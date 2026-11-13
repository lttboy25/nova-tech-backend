# Tổng hợp API - Nova Tech Backend

Tài liệu được tổng hợp từ các controller trong `src/main/java/nhom11/nova`.  
Base URL khi chạy local: `http://localhost:3636/api`.

## Quy ước chung

- API trả về thành công thường có dạng `Response<T>`:

  ```json
  {
    "success": true,
    "status": 200,
    "message": "...",
    "data": {},
    "errors": null,
    "timestamp": "2026-11-12T00:00:00Z"
  }
  ```

- Với API yêu cầu đăng nhập, gửi header `Authorization: Bearer <accessToken>`.
- `page` bắt đầu từ `0`; `size` mặc định thường là `10`.
- UUID được truyền dưới dạng chuỗi. Enum phải dùng đúng chữ hoa như trong source.
- `Page<T>` là kết quả phân trang của Spring Data, thường chứa `content`, `number`, `size`, `totalElements`, `totalPages`.
- Quyền: `Public` = không cần đăng nhập; `JWT` = cần đăng nhập; `MANAGER` = cần role quản lý.

## Danh sách API

| STT | Tên API | API | Đầu vào | Đầu ra | Mục đích |
|---:|---|---|---|---|---|
| 1 | Đăng ký khách hàng | `POST /api/auth/register` | JSON `RegisterRequest`: `fullname`, `email`, `phone`, `address`, `password` | `Response<UserRespones>` | Tạo tài khoản khách hàng. |
| 2 | Đăng ký quản lý | `POST /api/auth/register-manager` | JSON `RegisterRequest` | `Response<UserRespones>` | Tạo tài khoản quản lý. Route đang public theo cấu hình hiện tại. |
| 3 | Đăng nhập | `POST /api/auth/login` | JSON `LoginRequest`: `email`, `password` | `Response<LoginResponse>` gồm access token và refresh token | Xác thực người dùng và cấp JWT. |
| 4 | Làm mới token | `POST /api/auth/refresh` | JSON `RefreshTokenRequest`: `refreshToken` | `Response<LoginResponse>` | Cấp access token mới từ refresh token. |
| 5 | Đăng xuất | `POST /api/auth/logout` | JSON `RefreshTokenRequest`: `refreshToken` | `Response<Void>` | Thu hồi refresh token. |
| 6 | Quên mật khẩu | `POST /api/auth/forgot-password` | JSON `ForgotPasswordRequest`: `email` | `Response<Void>` | Gửi OTP đặt lại mật khẩu qua email. |
| 7 | Xác minh OTP | `POST /api/auth/verify-otp` | JSON `VerifyOtpRequest`: `email`, `otp` | `Response<Void>` | Xác minh OTP và gửi mật khẩu mới qua email. |
| 8 | Xem hồ sơ cá nhân | `GET /api/users/my` | Không có body; `JWT` | `Response<UserProfileResponse>` | Lấy thông tin người dùng hiện tại. |
| 9 | Cập nhật hồ sơ | `PUT /api/users/update` | JSON `UpdateProfileRequest`: `fullName`, `username`, `address`, `phone` | `Response<UserProfileResponse>` | Cập nhật thông tin cá nhân. |
| 10 | Đổi mật khẩu | `PUT /api/users/change-password` | JSON `ChangePasswordRequest`: `oldPassword`, `newPassword` | `Response<Void>` | Đổi mật khẩu của tài khoản hiện tại. |
| 11 | Vô hiệu hóa người dùng | `PUT /api/users/inactive-user` | Body là UUID người dùng; `MANAGER` | `Response<UserProfileResponse>` | Chuyển trạng thái tài khoản sang `INACTIVE`. |
| 12 | Kích hoạt người dùng | `PUT /api/users/active-user` | Body là UUID người dùng; `MANAGER` | `Response<UserProfileResponse>` | Chuyển trạng thái tài khoản sang `ACTIVE`. |
| 13 | Xem người dùng theo ID | `GET /api/users/{id}` | Path `id` là UUID; `MANAGER` | `Response<UserProfileResponse>` | Lấy chi tiết một người dùng. |
| 14 | Danh sách người dùng | `GET /api/users` | Query: `keyword`, `role`, `page`, `size`; `MANAGER` | `Response<Page<UserProfileResponse>>` | Tìm kiếm và phân trang người dùng. |
| 15 | Tạo sản phẩm | `POST /api/products` | JSON `ProductRequest`: `name`, `description`, `price`, `stock`, `brandId`, `categoryId` | `Response<ProductResponse>` | Tạo sản phẩm mới. |
| 16 | Cập nhật sản phẩm | `PUT /api/products/{id}` | Path `id`; JSON `ProductUpdateRequest`: `name`, `description`, `price`, `stock` | `Response<ProductResponse>` | Sửa thông tin sản phẩm. |
| 17 | Xóa sản phẩm | `DELETE /api/products/{productId}` | Path `productId` | `Response<Void>` | Xóa mềm sản phẩm, chuyển sang `INACTIVE`. |
| 18 | Khôi phục sản phẩm | `PATCH /api/products/{productId}/restore` | Path `productId` | `Response<Void>` | Kích hoạt lại sản phẩm đã xóa mềm. |
| 19 | Điều chỉnh tồn kho | `PATCH /api/products/{productId}/stock` | Path `productId`; JSON `StockAdjustmentRequest`: `type` (`IMPORT`/`SALE`), `quantity` | `Response<Void>` | Nhập kho hoặc trừ tồn kho. |
| 20 | Chi tiết sản phẩm | `GET /api/products/{productId}` | Path `productId` | `Response<ProductDetailResponse>` | Xem thông tin, danh mục, thương hiệu và ảnh của sản phẩm. |
| 21 | Danh sách sản phẩm | `GET /api/products` | Query tùy chọn: `keyword`, `categoryId`, `brandId`, `minPrice`, `maxPrice`, `status`, `outOfStock`, `page`, `size`, `sortBy`, `sortDir`, `includeDeleted` | `Response<Page<ProductSummaryResponse>>` | Tìm kiếm, lọc, sắp xếp và phân trang sản phẩm. |
| 22 | Tải ảnh sản phẩm | `POST /api/products/{productId}/images` | Multipart: `images` là danh sách file; `MANAGER` theo controller | `Response<List<ProductImageResponse>>` | Upload nhiều ảnh cho sản phẩm. |
| 23 | Đặt ảnh đại diện | `PATCH /api/products/{productId}/images/{imageId}/primary` | Path `productId`, `imageId`; `MANAGER` | `Response<List<ProductImageResponse>>` | Chọn ảnh chính của sản phẩm. |
| 24 | Xóa ảnh sản phẩm | `DELETE /api/products/{productId}/images/{imageId}` | Path `productId`, `imageId`; `MANAGER` | `Response<Void>` | Xóa một ảnh của sản phẩm. |
| 25 | Tạo thương hiệu | `POST /api/brands` | Multipart: part `brand` là JSON `brandName`, `description`; part `logo` tùy chọn | `Response<BrandResponse>` | Tạo thương hiệu và upload logo. |
| 26 | Cập nhật thương hiệu | `PUT /api/brands/{id}` | Path `id`; multipart `brand`, `logo` tùy chọn | `Response<BrandResponse>` | Cập nhật thông tin hoặc logo thương hiệu. |
| 27 | Kích hoạt thương hiệu | `PATCH /api/brands/{id}/activate` | Path `id` | `Response<BrandResponse>` | Chuyển thương hiệu sang `ACTIVE`. |
| 28 | Vô hiệu hóa thương hiệu | `PATCH /api/brands/{id}/deactivate` | Path `id` | `Response<BrandResponse>` | Chuyển thương hiệu sang `INACTIVE`. |
| 29 | Danh sách thương hiệu | `GET /api/brands` | Query: `keyword`, `status`, `page`, `size`, `sortBy`, `direction` | `Response<PageResponse<BrandResponse>>` | Tìm kiếm và phân trang thương hiệu. |
| 30 | Xóa thương hiệu | `DELETE /api/brands/{id}` | Path `id` | `Response<Void>` | Xóa thương hiệu không còn sản phẩm sử dụng. |
| 31 | Sản phẩm theo thương hiệu | `GET /api/brands/{id}/products` | Path `id` | `Response<List<ProductResponse>>` | Lấy các sản phẩm thuộc thương hiệu. |
| 32 | Tạo danh mục | `POST /api/categories` | JSON `CategoryCreateRequest`: `categoryName`, `description`, `status`; `MANAGER` | `Response<CategoryResponse>` | Tạo danh mục sản phẩm. |
| 33 | Cập nhật danh mục | `PUT /api/categories/info` | JSON `CategoryUpdateInfoRequest`: `cateId`, `categoryName`, `description`; `MANAGER` | `Response<CategoryResponse>` | Sửa thông tin danh mục. |
| 34 | Kích hoạt danh mục | `PUT /api/categories/active` | Body là UUID danh mục; `MANAGER` | `Response<CategoryResponse>` | Chuyển danh mục sang `ACTIVE`. |
| 35 | Vô hiệu hóa danh mục | `PUT /api/categories/inactive` | Body là UUID danh mục; `MANAGER` | `Response<CategoryResponse>` | Chuyển danh mục sang `INACTIVE`. |
| 36 | Xóa danh mục | `DELETE /api/categories/{id}` | Path `id`; `MANAGER` | `Response<Void>` | Xóa danh mục không còn sản phẩm sử dụng. |
| 37 | Danh sách danh mục | `GET /api/categories` | Query: `search`, `page`, `size` | `Response<Page<CategoryResponse>>` | Tìm kiếm và phân trang danh mục. |
| 38 | Chi tiết danh mục | `GET /api/categories/{id}` | Path `id` | `Response<CategoryResponse>` | Lấy thông tin một danh mục. |
| 39 | Sản phẩm theo danh mục | `GET /api/categories/{id}/products` | Path `id` | `Response<List<ProductInCategoryResponse>>` | Lấy sản phẩm thuộc danh mục. |
| 40 | Xem giỏ hàng | `GET /api/cart` | Không có body; `JWT` | `Response<CartResponseDTO>` | Lấy giỏ hàng của người dùng hiện tại. |
| 41 | Thêm sản phẩm vào giỏ | `PUT /api/cart/product/{productId}` | Path `productId`; `JWT` | `Response<CartResponseDTO>` | Thêm sản phẩm hoặc tăng số lượng trong giỏ. |
| 42 | Xóa sản phẩm khỏi giỏ | `DELETE /api/cart/product/{productId}` | Path `productId`; `JWT` | `Response<CartResponseDTO>` | Xóa sản phẩm khỏi giỏ hàng. |
| 43 | Cập nhật số lượng giỏ | `PATCH /api/cart` | Query bắt buộc: `cartItem`, `quantity`; `JWT` | `Response<CartResponseDTO>` | Cập nhật số lượng của một cart item. |
| 44 | Tạo đơn từ giỏ hàng | `POST /api/order/from-cart` | JSON `OrderCreateFromCartRequestDTO`: `cartItemIds`; `JWT` | `Response<OrderResponseDTO>` | Tạo đơn hàng từ các sản phẩm đã chọn trong giỏ. |
| 45 | Hủy đơn hàng | `PATCH /api/order/{orderId}/cancel` | Path `orderId`; `JWT` | `Response<Void>` | Hủy đơn hàng của chính người dùng. |
| 46 | Chi tiết đơn hàng | `GET /api/order/{orderId}` | Path `orderId`; `JWT` | `Response<OrderResponseDTO>` | Xem chi tiết đơn hàng của người dùng. |
| 47 | Danh sách đơn hàng cá nhân | `GET /api/order` | Model/query: `status`, `userId`, `fromDate`, `toDate`, `keyword`, `pageable`; `JWT` | `Response<Page<OrderSummaryResponseDTO>>` | Lấy danh sách đơn hàng của người dùng. |
| 48 | Danh sách đơn hàng quản lý | `GET /api/order/admin` | Model/query lọc đơn hàng và `pageable`; `MANAGER` | `Response<Page<OrderSummaryResponseDTO>>` | Quản lý xem toàn bộ đơn hàng. |
| 49 | Chi tiết đơn hàng quản lý | `GET /api/order/admin/{orderId}` | Path `orderId`; `MANAGER` | `Response<OrderResponseDTO>` | Quản lý xem chi tiết bất kỳ đơn hàng. |
| 50 | Cập nhật trạng thái đơn | `PATCH /api/order/admin/{orderId}` | Path `orderId`; query `status`; `MANAGER` | `Response<OrderResponseDTO>` | Cập nhật trạng thái một đơn hàng. |
| 51 | Lịch sử mua hàng | `GET /api/order/history` | Query `pageable`; `JWT` | `Response<Page<OrderSummaryResponseDTO>>` | Xem các đơn hàng đã giao của người dùng. |
| 52 | Cập nhật trạng thái hàng loạt | `PATCH /api/order/admin/status` | JSON `OrderUpdateStatusBatchRequestDTO`: `orderIds`, `newStatus`; `MANAGER` | `Response<List<OrderSummaryResponseDTO>>` | Cập nhật trạng thái nhiều đơn hàng. |
| 53 | Tạo yêu cầu thanh toán | `POST /api/payments` | JSON `PaymentCreateRequest`: `orderId`, `paymentMethod`; `CUSTOMER`/`MANAGER` | `Response<PaymentResponse>` | Tạo payment gắn với đơn hàng. |
| 54 | Xử lý thanh toán | `POST /api/payments/{paymentId}/process` | Path `paymentId`; `CUSTOMER`/`MANAGER` | `Response<PaymentResponse>` | Xử lý thanh toán hoặc mô phỏng cổng thanh toán. |
| 55 | Xác nhận thanh toán | `POST /api/payments/{paymentId}/confirm` | Path `paymentId`; `MANAGER` | `Response<PaymentResponse>` | Quản lý xác nhận thanh toán, ví dụ tiền mặt. |
| 56 | Thanh toán theo đơn hàng | `GET /api/payments/order/{orderId}` | Path `orderId`; `CUSTOMER`/`MANAGER` | `Response<PaymentResponse>` | Xem trạng thái thanh toán của đơn hàng. |
| 57 | Lấy biên nhận | `GET /api/payments/{paymentId}/receipt` | Path `paymentId`; `CUSTOMER`/`MANAGER` | `Response<ReceiptResponse>` | Lấy receipt được tạo sau thanh toán thành công. |
| 58 | Lịch sử thanh toán | `GET /api/payments` | Query: `method`, `status`, `page`, `size`; `MANAGER` | `Response<Page<PaymentResponse>>` | Lọc và phân trang lịch sử thanh toán. |
| 59 | Tạo thông tin giao hàng | `POST /api/shippings` | JSON `ShippingCreateRequest`: `orderId`, `recipientName`, `recipientPhone`, `shippingAddress`, `shippingMethod`; `CUSTOMER`/`MANAGER` | `Response<ShippingResponse>` | Tạo thông tin giao hàng cho đơn. |
| 60 | Tính phí giao hàng | `POST /api/shippings/fee` | JSON `ShippingFeeRequest`: `shippingAddress`, `shippingMethod`; `CUSTOMER`/`MANAGER` | `Response<BigDecimal>` | Tính phí ship trước khi tạo giao hàng. |
| 61 | Cập nhật trạng thái giao hàng | `PATCH /api/shippings/{shippingId}/status` | Path `shippingId`; JSON `ShippingStatusUpdateRequest`: `status`; `MANAGER` | `Response<ShippingResponse>` | Cập nhật trạng thái vận chuyển. |
| 62 | Theo dõi vận chuyển | `GET /api/shippings/{shippingId}/track` | Path `shippingId`; `CUSTOMER`/`MANAGER` | `Response<ShippingTrackResponse>` | Xem trạng thái và mã tracking. |
| 63 | Danh sách giao hàng | `GET /api/shippings` | Query: `status`, `page`, `size`; `MANAGER` | `Response<Page<ShippingResponse>>` | Quản lý danh sách giao hàng. |
| 64 | Cập nhật ngày giao thực tế | `PATCH /api/shippings/{shippingId}/actual-delivery` | Path `shippingId`; JSON `ActualDeliveryUpdateRequest`: `actualDeliveryDate`; `MANAGER` | `Response<ShippingResponse>` | Ghi nhận thời điểm giao hàng thực tế. |
| 65 | Giao hàng theo đơn | `GET /api/shippings/order/{orderId}` | Path `orderId`; `CUSTOMER`/`MANAGER` | `Response<ShippingResponse>` | Lấy thông tin giao hàng của một đơn. |
| 66 | Thống kê doanh thu | `GET /api/statistics/revenue` | Query: `period` (`DAY`/`MONTH`/`YEAR`), `from`, `to`; `MANAGER` | `Response<List<RevenueStatisticsResponse>>` | Thống kê doanh thu theo khoảng thời gian. |
| 67 | Thống kê trạng thái đơn | `GET /api/statistics/orders` | Không có body; `MANAGER` | `Response<List<OrderStatusStatisticsResponse>>` | Thống kê số lượng đơn theo trạng thái. |
| 68 | Thống kê tồn kho | `GET /api/statistics/inventory` | Query `threshold`, mặc định `10`; `MANAGER` | `Response<List<InventoryStatisticsResponse>>` | Liệt kê sản phẩm sắp hết hoặc hết hàng. |
| 69 | Sản phẩm bán chạy | `GET /api/statistics/best-sellers` | Query `limit`, mặc định `10`; `MANAGER` | `Response<List<BestSellerResponse>>` | Lấy top sản phẩm theo số lượng bán. |
| 70 | Doanh thu theo danh mục | `GET /api/statistics/category-revenue` | Không có body; `MANAGER` | `Response<List<GroupRevenueResponse>>` | Tổng hợp doanh thu theo danh mục. |
| 71 | Doanh thu theo thương hiệu | `GET /api/statistics/brand-revenue` | Không có body; `MANAGER` | `Response<List<GroupRevenueResponse>>` | Tổng hợp doanh thu theo thương hiệu. |
| 72 | Danh sách audit log | `GET /api/audit-logs` | Query: `userId`, `action`, `from`, `to`, `page`, `size`; `JWT` | `Response<Page<AuditLogResponse>>` | Tra cứu nhật ký hoạt động. |
| 73 | Chi tiết audit log | `GET /api/audit-logs/{logId}` | Path `logId`; `JWT` | `Response<AuditLogResponse>` | Xem một bản ghi audit log. |
| 74 | Audit log theo IP | `GET /api/audit-logs/ip/{ip}` | Path `ip`; query `page`, `size`; `JWT` | `Response<Page<AuditLogResponse>>` | Tra cứu log theo địa chỉ IP. |
| 75 | Tư vấn sản phẩm bằng AI | `POST /api/ai/consult` | JSON `ConsultRequest`: `message`, `conversationId` tùy chọn | `Response<ConsultResponse>` | Tư vấn và tìm sản phẩm theo câu hỏi người dùng. |
| 76 | Re-index sản phẩm AI | `POST /api/ai/admin/reindex` | Không có body; `MANAGER` | `Response<Integer>` | Nạp lại toàn bộ sản phẩm vào chỉ mục tìm kiếm/vector. |
| 77 | Ghi nhận tracking event | `POST /api/tracking/events` | JSON array `TrackingEventRequest[]`: `type`, `visitorId`, `productId`, `query` | `Response<Integer>` | Lưu các sự kiện hành vi người dùng. |
| 78 | Sản phẩm xu hướng | `GET /api/tracking/top-products` | Query `days` mặc định `7`, `limit` mặc định `5` | `Response<List<TrendingProduct>>` | Lấy sản phẩm nổi bật theo tracking event. |

## Một số enum thường dùng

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

