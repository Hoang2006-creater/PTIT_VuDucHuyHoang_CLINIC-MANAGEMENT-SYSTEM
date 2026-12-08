# Lộ trình phát triển – ClinicCare AI

## Phase 1 – Base Project (Đã hoàn thành)
- [x] Khởi tạo Monorepo (`backend/`, `frontend/`, `docs/`, `infrastructure/`, `.github/workflows/`).
- [x] Backend Java 21 + Spring Boot 3.5 + Gradle Groovy DSL + Gradle Wrapper.
- [x] Common API Response, ErrorResponse, PageResponse, GlobalExceptionHandler, BaseEntity (UTC).
- [x] Flyway Migrations (`V1` auth tables, `V2` seed 4 roles) + MySQL + Redis configuration.
- [x] Authentication & RBAC (`register`, `login`, `refresh` rotation, `logout`, `me`, 4 roles).
- [x] AI Foundation (`Spring AI BOM`, `AiProvider`, `AiSafetyValidator`, `SymptomPromptBuilder`, `AI_ENABLED=false`).
- [x] Frontend ReactJS + Vite + Tailwind CSS + Axios refresh queue + Zustand + TanStack Query + UI kit + Layouts + Auth Pages.
- [x] Dockerfiles (multi-stage non-root), Nginx config, Docker Compose, GitHub Actions CI.

## Phase 2 – Core Clinic Management & Scheduling (Chưa triển khai)
- [ ] Module `specialty`: Quản lý chuyên khoa và dịch vụ khám (`specialties`, `clinic_services`).
- [ ] Module `user`, `patient`, `doctor`: Quản lý tài khoản nhân sự, hồ sơ bác sĩ & bệnh nhân.
- [ ] Module `schedule`: Lịch làm việc bác sĩ và sinh khung giờ khám (`doctor_schedules`, `appointment_slots`).
- [ ] Module `appointment`: Đặt lịch khám trực tuyến với Transaction + Locking chống đặt trùng lịch.

## Phase 3 – Clinical Records & Billing (Chưa triển khai)
- [ ] Module `medicalrecord`: Hồ sơ bệnh án khám lâm sàng.
- [ ] Module `medicine` & `prescription`: Danh mục thuốc và kê đơn của bác sĩ.
- [ ] Module `payment`: Hóa đơn và thanh toán phòng khám (`invoices`, `payments`).
- [ ] Module `notification`: Nhắc lịch khám và thông báo trạng thái.

## Phase 4 – AI Clinical Intake Assistant (Chưa triển khai)
- [ ] Tích hợp LLM Provider thực tế qua Spring AI (OpenAI / Google Gemini) sau `AiProvider`.
- [ ] Hội thoại thu thập triệu chứng (`ai_conversations`, `ai_messages`, `ai_assessments`).
- [ ] Function Calling tra cứu chuyên khoa, bác sĩ và slot thực tế từ MySQL (bệnh nhân tự xác nhận đặt lịch).
- [ ] Tóm tắt triệu chứng tham khảo cho bác sĩ.
- [ ] RAG với nguồn tri thức y khoa đã được chuyên gia kiểm duyệt.

## Phase 5 – Reporting, Audit & Production Hardening (Chưa triển khai)
- [ ] Module `dashboard`: Báo cáo & thống kê từ dữ liệu vận hành thực tế.
- [ ] Module `audit`: Ghi vết thao tác nhạy cảm (`audit_logs`).
- [ ] Rate Limiting trên Redis cho các endpoint nhạy cảm (`/auth/*`, `/ai/*`).
- [ ] Kiểm thử hiệu năng, bảo mật và đánh giá chuyên môn y khoa trước khi triển khai thực tế.
