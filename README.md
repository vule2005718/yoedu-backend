# YoEdu Backend

Backend quản lý trung tâm đào tạo (education center management system) được xây dựng với **Spring Boot**. Hệ thống hỗ trợ quản lý học viên, phụ huynh, giáo viên, phòng học, lịch học, khóa học, lớp học, ghi danh, điểm danh, học phí và báo cáo cho ban quản trị.

## Tính năng chính

- **Xác thực & phân quyền**: đăng nhập bằng JWT (OAuth2 Resource Server), phân quyền theo vai trò (Role-based Access Control) với Spring Security. Các vai trò: `ADMIN`, `ACADEMIC_STAFF`, `CASHIER`, `PARENT`.
- **Quản lý người dùng**: tạo tài khoản hệ thống (chỉ `ADMIN`).
- **Quản lý học viên & phụ huynh**: CRUD học viên, phụ huynh, liên kết học viên–phụ huynh, chống trùng số điện thoại phụ huynh và mã học viên.
- **Quản lý giáo viên**: CRUD giáo viên, phân vai trò giáo viên (`TeacherRole`), chống trùng thông tin giáo viên.
- **Quản lý học thuật**: khóa học (`Course`), lớp học (`CourseClass`) với trạng thái (`CourseClassStatus`), phòng học (`Room`), lịch học (`ScheduleSlot`).
- **Ghi danh (Enrollment)**: đăng ký học viên vào lớp, theo dõi trạng thái ghi danh (`EnrollmentStatus`).
- **Điểm danh (Attendance)**: ghi nhận điểm danh học viên theo lớp/ngày, tra cứu theo lớp, học viên hoặc ngày.
- **Học phí (Tuition Payment)**: ghi nhận thanh toán học phí (nhiều phương thức, trạng thái thanh toán), tra cứu công nợ/số dư còn lại theo enrollment.
- **Báo cáo & Dashboard**: tổng hợp số liệu tổng quan hệ thống và doanh thu theo từng tháng trong năm.
- **Xử lý lỗi tập trung**: `GlobalExceptionHandler` chuẩn hóa response lỗi, custom exception cho từng domain (trùng dữ liệu, không tìm thấy, vi phạm nghiệp vụ...).

## Công nghệ sử dụng

| Thành phần | Công nghệ |
|---|---|
| Ngôn ngữ | Java 21 |
| Framework | Spring Boot 4.0.7 (Web MVC, Data JPA, Security, Validation) |
| Xác thực | JWT qua Spring Security OAuth2 Resource Server |
| Cơ sở dữ liệu | MySQL 8.4 |
| Quản lý schema | Flyway Migration |
| Mapping DTO | MapStruct |
| Validation | Jakarta/Hibernate Validation |
| Boilerplate | Lombok |
| Kiểm thử | JUnit 5, Mockito, Spring Security Test |
| Triển khai local | Docker, Docker Compose |

## Kiến trúc & cấu trúc thư mục

Dự án tổ chức theo **package-by-feature**, mỗi domain là một package độc lập gồm Entity, Controller, Service, Repository, DTO riêng:

```
src/main/java/com/yoedu/backend/
├── auth/            # Đăng nhập, JWT
├── user/             # Tài khoản hệ thống
├── student/          # Học viên
├── parent/           # Phụ huynh
├── teacher/          # Giáo viên
├── course/           # Khóa học
├── courseclass/      # Lớp học
├── room/             # Phòng học
├── schedule/         # Lịch học (ScheduleSlot)
├── enrollment/        # Ghi danh học viên vào lớp
├── attendance/        # Điểm danh
├── payment/           # Thanh toán học phí
├── report/            # Dashboard & báo cáo doanh thu
├── common/error/      # Xử lý lỗi tập trung
├── config/            # Cấu hình Security, JWT, Password
└── health/            # Health check
```

Mỗi domain tuân theo luồng: `Controller → Service → Repository → Entity`, dữ liệu vào/ra được kiểm soát qua DTO (và MapStruct Mapper ở các domain phức tạp như `attendance`, `payment`).

## Phân quyền theo vai trò (RBAC)

| Nhóm endpoint | Vai trò được phép |
|---|---|
| `/api/health`, `POST /api/auth/login` | Public |
| `POST /api/users` | `ADMIN` |
| `/api/attendance/**` | `ADMIN`, `ACADEMIC_STAFF` |
| `/api/tuition-payments/**`, `/api/reports/**` | `ADMIN`, `CASHIER` |
| `/api/students/**`, `/api/teachers/**`, `/api/parents/**`, `/api/courses/**`, `/api/course-classes/**`, `/api/rooms/**`, `/api/schedule-slots/**`, `/api/enrollments/**` | `ADMIN`, `ACADEMIC_STAFF` |
| Còn lại | Yêu cầu đăng nhập (JWT hợp lệ) |

## Cài đặt & chạy dự án

### Yêu cầu
- JDK 21
- Maven (hoặc dùng `mvnw`/`mvnw.cmd` đi kèm)
- Docker & Docker Compose (để chạy MySQL)

### Các bước

1. Clone repo:
   ```bash
   git clone https://github.com/vule2005718/yoedu-backend.git
   cd yoedu-backend
   ```

2. Tạo file cấu hình môi trường từ mẫu:
   ```bash
   cp .env.example .env
   ```
   Cập nhật các biến trong `.env`: `MYSQL_ROOT_PASSWORD`, `MYSQL_DATABASE`, `MYSQL_USER`, `MYSQL_PASSWORD`, `JWT_SECRET` (Base64, 32 byte), `JWT_EXPIRATION_SECONDS`.

3. Khởi động MySQL bằng Docker Compose (map cổng host `3307` → container `3306`):
   ```bash
   docker compose up -d
   ```

4. Chạy ứng dụng (Flyway sẽ tự chạy migration khi khởi động):
   ```bash
   ./mvnw spring-boot:run
   ```

5. Chạy test:
   ```bash
   ./mvnw test
   ```

Ứng dụng mặc định chạy tại `http://localhost:8080`.

## Database migration (Flyway)

| Version | Nội dung |
|---|---|
| `V1__create_identity_schema.sql` | Schema người dùng, xác thực |
| `V2__create_academic_schema.sql` | Schema học thuật: học viên, phụ huynh, giáo viên, khóa học, lớp học, phòng, lịch học, ghi danh |
| `V3__create_attendance_and_tuition_schema.sql` | Schema điểm danh và học phí |

## API chính

| Method | Endpoint | Mô tả | Quyền |
|---|---|---|---|
| POST | `/api/auth/login` | Đăng nhập, trả về JWT | Public |
| GET | `/api/auth/me` | Thông tin người dùng hiện tại | Đăng nhập |
| POST | `/api/users` | Tạo tài khoản | `ADMIN` |
| POST | `/api/students` | Tạo học viên | `ADMIN`, `ACADEMIC_STAFF` |
| GET | `/api/students`, `/api/students/{id}` | Danh sách / chi tiết học viên | `ADMIN`, `ACADEMIC_STAFF` |
| POST | `/api/parents` | Tạo phụ huynh | `ADMIN`, `ACADEMIC_STAFF` |
| GET | `/api/parents`, `/api/parents/{id}` | Danh sách / chi tiết phụ huynh | `ADMIN`, `ACADEMIC_STAFF` |
| POST | `/api/teachers` | Tạo giáo viên | `ADMIN`, `ACADEMIC_STAFF` |
| GET | `/api/teachers`, `/api/teachers/{id}` | Danh sách / chi tiết giáo viên | `ADMIN`, `ACADEMIC_STAFF` |
| POST | `/api/courses` | Tạo khóa học | `ADMIN`, `ACADEMIC_STAFF` |
| GET | `/api/courses`, `/api/courses/{id}` | Danh sách / chi tiết khóa học | `ADMIN`, `ACADEMIC_STAFF` |
| POST | `/api/course-classes` | Tạo lớp học | `ADMIN`, `ACADEMIC_STAFF` |
| GET | `/api/course-classes`, `/api/course-classes/{id}` | Danh sách / chi tiết lớp học | `ADMIN`, `ACADEMIC_STAFF` |
| POST | `/api/rooms` | Tạo phòng học | `ADMIN`, `ACADEMIC_STAFF` |
| GET | `/api/rooms`, `/api/rooms/{id}` | Danh sách / chi tiết phòng học | `ADMIN`, `ACADEMIC_STAFF` |
| POST | `/api/schedule-slots` | Tạo lịch học | `ADMIN`, `ACADEMIC_STAFF` |
| GET | `/api/schedule-slots`, `/api/schedule-slots/{id}` | Danh sách / chi tiết lịch học | `ADMIN`, `ACADEMIC_STAFF` |
| POST | `/api/enrollments` | Ghi danh học viên vào lớp | `ADMIN`, `ACADEMIC_STAFF` |
| GET | `/api/enrollments`, `/api/enrollments/{id}` | Danh sách / chi tiết ghi danh | `ADMIN`, `ACADEMIC_STAFF` |
| POST | `/api/attendance` | Ghi nhận điểm danh | `ADMIN`, `ACADEMIC_STAFF` |
| GET | `/api/attendance?courseClassId=&studentId=&date=` | Tra cứu điểm danh (lọc theo lớp/học viên/ngày) | `ADMIN`, `ACADEMIC_STAFF` |
| POST | `/api/tuition-payments` | Ghi nhận thanh toán học phí | `ADMIN`, `CASHIER` |
| GET | `/api/tuition-payments?enrollmentId=` | Lịch sử thanh toán theo ghi danh | `ADMIN`, `CASHIER` |
| GET | `/api/tuition-payments/balance/{enrollmentId}` | Số dư/công nợ học phí | `ADMIN`, `CASHIER` |
| GET | `/api/reports/dashboard` | Tổng quan hệ thống | `ADMIN`, `CASHIER` |
| GET | `/api/reports/revenue?year=` | Doanh thu theo tháng trong năm | `ADMIN`, `CASHIER` |
| GET | `/api/health` | Health check | Public |

## Roadmap

- [ ] Bổ sung Swagger/OpenAPI documentation
- [ ] Thêm chức năng thông báo (notification)
- [ ] Viết CI pipeline (GitHub Actions) chạy test tự động

## Tác giả

**Lê Mạnh Vũ**
- GitHub: [@vule2005718](https://github.com/vule2005718)
- Email: vule2005718@gmail.com
