# Hướng dẫn Refactor: Response + Global Exception

Tài liệu này hướng dẫn cách refactor các `Controller` và `Service` còn lại trong dự án **Nova Tech** sang chuẩn chung:

1. **Controller** trả về `Response<T>` thống nhất.
2. **Service** ném lỗi bằng `AppException` + `ErrorCode`, không dùng `RuntimeException` / `IllegalArgumentException` nữa.
3. **`GlobalExceptionHandler`** bắt tất cả lỗi và trả về JSON cùng một định dạng.

> **Đã làm sẵn:** `ErrorCode`, `AppException`, `GlobalExceptionHandler`, `JwtAuthenticationEntryPoint`, `JwtAccessDeniedHandler`, class `Response`.
> **Việc của bạn:** chỉ cần refactor Controller và Service theo mẫu.
>
> **File mẫu để tham khảo (làm giống y như vậy):**
> - `AuthenticationController.java` → mẫu cho **Response**
> - `AuthenticationServiceImpl.java` (và `AuthenticationService.java`) → mẫu cho **ném lỗi bằng Global Exception**

---

## 0. Base URL

Toàn bộ API dùng chung đường dẫn gốc:

```
http://localhost:3636/api
```

Cấu hình trong `application.properties`:

```properties
server.port=3636
server.servlet.context-path=/api
```

Vì đã có `context-path=/api`, trong Controller **không** thêm `/api` vào `@RequestMapping` nữa.

| Controller mapping | URL đầy đủ |
|---|---|
| `@RequestMapping("/auth")` + `@PostMapping("/login")` | `http://localhost:3636/api/auth/login` |
| `@RequestMapping("/products")` + `@GetMapping("/{id}")` | `http://localhost:3636/api/products/{id}` |

---

## 1. Cấu trúc các file liên quan

```
nhom11.nova
├── dto.auth.response.Response          ← khung trả về chung
├── exception
│   ├── ErrorCode                       ← danh sách mã lỗi (ĐÃ TẠO SẴN)
│   ├── AppException                    ← exception dùng để ném lỗi
│   ├── GlobalExceptionHandler          ← bắt lỗi, đổi thành JSON
│   ├── JwtAuthenticationEntryPoint     ← lỗi 401 từ Spring Security
│   └── JwtAccessDeniedHandler          ← lỗi 403 từ Spring Security
├── controller.AuthenticationController ← MẪU Response
└── service.impl.AuthenticationServiceImpl ← MẪU ném lỗi
```

---

## 2. PHẦN A: Refactor Controller sang `Response`

### Ý tưởng

Mọi endpoint đều trả về `Response<T>` thay vì trả thẳng DTO / entity / `ResponseEntity` tự chế.

### Bước 1: Import `Response`

```java
import nhom11.nova.dto.auth.response.Response;
```

### Bước 2: Đổi kiểu trả về của method thành `Response<T>`

`T` là kiểu dữ liệu thực sự muốn trả về. Nếu không có dữ liệu thì dùng `Response<Void>`.

| Trước | Sau |
|---|---|
| `public UserRespones register(...)` | `public Response<UserRespones> register(...)` |
| `public List<ProductResponse> getAll()` | `public Response<List<ProductResponse>> getAll()` |
| `public void delete(...)` | `public Response<Void> delete(...)` |

### Bước 3: Bọc kết quả bằng `Response.success(message, data)`

```java
// TRƯỚC
@PostMapping("/login")
public LoginResponse login(@RequestBody LoginRequest request) {
    return authenticationService.login(request);
}

// SAU
@PostMapping("/login")
public Response<LoginResponse> login(@RequestBody LoginRequest request) throws ParseException {
    LoginResponse result = authenticationService.login(request);
    return Response.success("Đăng nhập thành công", result);
}
```

### Bước 4: Với endpoint không có dữ liệu trả về, truyền `null`

```java
@PostMapping("/logout")
public Response<Void> logout(@RequestBody RefreshTokenRequest request) throws ParseException {
    authenticationService.logout(request);
    return Response.success("Đăng xuất thành công", null);
}
```

### Bước 5: KHÔNG dùng `try/catch` trong Controller

Controller **không** tự bắt lỗi. Lỗi được ném từ Service, `GlobalExceptionHandler` sẽ tự xử lý.

```java
// SAI - đừng làm vậy
@PostMapping("/login")
public Response<LoginResponse> login(@RequestBody LoginRequest request) {
    try {
        return Response.success("OK", authenticationService.login(request));
    } catch (Exception e) {
        return Response.builder().status(400).message(e.getMessage()).build();
    }
}

// ĐÚNG - để lỗi tự đi lên GlobalExceptionHandler
@PostMapping("/login")
public Response<LoginResponse> login(@RequestBody LoginRequest request) throws ParseException {
    return Response.success("Đăng nhập thành công", authenticationService.login(request));
}
```

### Bước 6: Đặt message thành công rõ ràng

Message nên mô tả hành động đã thực hiện, ví dụ: `"Tạo sản phẩm thành công"`, `"Xóa danh mục thành công"`, `"Lấy danh sách đơn hàng thành công"`.

### Checklist Controller

- [ ] Tất cả method trả về `Response<...>`
- [ ] Dùng `Response.success(message, data)`
- [ ] Không có `try/catch` trong Controller
- [ ] Không trả entity trực tiếp (dùng DTO response)
- [ ] `@RequestMapping` không có tiền tố `/api`

---

## 3. PHẦN B: Refactor Service sang ném lỗi bằng `AppException`

### Ý tưởng

Khi gặp tình huống lỗi trong Service, **ném `AppException` kèm `ErrorCode`**. Không dùng `RuntimeException`, `IllegalArgumentException`, `Exception`... nữa.

`GlobalExceptionHandler` sẽ tự đọc `ErrorCode` và trả về JSON:

```json
{
  "status": 1101,
  "message": "Email already exists"
}
```

HTTP status code (409, 404, 401...) cũng lấy từ `ErrorCode`.

### Bước 1: Import

```java
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
```

### Bước 2: Tìm tất cả chỗ đang ném lỗi kiểu cũ

Trong Service, tìm các cụm sau:

- `throw new RuntimeException(`
- `throw new IllegalArgumentException(`
- `throw new Exception(`
- `.orElseThrow(() -> new RuntimeException(`

### Bước 3: Chọn `ErrorCode` phù hợp

Mở `ErrorCode.java`, tìm mã lỗi đúng với tình huống. Các nhóm mã đã có sẵn:

| Nhóm | Mã | Ví dụ |
|---|---|---|
| Auth / JWT | 10xx | `UNAUTHENTICATED`, `UNAUTHORIZED`, `INVALID_TOKEN`, `INVALID_CREDENTIALS` |
| User | 11xx | `USER_EXISTED`, `USER_NOT_EXISTED`, `USER_INACTIVE` |
| OTP / Email | 12xx | `OTP_INVALID`, `OTP_INCORRECT`, `EMAIL_SEND_FAILED` |
| Category | 13xx | `CATEGORY_NOT_FOUND`, `CATEGORY_ALREADY_EXISTS`, `CATEGORY_IN_USE` |
| Brand | 14xx | `BRAND_NOT_FOUND`, `BRAND_ALREADY_EXISTS`, `BRAND_IN_USE` |
| Product / Image | 15xx | `PRODUCT_NOT_FOUND`, `INSUFFICIENT_STOCK`, `INVALID_IMAGE_FILE` |
| Cart | 16xx | `CART_ITEM_NOT_FOUND`, `INVALID_QUANTITY`, `NO_ITEM_SELECTED` |
| Order | 17xx | `ORDER_NOT_FOUND`, `ORDER_ACCESS_DENIED`, `ORDER_INVALID_STATE` |
| Payment | 18xx | `PAYMENT_NOT_FOUND`, `PAYMENT_ALREADY_PROCESSED`, `PAYMENT_FAILED` |
| Validation | 19xx | `INVALID_KEY`, `INVALID_SORT_FIELD`, `INVALID_PAGE_SIZE` |
| Shipping | 20xx | `SHIPPING_NOT_FOUND`, `SHIPPING_INVALID_STATE` |
| Audit log | 21xx | `AUDIT_LOG_NOT_FOUND` |
| Fallback | 9999 | `UNCATEGORIZED_EXCEPTION` |

### Bước 4: Thay thế

**a) Không tìm thấy dữ liệu (`orElseThrow`)**

```java
// TRƯỚC
User user = userRepository.findById(userId)
        .orElseThrow(() -> new RuntimeException("User not found"));

// SAU
User user = userRepository.findById(userId)
        .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
```

**b) Dữ liệu đã tồn tại**

```java
// TRƯỚC
if (userRepository.findByEmail(email).isPresent()) {
    throw new RuntimeException("Email already exists");
}

// SAU
if (userRepository.findByEmail(email).isPresent()) {
    throw new AppException(ErrorCode.USER_EXISTED);
}
```

**c) Sai trạng thái / vi phạm nghiệp vụ**

```java
// TRƯỚC
if (order.getStatus() != OrderStatus.PENDING) {
    throw new IllegalStateException("Cannot update order");
}

// SAU
if (order.getStatus() != OrderStatus.PENDING) {
    throw new AppException(ErrorCode.ORDER_INVALID_STATE);
}
```

**d) Cần message động (ví dụ kèm id)**

`AppException` có constructor thứ hai nhận message tùy chỉnh. `ErrorCode` (mã + HTTP status) vẫn giữ nguyên, chỉ thay phần message:

```java
throw new AppException(ErrorCode.PRODUCT_NOT_FOUND, "Product not found with id: " + id);
```

**e) Lỗi từ thư viện bên ngoài (ví dụ Spring Security)**

Bắt lỗi của thư viện rồi đổi sang `AppException`:

```java
try {
    authentication = authenticationManager.authenticate(token);
} catch (BadCredentialsException e) {
    throw new AppException(ErrorCode.INVALID_CREDENTIALS);
} catch (DisabledException | LockedException e) {
    throw new AppException(ErrorCode.USER_INACTIVE);
}
```

### Bước 5: Nếu chưa có `ErrorCode` phù hợp, thêm mới

Mở `ErrorCode.java`, thêm vào **đúng nhóm** (theo đầu số), theo dạng:

```java
TÊN_LỖI(mã_số, "Message tiếng Anh", HttpStatus.XXX),
```

Ví dụ:

```java
PRODUCT_OUT_OF_SEASON(1511, "Product is out of season", HttpStatus.CONFLICT),
```

Quy ước chọn HTTP status:

| Tình huống | HttpStatus |
|---|---|
| Không tìm thấy | `NOT_FOUND` (404) |
| Đã tồn tại / xung đột trạng thái | `CONFLICT` (409) |
| Dữ liệu đầu vào sai | `BAD_REQUEST` (400) |
| Chưa đăng nhập / token sai | `UNAUTHORIZED` (401) |
| Không đủ quyền | `FORBIDDEN` (403) |
| Lỗi hệ thống | `INTERNAL_SERVER_ERROR` (500) |

> Mã số trong cùng nhóm phải tăng dần và **không trùng nhau**.

### Bước 6: Lưu ý với `@Transactional`

`AppException` là `RuntimeException`, nên mặc định sẽ làm **rollback** transaction. Nếu muốn giữ lại thay đổi DB trước khi ném lỗi (ví dụ tăng số lần nhập sai OTP), dùng:

```java
@Transactional(dontRollbackOn = AppException.class)
public void verifyOtpAndResetPassword(VerifyOtpRequest request) { ... }
```

Trường hợp bình thường (lỗi thì rollback) thì **không cần** làm gì thêm.

### Bước 7: Những chỗ KHÔNG nên ném lỗi

Một số API cố ý không báo lỗi để tránh lộ thông tin. Ví dụ `forgotPassword` luôn trả thành công dù email có tồn tại hay không:

```java
if (userRepository.findByEmail(email).isEmpty()) return; // không throw
```

### Checklist Service

- [ ] Không còn `RuntimeException`, `IllegalArgumentException`, `IllegalStateException` trong Service
- [ ] Mọi lỗi nghiệp vụ đều dùng `AppException(ErrorCode.XXX)`
- [ ] Lỗi mới → đã thêm vào `ErrorCode` đúng nhóm, không trùng mã
- [ ] Không `catch` rồi nuốt lỗi (`catch (Exception e) {}`)
- [ ] Import đủ `AppException` và `ErrorCode`

---

## 4. Ví dụ hoàn chỉnh cho một chức năng mới

Giả sử refactor `CategoryService.delete(id)`.

**Controller**

```java
@DeleteMapping("/{id}")
public Response<Void> delete(@PathVariable UUID id) {
    categoryService.delete(id);
    return Response.success("Xóa danh mục thành công", null);
}
```

**Service**

```java
@Override
public void delete(UUID id) {
    Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));

    if (productRepository.existsByCategoryId(id)) {
        throw new AppException(ErrorCode.CATEGORY_IN_USE);
    }

    categoryRepository.delete(category);
}
```

**Kết quả khi lỗi** (HTTP 404):

```json
{
  "status": 1301,
  "message": "Category not found"
}
```

**Kết quả khi có xung đột** (HTTP 409):

```json
{
  "status": 1303,
  "message": "Category still has related products"
}
```

---

## 5. Cách `GlobalExceptionHandler` xử lý lỗi

| Loại lỗi | Xử lý |
|---|---|
| `AppException` | Trả `status` = mã `ErrorCode`, HTTP status theo `ErrorCode` |
| `MethodArgumentNotValidException` (validate `@Valid`) | Lấy message của field lỗi, nếu trùng tên `ErrorCode` thì dùng, không thì `INVALID_KEY` |
| `AccessDeniedException` | `UNAUTHORIZED` (403) |
| `DataIntegrityViolationException` | 409, message "Dữ liệu vi phạm ràng buộc hệ thống" |
| Chưa đăng nhập / token sai (Spring Security) | `JwtAuthenticationEntryPoint` → `UNAUTHENTICATED` (401) |
| Không đủ quyền (Spring Security filter) | `JwtAccessDeniedHandler` → `UNAUTHORIZED` (403) |
| Mọi lỗi còn lại | `UNCATEGORIZED_EXCEPTION` (500), ghi log |

### Dùng với validation (tùy chọn)

Đặt **tên `ErrorCode`** làm message trong annotation, ví dụ:

```java
@NotBlank(message = "INVALID_KEY")
private String email;
```

và thêm `@Valid` vào Controller:

```java
public Response<UserRespones> register(@RequestBody @Valid RegisterRequest request)
```

---

## 6. Quy trình làm việc gợi ý

1. Mở `AuthenticationController` và `AuthenticationServiceImpl` để xem mẫu.
2. Chọn một module (ví dụ Category), refactor **Controller** theo Phần A.
3. Refactor **Service** của module đó theo Phần B.
4. Chạy ứng dụng, test bằng Postman hoặc Swagger tại `http://localhost:3636/api/...`.
5. Test cả trường hợp **thành công** và **thất bại** để kiểm tra mã lỗi / message trả về đúng.
6. Commit theo từng module để dễ review.

---

## 7. Lỗi thường gặp

| Hiện tượng | Nguyên nhân | Cách sửa |
|---|---|---|
| Trả về `status: 9999` dù đã ném lỗi | Đang ném `RuntimeException` thay vì `AppException` | Đổi sang `AppException(ErrorCode.XXX)` |
| 404 khi gọi API | Thiếu `/api` trong URL hoặc thừa `/api` trong `@RequestMapping` | URL gọi phải có `/api`; Controller thì không |
| Lỗi nhưng dữ liệu vẫn bị rollback | `@Transactional` mặc định rollback với `RuntimeException` | Dùng `dontRollbackOn = AppException.class` nếu cần giữ dữ liệu |
| Controller trả JSON không có `status`/`message` | Chưa bọc bằng `Response.success(...)` | Đổi kiểu trả về thành `Response<T>` |
| Validate trả `INVALID_KEY` | Message trong annotation không trùng tên `ErrorCode` | Đặt đúng tên enum hoặc chấp nhận `INVALID_KEY` |
