package com.fashionweb.service.order;

import com.fashionweb.util.PayOSSignature;
import com.fashionweb.util.PaymentConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Gọi API payOS (https://api-merchant.payos.vn): tạo link thanh toán và hỏi trạng thái. Chi tiết endpoint, tên header và
 * quy tắc ký lấy từ SDK chính thức github.com/payOSHQ/payos-lib-java.
 *
 * <p>Header bắt buộc: x-client-id, x-api-key. Phản hồi dạng {"code":"00","desc":"success","data":{...},"signature":"..."};
 * code "00" là thành công.
 */
public class PayOSClient {

    /** Kết quả tạo link: địa chỉ trang thanh toán payOS (có mã QR) để chuyển khách tới. */
    public record PaymentLink(String checkoutUrl, String paymentLinkId) {
    }

    /** Trạng thái một link: PENDING, PAID, CANCELLED, EXPIRED, PROCESSING, UNDERPAID. */
    public record PaymentStatusInfo(String status, long amountPaid, String paymentLinkId) {
    }

    /** Lỗi khi gọi payOS: message là câu tiếng Việt có thể hiện cho khách. */
    public static class PayOSException extends RuntimeException {
        public PayOSException(String message) {
            super(message);
        }

        public PayOSException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    private static final ObjectMapper JSON = new ObjectMapper();

    private final PaymentConfig config;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();

    public PayOSClient() {
        this(PaymentConfig.get());
    }

    public PayOSClient(PaymentConfig config) {
        this.config = config;
    }

    /**
     * POST /v2/payment-requests. description tối đa 25 ký tự (payOS giới hạn). Khách bấm hủy hoặc thanh toán xong sẽ được
     * payOS chuyển về cancelUrl hoặc returnUrl.
     */
    public PaymentLink createPaymentLink(long orderCode, long amount, String description, String returnUrl, String cancelUrl) {
        ObjectNode body = JSON.createObjectNode();
        body.put("orderCode", orderCode);
        body.put("amount", amount);
        body.put("description", description);
        body.put("cancelUrl", cancelUrl);
        body.put("returnUrl", returnUrl);
        body.put("signature", PayOSSignature.signPaymentRequest(amount, cancelUrl, description, orderCode, returnUrl,
                config.getChecksumKey()));
        JsonNode data = call(HttpRequest.newBuilder(URI.create(config.getBaseUrl() + "/v2/payment-requests"))
                .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8)));
        String url = data.path("checkoutUrl").asText("");
        if (url.isEmpty()) {
            throw new PayOSException("Không tạo được link thanh toán, vui lòng thử lại sau.");
        }
        return new PaymentLink(url, data.path("paymentLinkId").asText(""));
    }

    /** GET /v2/payment-requests/{orderCode}: trạng thái thanh toán hiện tại của link. */
    public PaymentStatusInfo getPaymentStatus(long orderCode) {
        JsonNode data = call(HttpRequest.newBuilder(URI.create(config.getBaseUrl() + "/v2/payment-requests/" + orderCode)).GET());
        return new PaymentStatusInfo(data.path("status").asText(""), data.path("amountPaid").asLong(0), data.path("id").asText(""));
    }

    private JsonNode call(HttpRequest.Builder request) {
        HttpRequest req = request
                .header("Content-Type", "application/json")
                .header("x-client-id", config.getClientId())
                .header("x-api-key", config.getApiKey())
                .timeout(Duration.ofSeconds(10))
                .build();
        try {
            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            JsonNode root = JSON.readTree(res.body());
            if (!"00".equals(root.path("code").asText())) {
                throw new PayOSException("payOS từ chối yêu cầu: " + root.path("desc").asText("không rõ lý do"));
            }
            return root.path("data");
        } catch (IOException e) {
            throw new PayOSException("Không kết nối được tới payOS, vui lòng thử lại sau.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new PayOSException("Kết nối tới payOS bị gián đoạn.", e);
        }
    }
}
