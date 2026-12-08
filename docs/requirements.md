# Yêu cầu hệ thống – ClinicCare AI

## 1. Tổng quan dự án
- **Tên dự án**: ClinicCare AI – Hệ thống đặt lịch và quản lý phòng khám tích hợp trí tuệ nhân tạo.
- **Mục tiêu**: Hỗ trợ bệnh nhân đặt lịch khám trực tuyến, quản lý vận hành phòng khám (bác sĩ, lịch làm việc, hồ sơ bệnh án, đơn thuốc, hóa đơn) và tích hợp AI hỗ trợ sàng lọc triệu chứng ban đầu (chỉ mang tính tham khảo, không thay thế bác sĩ).

## 2. Vai trò người dùng (RBAC)
| Vai trò | Mã quyền | Trách nhiệm chính (Mục tiêu toàn dự án) |
|---|---|---|
| Quản trị viên | `ROLE_ADMIN` | Quản lý người dùng, bác sĩ, chuyên khoa, cấu hình hệ thống, báo cáo |
| Bác sĩ | `ROLE_DOCTOR` | Quản lý lịch làm việc, khám bệnh, lập hồ sơ bệnh án & đơn thuốc |
| Bệnh nhân | `ROLE_PATIENT` | Đăng ký tài khoản, đặt lịch khám, xem hồ sơ cá nhân, dùng trợ lý AI |
| Lễ tân | `ROLE_RECEPTIONIST` | Tiếp nhận check-in, hỗ trợ đặt lịch tại quầy, thu phí & hóa đơn |

## 3. Phạm vi giai đoạn Base Project (Đã triển khai)
- Kiến trúc Monorepo (`backend/`, `frontend/`, `docs/`, `infrastructure/`, `.github/workflows/`).
- Backend Spring Boot 3.5 + Java 21 + Gradle Groovy DSL + Gradle Wrapper.
- Chuẩn hóa API Response, ErrorResponse, PageResponse, GlobalExceptionHandler, BaseEntity (JPA Auditing UTC).
- Xác thực JWT Access Token + HttpOnly Cookie Refresh Token (SHA-256 hash + Rotation + Reuse Detection).
- Phân quyền RBAC cho 4 vai trò; đăng ký công khai chỉ gán `ROLE_PATIENT`.
- Flyway Migration (`users`, `roles`, `user_roles`, `refresh_tokens`) + seed 4 vai trò.
- Cấu hình Redis (`RedisTemplate`, `RedisCacheManager`) và Actuator Health / OpenAPI Swagger (chỉ bật trong `dev`).
- Kiến trúc nền tảng Module AI với Spring AI BOM, `AiProvider` abstraction, `AiSafetyValidator`, `SymptomPromptBuilder`, feature flag `AI_ENABLED=false`.
- Frontend ReactJS + Vite + Tailwind CSS + Axios single-flight refresh + Zustand (token trong bộ nhớ) + TanStack Query + UI Components dùng chung + 5 Layouts + 10 trang cơ bản.
- Dockerfiles (multi-stage, non-root), Nginx SPA/proxy, Docker Compose, GitHub Actions CI.

## 4. Phạm vi chưa triển khai (Lộ trình tiếp theo)
- User Management, Patient Management, Doctor Management, Specialty Management.
- Doctor Schedule Management & Appointment Booking (kèm cơ chế chống đặt trùng lịch).
- Medical Record Management, Prescription Management, Medicine Management.
- Billing & Payment, Notification, Dashboard & Reporting thực tế, Audit Log.
- Kết nối LLM Provider thật (OpenAI / Gemini), RAG y khoa kiểm duyệt, Function Calling.
