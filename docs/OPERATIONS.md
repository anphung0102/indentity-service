# Tài liệu vận hành — Identity Service (kèm Job/Industry)

## 1) Mục tiêu hệ thống
Dịch vụ cung cấp:
- Quản lý người dùng (User), vai trò (Role), quyền (Permission)
- Xác thực/ủy quyền bằng JWT (OAuth2 Resource Server)
- Module tuyển dụng (Job) và danh mục ngành nghề (Industry) để phục vụ UI tìm kiếm việc

Hệ thống chạy theo kiến trúc lớp:
`Controller -> Service -> Repository -> DB` + `DTO/Mapper` + `Security` + `GlobalExceptionHandler`.

---

## 2) Công nghệ & kỹ thuật áp dụng
**Ngôn ngữ/Build**
- Java 21
- Maven Wrapper (`mvnw`, `mvnw.cmd`)

**Framework**
- Spring Boot 3.2.2
- Spring Web (REST)
- Spring Security: OAuth2 Resource Server (JWT)
- Spring Data JPA (Hibernate)
- Jakarta Validation

**Mapping/Boilerplate**
- Lombok
- MapStruct

**Database**
- Oracle JDBC (`ojdbc11`) cho runtime
- H2 cho test profile (để test không phụ thuộc DB thực)

**Testing**
- JUnit 5
- Mockito
- Spring Boot Test + WebMvcTest
- JaCoCo (coverage)
- Maven Surefire (unit/web-slice) + Maven Failsafe (integration tests *IT.java)

**DevOps/Container**
- Dockerfile multi-stage (build bằng Maven + chạy bằng JDK 21 runtime)

---

## 3) Cấu hình chạy (Runtime)
### 3.1 Port & context path
Mặc định theo `src/main/resources/application.yaml`:
- Port: `8082`
- Context path: `/identity`
- Base URL: `http://localhost:8082/identity`

> Lưu ý: `application-prod.yaml` đang set port khác (8084). Khi chạy profile prod thì base URL thay đổi theo port.

### 3.2 Biến môi trường datasource
Ứng dụng đọc biến môi trường để kết nối DB:
- `DBMS_CONNECTION` (ví dụ Oracle): `jdbc:oracle:thin:@localhost:1522/FREEPDB1`
- `DBMS_USERNAME` (ví dụ): `system`
- `DBMS_PASSWORD` (ví dụ): `oracle`

Mặc định nếu không set env vars thì vẫn dùng giá trị fallback trong YAML.

### 3.3 Lệnh set env vars (Windows)
PowerShell:
```powershell
$env:DBMS_CONNECTION = 'jdbc:oracle:thin:@localhost:1522/FREEPDB1'
$env:DBMS_USERNAME = 'system'
$env:DBMS_PASSWORD = 'oracle'
```

CMD:
```bat
set DBMS_CONNECTION=jdbc:oracle:thin:@localhost:1522/FREEPDB1
set DBMS_USERNAME=system
set DBMS_PASSWORD=oracle
```

---

## 4) Cách build/run
### 4.1 Chạy tại máy dev
- Chạy nhanh:
```powershell
.\mvnw spring-boot:run
```

- Chạy profile prod (nếu cần):
```powershell
.\mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

### 4.2 Build ra file JAR
- Build + chạy unit/web tests:
```powershell
.\mvnw clean package -DskipITs=true
```

- Chạy JAR:
```powershell
java -jar target\identity-service-*.jar
```

### 4.3 Docker
Dockerfile hiện build jar bên trong container và chạy bằng Amazon Corretto 21.

- Build image:
```bash
docker build -t identity-service:local .
```

- Run container (truyền Oracle connection qua env vars):
```bash
docker run --name identity-service -p 8082:8082 \
  -e DBMS_CONNECTION=jdbc:oracle:thin:@host.docker.internal:1522/FREEPDB1 \
  -e DBMS_USERNAME=system \
  -e DBMS_PASSWORD=oracle \
  identity-service:local
```

> Với Docker on Windows, `host.docker.internal` thường dùng để container gọi về DB trên máy host.

---

## 5) Luồng nghiệp vụ & luồng bảo mật
### 5.1 Luồng Auth/JWT (high-level)
1) Client đăng nhập: `POST /auth/token` (username/password)
2) Server trả JWT (Bearer token)
3) Client gọi các API khác kèm header:
   - `Authorization: Bearer <token>`

Các endpoint auth phổ biến:
- `POST /auth/token`
- `POST /auth/introspect`
- `POST /auth/refresh`
- `POST /auth/logout`

### 5.2 Quyền truy cập (role-based)
Hệ thống dùng `@PreAuthorize` ở tầng Service.
- Job:
  - Create/Update/Delete: `ADMIN`
  - Get/List/Search: `ADMIN` hoặc `USER`
- Industry:
  - Create/Update/Delete: `ADMIN`
  - Get/List/Tree: `ADMIN` hoặc `USER`

---

## 6) Chuẩn request/response & lỗi
### 6.1 ApiResponse
Các controller trả về `ApiResponse<T>`.
- `code`: mã status nội bộ (thường `1000` cho thành công)
- `message`: (tùy trường hợp)
- `result`: dữ liệu trả về

### 6.2 Validation & ErrorCode
Request DTO dùng Jakarta Validation với message key (ví dụ `JOB_TITLE_INVALID`).
`GlobalExceptionHandler` map sang `ErrorCode` để trả đúng `code` và HTTP status.

---

## 7) Danh sách API chính
> Tất cả path bên dưới đều tính từ base path `/identity`.

### 7.1 Auth
- `POST /auth/token`
- `POST /auth/introspect`
- `POST /auth/refresh`
- `POST /auth/logout`

### 7.2 Job
- `POST /jobs` (ADMIN)
- `GET /jobs` (ADMIN/USER)
- `GET /jobs/{jobId}` (ADMIN/USER)
- `PUT /jobs/{jobId}` (ADMIN)
- `DELETE /jobs/{jobId}` (ADMIN)

**Search (Từ khóa + Ngành nghề + Nơi làm việc)**
- `GET /jobs/search?q=<keyword>&industryId=<industryId>&region=<region>`
  - `q` (optional): match `title` OR `description` (case-insensitive)
  - `industryId` (optional): filter theo ngành nghề
  - `region` (optional): filter theo region (case-insensitive)

Ví dụ:
```http
GET /identity/jobs/search?q=java&industryId=ind-1&region=HCM
```

### 7.3 Industry (Ngành nghề)
- `POST /industries` (ADMIN)
- `GET /industries` (ADMIN/USER) — danh sách phẳng
- `GET /industries/tree` (ADMIN/USER) — danh sách dạng cây
- `PUT /industries/{industryId}` (ADMIN)
- `DELETE /industries/{industryId}` (ADMIN)

Guard khi xóa Industry:
- Không cho xóa nếu còn industry con
- Không cho xóa nếu đang được Job tham chiếu

---

## 8) Ví dụ gọi API (Postman/cURL)
### 8.1 Lấy token
```bash
curl -X POST http://localhost:8082/identity/auth/token \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin"}'
```

### 8.2 Lỗi 415 Unsupported Media Type (Postman)
Nguyên nhân thường gặp: Postman gửi `text/plain` thay vì `application/json`.
Cách xử lý:
- Body -> raw -> chọn **JSON** (không để Text)
- Hoặc set header `Content-Type: application/json`

### 8.3 Tạo Industry
```bash
curl -X POST http://localhost:8082/identity/industries \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"name":"CNTT - Phần mềm","parentId":null}'
```

### 8.4 Tạo Job (kèm industryId)
```bash
curl -X POST http://localhost:8082/identity/jobs \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "title":"Java Backend Developer",
    "description":"Build APIs",
    "region":"HCM",
    "industryId":"<industry-id>",
    "salary":2500,
    "status":"OPEN",
    "requiredSkills":["Java","Spring Boot"],
    "expiryDate":"2026-02-01"
  }'
```

### 8.5 Search Job theo UI (Từ khóa / Ngành nghề / Nơi làm việc)
```bash
curl "http://localhost:8082/identity/jobs/search?q=java&industryId=<industry-id>&region=HCM" \
  -H "Authorization: Bearer <token>"
```

---

## 9) Chiến lược test & cách chạy
### 9.1 Unit/Web-slice tests (mặc định)
Chạy nhanh, không phụ thuộc Oracle:
```powershell
.\mvnw test
```

### 9.2 Oracle Integration Tests (opt-in)
Chỉ chạy khi bạn chủ động bật profile `oracle-it`:
```powershell
.\mvnw -Poracle-it verify
```

Profile này sẽ:
- `skipITs=false`
- `spring.profiles.active=test-oracle`
- `runOracleIT=true`

> Nên set env vars DBMS_* để IT kết nối đúng Oracle.

### 9.3 Lưu ý JDK 21 + Surefire
Có cấu hình JVM property để tránh lỗi URLClassPath trên Windows/JDK 21:
- `-Djdk.net.URLClassPath.disableClassPathURLCheck=true`

---

## 10) Troubleshooting nhanh
### 10.1 Port đã bị chiếm
Triệu chứng: app không start, báo port in use.
- Đổi port trong `application.yaml` hoặc stop process đang chiếm port.

### 10.2 Oracle không kết nối được
Triệu chứng: lỗi JDBC connection/refused.
- Kiểm tra listener/port (1521/1522), service name `FREEPDB1`
- Kiểm tra env vars `DBMS_CONNECTION/USERNAME/PASSWORD`

### 10.3 403 Forbidden khi gọi API
- Token thiếu role cần thiết (ví dụ gọi POST /jobs phải `ADMIN`)
- Token hết hạn → refresh/login lại

---

## 11) Gợi ý cải tiến vận hành (nếu triển khai thật)
- Thêm Spring Boot Actuator (`/actuator/health`, `/metrics`) phục vụ monitoring
- Chuẩn hóa logging (JSON logs) và correlation id
- Tách cấu hình theo môi trường (dev/staging/prod) + secret management
- Dùng migration tool (Flyway/Liquibase) thay cho `ddl-auto=update` ở production

---

## 12) Kiến trúc code chi tiết (Controller → Service → Repository → Entity/DTO/Mapper)

### 12.1 Quy ước vị trí mã nguồn
- `controller/*`: REST endpoints, nhận request + `@Valid`, trả `ApiResponse<T>`
- `service/*`: business logic + phân quyền bằng `@PreAuthorize`
- `repository/*`: Spring Data JPA repositories
- `entity/*`: JPA entities (DB model)
- `dto/request/*`, `dto/response/*`: request/response models
- `mapper/*`: MapStruct mapper (DTO <-> Entity)
- `configuration/*`: Security/JWT, auditing, init data
- `exception/*`: `ErrorCode`, `AppException`, `GlobalExceptionHandler`
- `validator/*`: custom validators (DOB/Phone...)

### 12.2 Sơ đồ dữ liệu (ER rút gọn)
> Tên join-table của quan hệ many-to-many (User–Role, Role–Permission) do JPA tự sinh vì entity chưa khai báo `@JoinTable`.

**User/Role/Permission**
- `APP_USERS` (`User`): `id`(UUID), `username`(unique), `email`(unique), `password`, `status`, audit fields
- `roles` (`Role`): `name`(PK), `description`
- `permissions` (`Permission`): `name`(PK), `description`
- Quan hệ:
  - User *—* Role (many-to-many)
  - Role *—* Permission (many-to-many)

**Job/Industry**
- `JOBS` (`Job`): `id`(UUID), `title`, `description`, `region`, `salary`, `status`, `expiry_date`, audit fields
- `INDUSTRIES` (`Industry`): `id`(UUID), `name`, `parent_id`(self FK)
- `JOB_REQUIRED_SKILLS` (element collection): `job_id`(FK), `skill`
- Quan hệ:
  - Job *—1 Industry (many-to-one, optional)
  - Industry —> Industry (parent/child tree)
  - Job 1—* requiredSkills (collection table)

**JWT blacklist**
- `INVALIDATED_TOKEN` (`InvalidatedToken`): `id`(JWT `jti`), `expiry_time`

### 12.3 Audit fields (createdAt/createdBy/updatedAt/updatedBy)
- Các entity có audit: `User`, `Job` (đang dùng `@EntityListeners(AuditingEntityListener.class)`).
- Auditing được bật tại `JpaAuditingConfig` và lấy `createdBy/updatedBy` theo `SecurityContext`:
  - Có đăng nhập: `authentication.getName()` (username)
  - Không có đăng nhập / anonymous: set mặc định `system`

### 12.4 Mapping endpoint → lớp xử lý chính

| API | Controller | Service | Repository/DB liên quan |
|---|---|---|---|
| `POST /auth/token` | `AuthenticationController` | `AuthenticationService.authenticate()` | `UserRepository.findByUsername()` |
| `POST /auth/introspect` | `AuthenticationController` | `AuthenticationService.introspect()` → `verifyToken()` | `InvalidatedTokenRepository.existsById(jti)` |
| `POST /auth/refresh` | `AuthenticationController` | `AuthenticationService.refreshToken()` | `InvalidatedTokenRepository.save()` + `UserRepository.findByUsername()` |
| `POST /auth/logout` | `AuthenticationController` | `AuthenticationService.logout()` | `InvalidatedTokenRepository.save()` |
| `POST /users` | `UserController` | `UserService.createUser()` | `UserRepository.existsByUsername/existsByEmail/save()` + `RoleRepository.findById()` |
| `GET /users/my-info` | `UserController` | `UserService.getMyInfo()` | `UserRepository.findByUsername()` |
| `GET /jobs/search` | `JobController` | `JobService.search()` | `JobRepository.findAll(spec)` (JPA Specification) |
| `POST /industries` | `IndustryController` | `IndustryService.create()` | `IndustryRepository.findById(parentId)` + `save()` |
| `GET /industries/tree` | `IndustryController` | `IndustryService.getTree()` | `IndustryRepository.findAll()` |
| `DELETE /industries/{id}` | `IndustryController` | `IndustryService.delete()` | `IndustryRepository.existsByParent_Id()` + `JobRepository.existsByIndustry_Id()` |

### 12.5 Chuẩn hóa Validation & ErrorCode
- Mỗi constraint trong DTO set `message` là key enum (vd: `JOB_TITLE_INVALID`, `INDUSTRY_NAME_INVALID`).
- `GlobalExceptionHandler` đọc key này để map sang `ErrorCode` và trả về `ApiResponse` thống nhất.
- Các constraint đặc thù:
  - `@DobConstraint` (DOB) và `@PhoneConstraint` (phone) ở package `validator/*`.
