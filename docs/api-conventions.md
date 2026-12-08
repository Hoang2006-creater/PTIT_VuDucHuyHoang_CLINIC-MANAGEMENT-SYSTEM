# Quy ước REST API – ClinicCare AI

## 1. Base URL & Versioning
- Mọi endpoint nghiệp vụ sử dụng tiền tố `/api/v1`.
- Không trả Entity JPA trực tiếp; luôn trả DTO qua chuẩn `ApiResponse<T>` hoặc `ErrorResponse`.

## 2. Cấu trúc Response chuẩn

### Thành công (`ApiResponse<T>`)
```json
{
  "success": true,
  "message": "Success",
  "data": {},
  "timestamp": "2026-12-08T08:00:00Z"
}
```

### Phân trang (`PageResponse<T>` trong trường `data`)
```json
{
  "content": [],
  "page": 0,
  "size": 20,
  "totalElements": 0,
  "totalPages": 0,
  "first": true,
  "last": true
}
```

### Lỗi (`ErrorResponse`)
```json
{
  "success": false,
  "code": "VALIDATION_ERROR",
  "message": "Invalid request",
  "errors": {
    "email": "Email format is invalid"
  },
  "timestamp": "2026-12-08T08:00:00Z"
}
```

## 3. Quy chuẩn HTTP Status Code
| Status | Ý nghĩa |
|---|---|
| `200 OK` | Truy vấn, cập nhật, đăng nhập, refresh, logout thành công |
| `201 Created` | Tạo mới tài nguyên (`POST /api/v1/auth/register`) |
| `204 No Content` | Xóa tài nguyên không trả nội dung |
| `400 Bad Request` | Lỗi dữ liệu đầu vào (`VALIDATION_ERROR`, `BAD_REQUEST`, `AI_SAFETY_VIOLATION`) |
| `401 Unauthorized` | Thiếu token, token hết hạn/không hợp lệ, sai thông tin đăng nhập |
| `403 Forbidden` | Không đủ vai trò RBAC hoặc Origin không hợp lệ |
| `404 Not Found` | Không tìm thấy tài nguyên |
| `409 Conflict` | Xung đột dữ liệu (ví dụ `EMAIL_ALREADY_EXISTS`) |
| `429 Too Many Requests` | Vượt giới hạn tần suất gọi API |
| `500 Internal Server Error` | Lỗi hệ thống nội bộ (không bao giờ trả stack trace hay secret) |
| `503 Service Unavailable` | Dịch vụ tạm thời không khả dụng (ví dụ `AI_SERVICE_UNAVAILABLE`) |

## 4. Danh sách API hiện có (Base Project)
| Method | Endpoint | Quyền truy cập | Mô tả |
|---|---|---|---|
| `POST` | `/api/v1/auth/register` | Public | Đăng ký tài khoản bệnh nhân (`ROLE_PATIENT`) |
| `POST` | `/api/v1/auth/login` | Public | Đăng nhập, trả Access Token + set HttpOnly Refresh Cookie |
| `POST` | `/api/v1/auth/refresh` | Public (HttpOnly Cookie) | Xoay vòng Refresh Token, cấp Access Token mới |
| `POST` | `/api/v1/auth/logout` | Public (HttpOnly Cookie) | Thu hồi Refresh Token và xóa cookie |
| `GET` | `/api/v1/auth/me` | Authenticated | Lấy hồ sơ người dùng hiện tại |
| `GET` | `/api/v1/ai/status` | Authenticated | Kiểm tra trạng thái bật/tắt module AI |
| `GET` | `/actuator/health` | Public | Kiểm tra trạng thái sức khỏe hệ thống |
| `GET` | `/swagger-ui.html` | Public (chỉ `dev`) | Tài liệu Swagger / OpenAPI tương tác |
