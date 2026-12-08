# Kiến trúc hệ thống – ClinicCare AI

## 1. Phong cách kiến trúc
- **Monorepo**: Quản lý đồng bộ Backend, Frontend, Infrastructure, CI/CD và tài liệu.
- **Modular Monolith (Package by Feature)**: Tổ chức theo từng phân hệ nghiệp vụ trong `com.cliniccare.modules.*`, không tách Microservices ở giai đoạn đầu để tối ưu tính nhất quán giao dịch và tốc độ phát triển.
- **Layered Architecture bên trong mỗi module**: `controller` → `service` → `repository` → `entity` / `dto` / `mapper`.
- **AI tích hợp trực tiếp trong Java Spring Boot** thông qua Spring AI (`spring-ai-bom`), không phát sinh service Python hay Node.js.

## 2. Sơ đồ luồng hệ thống
```text
Browser (React SPA)
   │
   ├── (Docker) Nginx (:3000 -> :8080) ── /api/* ──▶ Spring Boot Backend (:8080)
   │                                                      ├── Spring Security + JWT + Cookie Origin Filter
   │                                                      ├── Auth Module (JWT + Refresh Rotation)
   │                                                      ├── AI Module Foundation (AI_ENABLED=false)
   │                                                      ├── MySQL 8.4 (cliniccare_db, Flyway, UTC)
   │                                                      └── Redis 7.4 (Cache / Rate-limit readiness)
   └── (Dev Vite :5173) ── VITE_API_BASE_URL ───────────▶ Spring Boot Backend (:8080)
```

## 3. Chiến lược xác thực & bảo mật phiên
1. **Access Token (JWT HS256)**: Thời hạn ngắn (mặc định 15 phút), gửi qua header `Authorization: Bearer <token>`, Frontend chỉ lưu **trong bộ nhớ** (Zustand store), không lưu `localStorage`.
2. **Refresh Token (Opaque 48 bytes)**: Lưu trong **HttpOnly Cookie** (`cliniccare_refresh_token`, `Path=/api/v1/auth`, `SameSite=Lax` ở dev / `Strict` + `Secure=true` ở prod). Database chỉ lưu **SHA-256 hash** (`token_hash`).
3. **Refresh Token Rotation & Reuse Detection**: Mỗi lần `POST /api/v1/auth/refresh`, token cũ bị thu hồi và liên kết tới hash mới; nếu phát hiện tái sử dụng token đã bị thu hồi, toàn bộ refresh token đang hoạt động của người dùng sẽ bị thu hồi ngay lập tức.
4. **Phòng chống CSRF cho Cookie Endpoints**: Kết hợp `SameSite` cookie, CORS allowlist (`allowCredentials=true`) và `CookieOriginValidationFilter` kiểm tra `Origin` trên `POST /api/v1/auth/refresh` và `POST /api/v1/auth/logout`.
5. **Khởi tạo Admin an toàn**: Không có mật khẩu mặc định trong migration hay production. Chỉ kích hoạt khi đặt tường minh `ADMIN_BOOTSTRAP_ENABLED=true`, `ADMIN_BOOTSTRAP_EMAIL`, và `ADMIN_BOOTSTRAP_PASSWORD` (>= 12 ký tự).

## 4. Kiến trúc Module AI (`com.cliniccare.modules.ai`)
- `AiProvider` interface tách biệt hoàn toàn nghiệp vụ với nhà cung cấp LLM cụ thể (OpenAI, Gemini, Mock).
- `AiConfig` đăng ký `DisabledAiProvider` mặc định khi `AI_ENABLED=false`, đảm bảo ứng dụng khởi chạy bình thường mà không cần `AI_API_KEY`.
- `AiSafetyValidator` kiểm tra Prompt Injection, nhận diện dấu hiệu cấp cứu tất định (không phụ thuộc hoàn toàn vào LLM) và ép buộc disclaimer chuẩn trên mọi output.
- `SymptomPromptBuilder` sử dụng `PromptTemplate` của Spring AI.

## 5. Vai trò của Redis
- Đã tích hợp `RedisTemplate` và `RedisCacheManager` với TTL theo từng nhóm cache (`specialties` 60m, `doctors` 15m, `rateLimit` 1m, mặc định 10m).
- Chuẩn bị sẵn cho cache danh mục, rate limiting, trạng thái tạm thời và hỗ trợ kiểm soát tải đặt lịch.
- Không lưu thông tin y tế nhạy cảm không cần thiết trong Redis; MySQL luôn là nguồn dữ liệu chính (source of truth).
