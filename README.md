# Department Management API

REST API quản lý phòng ban, nhân viên, avatar và hồ sơ ứng tuyển. Dự án triển khai tuần tự các yêu cầu trong `Exercise01.md` đến `Exercise06.md`, sử dụng Spring Boot, PostgreSQL, Bean Validation và Cloudinary.

## Chức năng

- Tạo phòng ban với validation tên và mô tả.
- Tạo nhân viên, kiểm tra phòng ban tồn tại và email không trùng.
- Upload avatar JPG/JPEG/PNG nhỏ hơn 2MB.
- Nộp hồ sơ ứng tuyển dạng multipart với CV PDF.
- Rollback bản ghi ứng viên nếu upload Cloudinary thất bại.
- Chuẩn hóa mọi kết quả đã xử lý theo `status`, `message`, `data`.

## Yêu cầu môi trường

- Java 17+
- Docker (để chạy integration test bằng Testcontainers)
- PostgreSQL đang lắng nghe tại `localhost:5432`
- Tài khoản Cloudinary

Tạo database trước lần chạy đầu tiên:

```bash
createdb -h localhost -p 5432 -U rikkei department_management
```

Cấu hình được đọc từ biến môi trường; các giá trị PostgreSQL local đã có mặc định trong `application.properties`:

```bash
export DB_URL='jdbc:postgresql://localhost:5432/department_management'
export DB_USERNAME='rikkei'
export DB_PASSWORD='rikkei'
export CLOUDINARY_URL='cloudinary://<api-key>:<api-secret>@<cloud-name>'
```

Không đưa `CLOUDINARY_URL` thật vào source code hoặc Postman collection. Để URL CV PDF truy cập được, trong Cloudinary Console mở **Settings → Security** và bật **Allow delivery of PDF and ZIP files**.

## Chạy dự án

```bash
./mvnw spring-boot:run
```

Ứng dụng mặc định chạy tại `http://localhost:8080`. Hibernate cập nhật schema vào database `department_management` khi khởi động.

## Kiến trúc

Mã nguồn nằm dưới `com.example.departmentmanagement` và tách theo trách nhiệm:

```text
config/       cấu hình Cloudinary
controller/   HTTP và mapping request/response
dto/          input validation và output projection
exception/    custom exception và global error mapping
model/        JPA entity và hành vi domain
repository/   Spring Data JPA persistence
service/      use-case interface
service/impl/ implementation và transaction boundary
```

Controller phụ thuộc vào service interface; dịch vụ lưu file phụ thuộc vào `FileStorageService`, nên có thể thay Cloudinary bằng implementation khác mà không đổi use case.

## API

| Method | Endpoint | Content-Type | Kết quả thành công |
| --- | --- | --- | --- |
| `POST` | `/api/v1/departments` | `application/json` | `201 Created` |
| `POST` | `/api/v1/employees` | `application/json` | `201 Created` |
| `PUT` | `/api/v1/employees/{id}/avatar` | `multipart/form-data` | `200 OK` |
| `POST` | `/api/v1/candidates/apply` | `multipart/form-data` | `201 Created` |

Ví dụ tạo phòng ban:

```bash
curl -X POST http://localhost:8080/api/v1/departments \
  -H 'Content-Type: application/json' \
  -d '{"name":"Engineering","description":"Software development"}'
```

Ví dụ tạo nhân viên (thay `departmentId` bằng ID đã tạo):

```bash
curl -X POST http://localhost:8080/api/v1/employees \
  -H 'Content-Type: application/json' \
  -d '{"fullName":"Nguyễn Văn An","email":"an@example.com","phone":"0912345678","salary":8000000,"departmentId":1}'
```

Ví dụ upload file:

```bash
curl -X PUT http://localhost:8080/api/v1/employees/1/avatar \
  -F 'file=@/path/to/avatar.jpg'

curl -X POST http://localhost:8080/api/v1/candidates/apply \
  -F 'name=Nguyễn Văn An' \
  -F 'email=an@example.com' \
  -F 'cvFile=@/path/to/cv.pdf;type=application/pdf'
```

Response thành công và thất bại dùng cùng envelope:

```json
{
  "status": "SUCCESS",
  "message": "Tạo phòng ban thành công",
  "data": {
    "id": 1,
    "name": "Engineering",
    "description": "Software development"
  }
}
```

Các status nghiệp vụ chính: `400` cho validation/file sai, `404` khi không tìm thấy phòng ban hoặc nhân viên, `409` khi email trùng, và `500` khi lưu file thất bại.

## Kiểm thử

```bash
./mvnw test
./mvnw package
```

Bộ test gồm unit test cho service, MVC slice test cho toàn bộ kết quả endpoint và integration test PostgreSQL cho khóa ngoại cùng rollback transaction. Docker phải đang chạy để Testcontainers khởi tạo PostgreSQL 16 biệt lập.

## Postman scenarios

Import [postman/DepartmentManagement.postman_collection.json](postman/DepartmentManagement.postman_collection.json) vào Postman. Collection dùng biến `baseUrl`, tự lưu `departmentId`/`employeeId` từ request thành công và có test script cho status cùng response envelope.

Các request multipart không chứa đường dẫn máy cá nhân. Sau khi import, chọn file tương ứng trong tab **Body** cho các scenario avatar/CV; với scenario kích thước biên, chọn file đúng kích thước được ghi trong tên request.
