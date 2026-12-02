# NOVATECH – Website bán thiết bị máy tính

Website bán thiết bị máy tính **NOVATECH** (khu khách hàng và khu quản trị) tích hợp trợ lý AI tư vấn sản phẩm.
Đồ án môn Lập trình WWW (Java) – Nhóm 11 – Lớp DHKTPM19B.

| Thành phần | Repo |
|---|---|
| Backend (repo này, chứa `docker-compose.yml`) | https://github.com/lttboy25/nova-tech-backend |
| Frontend | https://github.com/lttboy25/nova-tech-fe |
| Bộ test API (Bruno) | https://github.com/lttboy25/nova-tech-be-testAPI |

Tài liệu này hướng dẫn từ **một máy hoàn toàn mới** đến khi website chạy được, gồm cả bước **nhập dữ liệu từ `data9.sql` vào MySQL trong Docker**.

## Mục lục

1. [Tổng quan](#1-tổng-quan)
2. [Cài phần mềm](#2-cài-phần-mềm)
3. [Lấy mã nguồn](#3-lấy-mã-nguồn)
4. [Tạo file `.env`](#4-tạo-file-env)
5. [Khởi động MySQL và Redis bằng Docker](#5-khởi-động-mysql-và-redis-bằng-docker)
6. [Nhập dữ liệu từ `data9.sql`](#6-nhập-dữ-liệu-từ-data9sql)
7. [MongoDB](#7-mongodb)
8. [Chạy backend và ngrok](#8-chạy-backend-và-ngrok)
9. [Chạy frontend](#9-chạy-frontend)
10. [Tài khoản demo](#10-tài-khoản-demo)
11. [Biến môi trường](#11-biến-môi-trường)
12. [Lệnh Docker hằng ngày](#12-lệnh-docker-hằng-ngày)
13. [Lỗi thường gặp](#13-lỗi-thường-gặp)
14. [Thành viên](#14-thành-viên)

## 1. Tổng quan

| Thành phần | Công nghệ |
|---|---|
| Backend | Java 17, Spring Boot 3.5, Spring Security (JWT), Spring Data JPA, Maven |
| Cơ sở dữ liệu | MySQL 8.4 (dữ liệu nghiệp vụ), Redis 7 (token đã thu hồi), MongoDB (vector AI, lịch sử hội thoại, hành vi người dùng) |
| AI | Spring AI, Groq (chính), Google Gemini (dự phòng và tạo vector) |
| Dịch vụ khác | Cloudinary (ảnh), Gmail SMTP (OTP, email đơn hàng) |
| Frontend | React 18, Vite 5, Tailwind CSS |

**Docker chạy MySQL (bằng Docker Compose) và Redis (bằng `docker run`).** Backend và frontend chạy trực tiếp trên máy (IntelliJ hoặc dòng lệnh), nên `docker compose logs backend` sẽ báo `no such service`. Trong Compose chỉ có một service là `mysql`, Redis là container riêng tên `redis-nova`.

| Dịch vụ | Cổng trên máy | Chạy bằng |
|---|---|---|
| Frontend | 5173 | `npm run dev` |
| Backend | 3636 (đường dẫn gốc `/api`) | IntelliJ hoặc `mvnw` |
| MySQL | **3308** (container `nova-mysql`) | Docker Compose |
| Redis | **6336** (container `redis-nova`) | `docker run` (mục 5) |
| MongoDB | Atlas (cloud) | `MONGODB_URI` trong `.env`, hoặc Docker (mục 7) |
| ngrok (tùy chọn) | trỏ vào cổng 3636 | Mở backend ra internet cho frontend ở máy khác (mục 8.2) |

## 2. Cài phần mềm

| Phần mềm | Dùng cho |
|---|---|
| [Git](https://git-scm.com/downloads) | Tải mã nguồn |
| [Docker Desktop](https://www.docker.com/products/docker-desktop/) | Chạy MySQL, Redis |
| [JDK 17](https://adoptium.net/) và IntelliJ IDEA (hoặc dùng `mvnw` có sẵn trong repo) | Chạy backend |
| [Node.js 20 LTS](https://nodejs.org/) | Chạy frontend |
| HeidiSQL hoặc MySQL Workbench (không bắt buộc) | Xem và nhập dữ liệu bằng giao diện |

Trên Windows, Docker Desktop cần **WSL2** và **ảo hóa (Virtualization) bật trong BIOS** (Task Manager → Performance → CPU → Virtualization: Enabled). Nếu được yêu cầu, mở PowerShell **Run as administrator**:
```powershell
wsl --install
wsl --update
```
rồi khởi động lại máy.

Mở Docker Desktop và đợi tới khi hiện **Engine running**. Kiểm tra:
```bash
git --version
docker --version
docker compose version
java -version
node -v
docker ps
```
`docker ps` hiện bảng (kể cả bảng trống) là Docker đã chạy.

## 3. Lấy mã nguồn

```bash
mkdir NovaTech
cd NovaTech
git clone https://github.com/lttboy25/nova-tech-backend.git
git clone https://github.com/lttboy25/nova-tech-fe.git
cd nova-tech-backend
```

## 4. Tạo file `.env`

File `.env` phải nằm **cùng thư mục với `docker-compose.yml`** (nếu không Docker báo `variable is not set`).

```bash
cp .env.example .env        # PowerShell: copy .env.example .env
```

Mở `.env` và thay các giá trị mẫu bằng giá trị thật. Nội dung mẫu:

```env
# ===== Database (MySQL trong Docker, cổng 3308) =====
DB_URL=jdbc:mysql://localhost:3308/nova
DB_USERNAME=root
DB_PASSWORD=your_mysql_password
MYSQL_ROOT_PASSWORD=your_mysql_password

# ===== Cloudinary =====
CLOUD_NAME=your_cloud_name
CLOUD_API_KEY=your_cloudinary_api_key
CLOUD_API_SECRET=your_cloudinary_api_secret

# ===== JWT (tối thiểu 64 ký tự) =====
SIGNER_KEY=...

# ===== Mail (Gmail + App Password) =====
MAIL_USERNAME=your_email@gmail.com
MAIL_PASSWORD=xxxx xxxx xxxx xxxx

# ===== AI =====
GEMINI_API_KEY=your_gemini_api_key
GEMINI_CHAT_MODEL=gemini-3.1-flash-lite
GROQ_API_KEY=your_groq_api_key
GROQ_CHAT_MODEL=qwen/qwen3.8-27b

# ===== MongoDB (Atlas) =====
MONGODB_URI=mongodb+srv://<username>:<password>@<cluster>.mongodb.net/
```

Lưu ý:

- `DB_PASSWORD` phải **trùng** `MYSQL_ROOT_PASSWORD`. Mật khẩu này chỉ có tác dụng khi Docker tạo MySQL lần đầu, muốn đổi sau này phải xóa volume (mục 12).
- Cổng trong `DB_URL` (**3308**) phải khớp phần `ports` trong `docker-compose.yml`. Redis **không** cấu hình trong `.env`: `application.properties` đã cố định `localhost:6336` (mục 5).
- Không đặt dấu ngoặc kép quanh giá trị và không có dấu cách quanh dấu `=`. Riêng `MAIL_PASSWORD` (App Password) có dấu cách bên trong thì giữ nguyên.
- **Không commit `.env`** lên Git, chỉ commit `.env.example`. Nếu lỡ để lộ khóa (Cloudinary, Gmail, Groq, Gemini, MongoDB, `SIGNER_KEY`) thì phải tạo khóa mới.
- Mọi biến trong mẫu trên đều **bắt buộc có mặt** trong `.env` (riêng `GEMINI_CHAT_MODEL` và `GROQ_CHAT_MODEL` có mặc định). Thiếu một biến là backend không khởi động được. Chưa có khóa dịch vụ thật thì điền giá trị tạm, chức năng tương ứng (AI, tải ảnh, gửi email) sẽ báo lỗi khi dùng (xem mục 11).

## 5. Khởi động MySQL và Redis bằng Docker

MySQL chạy bằng Docker Compose. Redis chạy bằng một container riêng ở cổng **6336**, đúng với cấu hình cố định trong `application.properties` (`spring.data.redis.port=6336`).

```bash
docker compose up -d
docker run -d --name redis-nova -p 6336:6379 redis:7-alpine
```

Lần đầu Docker tải image `mysql:8.4` và `redis:7-alpine` nên mất vài phút. Kiểm tra:

```bash
docker compose ps
docker compose logs mysql --tail 20
docker ps -a --filter "name=redis-nova"
docker exec redis-nova redis-cli ping
```

- `docker compose ps` thấy `mysql` ở trạng thái `running`. Đợi thêm khoảng 30 giây để MySQL khởi tạo xong, log MySQL có dòng `ready for connections`.
- `redis-nova` ở trạng thái `Up` (tốt) hoặc `Exited` (lỗi), và `ping` trả về `PONG` là Redis đang sống.
- Lúc này database `nova` đã được tạo sẵn nhưng **còn rỗng**, chưa có bảng và dữ liệu.

Container Redis tạo bằng `docker run` không tự bật lại sau khi khởi động lại máy, khi đó chạy `docker start redis-nova`. Tạo nhầm thì xóa bằng `docker rm -f redis-nova` rồi chạy lại lệnh `docker run`.

## 6. Nhập dữ liệu từ `data9.sql`

### 6.1. Đặt file

File dữ liệu nằm trong project tại `src/main/java/nhom11/nova/sql/data9.sql` (cùng thư mục có `data4.sql` … `data8.sql`, bản mới nhất là `data9.sql`). Các lệnh bên dưới dùng đường dẫn này và phải chạy ở **thư mục gốc `nova-tech-backend`** (nơi có `docker-compose.yml`). Nếu báo `The system cannot find the file specified` nghĩa là đường dẫn sai hoặc đang đứng sai thư mục: kiểm tra bằng `dir src\main\java\nhom11\nova\sql`.

### 6.2. Cách A: dùng dòng lệnh (khuyên dùng)

Dùng được trên cả PowerShell, CMD và Terminal của IntelliJ:

```bash
docker compose cp src/main/java/nhom11/nova/sql/data9.sql mysql:/tmp/data9.sql
docker compose exec mysql sh -c 'mysql -uroot -p$MYSQL_ROOT_PASSWORD --default-character-set=utf8mb4 nova < /tmp/data9.sql'
```

- Lệnh đầu chép file vào trong container.
- Lệnh sau chạy file ngay **bên trong container**. Làm vậy vì PowerShell không dùng được dấu `<`, còn dùng `>` hoặc `|` của PowerShell sẽ làm hỏng tiếng Việt (nó ghi UTF-16).
- Nhập thành công thì **không in gì cả**. Có thể thấy dòng cảnh báo `Using a password on the command line interface can be insecure`, bỏ qua được.
- Phải có `--default-character-set=utf8mb4`, thiếu thì tiếng Việt bị lỗi font.

### 6.3. Cách B: dùng HeidiSQL hoặc MySQL Workbench

1. Tạo kết nối mới: Hostname `127.0.0.1`, User `root`, Password là `MYSQL_ROOT_PASSWORD`, Port **3308**.
2. Mở kết nối, chọn database `nova` ở cây bên trái.
3. HeidiSQL: **File → Run SQL file...** rồi chọn `data9.sql`. (Workbench: **File → Run SQL Script...**, chọn schema `nova`.)
4. Đợi chạy xong, bấm F5 để làm mới danh sách bảng.

### 6.4. Kiểm tra đã nhập thành công

```bash
docker compose exec mysql mysql -uroot -proot nova -e "SHOW TABLES;"
docker compose exec mysql mysql -uroot -psapassword nova -e "SELECT COUNT(*) FROM products;"
docker compose exec mysql mysql -uroot -proot nova -e "SELECT * FROM products LIMIT 3\G"
```

(Thay `root` sau `-p` bằng giá trị `MYSQL_ROOT_PASSWORD` của bạn nếu đã đổi.) Thấy danh sách bảng, số dòng lớn hơn 0 và tiếng Việt hiển thị đúng là đạt. Các cột ID là UUID nhị phân (`binary(16)`), muốn đọc được thì dùng `BIN_TO_UUID(cột)`.

### 6.5. Lưu ý khi nhập

- **File có sẵn lệnh `DROP TABLE` / `CREATE TABLE`**: nhập thẳng như trên, bảng cũ (nếu có) sẽ bị xóa và tạo lại.
- **File chỉ có lệnh `INSERT`**: báo lỗi `Table ... doesn't exist` vì chưa có bảng. Khi đó chạy backend một lần (cấu hình `ddl-auto=update` nên Hibernate tự tạo bảng), tắt backend, rồi nhập lại `data9.sql`.
- **Báo `Duplicate entry`**: database đã có dữ liệu từ trước. Làm sạch rồi nhập lại:
  ```bash
  docker compose down -v
  docker compose up -d
  ```
  Đợi MySQL sẵn sàng (mục 5) rồi chạy lại mục 6.2. Cờ `-v` **xóa toàn bộ dữ liệu** MySQL trong Docker (Redis chạy riêng bằng `docker run` nên không bị ảnh hưởng).
- Lỗi `Unknown database 'nova'` nghĩa là volume MySQL cũ được tạo trước khi có `MYSQL_DATABASE`. Chạy `docker compose down -v` rồi `up -d` lại, hoặc tạo tay: `docker compose exec mysql mysql -uroot -proot -e "CREATE DATABASE nova CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci"`.

## 7. MongoDB

Backend dùng MongoDB cho tính năng AI và theo dõi hành vi, nhưng `docker-compose.yml` hiện **không có MongoDB**. Chọn một trong hai:

**Cách 1: dùng MongoDB Atlas (cloud), đang dùng trong dự án.** Đặt `MONGODB_URI=mongodb+srv://<username>:<password>@<cluster>.mongodb.net/` trong `.env`. Trên Atlas phải cho phép địa chỉ IP của máy bạn (Network Access → Add IP Address), nếu không backend không kết nối được.

**Cách 2: chạy bằng Docker** (database `NovaTech` được tạo tự động khi có dữ liệu):
```bash
docker run -d --name nova-mongo -p 27017:27017 mongodb/mongodb-atlas-local:8.0
```
rồi đặt `MONGODB_URI=mongodb://localhost:27017/?directConnection=true` trong `.env`. Các lần sau khởi động lại bằng `docker start nova-mongo`.

## 8. Chạy backend và ngrok

### 8.1. Chạy backend

**Bằng IntelliJ:** mở thư mục `nova-tech-backend`, đợi Maven tải xong, chạy lớp `NovaApplication`. Thư mục làm việc phải là thư mục gốc project để đọc được `.env`.

**Bằng dòng lệnh:**
```bash
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

Log có dòng `Started NovaApplication` là backend đã chạy. Kiểm tra:

- API: http://localhost:3636/api/products phải trả dữ liệu JSON.
- Swagger UI: http://localhost:3636/api/swagger-ui.html

Để gọi API cần đăng nhập trên Swagger: mở `POST /auth/login`, bấm **Try it out** và **Execute**, sao chép `data.accessToken`, bấm **Authorize** ở đầu trang rồi dán token (không cần chữ `Bearer`).

Bộ test API tự động (Bruno) nằm ở repo [nova-tech-be-testAPI](https://github.com/lttboy25/nova-tech-be-testAPI).

### 8.2. Mở backend ra internet bằng ngrok (tùy chọn)

Chỉ cần khi frontend chạy trên **máy khác** hoặc cần địa chỉ công khai cho backend. Nếu frontend và backend cùng một máy thì bỏ qua mục này và dùng chế độ local ở mục 9.

**Bước 1. Cài ngrok.** Mở PowerShell:
```powershell
winget install ngrok -s msstore
```
(hoặc cài từ Microsoft Store, hoặc `scoop install ngrok`). **Đóng và mở lại terminal** rồi kiểm tra `ngrok version`. Lỗi `The term 'ngrok' is not recognized` nghĩa là chưa cài ngrok hoặc terminal chưa được mở lại sau khi cài.

**Bước 2. Gắn tài khoản.** Đăng ký tài khoản miễn phí tại https://ngrok.com, vào dashboard lấy **authtoken** rồi chạy (chỉ làm một lần trên mỗi máy):
```powershell
ngrok config add-authtoken "<AUTHTOKEN>"
```

**Bước 3. Tạo domain cố định (nên làm).** Trong dashboard ngrok, mục **Domains**, tạo một domain miễn phí dạng `ten-cua-ban.ngrok-free.dev`. Có domain cố định thì địa chỉ không đổi giữa các lần chạy, khỏi phải sửa cấu hình frontend.

**Bước 4. Chạy tunnel.** Bật backend trước (cổng 3636), rồi mở một terminal khác:
```powershell
ngrok http 3636 --url https://ten-cua-ban.ngrok-free.dev
```
Nếu không có domain cố định, chạy `ngrok http 3636`: ngrok cấp một địa chỉ ngẫu nhiên và **địa chỉ này đổi mỗi lần chạy**, phải chép địa chỉ mới vào `.env.ngrok` của frontend (mục 9).

**Bước 5. Kiểm tra.** Mở `https://ten-cua-ban.ngrok-free.dev/api/products`, thấy JSON là đã thông. Có thể thấy trang cảnh báo của ngrok ở lần truy cập đầu bằng trình duyệt, bấm tiếp tục để vào.

Lưu ý:
- Phải **để cửa sổ ngrok chạy** trong lúc dùng. Tắt ngrok là frontend không gọi được API.
- Thứ tự bật: Docker (MySQL, Redis) → backend → ngrok → frontend.
- Domain ngrok thuộc về tài khoản đã tạo ra nó. Mỗi thành viên dùng tài khoản và domain của mình rồi sửa lại `VITE_PROXY_TARGET` trong `.env.ngrok`.

## 9. Chạy frontend

```bash
cd ../nova-tech-fe
npm install
```

Frontend gọi API qua proxy của Vite: mọi request `/api` được chuyển tới backend. Địa chỉ backend lấy từ biến `VITE_PROXY_TARGET`, có hai chế độ:

| Chế độ | Lệnh | Backend được gọi | Khi nào dùng |
|---|---|---|---|
| **Local** (mặc định) | `npm run dev` | `http://localhost:3636` | Backend chạy trên chính máy bạn, hoặc ngrok đang không truy cập được |
| **ngrok** | `npm run dev:ngrok` | domain ngrok trong `.env.ngrok` | Backend được mở ra qua ngrok (mục 8.2) |

Mở http://localhost:5173 sau khi chạy. Dòng đầu trong terminal của Vite cho biết đang gọi đâu, ví dụ `[vite] mode=development  /api -> http://localhost:3636`.

### 9.1. Thiết lập một lần

1. Dùng file `vite.config.js` mới của repo frontend: file này đọc `VITE_PROXY_TARGET`, nếu không có thì mặc định gọi local. Chỉ bật cấu hình `agent` và header `ngrok-skip-browser-warning` khi địa chỉ là `https` hoặc ngrok.
2. Thêm script vào `scripts` trong `package.json`:
   ```json
   "dev:ngrok": "vite --mode ngrok"
   ```
3. Tạo file `.env.ngrok` ở thư mục gốc `nova-tech-fe`:
   ```env
   VITE_PROXY_TARGET=https://ten-cua-ban.ngrok-free.dev
   ```
   File này chỉ chứa địa chỉ domain, không có khóa bí mật.

Không muốn thêm script thì chạy thẳng `npx vite --mode ngrok`.

### 9.2. Khi không truy cập được ngrok thì quay về local

1. Bật backend trên máy theo mục 8.1 (cổng 3636).
2. Trong terminal đang chạy frontend, bấm `Ctrl+C` rồi chạy lại:
   ```bash
   npm run dev
   ```
3. Kiểm tra dòng `[vite] ... /api -> http://localhost:3636` và thử đăng nhập.

Không cần sửa code. Phải dừng và chạy lại vì Vite chỉ đọc địa chỉ proxy lúc khởi động. Muốn quay lại ngrok thì chạy `npm run dev:ngrok`.

**Checklist cuối cùng:**

- [ ] Docker Desktop đang "Engine running", `docker compose ps` thấy `mysql` `running` và `docker ps -a --filter "name=redis-nova"` thấy `redis-nova` ở trạng thái `Up`
- [ ] `data9.sql` đã nhập, `SHOW TABLES` có bảng và `products` có dữ liệu
- [ ] Backend báo `Started NovaApplication`
- [ ] http://localhost:5173 mở được, thấy sản phẩm và đăng nhập được

## 10. Tài khoản demo

Có sẵn trong dữ liệu mẫu, mật khẩu chung **`Test@123`**:

| Vai trò | Email | Ghi chú |
|---|---|---|
| Manager | `quanly.nova@gmail.com` | Toàn quyền khu quản trị `/admin` |
| Customer | `khoa.tran.nova@gmail.com` | Đã có đơn hàng đã giao và đánh giá |
| Customer | `bao.pham.nova@gmail.com`, `trang.nguyen.nova@gmail.com`, `long.vo.nova@gmail.com` | Các khách hàng mẫu khác |

Hệ thống chỉ nhận email Gmail. Mật khẩu cần có chữ thường, chữ hoa, chữ số và ký tự đặc biệt.

## 11. Biến môi trường

### Backend (`nova-tech-backend/.env`)

Hầu hết biến **không có giá trị mặc định**: thiếu trong `.env` là backend không khởi động được (báo `Could not resolve placeholder`). Chỉ `GEMINI_CHAT_MODEL`, `GROQ_CHAT_MODEL` và `FRONTEND_URL` có mặc định. Redis (`localhost:6336`), Hibernate `ddl-auto=update` và `app.ai.index-on-startup=true` được viết cứng trong `application.properties`, không đổi được qua `.env`.

| Biến | Mặc định | Ý nghĩa |
|---|---|---|
| `MYSQL_ROOT_PASSWORD` | bắt buộc (cho Docker Compose) | Mật khẩu root khi Docker tạo MySQL |
| `DB_URL` | bắt buộc | `jdbc:mysql://localhost:3308/nova`, cổng khớp với Docker Compose |
| `DB_USERNAME`, `DB_PASSWORD` | bắt buộc | Tài khoản MySQL, `DB_PASSWORD` trùng `MYSQL_ROOT_PASSWORD` |
| `MONGODB_URI` | bắt buộc | Chuỗi kết nối MongoDB (Atlas hoặc local) |
| `SIGNER_KEY` | bắt buộc | Khóa ký JWT, tối thiểu 64 ký tự |
| `CLOUD_NAME`, `CLOUD_API_KEY`, `CLOUD_API_SECRET` | bắt buộc | Cloudinary (tải ảnh) |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | bắt buộc | Gmail và **App Password** (gửi OTP, email đơn hàng) |
| `GROQ_API_KEY` | bắt buộc | Khóa Groq (mô hình AI chính) |
| `GEMINI_API_KEY` | bắt buộc | Khóa Gemini (dự phòng và tạo vector). Sau khi điền khóa AI, đăng nhập Manager và gọi `POST /ai/admin/reindex` để nạp vector |
| `GROQ_CHAT_MODEL` | `llama-3.3-70b-versatile` | Tên mô hình Groq |
| `GEMINI_CHAT_MODEL` | `gemini-3.1-flash-lite` | Tên mô hình Gemini |
| `FRONTEND_URL` | `http://localhost:5173` | Địa chỉ frontend dùng trong email |

### Frontend (`nova-tech-fe/.env.ngrok`)

| Biến | Mặc định | Ý nghĩa |
|---|---|---|
| `VITE_PROXY_TARGET` | `http://localhost:3636` (khi không đặt) | Địa chỉ backend cho proxy `/api`. Đặt trong `.env.ngrok` để chạy bằng `npm run dev:ngrok` (mục 9) |
| `VITE_API_BASE` | `/api` | Chỉ đặt khi gọi thẳng backend ở domain khác |

## 12. Lệnh Docker hằng ngày

Chạy trong thư mục `nova-tech-backend`.

| Việc cần làm | Lệnh |
|---|---|
| Bật MySQL | `docker compose up -d` |
| Bật Redis (sau khi khởi động lại máy) | `docker start redis-nova` |
| Tắt, **giữ nguyên dữ liệu** | `docker compose stop` (hoặc `docker compose down`) |
| Xem trạng thái | `docker compose ps` |
| Xem log MySQL | `docker compose logs -f mysql` |
| Xem các service có trong Compose | `docker compose config --services` |
| Vào MySQL gõ lệnh trực tiếp | `docker compose exec mysql mysql -uroot -proot nova` |
| Xem key trong Redis | `docker exec redis-nova redis-cli --scan` |
| Xóa sạch dữ liệu MySQL, làm lại từ đầu | `docker compose down -v` rồi `docker compose up -d` |
| Tạo lại Redis từ đầu | `docker rm -f redis-nova` rồi `docker run -d --name redis-nova -p 6336:6379 redis:7-alpine` |

Dữ liệu MySQL nằm trong volume `mysql_data`, vẫn còn sau `stop` và `down`. Chỉ `down -v` mới xóa. MySQL có `restart: unless-stopped` nên tự bật lại khi Docker Desktop khởi động. Redis tạo bằng `docker run` không có chính sách này, nên sau khi khởi động lại máy phải chạy `docker start redis-nova`.

**Sao lưu MySQL** (dùng `cp` thay vì dấu `>` của PowerShell vì `>` ghi file UTF-16 làm hỏng tiếng Việt):
```bash
docker compose exec mysql sh -c 'mysqldump -uroot -p$MYSQL_ROOT_PASSWORD --single-transaction --routines --result-file=/tmp/backup.sql nova'
docker compose cp mysql:/tmp/backup.sql ./backup.sql
```
Không commit `backup.sql` và các file dump chứa dữ liệu thật lên Git.

## 13. Lỗi thường gặp

| Hiện tượng | Cách xử lý |
|---|---|
| `no such service: backend` | Compose chỉ có một service là `mysql`. Backend chạy bằng IntelliJ hoặc `mvnw` (mục 8). Xem tên service bằng `docker compose config --services` |
| `GetFileAttributesEx ... data9.sql: The system cannot find the file specified` | Sai đường dẫn file. Dùng `src/main/java/nhom11/nova/sql/data9.sql` và đứng ở thư mục gốc `nova-tech-backend` (mục 6) |
| `ngrok : The term 'ngrok' is not recognized` | Chưa cài ngrok, hoặc chưa mở lại terminal sau khi cài. Xem mục 8.2 |
| Web gọi API báo lỗi 502, 504, hoặc trang cảnh báo của ngrok / `ERR_NGROK_...` | Tunnel ngrok đã tắt, sai domain trong `.env.ngrok`, hoặc backend chưa chạy ở cổng 3636. Nếu không truy cập được ngrok, chạy `npm run dev` để dùng backend local (mục 9.2) |
| Đã đổi `.env.ngrok` nhưng web vẫn gọi chỗ cũ | Phải dừng (`Ctrl+C`) và chạy lại `npm run dev` hoặc `npm run dev:ngrok`, Vite chỉ đọc cấu hình lúc khởi động |
| `failed to connect to the docker API` | Docker Desktop chưa bật, mở lên và đợi **Engine running** |
| `WSL needs updating` hoặc `Virtualization is disabled` | Chạy `wsl --install` và `wsl --update` bằng PowerShell quyền quản trị rồi khởi động lại; bật Virtualization trong BIOS |
| `variable is not set` | `.env` không cùng thư mục với `docker-compose.yml`, hoặc thiếu `MYSQL_ROOT_PASSWORD` |
| `port is already allocated` | Cổng 3308 hoặc 6336 đang bị chương trình khác dùng. Tắt chương trình đó. Với MySQL có thể đổi số **bên trái** dấu `:` trong `docker-compose.yml` và sửa `DB_URL` cho khớp. Với Redis thì cổng 6336 được viết cứng trong `application.properties` nên phải giải phóng cổng 6336 |
| Backend báo `Communications link failure` hoặc `Connection refused` | MySQL chưa sẵn sàng, hoặc `DB_URL` còn cổng 3307. Kiểm tra `docker compose ps` và cổng trong `.env` |
| `Access denied for user 'root'` | `DB_PASSWORD` khác `MYSQL_ROOT_PASSWORD`. Muốn đổi mật khẩu phải `docker compose down -v` rồi chạy lại |
| `Public Key Retrieval is not allowed` | Thiếu `allowPublicKeyRetrieval=true` trong `DB_URL` |
| Backend báo `Unable to connect to Redis` / `localhost:6336 Connection refused` | Redis chưa chạy. Kiểm tra `docker ps -a --filter "name=redis-nova"` (`Up` là tốt, `Exited` hoặc không có dòng nào là lỗi), chạy `docker start redis-nova` hoặc tạo lại bằng lệnh ở mục 5. Mọi request có token đều kiểm tra Redis nên Redis chết thì hầu hết API trả 500 |
| `The container name "/redis-nova" is already in use` | Container đã được tạo rồi, chạy `docker start redis-nova`. Muốn tạo lại: `docker rm -f redis-nova` rồi chạy lại lệnh `docker run` ở mục 5 |
| Nhập `data9.sql` xong nhưng web không có dữ liệu | Kiểm tra bằng mục 6.4. Có thể đã nhập vào sai database, phải là `nova` |
| Tiếng Việt bị lỗi font | Thiếu `--default-character-set=utf8mb4` khi nhập, hoặc file dump bị ghi UTF-16 do dùng `>` trong PowerShell. Tạo lại file dump bằng cách ở mục 12 |
| Đăng nhập trả 400 hoặc báo email không hợp lệ | Hệ thống chỉ nhận email Gmail |
| Vào `/admin` bị chuyển về trang chủ | Đang đăng nhập bằng tài khoản Customer |
| AI không gợi ý được sản phẩm | Chưa có `GROQ_API_KEY` hoặc `GEMINI_API_KEY`, hoặc chưa chạy MongoDB (mục 7). Điền khóa, khởi động lại, gọi `POST /ai/admin/reindex` bằng Manager |
| Tải ảnh báo lỗi / không nhận email OTP | Chưa cấu hình Cloudinary / Gmail App Password (mục 11) |
| `npm install` lỗi trên máy khác hệ điều hành | Xóa `node_modules` và `package-lock.json` rồi chạy lại |

## 14. Thành viên

| MSSV | Họ tên | Phụ trách |
|---|---|---|
| 23656771 | Lê Thanh Tùng (nhóm trưởng) | Tài khoản, xác thực, nhật ký hệ thống, danh mục, AI tư vấn |
| 23650471 | Nguyễn Đức Thuận | Thương hiệu, sản phẩm, ảnh sản phẩm |
| 23658881 | Trầm Hồng Viên Thiệu | Thanh toán, giao hàng, thống kê |
| 23711521 | Nguyễn Trần Phi Hoàng | Giỏ hàng, đơn hàng, hóa đơn |