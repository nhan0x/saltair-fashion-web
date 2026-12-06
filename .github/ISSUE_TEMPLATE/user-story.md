---
name: User Story
about: One feature seen from the user's side, with Given/When/Then acceptance criteria
title: "[US-NN.NN] "
labels: "type: story"
assignees: ''
---

<!--
Quy ước: tiêu đề, nhãn và đề mục viết tiếng Anh, nội dung viết tiếng Việt.
Nhãn cần thêm: area (backend, frontend, devops, qa, docs), module (identity, catalog, order, admin, core),
priority (P0 đến P3), sprint-1 đến sprint-4 (đặt cùng milestone Sprint tương ứng). Sau khi tạo, nối Story vào Epic bằng sub-issue.
-->

## User Story
Là **<vai trò>**, tôi muốn **<việc cần làm>**, để **<lợi ích>**.

## Context
<!-- Một đến ba câu: bối cảnh và phạm vi của Story. -->

## Related Report Functions
<!-- Mã chức năng ở mục 2.4 của báo cáo, ví dụ G-04, C-06. Không có thì xóa mục này. -->

## Implementation Notes
<!-- Servlet, Service, DAO, JSP, bảng hoặc cột liên quan. -->
-

## Business Rules
<!-- Quy tắc có con số cụ thể: giới hạn, thời hạn, thứ tự kiểm tra. -->
-

## Acceptance Criteria
**AC1. <tên ngắn>**
- **Given** <điều kiện ban đầu>
- **When** <hành động>
- **Then** <kết quả đo được>

**AC2. <tên ngắn>**
- **Given**
- **When**
- **Then**

## Definition of Done
- [ ] Code đã merge vào `develop` qua Pull Request, có thành viên khác review
- [ ] `mvn test` xanh và các job CI xanh
- [ ] Các tiêu chí nghiệm thu ở trên đã thử trên bản chạy thật
- [ ] Không còn issue `[Bug]` liên quan chưa xử lý, hoặc đã ghi số issue bên cạnh

## Links
- Epic: #
- Related task: #

---
**General rules:** tạo nhánh riêng từ `develop`, PR ghi `Closes #<số-issue>`. Gặp lỗi thì tạo issue riêng, tiêu đề `[Bug] ...`, nhãn `bug`.
