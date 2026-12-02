# NOVATECH – Website bán thiết bị máy tính

Website bán thiết bị máy tính **NOVATECH** (khu khách hàng và khu quản trị) tích hợp trợ lý AI tư vấn sản phẩm.
Đồ án môn Lập trình WWW (Java) – Nhóm 11 – Lớp DHKTPM19B.

| Thành phần | Repo |
|---|---|
| Backend (repo này, chứa `docker-compose.yml`) | https://github.com/lttboy25/nova-tech-backend |
| Frontend | https://github.com/lttboy25/nova-tech-fe |
| Bộ test API (Bruno) | https://github.com/lttboy25/nova-tech-be-testAPI |

Tài liệu này hướng dẫn từ **một máy hoàn toàn mới** đến khi website chạy được, rồi mô tả công nghệ, cấu hình, API và cách xử lý lỗi.

## Mục lục

1. [Tổng quan](#1-tổng-quan)
2. [Cài đặt trên máy mới (chạy toàn bộ bằng Docker)](#2-cài-đặt-trên-máy-mới-chạy-toàn-bộ-bằng-docker)
3. [Chế độ phát triển (sửa code)](#3-chế-độ-phát-triển-sửa-code)
4. [Chạy thủ công không dùng Docker](#4-chạy-thủ-công-không-dùng-docker)
5. [Quản lý Docker hằng ngày](#5-quản-lý-docker-hằng-ngày)
6. [Tài khoản demo](#6-tài-khoản-demo)
7. [Biến môi trường](#7-biến-môi-trường)
8. [Cơ sở dữ liệu](#8-cơ-sở-dữ-liệu)
9. [Tài liệu API](#9-tài-liệu-api)
10. [Các màn hình chính](#10-các-màn-hình-chính)
11. [Cấu trúc thư mục](#11-cấu-trúc-thư-mục)
12. [Lỗi thường gặp](#12-lỗi-thường-gặp)
13. [Lưu ý khi đưa lên GitHub](#13-lưu-ý-khi-đưa-lên-github)
14. [Thành viên](#14-thành-viên)

## 1. Tổng quan

### Công nghệ

| Thành phần | Công nghệ |
|---|---|
| Backend | Java 17, Spring Boot 3.5 (MVC, Data JPA, Validation, Security, AOP, Mail), Maven, Lombok, MapStruct |
| Bảo mật | Spring Security, OAuth2 Resource Server, JWT HS512, BCrypt |
| Cơ sở dữ liệu | MySQL 8 (dữ liệu nghiệp vụ), Redis (token đã thu hồi), MongoDB (vector AI, lịch sử hội thoại, hành vi người dùng) |
| AI | Spring AI, Groq (mô hình chính), Google Gemini (dự phòng và tạo vector) |
| Dịch vụ khác | Cloudinary (lưu ảnh), Gmail SMTP (OTP, email xác nhận đơn) |
| Tài liệu API | springdoc-openapi (Swagger UI) |
| Frontend | React 18, Vite 5, React Router 6, Tailwind CSS, lucide-react, Axios (tự gắn và làm mới token), Nginx khi chạy bằng Docker |
| Triển khai | Docker Compose |

### Các cổng mặc định

| Dịch vụ | Cổng trên máy | Ghi chú |
|---|---|---|
| Frontend | 5173 | Docker (nginx) hoặc `npm run dev` |
| Backend | 3636 | Đường dẫn gốc `/api` |
| MySQL | 3307 | |
| Redis | 6336 | |
| MongoDB | 27017 | |

Ba chế độ chạy, chọn một:

| Chế độ | Khi nào dùng | Mục |
|---|---|---|
| **Toàn bộ trong Docker** | Máy mới, chỉ muốn xem hoặc demo | 2 |
| **Hạ tầng Docker + chạy code bằng IntelliJ và npm** | Đang sửa code | 3 |
| **Không dùng Docker** | Máy đã có sẵn MySQL, Redis, MongoDB | 4 |

## 2. Cài đặt trên máy mới (chạy toàn bộ bằng Docker)

Không cần cài Java, MySQL, Redis hay MongoDB. Docker lo hết.

### 2.1. Cài phần mềm

| Phần mềm | Dùng cho | Bắt buộc |
|---|---|---|
| [Git](https://git-scm.com/downloads) | Tải mã nguồn | Có |
| [Docker Desktop](https://www.docker.com/products/docker-desktop/) (Compose 2.24 trở lên) | Chạy hệ thống | Có |
| HeidiSQL hoặc MySQL Workbench | Xem dữ liệu bằng giao diện | Không |
| JDK 17, IntelliJ IDEA, Node.js 20 LTS | Chỉ khi sửa code (mục 3) | Không |

Với Windows, Docker Desktop cần **WSL2** và **ảo hóa (Virtualization) bật trong BIOS**. Kiểm tra ảo hóa: Task Manager → Performance → CPU, dòng "Virtualization" phải là Enabled. Khi cài Docker Desktop, chọn dùng WSL2. Nếu được yêu cầu, mở PowerShell **Run as administrator** chạy:
```powershell
wsl --install
wsl --update
```
rồi khởi động lại máy.

Mở Docker Desktop và **đợi tới khi hiện "Engine running"** (chấm xanh ở góc dưới bên trái). Lần đầu có thể mất 1 đến 2 phút. Bước đăng nhập Docker có thể bỏ qua (Skip).

### 2.2. Kiểm tra môi trường

Mở terminal (PowerShell hoặc Terminal):
```bash
git --version
docker --version
docker compose version
docker ps
```
`docker ps` hiện bảng (kể cả bảng trống) là Docker đã chạy. Nếu báo `failed to connect to the docker API` thì Docker Desktop chưa bật xong.

### 2.3. Lấy mã nguồn

Clone **hai repo vào cùng một thư mục cha**:
```bash
mkdir NovaTech
cd NovaTech
git clone https://github.com/lttboy25/nova-tech-backend.git
git clone https://github.com/lttboy25/nova-tech-fe.git
cd nova-tech-backend
```

### 2.4. Tạo file `.env`

Trong thư mục `nova-tech-backend` (cùng cấp `docker-compose.yml` và `pom.xml`):
```bash
cp .env.example .env        # Windows PowerShell: copy .env.example .env
```
Hệ thống vẫn chạy khi chưa điền khóa dịch vụ, chỉ các chức năng AI, tải ảnh và gửi email sẽ báo lỗi khi dùng (xem mục 2.7). Nếu bạn dùng file `.env` này cho cả Docker Compose, đảm bảo **`.env` nằm cùng thư mục với `docker-compose.yml`**, nếu không Docker sẽ báo `variable is not set`.

### 2.5. Khởi động toàn bộ hệ thống

```bash
docker compose --profile full up -d --build
```
Lần đầu mất vài phút để tải image và build. Docker Compose sẽ:

- Tạo MySQL 8 và **tự nạp dữ liệu mẫu** từ `database/nova_data.sql`.
- Tạo Redis và MongoDB Atlas Local (có hỗ trợ tìm kiếm vector).
- Build và chạy backend tại `http://localhost:3636/api`.
- Build và chạy frontend tại `http://localhost:5173`.

Muốn chỉ chạy backend (không có giao diện web), bỏ `--profile full`.

### 2.6. Kiểm tra hệ thống đã chạy

1. Xem trạng thái các container, tất cả phải là `running` (hoặc `healthy`):
   ```bash
   docker compose ps
   ```
2. Xem log backend, thấy dòng `Started NovaApplication` là xong:
   ```bash
   docker compose logs -f backend
   ```
   (thoát bằng `Ctrl+C`). Nếu backend báo lỗi kết nối MySQL ngay lúc đầu thì MySQL chưa sẵn sàng, đợi 30 giây rồi `docker compose restart backend`.
3. Thử API công khai: http://localhost:3636/api/products phải trả dữ liệu JSON.
4. Mở Swagger: http://localhost:3636/api/swagger-ui.html
5. Mở website: http://localhost:5173, đăng nhập bằng tài khoản ở [mục 6](#6-tài-khoản-demo) (ví dụ Customer `khoa.tran.nova@gmail.com`, mật khẩu `Test@123`) rồi xem vài trang sản phẩm.
6. Đăng nhập bằng Manager `quanly.nova@gmail.com` để vào khu quản trị `/admin`.

### 2.7. Điền khóa dịch vụ (không bắt buộc)

Mở `.env`, điền các biến ở [mục 7](#7-biến-môi-trường) rồi áp dụng:
```bash
docker compose up -d
```
Với AI: sau khi điền `GROQ_API_KEY` và `GEMINI_API_KEY`, đăng nhập bằng Manager và gọi `POST /ai/admin/reindex` trên Swagger để nạp vector sản phẩm. Gmail cần **App Password**, không dùng mật khẩu đăng nhập thường.

### Checklist máy mới

- [ ] Docker Desktop đang "Engine running"
- [ ] Hai repo nằm cùng một thư mục cha
- [ ] `docker compose --profile full up -d --build` chạy xong, `docker compose ps` đều `running`
- [ ] http://localhost:5173 mở được và đăng nhập được
- [ ] Thấy sản phẩm, đơn hàng mẫu trong khu quản trị

## 3. Chế độ phát triển (sửa code)

Hạ tầng (MySQL, Redis, MongoDB) chạy trong Docker, còn backend chạy bằng IntelliJ và frontend chạy bằng `npm`, để sửa code có hiệu lực ngay.

**Bước 1. Dựng hạ tầng và tắt backend trong Docker** (để trả cổng 3636 cho IntelliJ):
```bash
cd nova-tech-backend
docker compose up -d
docker compose stop backend
```
Không dùng `--profile full` ở chế độ này, vì frontend trong Docker sẽ chiếm cổng 5173 của `npm run dev`.

**Bước 2. Chạy backend trong IntelliJ.** Cài JDK 17, mở thư mục `nova-tech-backend`, đợi Maven tải xong, chạy lớp `NovaApplication`. Thư mục làm việc phải là thư mục gốc project để đọc được `.env`. Hoặc chạy bằng dòng lệnh:
```bash
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```
Các giá trị mặc định (MySQL 3307, Redis 6336, MongoDB 27017) khớp với cổng Docker nên không cần sửa `.env`.

**Bước 3. Chạy frontend** (cần Node.js 18 trở lên, khuyên dùng 20 LTS):
```bash
cd ../nova-tech-fe
npm install
cp .env.example .env.local    # Windows: copy .env.example .env.local
npm run dev
```
Mở http://localhost:5173. Mọi lời gọi `/api` được Vite chuyển sang backend theo `VITE_PROXY_TARGET` (mặc định `http://localhost:3636`), nên không bị lỗi CORS.

**Build bản chạy thật cho frontend:**
```bash
npm run build      # tạo thư mục dist/
npm run preview    # xem thử tại http://localhost:4173
```
Khi đưa `dist/` lên máy chủ, cần chuyển `/api` sang backend và trả `index.html` cho mọi đường dẫn khác (xem `nginx.conf.template`).

**Chạy riêng frontend bằng Docker** khi backend đã chạy sẵn trên máy:
```bash
cd nova-tech-fe
docker build -t nova-fe .
docker run -d -p 5173:80 -e BACKEND_URL=http://host.docker.internal:3636 nova-fe
```

## 4. Chạy thủ công không dùng Docker

### 4.1. Yêu cầu

- JDK 17, Maven 3.9 (hoặc dùng `mvnw` trong repo), Node.js 18 trở lên.
- MySQL 8, Redis 7, MongoDB (Atlas hoặc MongoDB Atlas Local).

Redis và MongoDB có thể chạy nhanh bằng Docker:
```bash
docker run -d --name nova-redis -p 6336:6379 redis:7-alpine
docker run -d --name nova-mongo -p 27017:27017 mongodb/mongodb-atlas-local:8.0
```

### 4.2. Tạo cơ sở dữ liệu

Script `database/nova_data.sql` tạo toàn bộ bảng và dữ liệu mẫu, chạy lại nhiều lần được.

Cách dễ nhất: mở **HeidiSQL** hoặc MySQL Workbench, tạo database `nova` (bảng mã `utf8mb4`), chọn database đó rồi chạy file (HeidiSQL: **File → Run SQL file...**).

Bằng dòng lệnh trên Linux hoặc macOS:
```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS nova CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci"
mysql -u root -p nova < database/nova_data.sql
```
Trên Windows PowerShell, dấu `<` không dùng được, hãy dùng HeidiSQL, hoặc nhập vào MySQL đang chạy trong Docker theo [mục 5.4](#54-nhập-lại-dữ-liệu-mẫu).

### 4.3. Cấu hình và chạy

```bash
cp .env.example .env
```
Sửa `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` cho đúng MySQL trên máy (mặc định cổng `3307`, tài khoản `root/root`). Nếu cổng MySQL của bạn khác, sửa trong `DB_URL`. Sau đó chạy backend như bước 2 của mục 3 và frontend như bước 3. Backend chạy tại `http://localhost:3636/api`.

## 5. Quản lý Docker hằng ngày

Chạy các lệnh này trong thư mục `nova-tech-backend`.

### 5.1. Lệnh cơ bản

| Việc cần làm | Lệnh |
|---|---|
| Bật hạ tầng và backend | `docker compose up -d` |
| Bật cả frontend | `docker compose --profile full up -d` |
| Tắt, **giữ nguyên dữ liệu** | `docker compose stop` hoặc `docker compose down` |
| Xem trạng thái | `docker compose ps` |
| Xem log một dịch vụ | `docker compose logs backend --tail 50` |
| Khởi động lại một dịch vụ | `docker compose restart backend` |
| Build lại sau khi sửa code | `docker compose up -d --build backend` |

Container tự bật lại khi máy khởi động nếu Docker Desktop đang chạy.

### 5.2. Xem dữ liệu MySQL

Cách dễ nhất là HeidiSQL: tạo session với Hostname `127.0.0.1`, User `root`, Password `root`, Port **3307**, rồi chọn database `nova`, bấm vào bảng, tab **Data**. Mật khẩu và cổng là mặc định của dự án, nếu bạn đã đổi trong `.env` hoặc `docker-compose.yml` thì dùng giá trị của bạn.

Bằng dòng lệnh (`mysql` là tên dịch vụ trong `docker-compose.yml`, nếu báo `no such service` thì chạy `docker compose ps --services` để xem tên đúng):
```bash
docker compose exec mysql mysql -uroot -proot nova -e "SHOW TABLES;"
docker compose exec mysql mysql -uroot -proot nova -e "DESCRIBE products;"
docker compose exec mysql mysql -uroot -proot nova -e "SELECT COUNT(*) FROM products;"
docker compose exec mysql mysql -uroot -proot nova -e "SELECT * FROM products LIMIT 5\G"
```
Các cột ID là UUID nhị phân (`binary(16)`). Muốn đọc được, dùng `BIN_TO_UUID(product_id)`, và khi lọc theo một UUID thì dùng `UUID_TO_BIN('...')`.

Xem Redis:
```bash
docker compose exec redis redis-cli ping       # trả về PONG là Redis sống
docker compose exec redis redis-cli --scan     # liệt kê các key (blacklist token)
```
Dữ liệu MongoDB (collection `user_events`, `product_vectors`, `ai_chat_memory` trong database `NovaTech`) xem bằng MongoDB Compass với địa chỉ `mongodb://localhost:27017/?directConnection=true`.

### 5.3. Sao lưu

Dùng `docker compose cp` thay vì dấu `>` của PowerShell (nó ghi file UTF-16 làm hỏng tiếng Việt):
```bash
docker compose exec mysql sh -c 'mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" --single-transaction --routines --result-file=/tmp/backup.sql nova'
docker compose cp mysql:/tmp/backup.sql ./backup.sql
```
Không commit `backup.sql` lên Git.

### 5.4. Nhập lại dữ liệu mẫu

Dùng khi bảng rỗng hoặc muốn đưa dữ liệu về như ban đầu. Script tạo lại toàn bộ bảng nên chạy lại nhiều lần được. Tắt backend trước để nó không giữ kết nối:
```bash
docker compose stop backend
docker compose cp database/nova_data.sql mysql:/tmp/nova_data.sql
docker compose exec mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD" --default-character-set=utf8mb4 nova < /tmp/nova_data.sql'
docker compose start backend
```
Lệnh nhập không in gì khi thành công. Kiểm tra bằng lệnh đếm số dòng ở mục 5.2. Thiếu `--default-character-set=utf8mb4` thì tiếng Việt bị lỗi font.

### 5.5. Làm lại từ đầu

```bash
docker compose down -v
docker compose up -d
```
> **Cảnh báo:** cờ `-v` **xóa luôn toàn bộ dữ liệu** MySQL, Redis và MongoDB trong Docker. Ở lần chạy sau, MySQL tự nạp lại dữ liệu mẫu. Dùng `down` hoặc `stop` (không có `-v`) nếu muốn giữ dữ liệu.

## 6. Tài khoản demo

Có sẵn trong dữ liệu mẫu, mật khẩu chung **`Test@123`**:

| Vai trò | Email | Ghi chú |
|---|---|---|
| Manager | `quanly.nova@gmail.com` | Toàn quyền khu quản trị `/admin` |
| Customer | `khoa.tran.nova@gmail.com` | Đã có đơn hàng đã giao và đánh giá |
| Customer | `bao.pham.nova@gmail.com`, `trang.nguyen.nova@gmail.com`, `long.vo.nova@gmail.com`... | Các khách hàng mẫu khác |

Hệ thống chỉ nhận email Gmail. Mật khẩu cần có chữ thường, chữ hoa, chữ số và ký tự đặc biệt. Có thể tự đăng ký tài khoản mới bằng Gmail thật (backend cần cấu hình Gmail để gửi mã OTP).

## 7. Biến môi trường

### Backend (`nova-tech-backend/.env`, xem `.env.example`)

Biến nào không khai báo sẽ dùng giá trị mặc định trong `application.properties`.

| Biến | Mặc định | Ý nghĩa |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3307/nova?...` | Chuỗi kết nối MySQL |
| `DB_USERNAME`, `DB_PASSWORD` | `root`, `root` | Tài khoản MySQL |
| `SIGNER_KEY` | (bắt buộc khi chạy thủ công, có sẵn trong `.env.example`) | Khóa ký JWT, tối thiểu 64 ký tự |
| `REDIS_HOST`, `REDIS_PORT` | `localhost`, `6336` | Redis |
| `MONGODB_URI` | `mongodb://localhost:27017/?directConnection=true` | MongoDB, có thể dùng Atlas `mongodb+srv://...` |
| `CLOUD_NAME`, `CLOUD_API_KEY`, `CLOUD_API_SECRET` | trống | Cloudinary |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | trống | Gmail và App Password để gửi email |
| `GROQ_API_KEY`, `GROQ_CHAT_MODEL` | trống, `llama-3.3-70b-versatile` | Mô hình AI chính |
| `GEMINI_API_KEY`, `GEMINI_CHAT_MODEL` | trống, `gemini-3.1-flash-lite` | Mô hình dự phòng và tạo vector |
| `AI_INDEX_ON_STARTUP` | `true` | Tự nạp vector sản phẩm vào MongoDB khi khởi động |
| `DDL_AUTO` | `update` | Chế độ Hibernate, **không dùng `create`** vì sẽ xóa dữ liệu |
| `SHOW_SQL` | `false` | In câu SQL ra log |
| `FRONTEND_URL` | `http://localhost:5173` | Địa chỉ frontend dùng trong email |

Trong `.env`, dòng nào chưa có giá trị thì để nguyên dấu `#` ở đầu, không để trống sau dấu `=`. Giá trị không đặt dấu ngoặc kép, không có dấu cách quanh dấu `=`.

### Frontend (`nova-tech-fe/.env.local`, xem `.env.example`)

| Biến | Mặc định | Ý nghĩa |
|---|---|---|
| `VITE_PROXY_TARGET` | `http://localhost:3636` | Địa chỉ backend cho proxy `/api` khi chạy `npm run dev` |
| `VITE_API_BASE` | `/api` | Đặt khi muốn gọi thẳng backend ở domain khác |
| `VITE_CLOUDINARY_CLOUD_NAME` | cloud của nhóm | Tải ảnh đại diện trực tiếp lên Cloudinary |
| `VITE_CLOUDINARY_UPLOAD_PRESET` | preset của nhóm | Upload preset dạng unsigned |
| `BACKEND_URL` (chỉ Docker) | `http://backend:3636` | Địa chỉ backend mà nginx chuyển `/api` tới |

## 8. Cơ sở dữ liệu

- **MySQL** gồm 18 bảng: `users`, `carts`, `cart_items`, `categories`, `brands`, `products`, `product_images`, `product_variants`, `reviews`, `orders`, `order_details`, `payments`, `receipts`, `shippings`, `audit_logs`, `refresh_token`, `registration_otp`, `password_reset_otp`.
- Khóa chính dùng UUID (`binary(16)`), riêng `orders` dùng mã dạng `ORD-ddMMyyyy-xxxxx`.
- `products.specifications` lưu thông số kỹ thuật dạng chuỗi JSON.
- **MongoDB** (database `NovaTech`) gồm 3 collection: `product_vectors` (vector sản phẩm cho AI), `ai_chat_memory` (lịch sử hội thoại, tự xóa sau 7 ngày), `user_events` (hành vi người dùng gồm lượt xem và tìm kiếm, tự xóa sau 90 ngày).
- **Redis** lưu blacklist các access token đã thu hồi. Mỗi key có thời gian sống bằng thời gian còn lại của token nên tự dọn.
- Script dữ liệu: `database/nova_data.sql`. Chạy lại script sẽ xóa và tạo lại toàn bộ bảng MySQL.

## 9. Tài liệu API

| Tài liệu | Địa chỉ |
|---|---|
| Swagger UI | http://localhost:3636/api/swagger-ui.html |
| OpenAPI JSON | http://localhost:3636/api/v3/api-docs |
| OpenAPI YAML | http://localhost:3636/api/v3/api-docs.yaml |

Gọi API cần đăng nhập trên Swagger:

1. Mở `POST /auth/login`, bấm **Try it out**, nhập email và mật khẩu demo, bấm **Execute**.
2. Sao chép giá trị `data.accessToken` trong kết quả.
3. Bấm nút **Authorize** ở đầu trang, dán token (không cần chữ `Bearer`), bấm **Authorize**.

Mọi phản hồi có cùng cấu trúc:
```json
{ "success": true, "status": 200, "message": "...", "data": { }, "errors": null, "timestamp": "..." }
```

Bộ test API tự động (167 request, có kiểm tra kết quả) nằm ở repo [nova-tech-be-testAPI](https://github.com/lttboy25/nova-tech-be-testAPI), mở bằng [Bruno](https://www.usebruno.com/).

### Các nhóm API chính

Tất cả nằm dưới `/api`. Chi tiết tham số xem trên Swagger.

| Nhóm | Endpoint tiêu biểu | Quyền |
|---|---|---|
| Xác thực | `/auth/login`, `/auth/register`, `/auth/register/verify`, `/auth/refresh`, `/auth/logout`, `/auth/forgot-password` | Công khai |
| Tài khoản | `/users/my`, `/users/update`, `/users/change-password`, `/users`, `/users/{id}/inactive-user` | Đã đăng nhập; quản lý: Manager |
| Danh mục, thương hiệu | `/categories`, `/brands` | Xem: công khai; sửa: Manager |
| Sản phẩm, ảnh | `/products`, `/products/{id}`, `/products/{id}/stock`, `/products/{id}/images` | Xem: công khai; sửa: Manager |
| Đánh giá | `/reviews/product/{id}`, `/reviews/product/{id}/summary`, `/reviews/{id}`, `/reviews` | Xem: công khai; viết: Customer đã nhận hàng |
| Giỏ hàng | `/cart`, `/cart/product/{id}` | Đã đăng nhập |
| Đơn hàng | `/order/from-cart`, `/order`, `/order/{id}/cancel`, `/order/history`, `/order/admin/**` | Customer; `/admin`: Manager |
| Giao hàng | `/shippings`, `/shippings/fee`, `/shippings/{id}/status`, `/shippings/{id}/track` | Customer, Manager |
| Thanh toán, hóa đơn | `/payments`, `/payments/{id}/process`, `/payments/{id}/confirm`, `/v1/receipts/**` | Customer, Manager |
| Thống kê | `/statistics/summary`, `/revenue`, `/customer-revenue`, `/category-revenue`, `/brand-revenue`, `/best-sellers`, `/inventory` | Manager |
| Nhật ký | `/audit-logs` | Manager |
| Hành vi người dùng | `/tracking/events`, `/tracking/top-products`, `/admin/tracking/**` | Gửi và xem top: công khai; thống kê: Manager |
| AI tư vấn | `/ai/consult`, `/ai/admin/reindex` | Đã đăng nhập; reindex: Manager |

## 10. Các màn hình chính

| Khu vực | Đường dẫn | Mô tả |
|---|---|---|
| Khách | `/`, `/products`, `/search?q=`, `/categories/:id`, `/brands/:id` | Trang chủ, danh sách, tìm kiếm, lọc sản phẩm |
| Khách | `/products/:id` | Chi tiết sản phẩm, thông số kỹ thuật, đánh giá |
| Khách | `/cart` | Giỏ hàng (khách chưa đăng nhập dùng giỏ tạm) |
| Customer | `/ai-advisor` | Trợ lý AI tư vấn sản phẩm |
| Customer | `/checkout`, `/payment/:orderId`, `/order-result/:orderId` | Đặt hàng, thanh toán, kết quả |
| Customer | `/orders`, `/orders/:id`, `/orders/history`, `/orders/:id/receipt` | Đơn hàng, theo dõi giao hàng, hóa đơn |
| Customer | `/profile`, `/profile/change-password` | Thông tin cá nhân |
| Xác thực | `/login`, `/register`, `/register/verify`, `/forgot-password` | Đăng nhập, đăng ký OTP, quên mật khẩu |
| Manager | `/admin`, `/admin/statistics`, `/admin/behavior` | Tổng quan, thống kê, hành vi người dùng |
| Manager | `/admin/orders`, `/admin/shipping`, `/admin/payments`, `/admin/receipts` | Đơn hàng, giao hàng, thanh toán, hóa đơn |
| Manager | `/admin/products`, `/admin/categories`, `/admin/brands`, `/admin/reviews` | Sản phẩm, danh mục, thương hiệu, đánh giá |
| Manager | `/admin/users`, `/admin/audit-logs` | Tài khoản, nhật ký hệ thống |

## 11. Cấu trúc thư mục

```
NovaTech/
├── nova-tech-backend/
│   ├── database/nova_data.sql     # script tạo bảng và dữ liệu mẫu
│   ├── docker-compose.yml         # MySQL, Redis, MongoDB, backend (+ frontend với --profile full)
│   ├── Dockerfile
│   ├── .env.example               # mẫu biến môi trường
│   ├── pom.xml
│   └── src/main/java/nhom11/nova/
│       ├── config/                # Security, JWT, CORS, Cloudinary, AI, OpenAPI
│       ├── controller/            # REST controller
│       ├── service/ , service/impl/
│       ├── repository/            # Spring Data JPA, Specification
│       ├── entity/ , enums/ , dto/ , mapper/
│       ├── exception/             # AppException, ErrorCode, GlobalExceptionHandler
│       ├── aspect/                # AuditLogAspect ghi nhật ký tự động
│       ├── tracking/              # hành vi người dùng (MongoDB)
│       └── util/
└── nova-tech-fe/
    ├── index.html, vite.config.js, tailwind.config.js
    ├── Dockerfile, nginx.conf.template
    ├── .env.example
    └── src/
        ├── main.jsx, App.jsx
        ├── routes/        # AppRoutes, ProtectedRoute, StorefrontRoute, ManagerRoute, GuestOnly
        ├── layouts/       # MainLayout, AccountLayout, AdminLayout, AuthLayout
        ├── pages/         # trang khách hàng
        │   └── admin/     # trang quản trị
        ├── components/    # thành phần dùng chung (product, cart, order, payment, stats, ai-advisor...)
        ├── service/       # gọi API
        ├── context/       # AuthContext, ToastContext
        ├── hooks/
        ├── utils/
        ├── config/
        └── styles/
```

## 12. Lỗi thường gặp

| Hiện tượng | Cách xử lý |
|---|---|
| `failed to connect to the docker API` | Docker Desktop chưa bật, mở lên và đợi **Engine running** |
| Docker Desktop báo `WSL needs updating` hoặc `Virtualization is disabled` | Chạy `wsl --install` và `wsl --update` bằng PowerShell quyền quản trị rồi khởi động lại; bật Virtualization trong BIOS |
| `variable is not set` | `.env` không cùng thư mục với `docker-compose.yml` hoặc đặt sai tên |
| `port is already allocated` | Cổng 3307, 6336, 27017, 3636 hoặc 5173 đang bị dùng. Tắt ứng dụng đang chiếm, hoặc đổi cổng bên trái dấu `:` trong `docker-compose.yml`. Ở chế độ phát triển, không chạy `--profile full` cùng lúc với `npm run dev` |
| Backend báo lỗi kết nối MySQL ngay khi khởi động | MySQL chưa sẵn sàng, chờ thêm rồi `docker compose restart backend` |
| `Access denied for user 'root'` | `DB_PASSWORD` khác mật khẩu MySQL. Mật khẩu chỉ áp dụng khi tạo volume mới, muốn đổi phải `docker compose down -v` rồi chạy lại |
| `Public Key Retrieval is not allowed` | Thiếu `allowPublicKeyRetrieval=true` trong `DB_URL` |
| Ứng dụng chạy nhưng bảng rỗng, không có dữ liệu | Chưa nạp dữ liệu mẫu, làm theo mục 5.4. Hoặc volume MySQL đã tồn tại từ trước nên không tự nạp lại, chạy `docker compose down -v` rồi `up` lại |
| Tiếng Việt bị lỗi font khi nhập dữ liệu | Thiếu `--default-character-set=utf8mb4`, hoặc file dump bị ghi UTF-16 do dùng `>` trong PowerShell |
| Dữ liệu bị xóa mỗi lần khởi động | Đang để `DDL_AUTO=create`, đổi về `update` |
| Đăng nhập trả 400 hoặc báo email không hợp lệ | Hệ thống chỉ nhận email Gmail |
| Trang web báo không tải được dữ liệu, console lỗi 502 hoặc 504 ở `/api` | Backend chưa chạy hoặc sai `VITE_PROXY_TARGET` |
| Vào `/admin` bị chuyển về trang chủ | Đang đăng nhập bằng tài khoản Customer |
| Manager vào giỏ hàng bị chặn | Đúng thiết kế: Manager không dùng chức năng mua hàng |
| AI trả lỗi, không gợi ý được sản phẩm | Chưa có `GROQ_API_KEY` hoặc `GEMINI_API_KEY`. Điền khóa, khởi động lại, rồi gọi `POST /ai/admin/reindex` bằng tài khoản Manager |
| Tải ảnh lên báo lỗi | Chưa cấu hình Cloudinary |
| Không nhận được email OTP | Chưa cấu hình `MAIL_USERNAME` và App Password của Gmail |
| `npm install` lỗi trên máy khác hệ điều hành | Xóa `node_modules` và `package-lock.json` rồi chạy lại `npm install` |

## 13. Lưu ý khi đưa lên GitHub

- `docker-compose.yml` và `.env.example` **nên commit**, vì chỉ chứa cấu hình và giá trị mẫu.
- **Không commit** `.env`, `.env.local`, `backup.sql` và mọi file dump chứa dữ liệu thật. Đảm bảo các tên này nằm trong `.gitignore`.
- Kiểm tra `.env` chưa từng bị commit: `git log --all --oneline -- .env`. Nếu có kết quả, phải **đổi tất cả khóa và mật khẩu** trong đó (JWT, Groq, Gemini, Cloudinary, Gmail, Mongo Atlas, MySQL).
- Dữ liệu mẫu chỉ chứa tài khoản giả (`*.nova@gmail.com`). Không đưa email hoặc số điện thoại thật vào `database/nova_data.sql`.

## 14. Thành viên

| MSSV | Họ tên | Phụ trách |
|---|---|---|
| 23656771 | Lê Thanh Tùng (nhóm trưởng) | Tài khoản, xác thực, nhật ký hệ thống, danh mục, AI tư vấn |
| 23650471 | Nguyễn Đức Thuận | Thương hiệu, sản phẩm, ảnh sản phẩm |
| 23658881 | Trầm Hồng Viên Thiệu | Thanh toán, giao hàng, thống kê |
| 23711521 | Nguyễn Trần Phi Hoàng | Giỏ hàng, đơn hàng, hóa đơn |
