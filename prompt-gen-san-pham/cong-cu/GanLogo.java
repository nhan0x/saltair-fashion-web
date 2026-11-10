import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;

/**
 * Gắn logo Saltair vào ảnh sản phẩm, đưa về khổ chuẩn của web: vuông 1200x1200, nền xám nhạt, JPG.
 * Logo cao khoảng 125px, cách mép phải và mép dưới 44px (giống 24 ảnh sản phẩm đang có).
 *
 * Không cần thư viện ngoài, chạy thẳng bằng Java 17 (dự án đã có):
 *   java prompt-gen-san-pham/cong-cu/GanLogo.java <ảnh hoặc thư mục vào> <ảnh .jpg hoặc thư mục ra> [đường dẫn logo]
 * Ví dụ cả thư mục:
 *   java prompt-gen-san-pham/cong-cu/GanLogo.java prompt-gen-san-pham/anh-goc prompt-gen-san-pham/anh-da-gan-logo
 *
 * Chỉ đọc JPG và PNG. Ảnh WebP hoặc HEIC thì đổi trước bằng sips (có sẵn trên macOS):
 *   sips -s format png anh.webp --out anh.png
 */
public class GanLogo {

    static final int SIZE = 1200;
    static final Color BACKGROUND = new Color(0xED, 0xED, 0xED);
    static final int LOGO_HEIGHT = 125;
    static final int MARGIN = 44;
    static final String DEFAULT_LOGO = "src/main/webapp/assets/brand/saltair-logo.png";

    public static void main(String[] args) throws IOException {
        if (args.length < 2) {
            System.err.println("Dùng: java GanLogo.java <ảnh hoặc thư mục vào> <ảnh .jpg hoặc thư mục ra> [logo.png]");
            System.exit(1);
        }
        File in = new File(args[0]);
        File out = new File(args[1]);
        BufferedImage raw = ImageIO.read(new File(args.length > 2 ? args[2] : DEFAULT_LOGO));
        if (raw == null) {
            throw new IOException("Không đọc được logo");
        }
        BufferedImage logo = inkOnly(raw);
        if (in.isDirectory()) {
            if (!out.exists() && !out.mkdirs()) {
                throw new IOException("Không tạo được thư mục " + out);
            }
            File[] files = in.listFiles((d, n) -> n.toLowerCase(Locale.ROOT).matches(".*\\.(jpe?g|png)$"));
            Arrays.sort(files);
            int ok = 0;
            for (File f : files) {
                String base = f.getName().replaceFirst("\\.[^.]+$", "");
                if (process(f, new File(out, base + ".jpg"), logo)) {
                    ok++;
                }
            }
            System.out.println("Xong " + ok + "/" + files.length + " ảnh -> " + out);
        } else {
            process(in, out, logo);
        }
    }

    /**
     * Chỉ giữ nét mực của logo: mọi điểm ảnh thành màu gần đen, độ trong suốt theo độ đậm.
     * File logo có điểm ảnh gần trắng ở nền, nếu dán thẳng sẽ thành một khung trắng mờ trên nền xám.
     */
    static BufferedImage inkOnly(BufferedImage src) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                int r = (argb >> 16) & 0xFF, gr = (argb >> 8) & 0xFF, b = argb & 0xFF;
                int lum = (r * 299 + gr * 587 + b * 114) / 1000;
                int alpha = Math.min(a, 255 - lum);
                out.setRGB(x, y, (alpha << 24) | 0x111111);
            }
        }
        return out;
    }

    static boolean process(File src, File dst, BufferedImage logo) throws IOException {
        BufferedImage img = ImageIO.read(src);
        if (img == null) {
            System.err.println("BỎ QUA (không đọc được, hãy đổi sang PNG/JPG): " + src);
            return false;
        }
        BufferedImage canvas = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = canvas.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(BACKGROUND);
        g.fillRect(0, 0, SIZE, SIZE);

        // Đưa ảnh vào khung vuông (giữ tỉ lệ, canh giữa; ảnh vuông thì phủ kín khung)
        double scale = Math.min((double) SIZE / img.getWidth(), (double) SIZE / img.getHeight());
        int w = (int) Math.round(img.getWidth() * scale);
        int h = (int) Math.round(img.getHeight() * scale);
        g.drawImage(img, (SIZE - w) / 2, (SIZE - h) / 2, w, h, null);

        // Logo góc dưới phải
        int lh = LOGO_HEIGHT;
        int lw = (int) Math.round((double) logo.getWidth() * lh / logo.getHeight());
        g.drawImage(logo, SIZE - MARGIN - lw, SIZE - MARGIN - lh, lw, lh, null);
        g.dispose();

        File parent = dst.getAbsoluteFile().getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Không tạo được thư mục " + parent);
        }
        ImageWriter writer = ImageIO.getImageWritersByFormatName("jpg").next();
        ImageWriteParam param = writer.getDefaultWriteParam();
        param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        param.setCompressionQuality(0.9f);
        try (ImageOutputStream ios = ImageIO.createImageOutputStream(dst)) {
            writer.setOutput(ios);
            writer.write(null, new IIOImage(canvas, null, null), param);
        } finally {
            writer.dispose();
        }
        System.out.println("OK  " + src.getName() + " -> " + dst);
        return true;
    }
}
