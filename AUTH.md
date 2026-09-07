# AUTH

Hướng dẫn nhanh tạo tài khoản và đăng nhập API Nova.

## 1. Chuẩn bị

Khởi động backend tại:

```text
http://localhost:3636
```

Trong Postman, chọn method `POST`, dán URL tương ứng và chọn **Body > raw > JSON**.

## 2. Tạo tài khoản

[POST http://localhost:3636/auth/register](http://localhost:3636/auth/register)

Body:

```json
{
  "phone": "0901234567",
  "password": "123456"
}
```

Ví dụ response:

```json
{
  "code": 1000,
  "message": null,
  "result": {
    "phone": "0901234567",
    "password": "$2a$10$..."
  }
}
```

`password` trong response là mật khẩu đã mã hóa. Không sử dụng giá trị này để đăng nhập; hãy dùng mật khẩu ban đầu.

## 3. Đăng nhập lấy token

[POST http://localhost:3636/auth/login](http://localhost:3636/auth/login)

Body:

```json
{
  "phone": "0901234567",
  "password": "123456"
}
```

Ví dụ response:

```json
{
  "code": 1000,
  "message": null,
  "result": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiJ9..."
  }
}
```

Copy giá trị `accessToken`, sau đó gọi API cần đăng nhập với header:

```text
Authorization: Bearer <accessToken>
```

Ví dụ:

```text
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

## 4. Làm mới access token

Khi `accessToken` hết hạn, dùng `refreshToken` để lấy token mới:

[POST http://localhost:3636/auth/refresh](http://localhost:3636/auth/refresh)

Body:

```json
{
  "refreshToken": "<refreshToken>"
}
```

## 5. Đăng xuất

[POST http://localhost:3636/auth/logout](http://localhost:3636/auth/logout)

Body:

```json
{
  "refreshToken": "<refreshToken>"
}
```

## 6. Test nhanh bằng cURL

Đăng ký:

```bash
curl -X POST http://localhost:3636/auth/register -H "Content-Type: application/json" -d "{\"phone\":\"0901234567\",\"password\":\"123456\"}"
```

Đăng nhập:

```bash
curl -X POST http://localhost:3636/auth/login -H "Content-Type: application/json" -d "{\"phone\":\"0901234567\",\"password\":\"123456\"}"
```

Nếu tài khoản đã tồn tại, hãy đổi số điện thoại trong ví dụ. Các endpoint auth đều bắt buộc dùng method `POST`.
