# YoEdu - Phần bổ sung để khớp nội dung CV

## Chức năng được bổ sung

1. Điểm danh học viên theo lượt ghi danh và ngày học.
2. Thu học phí, theo dõi số đã đóng và còn thiếu.
3. Dashboard tổng hợp học viên, lớp đang hoạt động, ghi danh, tỷ lệ chuyên cần,
   doanh thu và công nợ.
4. Báo cáo doanh thu theo 12 tháng của một năm.
5. MapStruct được dùng thật trong `AttendanceMapper` và `TuitionPaymentMapper`.
6. Phân quyền riêng cho ACADEMIC_STAFF và CASHIER.

## API mới

- `POST /api/attendance`
- `GET /api/attendance?courseClassId=1&date=2026-08-10`
- `GET /api/attendance?studentId=1`
- `POST /api/tuition-payments`
- `GET /api/tuition-payments?enrollmentId=1`
- `GET /api/tuition-payments/balance/1`
- `GET /api/reports/dashboard`
- `GET /api/reports/revenue?year=2026`

## Thứ tự áp dụng

Chép các file theo đúng cấu trúc thư mục, sau đó chạy:

```powershell
docker compose up -d
.\mvnw.cmd test
```

Flyway sẽ tự chạy migration `V3__create_attendance_and_tuition_schema.sql`.

Không sửa file V1 hoặc V2 đã chạy. Nếu V3 cần thay đổi sau khi đã dùng chung,
hãy tạo migration V4.
