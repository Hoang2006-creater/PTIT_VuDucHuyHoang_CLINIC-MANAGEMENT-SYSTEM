# Nguyên tắc An toàn Trí tuệ Nhân tạo – ClinicCare AI

## 1. Vai trò & Giới hạn lâm sàng
Trí tuệ nhân tạo trong ClinicCare AI **chỉ đóng vai trò hỗ trợ tiếp nhận triệu chứng, sàng lọc mức độ khẩn cấp sơ bộ và gợi ý chuyên khoa phù hợp**. AI **không thay thế** bác sĩ trong thăm khám, chẩn đoán xác định và điều trị.

## 2. Các nguyên tắc an toàn bắt buộc
1. **Không khẳng định chẩn đoán bệnh** khi chưa có xác nhận chính thức của bác sĩ.
2. **Không kê đơn thuốc**, không gợi ý liều dùng hoặc phác đồ điều trị tự ý.
3. **Không tự tạo tỷ lệ/xác suất mắc bệnh thiếu căn cứ khoa học**.
4. **Không tự động ghi kết quả AI vào hồ sơ chẩn đoán chính thức** (`medical_records`).
5. **Không tự động đặt lịch khám** khi bệnh nhân chưa trực tiếp xem xét và xác nhận.
6. **Khử định danh dữ liệu (De-identification)**: Không gửi họ tên, email, số điện thoại, CCCD hoặc thông tin định danh không cần thiết tới LLM Provider.
7. **Không ghi nội dung hội thoại y tế nhạy cảm vào application log**.
8. **Chống Prompt Injection**: Kiểm tra đầu vào bằng `AiSafetyValidator` trước khi dựng prompt.
9. **Phát hiện cấp cứu tất định (Deterministic Red-Flag Screening)**: Không phụ thuộc hoàn toàn vào LLM; các dấu hiệu nguy hiểm (đau ngực dữ dội, khó thở nặng, bất tỉnh, co giật, dấu hiệu đột quỵ...) được xử lý ngay bằng quy tắc an toàn cứng và hướng dẫn gọi cấp cứu 115.
10. **Ép buộc Disclaimer & Kiểm soát cấu trúc Output**: Mọi phản hồi đều phải qua `AiSafetyValidator.sanitizeOutput` để đảm bảo đúng cấu trúc `SymptomAnalysisResponse` và mang thông điệp miễn trừ trách nhiệm chuẩn:
    > *"Thông tin chỉ mang tính tham khảo và không thay thế chẩn đoán của bác sĩ."*
11. **Timeout, Rate Limit và Fallback**: Giới hạn thời gian chờ (`AI_TIMEOUT_MS`), giới hạn tần suất gọi và xử lý lỗi `503 AI_SERVICE_UNAVAILABLE` rõ ràng khi nhà cung cấp AI không khả dụng.
12. **Đánh giá chuyên môn trước khi vận hành thực tế**: Không đưa tính năng AI vào sử dụng y tế thực tế khi chưa được hội đồng chuyên môn kiểm duyệt.

## 3. Cấu trúc Output chuẩn (`SymptomAnalysisResponse`)
```json
{
  "symptomSummary": "",
  "followUpQuestions": [],
  "possibleConditions": [],
  "urgencyLevel": "UNKNOWN",
  "recommendedSpecialty": null,
  "recommendations": [],
  "warningSigns": [],
  "disclaimer": "Thông tin chỉ mang tính tham khảo và không thay thế chẩn đoán của bác sĩ."
}
```
Mức độ sàng lọc hợp lệ (`UrgencyLevel`): `ROUTINE`, `URGENT`, `EMERGENCY`, `UNKNOWN`.

## 4. Phạm vi trong Base Project
- Mặc định `AI_ENABLED=false` (`DisabledAiProvider`).
- Backend khởi động và hoạt động bình thường **không cần `AI_API_KEY`**.
- Chưa gọi LLM thật, chưa triển khai RAG và chưa tạo chẩn đoán giả lập.
