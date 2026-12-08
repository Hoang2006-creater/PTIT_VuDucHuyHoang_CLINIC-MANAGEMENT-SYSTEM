# ClinicCare AI – Hệ thống đặt lịch và quản lý phòng khám tích hợp trí tuệ nhân tạo

ClinicCare AI là hệ thống web hỗ trợ bệnh nhân đặt lịch khám trực tuyến, quản lý hoạt động phòng khám (bác sĩ, bệnh nhân, lịch làm việc, hồ sơ bệnh án, đơn thuốc, thanh toán) và tích hợp trí tuệ nhân tạo hỗ trợ sàng lọc triệu chứng ban đầu, gợi ý chuyên khoa.

> **Lưu ý quan trọng**: Trợ lý AI chỉ đóng vai trò hỗ trợ tham khảo, không thay thế chẩn đoán chính thức và chỉ định điều trị của bác sĩ. Hiện tại repository đang ở giai đoạn **Base Project**.

---

## 1. Kiến trúc & Công nghệ

- **Kiến trúc**: Monorepo, Modular Monolith (Package by Feature), Layered Architecture bên trong từng module, RESTful API `/api/v1`.
- **Backend**: Java 21, Spring Boot 3.5.13, Gradle 8.14.3 (Groovy DSL + Gradle Wrapper), Spring Web, Spring Security, JWT (JJWT 0.12.6), Spring Data JPA, Hibernate (`ddl-auto: validate`), Jakarta Bean Validation, MySQL 8.4, Redis 7.4, Flyway Migration, Lombok, SpringDoc OpenAPI 2.8.8, Spring Boot Actuator, Spring AI BOM 1.0.3 (`spring-ai-client-chat`), JUnit 5, Mockito, Testcontainers.
- **Frontend**: React 19, Vite 6, JavaScript ES6+, Tailwind CSS 3.4, React Router DOM 7, Axios, Zustand 5, TanStack Query 5, React Hook Form 7, Lucide React, ESLint 9, Prettier, Vitest 3, React Testing Library.
- **DevOps**: Docker (multi-stage, non-root), Docker Compose, Nginx, GitHub Actions CI.

---

## 2. Cấu trúc thư mục

```text
ClinicCare-AI/
├── backend/                     # Spring Boot 3.5 + Java 21 + Gradle Groovy
│   ├── build.gradle
│   ├── settings.gradle
│   ├── gradlew / gradlew.bat
│   ├── gradle/wrapper/
│   ├── Dockerfile
│   └── src/
├── frontend/                    # ReactJS + Vite + Tailwind CSS
│   ├── Dockerfile
│   ├── package.json
│   ├── package-lock.json
│   └── src/
├── docs/                        # Tài liệu kỹ thuật
│   ├── requirements.md
│   ├── architecture.md
│   ├── database.md
│   ├── api-conventions.md
│   ├── ai-safety.md
│   └── development-roadmap.md
├── infrastructure/
│   └── nginx/default.conf
├── .github/workflows/ci.yml
├── docker-compose.yml
├── .env.example
├── .gitignore
├── AGENTS.md
└── README.md
```

---

## 3. Yêu cầu môi trường

- **JDK 21** (khuyến nghị Eclipse Temurin 21). Không cần cài đặt Gradle toàn cục (sử dụng Gradle Wrapper).
- **Node.js 22 LTS** & npm 10+.
- **Docker** & **Docker Compose** (để chạy MySQL, Redis, hoặc toàn bộ stack và Testcontainers).

---

## 4. Cấu hình biến môi trường (`.env`)

1. Tạo file `.env` từ mẫu tại thư mục gốc (và `frontend/.env` nếu chạy Vite riêng):
   ```powershell
   Copy-Item .env.example .env
   Copy-Item frontend\.env.example frontend\.env
   ```
2. Sinh `JWT_SECRET` ngẫu nhiên tối thiểu 256-bit (32 bytes) dạng Base64:
   - **Windows PowerShell**:
     ```powershell
     [Convert]::ToBase64String((1..48 | ForEach-Object { Get-Random -Maximum 256 }))
     ```
   - **Linux / macOS / Git Bash**:
     ```bash
     openssl rand -base64 48
     ```
3. Điền các giá trị `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD`, `JWT_SECRET` vào `.env`. **Không commit `.env` lên Git.**
4. **Lưu ý quan trọng về Spring Boot và `.env`**:
   - Spring Boot **không tự động đọc** file `.env` khi chạy bằng `./gradlew bootRun`.
   - **Phân biệt địa chỉ DB & Redis**:
     - Chạy Backend trực tiếp trên máy local (MySQL/Redis chạy qua Docker): `DB_HOST=localhost`, `DB_PORT=3307`, `REDIS_HOST=localhost`.
     - Chạy Backend trong Docker Compose: `docker-compose.yml` tự ghi đè `DB_HOST=mysql`, `DB_PORT=3306`, `REDIS_HOST=redis`.
   - **Biến `VITE_*`**: Mọi biến bắt đầu bằng `VITE_` sẽ được nhúng vào bundle trình duyệt — tuyệt đối không chứa secret.

### Nạp biến môi trường trên Windows PowerShell (trước khi chạy `bootRun`)
```powershell
Get-Content .env | Where-Object { $_ -and $_ -notmatch '^#' } | ForEach-Object {
    $parts = $_ -split '=', 2
    [Environment]::SetEnvironmentVariable($parts[0].Trim(), $parts[1].Trim(), 'Process')
}
```

### Nạp biến môi trường trong IntelliJ IDEA
1. Mở thư mục `backend` (hoặc mở root monorepo và chọn Gradle project `backend/build.gradle`).
2. Vào **File → Project Structure → Project SDK**: chọn **JDK 21**.
3. Vào **Run → Edit Configurations → `ClinicCareApplication`**:
   - Đặt **Environment variables** từ file `.env` (hoặc cài plugin *EnvFile* trỏ tới `.env` ở thư mục gốc).
   - Chọn Active profile `dev`.

---

## 5. Hướng dẫn chạy & kiểm thử

### 5.1. Khởi chạy bằng Docker Compose (Khuyên dùng)
```bash
docker compose config
docker compose up -d --build
docker compose ps
docker compose logs -f backend
docker compose down
```
- Frontend (Nginx): `http://localhost:3000`
- Backend API: `http://localhost:8080`
- Swagger UI (chỉ bật ở profile `dev`): `http://localhost:8080/swagger-ui.html`
- Health Endpoint: `http://localhost:8080/actuator/health`

### 5.2. Chạy Backend bằng Gradle Wrapper

**Windows PowerShell** (đảm bảo `JAVA_HOME` trỏ tới JDK 21):
```powershell
cd backend
.\gradlew.bat --version
.\gradlew.bat bootRun
.\gradlew.bat test
.\gradlew.bat integrationTest
.\gradlew.bat clean build
.\gradlew.bat bootJar
```

**Linux / macOS**:
```bash
cd backend
./gradlew --version
./gradlew bootRun
./gradlew test
./gradlew integrationTest
./gradlew clean build
./gradlew bootJar
```
File thực thi Spring Boot JAR được đóng gói tại `backend/build/libs/cliniccare.jar`.

### 5.3. Chạy Frontend (Vite)
```bash
cd frontend
npm ci
npm run dev
npm run lint
npm run test
npm run build
```
*(Trên Windows PowerShell có Execution Policy hạn chế `npm.ps1`, có thể dùng `npm.cmd` thay cho `npm`.)*
- Frontend Vite Dev Server: `http://localhost:5173`

---

## 6. Trạng thái chức năng

### Đã hoàn thành (Base Project)
- Kiến trúc Monorepo, Gradle Wrapper (Groovy DSL, Java 21), React Vite + Tailwind CSS.
- Common API Response (`ApiResponse`, `ErrorResponse`, `PageResponse`), `GlobalExceptionHandler`, `BaseEntity` (JPA Auditing UTC).
- Flyway Migration cho `roles`, `users`, `user_roles`, `refresh_tokens` và seed 4 vai trò.
- Authentication APIs (`/api/v1/auth/register`, `/login`, `/refresh`, `/logout`, `/me`) với BCrypt, JWT Access Token, HttpOnly Cookie Refresh Token Rotation & Reuse Detection, Origin CSRF defense, RBAC 4 vai trò.
- Khởi tạo Admin ban đầu an toàn qua biến môi trường (tắt mặc định, không dùng mật khẩu cứng).
- Cấu hình Redis (`RedisTemplate`, `RedisCacheManager`), Actuator Health, Swagger OpenAPI (chỉ bật trong `dev`).
- Kiến trúc nền tảng Module AI (`Spring AI BOM`, `AiProvider`, `AiSafetyValidator`, `SymptomPromptBuilder`, `AI_ENABLED=false` mặc định, `GET /api/v1/ai/status`).
- Frontend UI Components dùng chung, 5 Layouts theo vai trò, 10 trang (Home, About, Login, Register, 4 Dashboards, 403, 404), Axios single-flight refresh, Zustand in-memory token store, ProtectedRoute & RoleBasedRoute.
- Backend & Frontend Dockerfiles (multi-stage non-root), Nginx SPA/proxy, Docker Compose, GitHub Actions CI.

### Chưa triển khai (Xem `docs/development-roadmap.md`)
- Quản lý Người dùng, Bệnh nhân, Bác sĩ, Chuyên khoa, Lịch làm việc bác sĩ.
- Đặt lịch khám trực tuyến (Booking & Double-booking prevention).
- Hồ sơ bệnh án, Đơn thuốc, Danh mục thuốc, Hóa đơn & Thanh toán, Thông báo.
- Kết nối LLM Provider thật (OpenAI / Gemini), RAG y khoa kiểm duyệt, Function Calling.
- Dashboard thống kê dữ liệu thực và Audit Log.

---

## 7. Quy ước Git

- **Nhánh chính**: `main`, `develop`.
- **Nhánh tính năng**: `feature/base-project`, `feature/auth`, `feature/user-management`, `feature/doctor-management`, `feature/patient-management`, `feature/schedule`, `feature/appointment`, `feature/medical-record`, `feature/ai-diagnosis`, `feature/payment`, `feature/notification`, `feature/dashboard`.
- **Commit Convention**: `feat:`, `fix:`, `refactor:`, `docs:`, `test:`, `chore:`, `ci:`, `build:`.
