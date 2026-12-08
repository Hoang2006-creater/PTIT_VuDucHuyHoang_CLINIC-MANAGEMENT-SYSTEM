# Thiết kế Cơ sở dữ liệu – ClinicCare AI

## 1. Quy chuẩn chung
- **Hệ quản trị CSDL**: MySQL 8.4 (`cliniccare_db`, `utf8mb4_unicode_ci`, InnoDB).
- **Quản lý Schema**: Bắt buộc dùng **Flyway Migration** (`src/main/resources/db/migration`). Hibernate cấu hình `ddl-auto: validate`.
- **Khóa chính**: `BIGINT AUTO_INCREMENT` cho dữ liệu nghiệp vụ.
- **Múi giờ**: Mọi cột thời gian lưu theo **UTC** (`TIMESTAMP(6)`). Tầng hiển thị lịch khám chuyển đổi sang `Asia/Ho_Chi_Minh`.
- **Bảo mật Migration**: Không lưu mật khẩu, JWT secret, API key hoặc dữ liệu bệnh nhân thật trong các file migration.

## 2. Các bảng đã triển khai (Base Project)

### `roles` (`V1__init_auth_tables.sql`, seed tại `V2__seed_roles.sql`)
| Cột | Kiểu | Ràng buộc |
|---|---|---|
| `id` | `BIGINT` | PK, AUTO_INCREMENT |
| `name` | `VARCHAR(50)` | NOT NULL, UNIQUE (`ROLE_ADMIN`, `ROLE_DOCTOR`, `ROLE_PATIENT`, `ROLE_RECEPTIONIST`) |
| `description` | `VARCHAR(255)` | NULL |
| `created_at` / `updated_at` | `TIMESTAMP(6)` | NOT NULL (UTC) |

### `users`
| Cột | Kiểu | Ràng buộc |
|---|---|---|
| `id` | `BIGINT` | PK, AUTO_INCREMENT |
| `email` | `VARCHAR(255)` | NOT NULL, UNIQUE |
| `password_hash` | `VARCHAR(255)` | NOT NULL (BCrypt) |
| `full_name` | `VARCHAR(150)` | NOT NULL |
| `phone_number` | `VARCHAR(30)` | NULL |
| `enabled` | `BOOLEAN` | NOT NULL, DEFAULT TRUE, INDEX |
| `created_at` / `updated_at` | `TIMESTAMP(6)` | NOT NULL (UTC) |

### `user_roles`
- Composite PK `(user_id, role_id)`, FK tới `users(id)` (`ON DELETE CASCADE`) và `roles(id)` (`ON DELETE RESTRICT`).

### `refresh_tokens`
| Cột | Kiểu | Ràng buộc |
|---|---|---|
| `id` | `BIGINT` | PK, AUTO_INCREMENT |
| `user_id` | `BIGINT` | NOT NULL, FK → `users(id)` (`ON DELETE CASCADE`), INDEX |
| `token_hash` | `VARCHAR(64)` | NOT NULL, UNIQUE (SHA-256 hex) |
| `expires_at` | `TIMESTAMP(6)` | NOT NULL, INDEX |
| `revoked` | `BOOLEAN` | NOT NULL, DEFAULT FALSE |
| `revoked_at` | `TIMESTAMP(6)` | NULL |
| `replaced_by_token_hash` | `VARCHAR(64)` | NULL |
| `created_at` / `updated_at` | `TIMESTAMP(6)` | NOT NULL (UTC) |

## 3. Các bảng nghiệp vụ dự kiến (Chưa tạo migration)
`patients`, `doctors`, `specialties`, `doctor_specialties`, `doctor_schedules`, `appointment_slots`, `appointments`, `medical_records`, `prescriptions`, `prescription_details`, `medicines`, `clinic_services`, `invoices`, `payments`, `notifications`, `ai_conversations`, `ai_messages`, `ai_assessments`, `reviews`, `audit_logs`.

## 4. Thiết kế Transaction & Chống đặt trùng lịch (Cho module Appointment tương lai)
Để đảm bảo không xảy ra double-booking ngay cả khi nhiều bệnh nhân đặt cùng một khung giờ đồng thời:
1. **Nguồn dữ liệu nhất quán tại MySQL**: Không phụ thuộc hoàn toàn vào Redis lock.
2. **Unique Constraint trên slot đang hoạt động**: Ràng buộc duy nhất ở mức CSDL cho `(doctor_id, slot_start_utc)` (hoặc `appointment_slot_id` kết hợp trạng thái active) để ngăn tuyệt đối ghi trùng.
3. **Transaction & Pessimistic Locking (`SELECT ... FOR UPDATE`) hoặc Optimistic Locking (`@Version`)**:
   - Giao dịch `@Transactional` khóa bản ghi `appointment_slots` cần đặt (`PESSIMISTIC_WRITE`), kiểm tra `status = AVAILABLE`, cập nhật `status = BOOKED` và tạo bản ghi `appointments` trong cùng một transaction.
4. **Redis hỗ trợ giảm tải**: Có thể dùng Redis làm rate limit / giữ chỗ tạm (short TTL) trước bước xác nhận cuối, nhưng kiểm tra và xác nhận cuối cùng luôn thực hiện trong MySQL transaction.
