# AGENTS.md – AI Coding Agent Rules for ClinicCare AI

Tài liệu này quy định các nguyên tắc bắt buộc cho mọi AI coding agent khi làm việc trên repository **ClinicCare AI**.

## Nguyên tắc bắt buộc

1. **Luôn đọc tài liệu và kiểm tra workspace trước khi sửa code.** Đọc `README.md`, `docs/architecture.md`, `docs/database.md`, `docs/api-conventions.md`, và `docs/ai-safety.md` trước khi đề xuất hoặc thực hiện thay đổi.
2. **Backend bắt buộc sử dụng Java Spring Boot.** Toàn bộ backend và module AI chạy trên Java 21 + Spring Boot 3.x; không tạo thêm backend Python, Flask, FastAPI hay Node.js.
3. **Build Tool bắt buộc là Gradle – Groovy DSL.** Sử dụng `build.gradle`, `settings.gradle`, và Gradle Wrapper (`./gradlew` / `.\gradlew.bat`). Không dùng `build.gradle.kts`.
4. **Không chuyển đổi sang Maven.** Không tạo `pom.xml` hay Maven Wrapper (`mvnw`, `mvnw.cmd`).
5. **Không tự ý thay đổi kiến trúc dự án.** Giữ vững kiến trúc Modular Monolith (Package by Feature) với Layered Architecture bên trong từng module; không tách Microservices ở giai đoạn đầu.
6. **Không tự ý bổ sung framework không cần thiết.** Không thêm cơ sở dữ liệu ngoài phạm vi (ví dụ MongoDB) hoặc thư viện dư thừa khi chưa có yêu cầu rõ ràng.
7. **Không sửa module ngoài phạm vi yêu cầu.** Giới hạn thay đổi trong đúng module/chức năng được giao.
8. **Không xóa test để build thành công.** Không dùng `continue-on-error`, `-x test`, hay xóa/vô hiệu hóa test để che giấu lỗi.
9. **Không hardcode thông tin nhạy cảm.** Không hardcode mật khẩu, JWT secret, API key, hay dữ liệu cấu hình môi trường trong mã nguồn hoặc migration.
10. **Không thay đổi database schema mà không tạo Flyway Migration.** Luôn dùng `spring.jpa.hibernate.ddl-auto=validate` và tạo file migration theo chuẩn `V{version}__{description}.sql`; không chỉnh sửa file migration đã áp dụng.
11. **Không tự động commit hoặc push code.** Không chạy `git commit`, `git push`, `git push --force`, hay thay đổi remote Git khi chưa có yêu cầu rõ ràng từ người dùng.
12. **Không ghi đè mã nguồn hiện có khi chưa kiểm tra.** Luôn đọc kỹ file hiện hữu trước khi chỉnh sửa.
13. **Không trả Entity trực tiếp ra API.** Luôn dùng Request/Response DTO và Mapper; không để lộ `passwordHash` hoặc thông tin nhạy cảm.
14. **Không tạo logic trùng lặp.** Tái sử dụng common response, exception handling, validation, Axios client và UI components dùng chung.
15. **Không đánh dấu chức năng hoàn thành nếu chưa kiểm chứng.** Chỉ báo cáo hoàn thành sau khi đã build/test/kiểm tra thực tế và nêu rõ hạn chế nếu có.
16. **Không tạo chức năng y tế giả để trình diễn như chức năng thực tế.** Không tạo dữ liệu chẩn đoán giả, tỷ lệ mắc bệnh thiếu cơ sở, hay số liệu thống kê giả lập như dữ liệu thật; tuân thủ nghiêm `docs/ai-safety.md`.
17. **Phải chạy test sau khi thay đổi code nếu môi trường cho phép.** Chạy đầy đủ unit test, integration test (nếu môi trường hỗ trợ), lint và build.
18. **Phải báo cáo các file đã tạo và chỉnh sửa.** Liệt kê chính xác đường dẫn file thay đổi sau mỗi đợt công việc.
19. **Phải báo cáo lỗi và hạn chế còn tồn tại.** Minh bạch mọi lỗi gặp phải, điều kiện môi trường chưa kiểm chứng được, và bước tiếp theo.
20. **Ưu tiên Clean Code, SOLID, DRY và Separation of Concerns.** Không over-engineering, không tạo class/interface rỗng dư thừa.
