# Nova Tech Backend — tài liệu API cho Frontend

> Tài liệu này được lập từ source hiện có trong `D:\HKI_2026_2027\WWW\DuAnNhom\nova-tech-backend` (controller, service/impl, repository, entity, DTO, mapper, security/config, exception, enum, `pom.xml`, `application.properties`, `ai` và `tracking`). Không suy đoán thêm nghiệp vụ. Các giá trị ví dụ chỉ là placeholder.

## I. PROJECT OVERVIEW

- Ứng dụng Spring Boot `3.5.16`, Java 17, artifact `nova`.
- Có **14 controller và 78 endpoint**:
  - Authentication 7; User 7; Product 7; Product image 4; Brand 7; Category 8.
  - Cart 4; Order 8; Payment 6; Shipping 7; Statistics 6; Audit log 3.
  - AI 2; Tracking 2.
- JPA/MySQL là dữ liệu nghiệp vụ; MongoDB là chat memory, vector store và tracking event; Cloudinary lưu ảnh sản phẩm.
- Một số interface/DTO cũ (ví dụ `OrderBuyNowRequestDTO`, `ReceiptResponseDTO`) chưa được controller gọi; chúng không tạo endpoint.
- Không có file OpenAPI/Swagger trong source được đọc. Response/validation dưới đây là serialization và logic thực tế của code, không phải hợp đồng được kiểm thử bằng server.

### Công nghệ và kiến trúc

Backend là ứng dụng Spring Boot dạng layered architecture: `Controller` nhận HTTP request, `Service/impl` xử lý nghiệp vụ, `Repository` truy cập MySQL/MongoDB, rồi mapper/DTO tạo response. JWT Resource Server bảo vệ request; Cloudinary lưu ảnh; Spring AI/Groq/Gemini phục vụ tư vấn sản phẩm.

### Project structure

| Folder/package | Chức năng | Thành phần quan trọng |
|---|---|---|
| `controller`, `ai/controller`, `tracking/controller` | REST endpoint | 14 controller, 78 mapping |
| `service`, `service/impl`, `ai/service`, `tracking/service` | Nghiệp vụ và tích hợp | `AuthenticationServiceImpl`, `ProductServiceImpl`, `OrderServiceImpl`, `PaymentServiceImpl` |
| `repository`, `repository/specification` | Truy vấn dữ liệu | JPA repositories, filter order/audit |
| `entity`, `tracking/entity` | Entity MySQL và document MongoDB | `User`, `Product`, `Order`, `Payment`, `Shipping`, `UserEvent` |
| `dto`, `ai/dto`, `tracking/dto` | Request/response contract | DTO auth, product, order, payment, statistics |
| `mapper` | Map entity sang DTO | Cart và Order mappers |
| `config`, `ai/config` | Security, JWT, Cloudinary, AI | `SecurityConfig`, `JwtDecoderConfig`, `AiConfig` |
| `exception` | Error code và exception handler | `GlobalExceptionHandler`, JWT handlers |
| `enums` | Giá trị trạng thái/nghiệp vụ | `OrderStatus`, `PaymentStatus`, `UserRole` |
| `aspect`, `util` | Audit và tiện ích | `AuditLogAspect`, `SecurityUtils`, `FileStorageUtil` |

## II. SYSTEM WORKFLOW

### Roles và quyền hạn thực tế

| Role | Quyền hạn | Chức năng |
|---|---|---|
| `GUEST` | Có trong enum; không có flow đăng ký/login riêng | Chưa xác định từ source |
| `CUSTOMER` | Cart, order của chính mình, payment/shipping của chính mình; AI/catalog public | Mua hàng, thanh toán, theo dõi đơn |
| `MANAGER` | User, category, order admin, payment confirm/list, shipping admin, statistics, AI reindex | Quản trị catalog, đơn hàng và báo cáo |
| JWT bất kỳ | Brand và audit log theo filter hiện tại | Đây là behavior source; controller chưa giới hạn `MANAGER` |

### Luồng tổng quát

```mermaid
sequenceDiagram
  participant FE as Frontend
  participant API as Spring Boot API
  participant DB as MySQL/MongoDB
  FE->>API: HTTP request + Authorization (nếu private)
  API->>API: JWT filter, validation, Controller
  API->>DB: Service -> Repository
  DB-->>API: Entity/document
  API-->>FE: Response envelope hoặc HTTP 204/error
```

### API overview — toàn bộ endpoint đã triển khai

Base path local là `/api`; endpoint dưới đây ghi theo path sau context path.

| # | Module | Method | Endpoint | Chức năng | Auth/role |
|---:|---|---|---|---|---|
| 1 | Authentication | POST | `/auth/register` | Đăng ký customer | Public |
| 2 | Authentication | POST | `/auth/register-manager` | Đăng ký manager | Public (rủi ro) |
| 3 | Authentication | POST | `/auth/login` | Đăng nhập | Public |
| 4 | Authentication | POST | `/auth/refresh` | Cấp access token mới | Public |
| 5 | Authentication | POST | `/auth/logout` | Revoke refresh token | Public |
| 6 | Authentication | POST | `/auth/forgot-password` | Gửi OTP reset password | Public |
| 7 | Authentication | POST | `/auth/verify-otp` | Xác minh OTP | Public |
| 8 | User | GET | `/users/my` | Lấy profile hiện tại | JWT |
| 9 | User | PUT | `/users/update` | Cập nhật profile | JWT |
| 10 | User | PUT | `/users/change-password` | Đổi mật khẩu | JWT |
| 11 | User | PUT | `/users/inactive-user` | Vô hiệu hóa user | MANAGER |
| 12 | User | PUT | `/users/active-user` | Kích hoạt user | MANAGER |
| 13 | User | GET | `/users/{id}` | Lấy user theo UUID | MANAGER |
| 14 | User | GET | `/users` | Danh sách user phân trang | MANAGER |
| 15 | Product | POST | `/products` | Tạo product | Public theo config |
| 16 | Product | PUT | `/products/{id}` | Cập nhật product | Public theo config |
| 17 | Product | DELETE | `/products/{productId}` | Xóa mềm product | Public theo config |
| 18 | Product | PATCH | `/products/{productId}/restore` | Khôi phục product | Public theo config |
| 19 | Product | PATCH | `/products/{productId}/stock` | Điều chỉnh tồn kho | Public theo config |
| 20 | Product | GET | `/products/{productId}` | Chi tiết product | Public |
| 21 | Product | GET | `/products` | Tìm kiếm/lọc product | Public |
| 22 | Product image | POST | `/products/{productId}/images` | Upload ảnh | Public theo config |
| 23 | Product image | DELETE | `/products/{productId}/images/{imageId}` | Xóa ảnh | Public theo config |
| 24 | Product image | PATCH | `/products/{productId}/images/{imageId}/primary` | Chọn ảnh chính | Public theo config |
| 25 | Product image | GET | `/products/{productId}/images` | Danh sách ảnh | Public |
| 26 | Brand | POST | `/brands` | Tạo brand + logo | JWT |
| 27 | Brand | PUT | `/brands/{id}` | Cập nhật brand | JWT |
| 28 | Brand | PATCH | `/brands/{id}/activate` | Kích hoạt brand | JWT |
| 29 | Brand | PATCH | `/brands/{id}/deactivate` | Vô hiệu hóa brand | JWT |
| 30 | Brand | GET | `/brands` | Danh sách brand | JWT |
| 31 | Brand | DELETE | `/brands/{id}` | Xóa brand | JWT |
| 32 | Brand | GET | `/brands/{id}/products` | Product của brand | JWT |
| 33 | Category | POST | `/categories` | Tạo category | MANAGER |
| 34 | Category | PUT | `/categories/info` | Sửa thông tin category | MANAGER |
| 35 | Category | PUT | `/categories/active` | Kích hoạt category | MANAGER |
| 36 | Category | PUT | `/categories/inactive` | Vô hiệu hóa category | MANAGER |
| 37 | Category | DELETE | `/categories/{id}` | Xóa category | MANAGER |
| 38 | Category | GET | `/categories` | Danh sách category | Public |
| 39 | Category | GET | `/categories/{id}` | Chi tiết category | Public |
| 40 | Category | GET | `/categories/{id}/products` | Product trong category | Public |
| 41 | Cart | GET | `/cart` | Lấy cart hiện tại | JWT |
| 42 | Cart | PUT | `/cart/product/{productId}` | Thêm/tăng product | JWT |
| 43 | Cart | DELETE | `/cart/product/{productId}` | Xóa product khỏi cart | JWT |
| 44 | Cart | PATCH | `/cart` | Cộng delta quantity | JWT |
| 45 | Order | POST | `/order/from-cart` | Tạo order từ cart | JWT |
| 46 | Order | PATCH | `/order/{orderId}/cancel` | Hủy order | JWT |
| 47 | Order | GET | `/order/{orderId}` | Chi tiết order | JWT |
| 48 | Order | GET | `/order` | Lịch sử order phân trang | JWT |
| 49 | Order | GET | `/order/admin` | Danh sách order admin | MANAGER |
| 50 | Order | PATCH | `/order/admin/{orderId}` | Cập nhật status order | MANAGER |
| 51 | Order | GET | `/order/history` | Order DELIVERED của user | JWT |
| 52 | Order | PATCH | `/order/admin/status` | Batch update status | MANAGER |
| 53 | Payment | POST | `/payments` | Tạo payment | CUSTOMER/MANAGER |
| 54 | Payment | POST | `/payments/{paymentId}/process` | Process payment | CUSTOMER/MANAGER |
| 55 | Payment | POST | `/payments/{paymentId}/confirm` | Manager confirm CASH | MANAGER |
| 56 | Payment | GET | `/payments/order/{orderId}` | Payment theo order | CUSTOMER/MANAGER |
| 57 | Payment | GET | `/payments/{paymentId}/receipt` | Lấy receipt | CUSTOMER/MANAGER |
| 58 | Payment | GET | `/payments` | Danh sách payment | MANAGER |
| 59 | Shipping | POST | `/shippings` | Tạo shipping | CUSTOMER/MANAGER |
| 60 | Shipping | POST | `/shippings/fee` | Tính phí ship | CUSTOMER/MANAGER |
| 61 | Shipping | PATCH | `/shippings/{shippingId}/status` | Cập nhật shipping status | MANAGER |
| 62 | Shipping | GET | `/shippings/{shippingId}/track` | Theo dõi shipping | CUSTOMER/MANAGER |
| 63 | Shipping | GET | `/shippings` | Danh sách shipping | MANAGER |
| 64 | Shipping | PATCH | `/shippings/{shippingId}/actual-delivery` | Ghi ngày giao thực tế | MANAGER |
| 65 | Shipping | GET | `/shippings/order/{orderId}` | Shipping theo order | CUSTOMER/MANAGER |
| 66 | Statistics | GET | `/statistics/revenue` | Thống kê doanh thu | MANAGER |
| 67 | Statistics | GET | `/statistics/orders` | Thống kê order status | MANAGER |
| 68 | Statistics | GET | `/statistics/inventory` | Thống kê tồn kho | MANAGER |
| 69 | Statistics | GET | `/statistics/best-sellers` | Sản phẩm bán chạy | MANAGER |
| 70 | Statistics | GET | `/statistics/category-revenue` | Doanh thu category | MANAGER |
| 71 | Statistics | GET | `/statistics/brand-revenue` | Doanh thu brand | MANAGER |
| 72 | Audit log | GET | `/audit-logs` | Tìm audit log | JWT |
| 73 | Audit log | GET | `/audit-logs/{logId}` | Chi tiết audit log | JWT |
| 74 | Audit log | GET | `/audit-logs/ip/{ip}` | Audit log theo IP | JWT |
| 75 | AI | POST | `/ai/consult` | Tư vấn sản phẩm | Public |
| 76 | AI | POST | `/ai/admin/reindex` | Reindex product | MANAGER |
| 77 | Tracking | POST | `/tracking/events` | Ghi event tracking | JWT theo filter |
| 78 | Tracking | GET | `/tracking/top-products` | Top product theo event | JWT theo filter |

### IV. API CONFIGURATION

### Base URL

`application.properties` đặt `server.port=3636` và `server.servlet.context-path=/api`, vì vậy khi chạy local:

```text
http://localhost:3636/api
```

### JWT

- Gửi header `Authorization: Bearer <accessToken>` cho endpoint cần đăng nhập.
- `/auth/login` cấp access token hạn 30 phút; refresh token hạn 30 ngày và được lưu/revoke trong bảng `refresh_token`.
- JWT dùng HS512, issuer `nova-tech`, claim:
  - access: `sub=email`, `userId=UUID`, `role=GUEST|CUSTOMER|MANAGER`, `iss`, `iat`, `exp`, `jti`;
  - refresh: `sub=UUID`, `email`, `role`, `iat`, `exp`, `jti`.
- Converter đọc claim `role` và thêm tiền tố `ROLE_`; do đó `hasRole('MANAGER')` thực tế yêu cầu role `MANAGER`.
- `GUEST` có trong enum nhưng không có luồng đăng ký/login riêng trong controller.

### Route public trong `SecurityConfig`

Được permit trực tiếp: `/auth/login`, `/auth/logout`, `/auth/refresh`, `/auth/register`, `/auth/register-manager`, `/auth/forgot-password`, `/auth/verify-otp`, `/categories`, `/categories/{id}`, `/categories/{id}/products`, `/products`, `/products/**`, `/ai/consult`.

Các request còn lại mặc định phải authenticated. `@PreAuthorize` vẫn được áp dụng sau đó. CORS hiện chỉ cho `http://localhost:5173`, methods `GET, POST, PUT, DELETE, PATCH`, credentials bật.

> Lưu ý: `@PreAuthorize` không có trên các thao tác ghi của Brand, Product, ProductImage và AuditLog; theo source, Product và ảnh nằm trong `/products/**` nên đang public, còn Brand/AuditLog chỉ cần bất kỳ JWT hợp lệ.

### VII. COMMON RESPONSE FORMAT

### Success envelope

Các controller trả `Response.success(...)` có dạng thực tế:

```json
{
  "success": true,
  "status": 200,
  "message": "Lấy chi tiết sản phẩm thành công",
  "data": {},
  "errors": null,
  "timestamp": "2026-11-05T09:00:00Z"
}
```

`timestamp` là `Instant`. Riêng `DELETE/PATCH /order/{orderId}/cancel` trả HTTP **204**, không có envelope.

### Error envelope

`GlobalExceptionHandler`, `JwtAuthenticationEntryPoint` và `JwtAccessDeniedHandler` đặt HTTP status theo lỗi. Trường `status` trong JSON là **mã ErrorCode**, không phải HTTP status; body lỗi thường có `success=false` mặc định, `data=null`, `errors=null` và có thể không có timestamp do dùng Lombok builder:

```json
{
  "success": false,
  "status": 1501,
  "message": "Product not found",
  "data": null,
  "errors": null
}
```

JSON sai, UUID/enum sai, `@Valid` không đạt hoặc multipart brand parse lỗi thường là HTTP 400 / mã `1900 INVALID_KEY`. HTTP 401 dùng `1001 UNAUTHENTICATED` hoặc `1003 INVALID_TOKEN`; HTTP 403 dùng `1002 UNAUTHORIZED`.

### Phân trang và kiểu dữ liệu

- `page` bắt đầu từ 0.
- `Page<T>` của Spring được trả nguyên trong `data` (serialization có các trường Spring Data như `content`, `number`, `size`, `totalElements`, `totalPages`, `first`, `last`, ...).
- Brand dùng `PageResponse<T>` riêng: `content`, `page`, `size`, `totalElements`, `totalPages`, `first`, `last`.
- UUID dùng chuỗi; `BigDecimal` là số JSON; `LocalDate` là `yyyy-MM-dd`; `LocalDateTime` nhận/ trả ISO-8601.

### DTO/enum dùng chung

Các enum hợp lệ đúng theo source:

| Enum | Giá trị |
|---|---|
| `UserRole` | `GUEST`, `CUSTOMER`, `MANAGER` |
| `UserStatus` | `PENDING`, `ACTIVE`, `INACTIVE` |
| `ProductStatus` | `ACTIVE`, `INACTIVE`, `OUT_OF_STOCK` |
| `BrandStatus` | `ACTIVE`, `INACTIVE`, `PENDING` |
| `CategoryStatus` | `ACTIVE`, `INACTIVE` |
| `OrderStatus` | `PENDING`, `CONFIRMED`, `SHIPPING`, `DELIVERED`, `CANCELLED` |
| `PaymentMethod` | `CASH`, `CREDIT_CARD` |
| `PaymentStatus` | `UNPAID`, `PAYMENT_SUCCESS` |
| `ShippingStatus` | `PENDING`, `SHIPPING`, `DELIVERED`, `CANCELLED` |
| `RevenuePeriod` | `DAY`, `MONTH`, `YEAR` |
| `StockAjustmentType` | `IMPORT`, `SALE` |
| `AuditAction` | `CREATE`, `UPDATE`, `DELETE`, `LOGIN`, `LOGOUT` |

Response DTO chính: `ProductSummaryResponse` gồm `productId,name,price,stock,outOfStockNow,status,brandName,categoryName,primaryImageUrl,createdAt`; `ProductDetailResponse` gồm thêm `description,brand{brandId,name},category{categoryId,name},images[]`; `ProductResponse` gồm brand/category id và tên; `UserProfileResponse` gồm `email,username,phone,fullName,address,role,status,createAt`; `CartResponseDTO` gồm `cartId,items[],total`; `OrderResponseDTO` gồm `orderId,orderDate,totalAmount,status,paymentId,paymentMethod,userId,phone,shippingId,recipientName,orderDetails[]`; `OrderSummaryResponseDTO` gồm `orderId,orderDate,totalAmount,status`.

### VI. API DETAIL — Authentication (`/auth`)

Các request auth **không gắn `@Valid`**, nên field bắt buộc chỉ được kiểm tra gián tiếp trong service/provider. Ví dụ đều là JSON.

| Method/path | Auth | Request, validation, ví dụ | Response thực tế | Lỗi từ source |
|---|---|---|---|---|
| `POST /auth/register` | Public | `RegisterRequest`: `fullname,email,phone,address,password`; không có annotation validation. Ví dụ `{"fullname":"Nguyen Van A","email":"a@example.com","phone":"0900000000","address":"Ha Noi","password":"..."}` | `Response<UserRespones>`; data chỉ có `email` và **password là chuỗi đã hash BCrypt**. | `1101 USER_EXISTED` (409); lỗi DB 409; lỗi khác 9999. Email chào mừng gửi async và không làm request fail. |
| `POST /auth/register-manager` | Public | Cùng body/field như register. | `Response<UserRespones>`. | Cùng register. Đây là đăng ký manager public theo cấu hình hiện tại. |
| `POST /auth/login` | Public | `{"email":"a@example.com","password":"..."}` (`LoginRequest`). | `Response<LoginResponse>` với `accessToken,refreshToken`. | `1005 INVALID_CREDENTIALS` (401), `1104 USER_INACTIVE` (403), lỗi parse/token 9999. |
| `POST /auth/refresh` | Public | `{"refreshToken":"<refresh-token>"}`. | `Response<LoginResponse>`; access token mới, refresh token cũ. | `1003 INVALID_TOKEN` (401), `1102 USER_NOT_EXISTED`, `1104 USER_INACTIVE`; token malformed có thể 9999. |
| `POST /auth/logout` | Public | `{"refreshToken":"<refresh-token>"}`. | `Response<Void>` data `null`. | Token không tìm thấy bị `RuntimeException` nên thường 9999; token parse lỗi cũng vậy. |
| `POST /auth/forgot-password` | Public | `{"email":"a@example.com"}`. | `Response<Void>` với message “Nếu email tồn tại, mã OTP đã được gửi”; email không tồn tại vẫn trả thành công. | Không lộ email tồn tại; mail lỗi chỉ log async. |
| `POST /auth/verify-otp` | Public | `{"email":"a@example.com","otp":"123456"}`. OTP sống 5 phút, sai tối đa 5 lần. | `Response<Void>`; mật khẩu mới được gửi email. | `1201 OTP_INVALID` (400), `1202 OTP_INCORRECT` (400); email gửi lỗi chỉ log. |

### VI. API DETAIL — User (`/users`)

| Method/path | Auth/role | Request/query, validation, ví dụ | Response | Lỗi |
|---|---|---|---|---|
| `GET /users/my` | Authenticated | Không body. | `Response<UserProfileResponse>`. | `1102 USER_NOT_EXISTED`; lỗi JWT thiếu subject 9999. |
| `PUT /users/update` | Authenticated | `UpdateProfileRequest`: `fullName,username,address,phone`; không validation. Ví dụ `{"fullName":"A","username":"a","address":"HCM","phone":"0900"}`. | `Response<UserProfileResponse>`. | `1102 USER_NOT_EXISTED`, lỗi khác 9999. |
| `PUT /users/change-password` | Authenticated | `{"oldPassword":"...","newPassword":"..."}`; không validation. | `Response<Void>` data `null`. | `1103 INVALID_PASSWORD` (400), `1102 USER_NOT_EXISTED`. |
| `PUT /users/inactive-user` | `MANAGER` | Body là một UUID JSON, ví dụ `"00000000-0000-0000-0000-000000000001"`. | `Response<UserProfileResponse>`. | `1102 USER_NOT_EXISTED`, 403 `1002`. |
| `PUT /users/active-user` | `MANAGER` | Body UUID JSON. | `Response<UserProfileResponse>`. | `1102 USER_NOT_EXISTED`, 403 `1002`. |
| `GET /users/{id}` | `MANAGER` | Path UUID. | `Response<UserProfileResponse>`. | UUID sai `1900`; `1102`; 403. |
| `GET /users?keyword=&role=&page=0&size=10` | `MANAGER` | `keyword` mặc định `""`; `role` tùy chọn `UserRole`; page/size mặc định 0/10. Không kiểm tra page/size trong service trước `PageRequest`. | `Response<Page<UserProfileResponse>>`. | UUID/enum `1900`; page/size không hợp lệ có thể 9999; 403. |

### VI. API DETAIL — Product (`/products`)

Product và ProductImage không có method security; `/products/**` được permit trong security config. Frontend không nên coi việc public này là phân quyền nghiệp vụ.

### Request và validation

- `ProductRequest`: `name` bắt buộc, tối đa 255; `description` tối đa 2000; `price` bắt buộc và >0; `stock` bắt buộc và >=0; `brandId`, `categoryId` bắt buộc UUID.
- `ProductUpdateRequest`: `name,description,price,stock` với cùng giới hạn; không đổi brand/category.
- `StockAdjustmentRequest`: `type` bắt buộc (`IMPORT|SALE`), `quantity` bắt buộc và >=1.

| Method/path | Auth | Request/query, ví dụ | Response | Lỗi |
|---|---|---|---|---|
| `POST /products` | Public theo config | JSON `{"name":"Laptop X","description":"...","price":15000000,"stock":10,"brandId":"<uuid>","categoryId":"<uuid>"}`; `@Valid`. | `Response<ProductResponse>`. status tạo `ACTIVE`. | `1900` validation; `1401 BRAND_NOT_FOUND`, `1301 CATEGORY_NOT_FOUND`, `1404 BRAND_STATUS_CONFLICT`, `1502 PRODUCT_ALREADY_EXISTS`, DB 409. |
| `PUT /products/{id}` | Public theo config | Path UUID; JSON `{"name":"Laptop X2","description":"...","price":16000000,"stock":8}`; `@Valid`. | `Response<ProductResponse>`. | `1900`, `1501 PRODUCT_NOT_FOUND`, `1502`; UUID sai `1900`. |
| `DELETE /products/{productId}` | Public theo config | Path UUID, không body. Xóa mềm: status thành `INACTIVE`. | `Response<Void>` data `null`. | `1501`; lỗi khác 9999. |
| `PATCH /products/{productId}/restore` | Public theo config | Path UUID. Chỉ đổi `INACTIVE` thành `ACTIVE`; gọi lại khi ACTIVE là no-op. | `Response<Void>`. | `1501`; lỗi khác 9999. |
| `PATCH /products/{productId}/stock` | Public theo config | JSON `{"type":"IMPORT","quantity":5}` hoặc `{"type":"SALE","quantity":1}`; `@Valid`. | `Response<Void>`. | `1900`, `1501`, `1503 PRODUCT_DELETED`, `1504 INSUFFICIENT_STOCK`. |
| `GET /products/{productId}` | Public | Path UUID. | `Response<ProductDetailResponse>`; ảnh gồm `imageId,imageUrl,publicId,isPrimary`. | `1900`, `1501`. |
| `GET /products?keyword=&categoryId=&brandId=&minPrice=&maxPrice=&status=&outOfStock=&page=0&size=10&sortBy=createdAt&sortDir=desc&includeDeleted=false` | Public | Tất cả query tùy chọn; sortBy chỉ `price|name|createdAt`; size tối đa bị giới hạn 100; `minPrice<=maxPrice`; `outOfStock=true` lọc stock=0, false stock>0. | `Response<Page<ProductSummaryResponse>>`. Product INACTIVE bị loại mặc định; `status=INACTIVE` tự cho phép include. | `1505 INVALID_PRICE_RANGE`, `1901 INVALID_SORT_FIELD`, `1902 INVALID_PAGE_SIZE`, UUID/enum `1900`. |

### VI. API DETAIL — Brand, Category và Product image

### Brand (`/brands`)

Brand yêu cầu authenticated ở filter chain nhưng controller không giới hạn MANAGER. `BrandRequest` là JSON string nằm trong multipart part `brand` (`brandName` bắt buộc/max 255; `description` max 2000), `logo` là part file tùy chọn.

| Method/path | Auth | Request/query, ví dụ | Response | Lỗi |
|---|---|---|---|---|
| `POST /brands` | Bất kỳ JWT | `Content-Type: multipart/form-data`; `brand="{\"brandName\":\"Acme\",\"description\":\"...\"}"`, `logo=<file>`. | `Response<BrandResponse>` (`brandId,brandName,description,logo,brandStatus,createdAt,updatedAt`). | JSON/validation `1900`; `1402 BRAND_ALREADY_EXISTS`; logo lưu lỗi `1510 IMAGE_UPLOAD_FAILED`; DB 409. |
| `PUT /brands/{id}` | Bất kỳ JWT | Multipart như POST; logo tùy chọn; path UUID. | `Response<BrandResponse>`. | `1900`, `1401`, `1402`, `1510`, DB 409. |
| `PATCH /brands/{id}/activate` | Bất kỳ JWT | Path UUID, không body. | `Response<BrandResponse>`. | `1401`, `1404 BRAND_STATUS_CONFLICT`. |
| `PATCH /brands/{id}/deactivate` | Bất kỳ JWT | Path UUID. | `Response<BrandResponse>`. | `1401`, `1404`. |
| `GET /brands?keyword=&status=&page=0&size=10&sortBy=createdAt&direction=desc` | Bất kỳ JWT | `status` là BrandStatus; sortBy chỉ `brandName|createdAt|updatedAt`; size bị giới hạn 100. | `Response<PageResponse<BrandResponse>>`. | `1901`, `1902`, enum `1900`. |
| `DELETE /brands/{id}` | Bất kỳ JWT | Path UUID. Chỉ xóa được khi không còn product. | `Response<Void>`. | `1401`, `1403 BRAND_IN_USE`, DB constraint 409. |
| `GET /brands/{id}/products` | Bất kỳ JWT | Path UUID. | `Response<List<ProductResponse>>`, sắp theo name tăng dần. | `1401 BRAND_NOT_FOUND`. |

### Category (`/categories`)

Tạo/sửa/trạng thái/xóa yêu cầu `MANAGER`; đọc danh sách/chi tiết/sản phẩm không có `@PreAuthorize` (quyền public phụ thuộc matcher như phần II). DTO không có annotation validation.

| Method/path | Auth/role | Request/query, ví dụ | Response | Lỗi |
|---|---|---|---|---|
| `POST /categories` | `MANAGER` | JSON `{"categoryName":"Laptop","description":"...","status":"ACTIVE"}`. | `Response<CategoryResponse>` (`categoryId,categoryName,description,status,productCount,createAt,updateAt`). | `1302 CATEGORY_ALREADY_EXISTS`, 403, lỗi null/DB có thể 9999. |
| `PUT /categories/info` | `MANAGER` | JSON `{"cateId":"<uuid>","categoryName":"Laptop mới","description":"..."}`. | `Response<CategoryResponse>`. | `1301`, 403. |
| `PUT /categories/active` | `MANAGER` | Body UUID JSON. | `Response<CategoryResponse>`, status ACTIVE. | `1301`, 403. |
| `PUT /categories/inactive` | `MANAGER` | Body UUID JSON. | `Response<CategoryResponse>`, status INACTIVE. | `1301`, 403. |
| `DELETE /categories/{id}` | `MANAGER` | Path UUID; chỉ xóa khi không có product. | `Response<Void>`. | `1301`, `1303 CATEGORY_IN_USE`, 403. |
| `GET /categories?search=&page=0&size=10` | Theo filter config (controller không role) | Query tùy chọn; sort cố định categoryName tăng dần. | `Response<Page<CategoryResponse>>`. | UUID/enum không liên quan; page/size sai có thể 9999. |
| `GET /categories/{id}` | Theo filter config | Path UUID. | `Response<CategoryResponse>`. | `1301`. |
| `GET /categories/{id}/products` | Theo filter config | Path UUID. Chỉ trả product ACTIVE. | `Response<List<ProductInCategoryResponse>>`; source map chỉ chắc chắn name/description/price/stock/status, các field brand/category/image có thể null do không map. | `1301`. |

### Product image (`/products/{productId}/images`)

| Method/path | Auth | Request, validation | Response | Lỗi |
|---|---|---|---|---|
| `POST /products/{productId}/images?isPrimary=false` | Public theo `/products/**` | Multipart part bắt buộc `file`; MIME chỉ `image/jpeg|image/png|image/webp`, tối đa 5 MiB; `isPrimary` mặc định false. Ảnh đầu tiên tự primary, tối đa 5 ảnh/product. | `Response<ProductImageResponse>` (`imageId,imageUrl,publicId,isPrimary`). | `1501`, `1503`, `1508 INVALID_IMAGE_FILE`, `1509 IMAGE_TOO_LARGE`, `1507 MAX_IMAGE_COUNT_EXCEEDED`, `1510`. |
| `DELETE /products/{productId}/images/{imageId}` | Public theo config | Path UUIDs. | `Response<Void>`; nếu xóa primary, ảnh đầu tiên còn lại được chọn primary. | `1501`, `1506 IMAGE_NOT_FOUND`; lỗi Cloudinary destroy chỉ log. |
| `PATCH /products/{productId}/images/{imageId}/primary` | Public theo config | Path UUIDs. | `Response<Void>`; idempotent nếu đã primary. | `1501`, `1506`. |
| `GET /products/{productId}/images` | Public | Path UUID. | `Response<List<ProductImageResponse>>`, primary trước. | `1501`. |

### VI. API DETAIL — Cart và Order

### Cart (`/cart`)

Tất cả route yêu cầu authenticated; email lấy từ `Principal`. DTO response: item gồm `cartItemId,productId,name,imageUrl,quantity,unitPrice,subtotal`.

| Method/path | Auth | Request/query, ví dụ | Response | Lỗi thực tế |
|---|---|---|---|---|
| `GET /cart` | Authenticated | Không body. | `Response<CartResponseDTO>`. | User/cart không tồn tại ném `RuntimeException` => 9999. |
| `PUT /cart/product/{productId}` | Authenticated | Path UUID, không body; mỗi lần thêm tăng 1 nếu còn stock. | `Response<CartResponseDTO>`. | User/cart/product không tồn tại => 9999; tăng quá stock là no-op trong entity. |
| `DELETE /cart/product/{productId}` | Authenticated | Path UUID. Nếu không có item, service vẫn trả cart. | `Response<CartResponseDTO>`. | User/cart không tồn tại => 9999. |
| `PATCH /cart?cartItem=<uuid>&quantity=1` | Authenticated | Query bắt buộc `cartItem` UUID và `quantity` Integer. Source cộng `quantity` vào số hiện tại; không phải set tuyệt đối. | `Response<CartResponseDTO>`. | quantity mới <1 hoặc vượt stock ném RuntimeException => 9999; cartItem không tồn tại có thể NPE => 9999. |

### Order (`/order`)

`OrderCreateFromCartRequestDTO` chỉ có `cartItemIds: UUID[]`; `OrderGetAllRequestDTO` có `status,userId,fromDate,toDate`; `OrderUpdateStatusBatchRequestDTO` có `orderIds:string[]` và `newStatus`. Các DTO này không có validation annotation.

| Method/path | Auth/role | Request/query, ví dụ | Response | Lỗi từ source |
|---|---|---|---|---|
| `POST /order/from-cart` | Authenticated | `{"cartItemIds":["<cart-item-uuid>"]}`. Tạo order PENDING, trừ stock, xóa item khỏi cart. | `Response<OrderResponseDTO>`. | Rỗng/không thuộc cart, user/cart thiếu, stock âm đều ném RuntimeException/IllegalArgumentException => 9999 (không dùng `1603/1504` ở flow này). |
| `PATCH /order/{orderId}/cancel` | Authenticated | Path orderId string, không body. Chỉ chủ order; chỉ PENDING/CONFIRMED. | HTTP 204, không body. | Không tìm thấy/không sở hữu/đang vận chuyển đều RuntimeException => 9999. |
| `GET /order/{orderId}` | Authenticated | Path orderId. | `Response<OrderResponseDTO>`. | Không tìm thấy/không sở hữu => RuntimeException 9999. Source dùng `!=` khi so UUID, nên có nguy cơ từ chối chủ sở hữu (xem XIV). |
| `GET /order` | Authenticated | GET có body `OrderGetAllRequestDTO` (có thể rỗng); `page,size,sort` là query Pageable. | `Response<Page<OrderSummaryResponseDTO>>`. | JSON/enum/date sai `1900`; Pageable sai có thể 9999. |
| `GET /order/admin` | `MANAGER` | GET có body `OrderGetAllRequestDTO`; Pageable query. Lọc `userId,status,fromDate,toDate`. | `Response<Page<OrderSummaryResponseDTO>>`. | `1002`, JSON/enum/date `1900`, lỗi page có thể 9999. |
| `PATCH /order/admin/{orderId}?status=CONFIRMED` | `MANAGER` | Query `status` bắt buộc, enum OrderStatus. Transition hợp lệ: PENDING→CONFIRMED→SHIPPING→DELIVERED. | `Response<OrderResponseDTO>`. | Không tìm thấy/transition sai là RuntimeException => 9999; enum sai `1900`. |
| `GET /order/history` | Authenticated | Pageable query. | `Response<Page<OrderSummaryResponseDTO>>`; chỉ order DELIVERED của user hiện tại. | User không tồn tại/page lỗi => 9999. |
| `PATCH /order/admin/status` | `MANAGER` | `{"orderIds":["ORD-..."],"newStatus":"SHIPPING"}`. Áp dụng transition cho toàn bộ. | `Response<List<OrderSummaryResponseDTO>>`. | Order thiếu/transition sai RuntimeException => 9999; 403/JSON `1900`. |

### VI. API DETAIL — Payment và Shipping

### Payment (`/payments`)

`PaymentCreateRequest`: `orderId`, `paymentMethod` (`CASH|CREDIT_CARD`), không có validation annotation. CREDIT_CARD được giả lập luôn thành công; CASH sau process vẫn `UNPAID` và cần manager confirm.

| Method/path | Auth/role | Request/query, ví dụ | Response | Lỗi |
|---|---|---|---|---|
| `POST /payments` | `CUSTOMER` hoặc `MANAGER` | `{"orderId":"ORD-...","paymentMethod":"CASH"}`. | `Response<PaymentResponse>` (`paymentId,orderId,amount,paymentDate,paymentMethod,status`). | `1701 ORDER_NOT_FOUND`, `1702 ORDER_ACCESS_DENIED`, `1802 PAYMENT_ALREADY_EXISTS`, JSON `1900`. |
| `POST /payments/{paymentId}/process` | `CUSTOMER` hoặc `MANAGER` | Path UUID, không body. | `Response<PaymentResponse>`; CREDIT_CARD chuyển PAYMENT_SUCCESS và sinh Receipt; CASH vẫn UNPAID. | `1801`, `1702`, `1803 PAYMENT_ALREADY_PROCESSED`, `1804 PAYMENT_FAILED`. |
| `POST /payments/{paymentId}/confirm` | `MANAGER` | Path UUID. | `Response<PaymentResponse>`; confirm và sinh receipt. | `1801`, lỗi trạng thái DB/403. |
| `GET /payments/order/{orderId}` | `CUSTOMER` hoặc `MANAGER` | Path orderId. | `Response<PaymentResponse>`. | `1801` (message “Đơn hàng chưa có…”), `1702`. |
| `GET /payments/{paymentId}/receipt` | `CUSTOMER` hoặc `MANAGER` | Path UUID. | `Response<ReceiptResponse>` (`receiptId,paymentId,amount,note`). | `1801`, `1702`, `1805 RECEIPT_NOT_FOUND`. |
| `GET /payments?method=CASH&status=UNPAID&page=0&size=10` | `MANAGER` | Filter method/status tùy chọn; page/size, size phải >=1 và page >=0. | `Response<Page<PaymentResponse>>`. | `1902 INVALID_PAGE_SIZE`, enum `1900`, 403. |

### Shipping (`/shippings`)

`ShippingCreateRequest`: `orderId,recipientName,recipientPhone,shippingAddress,shippingMethod`; `ShippingFeeRequest`: `shippingAddress,shippingMethod`; không có annotation validation. Fee mặc định base 15.000; EXPRESS +20.000; địa chỉ ngoài Hà Nội/HCM/Đà Nẵng +10.000. Đây là logic source, không phải bảng giá cấu hình.

| Method/path | Auth/role | Request/query, ví dụ | Response | Lỗi |
|---|---|---|---|---|
| `POST /shippings` | `CUSTOMER` hoặc `MANAGER` | `{"orderId":"ORD-...","recipientName":"A","recipientPhone":"0900","shippingAddress":"Ha Noi","shippingMethod":"STANDARD"}`. | `Response<ShippingResponse>` (`shippingId,orderId,recipientName,recipientPhone,shippingAddress,shippingMethod,shippingFee,trackingNumber,estimatedDeliveryDate,actualDeliveryDate,status`). | `1701`, `1702`, `2002 SHIPPING_ALREADY_EXISTS`, lỗi input 9999/1900 tùy parser. |
| `POST /shippings/fee` | `CUSTOMER` hoặc `MANAGER` | `{"shippingAddress":"Da Nang","shippingMethod":"EXPRESS"}`. | `Response<BigDecimal>`. | Null address có thể lỗi 9999; không có validation method. |
| `PATCH /shippings/{shippingId}/status` | `MANAGER` | `{"status":"SHIPPING"}`. | `Response<ShippingResponse>`. | `2001`, null status `1900`; entity nhận status trực tiếp, không tự enforce transition dù comment mô tả transition. |
| `GET /shippings/{shippingId}/track` | `CUSTOMER` hoặc `MANAGER` | Path UUID. Customer phải là chủ order. | `Response<ShippingTrackResponse>` (`shippingId,trackingNumber,status,estimatedDeliveryDate,actualDeliveryDate,message`). | `2001`, `1702`. |
| `GET /shippings?status=PENDING&page=0&size=10` | `MANAGER` | status tùy chọn; page >=0, size >=1. | `Response<Page<ShippingResponse>>`. | `1902`, enum `1900`, 403. |
| `PATCH /shippings/{shippingId}/actual-delivery` | `MANAGER` | `{"actualDeliveryDate":"2026-11-05T10:00:00"}`; null thì dùng giờ server. | `Response<ShippingResponse>`, status DELIVERED. | `2001`, JSON datetime `1900`. |
| `GET /shippings/order/{orderId}` | `CUSTOMER` hoặc `MANAGER` | Path orderId. | `Response<ShippingResponse>`. | `2001` nếu chưa có shipping, `1702`. |

### VI. API DETAIL — Statistics và Audit log

### Statistics (`/statistics`)

Class và từng method đều yêu cầu `MANAGER`.

| Method/path | Query/request | Response thực tế | Lỗi |
|---|---|---|---|
| `GET /statistics/revenue?period=MONTH&from=2026-01-01T00:00:00&to=2026-11-05T23:59:59` | period mặc định MONTH; from/to ISO datetime, mặc định khoảng 1 năm đến hiện tại. | `Response<List<RevenueStatisticsResponse>>`, phần tử `period,totalRevenue,totalOrders`; loại order CANCELLED. | `1903 INVALID_DATE_RANGE` nếu from>to; enum/datetime `1900`. |
| `GET /statistics/orders` | Không query. | `Response<List<OrderStatusStatisticsResponse>>`, phần tử `status,count`. | DB/lỗi khác 9999. |
| `GET /statistics/inventory?threshold=10` | threshold mặc định 10, phải >=0. | `Response<List<InventoryStatisticsResponse>>`, `productId,name,stock,status` (`OUT_OF_STOCK` hoặc `LOW_STOCK`). | `1900` nếu threshold âm. |
| `GET /statistics/best-sellers?limit=10` | limit mặc định 10, phải >=1. | `Response<List<BestSellerResponse>>`, `productId,name,totalSold,revenue`. | `1902` nếu limit<1. |
| `GET /statistics/category-revenue` | Không query. | `Response<List<GroupRevenueResponse>>`, `id,name,revenue,quantitySold`. | DB/lỗi khác 9999. |
| `GET /statistics/brand-revenue` | Không query. | `Response<List<GroupRevenueResponse>>`, `id,name,revenue,quantitySold`. | DB/lỗi khác 9999. |

### Audit log (`/audit-logs`)

Controller không có `@PreAuthorize` cụ thể; filter chain yêu cầu bất kỳ JWT. Log login được tạo trong auth; không thấy controller ghi log cho mọi mutation khác.

| Method/path | Query/request | Response | Lỗi |
|---|---|---|---|
| `GET /audit-logs?userId=<uuid>&action=LOGIN&from=2026-01-01T00:00:00&to=2026-11-05T00:00:00&page=0&size=10` | Tất cả filter tùy chọn; page/size không validate trước PageRequest. | `Response<Page<AuditLogResponse>>`; item `logId,userId,userEmail,action,entityName,description,ipAddress,createdAt`. | `1900` cho UUID/enum/date; page lỗi có thể 9999. |
| `GET /audit-logs/{logId}` | Path UUID. | `Response<AuditLogResponse>`. | `2101 AUDIT_LOG_NOT_FOUND`. |
| `GET /audit-logs/ip/{ip}?page=0&size=10` | IP path dạng string, page/size. | `Response<Page<AuditLogResponse>>`. | page lỗi có thể 9999. |

### VI. API DETAIL — AI tư vấn và lập chỉ mục (`/ai`)

| Method/path | Auth | Request/validation, ví dụ | Response | Lỗi/integration |
|---|---|---|---|---|
| `POST /ai/consult` | Public | `ConsultRequest`: `message` bắt buộc không blank; `conversationId` tùy chọn tối đa 64 ký tự. Ví dụ `{"message":"Tôi cần laptop cho sinh viên dưới 20 triệu","conversationId":"fe-session-1"}`; `@Valid`. | `Response<ConsultResponse>`; `answer` và `productIds: UUID[]`. Chỉ product ACTIVE, stock>0, tối đa 5 kết quả; nếu không có trả answer fallback và mảng rỗng. | Validation `1900`; lỗi model/vector không được ném nếu bước soạn answer fail (fallback liệt kê dữ liệu); lỗi tìm kiếm/hạ tầng có thể 9999. |
| `POST /ai/admin/reindex` | `MANAGER` | Không body. | `Response<Integer>`; số product ACTIVE nạp thành công. | 403; mỗi product lỗi bị log/bỏ qua, tiến trình đang chạy trả 0. |

AI dùng `ChatClient` với Groq làm primary và Gemini fallback (`FallbackChatModel`), embedding Gemini `gemini-embedding-001`, vector MongoDB collection `product_vectors`, chat memory MongoDB TTL 7 ngày. `app.ai.index-on-startup=true` khiến index thiếu chạy nền sau startup. `GEMINI_API_KEY`, `GROQ_API_KEY`, `MONGODB_URI` phải có trong môi trường.

### VI. API DETAIL — Tracking (`/tracking`)

Tracking không có `@PreAuthorize`; do không nằm trong public list, filter chain yêu cầu authenticated. Tuy nhiên `currentUserId()` cho phép anonymous và ghi `userId=null` nếu SecurityContext anonymous; route vẫn có thể bị chặn trước đó bởi filter chain.

| Method/path | Auth theo filter | Request/query, validation | Response | Logic/lỗi |
|---|---|---|---|---|
| `POST /tracking/events` | Authenticated theo config | Body là array `TrackingEventRequest[]`; mỗi item `type` bắt buộc non-blank, `visitorId` max64, `productId` max64, `query` max200. Ví dụ `[{"type":"VIEW_PRODUCT","visitorId":"v1","productId":"<uuid>"},{"type":"SEARCH","query":"laptop"}]`. | `Response<Integer>` với số event thực sự ghi. | Chỉ nhận `VIEW_PRODUCT|SEARCH|ADD_TO_CART`; tối đa 20; event sai loại/product/query bị **lọc im lặng**, không báo lỗi. |
| `GET /tracking/top-products?days=7&limit=5` | Authenticated theo config | days mặc định 7, limit mặc định 5; code chỉ clamp tối đa (`days<=90`, `limit<=20`), không clamp giá trị âm. | `Response<List<{productId,name,price}>>`, tối đa limit; dữ liệu 7 ngày mặc định, điểm ADD_TO_CART=5 và VIEW_PRODUCT=1. | days/limit âm có thể gây lỗi runtime; Mongo event hỏng UUID có thể 9999. |

Event MongoDB lưu trong `user_events`, TTL 90 ngày. `visitorId` do FE gửi; `userId` lấy từ JWT chứ không tin field client.

## XI. FRONTEND INTEGRATION GUIDE

### Biến môi trường được source yêu cầu

`application.properties` import optional `.env` và dùng các biến: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` (tên property password bị che trong file), `CLOUD_NAME`, `CLOUD_API_KEY`, `CLOUD_API_SECRET`, `SIGNER_KEY`, `MAIL_USERNAME`, `MAIL_PASSWORD` (tên property password bị che), `GEMINI_API_KEY`, `GEMINI_CHAT_MODEL` tùy chọn, `GROQ_API_KEY`, `GROQ_CHAT_MODEL` tùy chọn, `MONGODB_URI`.

Không đưa giá trị secret trong tài liệu. Source có phần cấu hình cũ đã comment; cần tránh commit lại các credential đó.

### Dependency và hạ tầng

`pom.xml` dùng Spring Web/Validation/Security OAuth2 Resource Server, JPA + MySQL, Mail, Cloudinary, MapStruct, Lombok, Spring AI OpenAI/Google GenAI/Google embedding/Mongo vector/chat memory, MongoDB và Caffeine. Hibernate `ddl-auto=update`, `show-sql=true`, dialect MySQL.

### Trình tự tích hợp FE được suy ra từ source

1. Register/login; giữ access + refresh token an toàn, không gửi mật khẩu đã hash từ response register ngược lại.
2. Gọi public catalog (`/products`, `/categories`, `/ai/consult`); gửi Bearer cho cart/order.
3. Tạo order từ cart, sau đó tạo shipping/payment theo `orderId`; process payment; CASH cần manager confirm.
4. Theo dõi shipping/payment bằng UUID trả trong response order/payment/shipping.
5. Với pagination, luôn gửi page từ 0; với GET order admin/user, source đọc **request body**, nên FE phải hỗ trợ body trên GET hoặc cần backend sửa.
6. Gửi event tracking theo đúng loại/product UUID; không coi số event response là số event FE gửi (vì backend lọc).

### Axios client tối thiểu

```js
import axios from "axios";

export const api = axios.create({
  baseURL: "http://localhost:3636/api",
  headers: { "Content-Type": "application/json" }
});

api.interceptors.request.use((config) => {
  const token = sessionStorage.getItem("accessToken");
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

export async function login(email, password) {
  const { data } = await api.post("/auth/login", { email, password });
  sessionStorage.setItem("accessToken", data.data.accessToken);
  sessionStorage.setItem("refreshToken", data.data.refreshToken);
  return data.data;
}

export async function getProducts(params) {
  const { data } = await api.get("/products", { params });
  return data.data;
}
```

`data.success === true` là kiểm tra thành công; payload nằm ở `data.data`. Khi lỗi, đọc `data.status`, `data.message` và HTTP status, không dùng `status` trong envelope lỗi như HTTP status. Với upload brand/image, dùng `FormData` và không tự đặt `Content-Type` để browser thêm boundary. Khi access token hết hạn, gọi `/auth/refresh` với refresh token rồi retry request; nếu refresh lỗi thì xóa token và đưa người dùng về login. Luôn có loading, empty (`content=[]` hoặc `data=[]`), error state và xử lý riêng HTTP 204.

## XII. API BUSINESS FLOW

### Mua hàng từ cart

```mermaid
flowchart TD
  A[POST /auth/login] --> B[PUT /cart/product/{productId}]
  B --> C[GET /cart]
  C --> D[POST /order/from-cart]
  D --> E[POST /shippings]
  E --> F[POST /payments]
  F --> G[POST /payments/{paymentId}/process]
  G --> H{CASH?}
  H -- Có --> I[Manager: POST /payments/{paymentId}/confirm]
  H -- Không --> J[CREDIT_CARD simulated success]
  I --> K[GET /shippings/{shippingId}/track]
  J --> K
```

1. Frontend đăng nhập và lưu `accessToken`/`refreshToken`.
2. Thêm product vào cart, lấy `cartItemId` từ `GET /cart`.
3. Gửi các `cartItemIds` vào `POST /order/from-cart`; response cung cấp `orderId`.
4. Tạo shipping và payment theo `orderId`; process payment.
5. Với `CASH`, manager phải confirm; sau đó frontend đọc payment receipt và shipping tracking.

### Quản trị catalog

Manager tạo category/brand, tạo product bằng các UUID tương ứng, upload ảnh, rồi dùng activate/deactivate và các API list để hiển thị trạng thái. Các API admin cần gửi JWT có claim `role=MANAGER`; nếu thiếu quyền, xử lý HTTP 403 và error code `1002`.

## XIII. KNOWN ISSUES & INTEGRATION NOTES

### Phạm vi chưa xác định

### ErrorCode có trong source

`1001 UNAUTHENTICATED` (401), `1002 UNAUTHORIZED` (403), `1003 INVALID_TOKEN` (401), `1004 REFRESH_TOKEN_REVOKED` (401 nhưng service refresh hiện ném `INVALID_TOKEN`), `1005 INVALID_CREDENTIALS` (401); `1101 USER_EXISTED` (409), `1102 USER_NOT_EXISTED` (404), `1103 INVALID_PASSWORD` (400), `1104 USER_INACTIVE` (403); `1201 OTP_INVALID`, `1202 OTP_INCORRECT` (400), `1203 EMAIL_SEND_FAILED` (500); category `1301/1302/1303`; brand `1401/1402/1403/1404`; product/image `1501..1510`; cart `1601/1602/1603`; order `1701/1702/1703`; payment/receipt `1801..1805`; validation `1900 INVALID_KEY`, `1901 INVALID_SORT_FIELD`, `1902 INVALID_PAGE_SIZE`, `1903 INVALID_DATE_RANGE`; shipping `2001/2002/2003`; audit `2101`; AI `2201/2202/2203`; fallback `9999 UNCATEGORIZED_EXCEPTION`. Các thông báo và HTTP status lấy từ `ErrorCode.java`.

### Known issues ảnh hưởng trực tiếp Frontend

1. **Bảo mật route:** `/auth/register-manager` public; Product/ProductImage public kể cả thao tác ghi; Brand và AuditLog chỉ cần bất kỳ user login. Đây là behavior hiện tại, không phải khuyến nghị.
2. **Response register lộ password hash:** `UserRespones.password` chứa BCrypt hash. Frontend không nên hiển thị/lưu; backend nên bỏ field này.
3. **JWT log secret:** `JwtServiceImpl.generateToken` có `System.out.println("Secret: " + secretKey)`, có thể lộ secret trong log.
4. **Order ownership bug:** `OrderServiceImpl.getOrderDetail` so sánh UUID bằng `!=`; cùng UUID nhưng khác object có thể bị từ chối.
5. Nhiều service cũ ném `RuntimeException` thay vì `AppException`, nên FE nhận mã 9999 thay vì các mã 160x/170x/2003 tương ứng.
6. `PATCH /cart` cộng delta nhưng kiểm tra stock bằng delta (`quantity`) thay vì quantity mới; item không tồn tại có thể NullPointerException.
7. `POST /order/from-cart` không kiểm tra ProductStatus/stock trước khi trừ; lỗi âm stock thành 9999.
8. `GET /order` và `/order/admin` dùng body trên GET; proxy/browser có thể loại bỏ body.
9. Category DTO, auth DTO, payment/shipping/order DTO phần lớn không có Bean Validation; null/blank thường chỉ phát hiện muộn.
10. Shipping comment mô tả transition nhưng `Shipping.updateStatus` nhận mọi enum trực tiếp; `ShippingStatus` và `OrderStatus` không tự đồng bộ.
11. Tracking route không public trong `SecurityConfig`, dù code có nhánh anonymous; giá trị days/limit âm chưa được chặn.
12. `ProductInCategoryResponse` được builder chỉ map một phần field; FE không nên giả định `brandName`, `categoryName`, `imageUrls` luôn có dữ liệu.
13. `refresh()` không kiểm tra chữ ký/expiry trực tiếp trước `extractUserId` ngoài `RefreshTokenService.isTokenValid` kiểm tra jti trong DB; token malformed có thể rơi vào 9999. `REFRESH_TOKEN_REVOKED` có trong enum nhưng chưa được service dùng.
14. Không xác định được contract của cổng thanh toán thật: `CREDIT_CARD` chỉ `simulateGateway()` luôn thành công; không có webhook/provider bên ngoài.
15. Không xác định được schema/credentials/seed dữ liệu MySQL, MongoDB, Cloudinary, mail từ repository; cần triển khai `.env`/hạ tầng riêng.

## XIV. FRONTEND CHECKLIST

- [ ] Đã cấu hình đúng Base URL `http://localhost:3636/api` hoặc URL môi trường triển khai.
- [ ] Đã cấu hình Axios/Fetch và `Authorization: Bearer <access_token>`.
- [ ] Đã hiểu access/refresh token, logout và xử lý token hết hạn.
- [ ] Đã hiểu response envelope, HTTP 204 và các response `Page<T>`.
- [ ] Đã xử lý 400/401/403/404/409/500 theo `status` và `message`.
- [ ] Đã nắm các enum `UserRole`, `OrderStatus`, `PaymentStatus`, `ShippingStatus`, `ProductStatus`.
- [ ] Đã tích hợp đủ các module cần dùng từ bảng API overview.
- [ ] Đã xử lý loading, empty, validation error và system error.
- [ ] Đã kiểm tra flow cart → order → shipping → payment → tracking.
- [ ] Đã kiểm tra multipart upload và không hard-code credential/secret.

**Phạm vi tài liệu:** 14 controller và 78 endpoint mapping đã được đối chiếu với source. Những behavior không nhất quán hoặc chưa xác định được giữ nguyên dưới dạng ghi chú, không tự ý sửa source.
