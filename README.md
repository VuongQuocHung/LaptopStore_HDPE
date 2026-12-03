# 💻 LaptopStore – Website bán laptop đa chi nhánh

Hệ thống thương mại điện tử cho chuỗi cửa hàng laptop nhiều chi nhánh, gồm **Backend (Spring Boot)** và **Frontend (Next.js)**. Mỗi chi nhánh có kho và đơn hàng riêng, phân quyền theo vai trò, hỗ trợ nhiều cổng thanh toán và chatbot tư vấn AI.

🎨 Bản thiết kế Figma: [project-ttcs](https://www.figma.com/design/FB3zne9SEolB1CYDr2dKo0/project-ttcs?node-id=4-5536&t=XFXDmPD4CKwmpdZj-0)

---

## 📑 Mục lục

1. [Tính năng](#-tính-năng)
2. [Công nghệ](#️-công-nghệ)
3. [Cấu trúc repo](#-cấu-trúc-repo)
4. [Chạy nhanh](#-chạy-nhanh)
5. [Cấu hình biến môi trường](#-cấu-hình-biến-môi-trường)
6. [Chạy bằng Docker](#-chạy-bằng-docker)
7. [Tài liệu API (Swagger)](#-tài-liệu-api-swagger)
8. [Cấu trúc mã nguồn](#-cấu-trúc-mã-nguồn)
9. [Dữ liệu mẫu](#-dữ-liệu-mẫu)
10. [Nhánh trong repo](#-nhánh-trong-repo)
11. [Lưu ý bảo mật](#-lưu-ý-bảo-mật)

---

## 🚀 Tính năng

**Khách hàng**
- Xem danh sách sản phẩm, lọc theo hãng, danh mục, giá, ROM…; xem chi tiết và **so sánh sản phẩm**.
- Giỏ hàng (khách vãng lai vẫn thêm được), đặt hàng, áp dụng **voucher**, xem lịch sử và chi tiết đơn.
- Đăng ký, đăng nhập (email/mật khẩu hoặc **Google**), xác thực email, quên/đặt lại mật khẩu, đổi mật khẩu, cập nhật hồ sơ.
- Đánh giá sản phẩm.
- **Chatbot AI** (Gemini) tư vấn sản phẩm.
- Thanh toán qua **VNPay, MoMo, ZaloPay, Stripe**.

**Quản lý & quản trị**
- **Đa chi nhánh**: tồn kho (`Inventory`) và đơn hàng (`Order`) tách riêng theo từng chi nhánh (`Branch`).
- Phân quyền (RBAC) theo 4 vai trò:

  | Vai trò | Quyền |
  |---|---|
  | `GUEST` | Xem sản phẩm, tồn kho, đăng ký |
  | `CUSTOMER` | Quản lý hồ sơ, giỏ hàng, đặt hàng, đánh giá (chỉ truy cập dữ liệu của chính mình) |
  | `MANAGER` | Quản lý kho, đơn hàng, voucher, sản phẩm của chi nhánh mình |
  | `ADMIN` | Quản trị toàn hệ thống: chi nhánh, hãng, danh mục, sản phẩm, người dùng, voucher, đơn hàng |
- Dashboard tổng quan, quản lý ảnh sản phẩm (upload), nhập dữ liệu sản phẩm từ file JSON (ETL).

---

## 🛠️ Công nghệ

| Phần | Công nghệ |
|---|---|
| **Backend** | Java 17, Spring Boot 3.2.4, Spring Security 6 + JWT (JJWT), Spring Data JPA / Hibernate, MySQL 8, MapStruct, Lombok, Hibernate Validator, SpringDoc OpenAPI, Spring Mail, `dotenv-java`, Stripe SDK, Google API Client |
| **Frontend** | Next.js 16 (App Router), React 19, TypeScript, Tailwind CSS 4, `@react-oauth/google`, `lucide-react`, `react-icons`, `dompurify` |
| **Triển khai** | Docker (có sẵn `Dockerfile` cho cả BE và FE) |

---

## 📂 Cấu trúc repo

```
LaptopStore/
├── BE/
│   ├── backend/            # Mã nguồn Spring Boot (pom.xml, Dockerfile, .env.example)
│   ├── laptop_data/        # Dữ liệu mẫu + script thu thập/sinh dữ liệu
│   ├── Documents/          # Tài liệu báo cáo
│   └── class_diagram.md    # Sơ đồ lớp
├── FE/                     # Mã nguồn Next.js (package.json, Dockerfile, src/)
└── README.md
```

---

## ⚡ Chạy nhanh

### Yêu cầu
- **JDK 17+**, **Maven 3.8+**, **MySQL 8.0+**
- **Node.js 20+** và npm

### 1. Backend

```bash
cd BE/backend

# Tạo file cấu hình từ mẫu rồi điền giá trị thật (xem phần Biến môi trường)
cp .env.example .env

# Chạy ứng dụng
mvn spring-boot:run
```

- Backend chạy tại **http://localhost:8080**.
- Database `laptop_shop` được tự tạo nếu chưa có (`createDatabaseIfNotExist=true`), bảng được tự cập nhật (`ddl-auto=update`). Chỉ cần MySQL đang chạy và `DB_USERNAME`/`DB_PASSWORD` trong `.env` đúng.
- Lần chạy đầu sẽ tự tạo tài khoản **ADMIN** theo `ADMIN_EMAIL` / `ADMIN_PASSWORD` trong `.env` và tự import dữ liệu sản phẩm mẫu từ `APP_IMPORT_PATH` (xem [Dữ liệu mẫu](#-dữ-liệu-mẫu)).

### 2. Frontend

```bash
cd FE
npm install

# Tạo file cấu hình (tuỳ chọn, xem phần Biến môi trường)
cp .env.example .env

npm run dev
```

- Frontend chạy tại **http://localhost:3000**.
- Mặc định FE gọi backend ở `http://localhost:8080`. Đổi bằng `NEXT_PUBLIC_API_BASE_URL`.

Các lệnh khác của FE: `npm run build`, `npm start`, `npm run lint`.

---

## 🔐 Cấu hình biến môi trường

> ⚠️ **Không commit file `.env`.** Repo chỉ chứa các file mẫu `.env.example` với giá trị placeholder.

### Backend – `BE/backend/.env`

Ứng dụng đọc `.env` ở thư mục `backend/` (hoặc thư mục cha). Toàn bộ khóa có trong [`BE/backend/.env.example`](BE/backend/.env.example):

| Nhóm | Biến | Ghi chú |
|---|---|---|
| Server | `SERVER_PORT` | Mặc định `8080` |
| Database | `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | **Bắt buộc** |
| JWT | `JWT_SECRET`, `JWT_EXPIRATION`, `JWT_REFRESH_EXPIRATION` | Sinh khóa ngẫu nhiên, ví dụ `openssl rand -base64 48` |
| Frontend | `FRONTEND_URL` | Dùng cho CORS, link trong email và trang kết quả thanh toán (mặc định `http://localhost:3000`). Nhiều origin thì ngăn cách bằng dấu phẩy, link lấy origin đầu tiên |
| Mail | `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD` | Gửi email xác thực / đặt lại mật khẩu |
| Xác thực email | `REQUIRE_EMAIL_VERIFICATION` | Mặc định `true`. Đặt `false` khi hosting chặn SMTP: tài khoản mới dùng được ngay. Khi đó, tài khoản khách đăng ký bằng mật khẩu sẽ bị xoá mật khẩu ở lần đầu đăng nhập Google (chống chiếm tài khoản bằng email người khác) |
| Google OAuth | `GOOGLE_OAUTH_CLIENT_ID`, `GOOGLE_OAUTH_CLIENT_SECRET` | Đăng nhập Google |
| Admin | `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `ADMIN_FULLNAME` | Tài khoản admin tạo lần đầu |
| Dữ liệu test | `APP_SEED_ENABLED` | Mặc định `false`. Đặt `true` ở máy dev để seed chi nhánh, tài khoản test, voucher, đơn hàng |
| Thanh toán | `VNPAY_*`, `MOMO_*`, `ZALOPAY_*`, `STRIPE_*`, `PAYMENT_BACKEND_URL` | Để trống thì dùng cấu hình sandbox mặc định trong `application.properties` |
| AI | `GEMINI_KEY`, `GEMINI_MODEL` | Chatbot tư vấn |
| Đường dẫn | `APP_IMPORT_PATH`, `APP_UPLOAD_DIR` | File JSON để import và thư mục lưu ảnh upload |

### Frontend – `FE/.env`

| Biến | Ghi chú |
|---|---|
| `NEXT_PUBLIC_API_BASE_URL` | URL backend, mặc định `http://localhost:8080` |
| `NEXT_PUBLIC_GOOGLE_CLIENT_ID` | Cùng Client ID với `GOOGLE_OAUTH_CLIENT_ID` của backend |

> Các biến `NEXT_PUBLIC_*` được **đóng cứng vào bundle lúc build**, nên khi build Docker phải truyền bằng `--build-arg`.

---

## 🐳 Chạy bằng Docker

**Backend** (cấu hình truyền qua biến môi trường lúc chạy, mount volume để giữ ảnh upload):

```bash
cd BE/backend
docker build -t laptopstore-be .

docker run -d --name laptopstore-be -p 8080:8080 \
  --env-file .env \
  -e DB_URL="jdbc:mysql://<host-mysql>:3306/laptop_shop?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true" \
  -v laptopstore-uploads:/app/uploads \
  laptopstore-be
```

> Trong container, `localhost` là chính container đó nên `DB_URL` phải trỏ tới host MySQL thật.

**Frontend:**

```bash
cd FE
docker build -t laptopstore-fe \
  --build-arg NEXT_PUBLIC_API_BASE_URL=http://localhost:8080 \
  --build-arg NEXT_PUBLIC_GOOGLE_CLIENT_ID=<google-client-id> .

docker run -d --name laptopstore-fe -p 3000:3000 laptopstore-fe
```

---

## 📖 Tài liệu API (Swagger)

Khi backend đang chạy, mở Swagger UI tại 📍 **http://localhost:8080/docs**.

Test API cần đăng nhập:
1. Gọi `POST /api/v1/auth/login` để lấy `token`.
2. Bấm nút **Authorize** (ổ khóa) trên Swagger.
3. Nhập `Bearer <token>`.
4. Gọi được các nhóm API `/api/v1/me/**`, `/api/v1/manager/**`, `/api/v1/admin/**` tuỳ vai trò.

---

## 🧱 Cấu trúc mã nguồn

**Backend** – `BE/backend/src/main/java/com/laptopshop/`

| Thư mục | Vai trò |
|---|---|
| `config/` | Cấu hình Security, Swagger, khởi tạo dữ liệu (admin, dữ liệu mẫu) |
| `controller/` | REST controller, chia nhóm `auth`, `pub`, `me`, `manager`, `admin` và `PaymentController` |
| `dto/`, `mapper/` | Request/Response DTO và MapStruct mapper |
| `entity/` | JPA entity: `User`, `Product`, `ProductVariant`, `Brand`, `Category`, `Branch`, `Inventory`, `Cart`, `Order`, `Payment`, `Voucher`, `Review`… |
| `repository/` | Spring Data JPA repository |
| `security/` | JWT, filter xác thực |
| `service/` | Nghiệp vụ: đơn hàng, kho, thanh toán, AI chat, ETL… |
| `exception/` | Xử lý ngoại lệ toàn cục |

**Frontend** – `FE/src/`

| Thư mục | Vai trò |
|---|---|
| `app/(main)/` | Trang khách: trang chủ, danh sách/chi tiết/so sánh sản phẩm, giỏ hàng, thanh toán |
| `app/(auth)/` | Đăng nhập, đăng ký, quên/đặt lại mật khẩu, hồ sơ, đơn hàng, voucher của tôi |
| `app/admin/`, `app/manager/` | Khu quản trị và quản lý chi nhánh |
| `app/payment/`, `app/verify-email/` | Kết quả thanh toán, xác thực email |
| `components/`, `app/components/` | Component dùng chung (route bảo vệ theo vai trò, header, footer…) |
| `context/` | `AuthContext`, `CartContext` |
| `lib/` | Gọi API (`api.ts`, `api-endpoints.ts`), tiện ích |

---

## 🧪 Dữ liệu mẫu

- `BE/laptop_data/final_gallery_data.json` là dữ liệu sản phẩm mẫu, khớp với logic ETL của backend. Khi `app.import.enabled=true`, backend tự import file này lúc khởi động. Đường dẫn mặc định `../laptop_data/final_gallery_data.json` tính từ thư mục `backend/`.
- Đặt `APP_SEED_ENABLED=true` để seed thêm dữ liệu test (khi DB có không quá 1 chi nhánh): 10 chi nhánh, voucher, đơn hàng, đánh giá và các tài khoản `manager1`–`manager5`, `user1`–`user15` với mật khẩu `password123`. **Không bật khi deploy.**
- `generate_variants.py` và `scrape_laptop88_real.py` trong cùng thư mục là script sinh biến thể và thu thập dữ liệu.

---

## 🌿 Nhánh trong repo

- `main`: bản ổn định mới nhất của cả BE và FE.
- Các nhánh tính năng của BE giữ tên gốc (ví dụ `feature/voucher`, `final-update`, `chatbotAI`).
- Các nhánh **`fe/*`** là lịch sử các nhánh Frontend được nhập từ repo cũ (`Project-TTCS-FE`); chúng chỉ chứa thư mục `FE/` và không chung lịch sử với `main`.

---

## 🛡️ Lưu ý bảo mật

- Không đưa `.env`, khóa API, mật khẩu thật lên git. Đổi `JWT_SECRET` và mật khẩu admin trước khi triển khai thật.
- Nội dung mô tả sản phẩm được lọc bằng DOMPurify ở FE trước khi hiển thị; nên lọc thêm ở backend khi lưu.
- Trang đăng nhập chỉ chấp nhận `callbackUrl` là đường dẫn nội bộ (chống open redirect).
