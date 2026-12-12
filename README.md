# Login bằng Spring Security 7 + Spring Boot 4 + MapStruct

Bài làm theo file **"HƯỚNG DẪN CHỨC NĂNG LOGIN BẰNG SPRING SECURITY 7 + SPRING BOOT + MAPSTRUCT"**
(chủ yếu theo Ví dụ 2, có thêm phần phân quyền ADMIN / trang 403 của Ví dụ 1).

- Spring Boot **4.1.1** (Spring Security **7**, Spring Framework 7)
- Đăng nhập bằng **username HOẶC email** (custom `UserDetailsService` + `CustomUserDetails`)
- Header hiển thị **avatar, họ tên, username, quyền** của user đang đăng nhập
- **MapStruct** map `User` (Entity) → `UserDTO`
- Thymeleaf + **Layout Dialect** + `thymeleaf-extras-springsecurity6`
- Mật khẩu mã hoá **BCrypt**, có CSRF, logout, phân quyền `/admin/**` chỉ cho ADMIN
- Database mặc định **H2** (không cần cài gì), có sẵn cấu hình chuyển sang **SQL Server**

## 1. Tài khoản đăng nhập mẫu

| Vai trò | Username | Email | Mật khẩu |
|---|---|---|---|
| ADMIN | `quantri` | `quantri@uteshop.vn` | `QuanTri@2026` |
| USER | `sinhvien01` | `sinhvien01@uteshop.vn` | `SinhVien@123` |
| USER bị khoá (để thử, không đăng nhập được) | `bikhoa` | `bikhoa@uteshop.vn` | `BiKhoa@123` |

Ô đăng nhập nhập **username hoặc email** đều được (không phân biệt hoa thường).
Dữ liệu mẫu được tạo tự động lúc khởi động trong `config/DataInitializer.java`.

## 2. Yêu cầu

- **JDK 21 trở lên** (21, 25, 26 đều được)
- **IntelliJ IDEA** (Community hoặc Ultimate). Không cần cài Maven riêng vì IntelliJ có sẵn Maven, project cũng kèm Maven Wrapper (`mvnw`).
- Plugin **Lombok** (IntelliJ bản mới đã có sẵn).

## 3. Mở và chạy trên IntelliJ IDEA

1. Giải nén file zip.
2. IntelliJ → **File → Open...** → chọn thư mục `login-security7` (thư mục có file `pom.xml`) → **Trust Project**.
3. Đợi IntelliJ tải thư viện Maven (thanh tiến trình ở góc dưới). Nếu không tự tải: mở tab **Maven** bên phải → bấm nút **Reload All Maven Projects**.
4. Kiểm tra JDK: **File → Project Structure → Project → SDK** chọn JDK 21+ (nếu chưa có thì chọn *Add SDK → Download JDK*).
5. Bật annotation processing (cho Lombok + MapStruct): **Settings → Build, Execution, Deployment → Compiler → Annotation Processors** → tick **Enable annotation processing** (IntelliJ thường tự bật khi import Maven).
6. Mở `src/main/java/vn/iotstar/LoginSecurity7Application.java` → bấm nút ▶ cạnh hàm `main` → **Run**.
7. Mở trình duyệt: **http://localhost:8088** → tự chuyển đến trang đăng nhập.

> Nếu báo lỗi kiểu *"cannot find symbol UserMapperImpl"* hoặc lỗi getter/setter: chạy **Build → Rebuild Project**, hoặc trong tab Maven chạy `Lifecycle → clean` rồi `compile`.

Chạy bằng dòng lệnh (không cần IntelliJ):

```bash
# Windows
mvnw.cmd spring-boot:run
# macOS / Linux
./mvnw spring-boot:run
```

## 4. Thử chức năng

1. Vào http://localhost:8088 → bị chuyển về `/login`.
2. Đăng nhập `quantri` / `QuanTri@2026` → về trang chủ, header hiện avatar đỏ + "Trần Quản Trị" + `ROLE_ADMIN`, có menu **Quản lý user** (`/admin/users`).
3. Đăng xuất, đăng nhập bằng **email** `sinhvien01@uteshop.vn` / `SinhVien@123` → header hiện "Lê Minh An". Vào `/admin/users` → trang **403 không có quyền**.
4. Nhập sai mật khẩu hoặc dùng `bikhoa` → báo lỗi đăng nhập.

H2 Console (xem dữ liệu): http://localhost:8088/h2-console
JDBC URL: `jdbc:h2:file:./data/loginsec7;MODE=MSSQLServer;DATABASE_TO_LOWER=TRUE`, user `sa`, mật khẩu để trống.
Muốn xoá dữ liệu làm lại từ đầu: tắt app, xoá thư mục `data/`.

## 5. (Tuỳ chọn) Dùng SQL Server thay cho H2

1. Trong SQL Server tạo database: `CREATE DATABASE loginsec7;`
2. Copy file `.env.example` thành `.env` (ngang cấp `pom.xml`), sửa `DB_USERNAME`, `DB_PASSWORD` theo máy bạn.
3. Bật profile `sqlserver`:
   - IntelliJ: **Run → Edit Configurations...** → chọn `LoginSecurity7Application` → mục **Active profiles** gõ `sqlserver`
     (bản Community không có ô này thì vào *Modify options → Add VM options* và gõ `-Dspring.profiles.active=sqlserver`).
   - Dòng lệnh: `mvnw spring-boot:run -Dspring-boot.run.profiles=sqlserver`
4. Chạy lại, Hibernate tự tạo bảng `roles`, `users` và dữ liệu mẫu.

## 6. Cấu trúc project

```
src/main/java/vn/iotstar
├── LoginSecurity7Application.java
├── config/      EncodingConfig, SecurityConfig, DataInitializer
├── controller/  AuthController (/login, /access-denied), HomeController (/), AdminController (/admin/users)
├── dto/         UserDTO, LoginDTO
├── entity/      User, Role
├── mapper/      UserMapper (MapStruct)
├── repository/  UserRepository (findByUsernameOrEmail), RoleRepository
├── security/    CustomUserDetails, CustomUserDetailsService
└── service/     UserService, impl/UserServiceImpl
src/main/resources
├── application.properties, application-sqlserver.properties
├── templates/   layouts/layout.html, fragments/header.html, home.html,
│                auth/login.html, auth/access-denied.html, admin/users.html
└── static/      css/app.css, images/*.svg
```

Phương thức **POST /login** do Spring Security tự sinh, controller chỉ cần `GET /login`.

## 7. Kiểm thử tự động

`src/test/java/vn/iotstar/LoginTests.java` (7 test): đăng nhập bằng username, bằng email, sai mật khẩu,
tài khoản bị khoá, header hiện họ tên, USER bị chặn trang admin, ADMIN xem được danh sách user.
Chạy: chuột phải file → **Run 'LoginTests'**, hoặc `mvnw test`.
