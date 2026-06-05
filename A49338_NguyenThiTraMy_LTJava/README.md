# Hệ thống đặt phòng khách sạn

Ứng dụng web **Spring Boot 3.4** + **Thymeleaf** (Frontend) + **H2** (CSDL), bài tập lớn môn Lập trình Java.

## Công nghệ

| Thành phần | Công nghệ |
|------------|-----------|
| Backend | Spring Boot, Spring Data JPA, Spring Security |
| Frontend | Thymeleaf, HTML, CSS |
| CSDL | H2 (file `./data/hoteldb`) |
| API | REST JSON (`/api/phong`, `/api/dat-phong`) |
| Java | 21 |

## Chức năng (theo đề bài)

- **CRUD phòng** — danh mục phòng khách sạn (`/phong`, ADMIN quản lý)
- **CRUD đặt phòng** — đơn booking (`/dat-phong`)
- **Tìm kiếm** — phòng theo từ khóa; đơn đặt theo khoảng ngày + từ khóa (nâng cao)
- **Đăng nhập** — form `/login`
- **Phân quyền** — `USER` (khách) / `ADMIN` (quản trị)
- **REST API** — xem mục dưới

## Cấu trúc CSDL

| Bảng | Entity | Mô tả |
|------|--------|--------|
| `users` | `NguoiDung` | Tài khoản đăng nhập |
| `rooms` | `Phong` | Số phòng, loại, giá/đêm |
| `bookings` | `DatPhong` | Đơn đặt (user + phòng + ngày) |

## Chạy ứng dụng

1. Cài **JDK 21** và mở project bằng **IntelliJ IDEA**.
2. Chạy class `vn.ltjava.khachsan.UngDungDatPhongKhachSan`.
3. Trình duyệt: [http://localhost:8080](http://localhost:8080)

**Tài khoản mẫu** (tạo tự động lần đầu):

| User | Mật khẩu | Vai trò |
|------|----------|---------|
| `admin` | `admin123` | ADMIN |
| `user` | `user123` | USER |

> Nếu đổi cấu trúc bảng: xóa thư mục `data/` rồi chạy lại.

## REST API là gì?

**REST API** là cách client (Postman, app mobile, frontend React…) gọi server bằng **URL + phương thức HTTP** (GET, POST, PUT, DELETE), nhận/trả dữ liệu **JSON**, **không** qua trang HTML.

Trong project:

- **Giao diện web** → Controller MVC (`DieuKhienPhongMvc`, `DieuKhienDatPhongMvc`) → trả file HTML.
- **REST API** → Controller `@RestController` → trả JSON.

Cả hai dùng chung lớp **Service** và **Repository**, nên logic nghiệp vụ giống nhau.

API yêu cầu **đăng nhập** (HTTP Basic hoặc session cookie sau khi login). Đường dẫn `/api/**` tắt CSRF để gọi từ Postman dễ hơn.

### REST API — Phòng (`/api/phong`)

| Method | URL | Quyền | Mô tả |
|--------|-----|-------|--------|
| GET | `/api/phong` | Đã login | Danh sách phòng |
| GET | `/api/phong?tuKhoa=deluxe` | Đã login | Tìm phòng |
| GET | `/api/phong/{ma}` | Đã login | Chi tiết phòng |
| POST | `/api/phong` | ADMIN | Thêm phòng |
| PUT | `/api/phong/{ma}` | ADMIN | Sửa phòng |
| DELETE | `/api/phong/{ma}` | ADMIN | Xóa phòng |

**Ví dụ thêm phòng (POST):**

```http
POST http://localhost:8080/api/phong
Content-Type: application/json
Authorization: Basic YWRtaW46YWRtaW4xMjM=

{
  "soPhong": "401",
  "loaiPhong": "VIP",
  "giaMoiDem": 3500000,
  "moTa": "Phòng VIP tầng 4"
}
```

**Ví dụ phản hồi (GET):**

```json
{
  "ma": 1,
  "soPhong": "101",
  "loaiPhong": "Standard",
  "giaMoiDem": 850000,
  "moTa": "Phòng tiêu chuẩn tầng 1"
}
```

### REST API — Đặt phòng (`/api/dat-phong`)

| Method | URL | Mô tả |
|--------|-----|--------|
| GET | `/api/dat-phong` | Danh sách đơn (USER: của mình; ADMIN: tất cả) |
| GET | `/api/dat-phong/{ma}` | Chi tiết đơn |
| POST | `/api/dat-phong` | Tạo đơn đặt |
| PUT | `/api/dat-phong/{ma}` | Cập nhật đơn |
| DELETE | `/api/dat-phong/{ma}` | Hủy đơn |
| GET | `/api/dat-phong/tim-kiem?tu=2026-05-01&den=2026-06-01&tuKhoa=101` | Tìm nâng cao |

**Ví dụ tạo đơn (POST):**

```json
{
  "maPhong": 1,
  "ngayNhan": "2026-05-10",
  "ngayTra": "2026-05-12",
  "tenKhach": "Nguyen Van A",
  "soDienThoai": "0901234567",
  "ghiChu": "Giường đôi"
}
```

**Lỗi thường gặp (JSON):**

| HTTP | Ý nghĩa |
|------|---------|
| 409 | Trùng lịch phòng / trùng số phòng |
| 403 | Không đủ quyền |
| 400 | Dữ liệu không hợp lệ |

## Gọi API bằng Postman

1. Tab **Authorization** → Type: **Basic Auth** → `admin` / `admin123`.
2. Hoặc đăng nhập web trước, copy cookie `JSESSIONID` sang request.

## Cấu trúc thư mục mã nguồn

```
src/main/java/vn/ltjava/khachsan/
├── UngDungDatPhongKhachSan.java    # Main
├── config/                         # Bảo mật, khởi tạo dữ liệu
├── controller/                     # MVC + REST
├── dto/                            # Biểu mẫu & phản hồi JSON
├── entity/                         # JPA (Phong, DatPhong, NguoiDung)
├── repository/                     # Kho CSDL
├── service/                        # Nghiệp vụ
└── security/                       # Đăng nhập

src/main/resources/
├── templates/                      # HTML Thymeleaf
├── static/css/                     # Giao diện
└── application.properties
```

## Trang web chính

| Đường dẫn | Mô tả |
|-----------|--------|
| `/login` | Đăng nhập |
| `/phong` | Danh mục phòng + tìm kiếm |
| `/phong/new` | Thêm phòng (ADMIN) |
| `/dat-phong` | Danh sách đơn đặt |
| `/dat-phong/new` | Form đặt phòng |
| `/dat-phong/tim-kiem` | Tìm kiếm nâng cao |
| `/dat-phong/ngay` | Xem theo ngày |

## H2 Console

- URL: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
- JDBC URL: `jdbc:h2:file:./data/hoteldb`
- User: `sa`, password: (để trống)

---

*Sinh viên: Nguyễn Thị Trà My — A49338 — LT Java*
