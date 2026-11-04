-- =====================================================================
-- NOVA - DỮ LIỆU MẪU (MySQL 8+)  |  cập nhật 04/11/2026
-- Sản phẩm, giá và thông số được cập nhật theo các mẫu đang bán tại Việt Nam (giá tham khảo
-- tại các đại lý lớn như CellphoneS, Hoàng Hà Mobile, FPT Shop, Viettel Store; đầu tháng 11/2026).
-- Giá thay đổi liên tục theo khuyến mãi nên chỉ mang tính tham khảo cho dữ liệu demo.
-- Giữ nguyên toàn bộ UUID => đơn hàng, giỏ hàng, thanh toán vẫn khớp; tổng tiền đã tính lại.
-- Ảnh sản phẩm: placeholder có tên sản phẩm (xem mục PRODUCT_IMAGES để thay link ảnh thật).
--
-- SAU KHI CHẠY: gọi POST /ai/admin/reindex để nạp lại vector (tên/mô tả sản phẩm đã đổi).
-- Sinh từ các entity trong Data.zip (Spring Boot 3.5 / Hibernate 6)
--
-- CÁCH DÙNG:
--   1. Chạy app Spring Boot 1 lần để Hibernate tự tạo bảng (ddl-auto=update/create).
--   2. Chọn đúng database bên dưới (sửa tên cho khớp) rồi chạy cả file.
--
-- GHI CHÚ:
--   * Hibernate 6 + MySQL lưu UUID dạng BINARY(16) => dùng UUID_TO_BIN().
--     (Nếu cột của bạn là CHAR(36), thay UUID_TO_BIN('xxx') bằng 'xxx'.)
--   * Mật khẩu tất cả tài khoản mẫu: 123456 (BCrypt).
--   * Tài khoản MANAGER : manager@nova.vn
--   * Tài khoản CUSTOMER: an.nguyen@gmail.com, binh.tran@gmail.com, chi.le@gmail.com
-- =====================================================================

-- USE nova;   -- <== đổi thành tên database của bạn

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- Xóa dữ liệu cũ (bỏ comment nếu muốn chạy lại từ đầu)
-- TRUNCATE TABLE audit_logs;   TRUNCATE TABLE receipts;    TRUNCATE TABLE shippings;
-- TRUNCATE TABLE payments;     TRUNCATE TABLE order_details; TRUNCATE TABLE orders;
-- TRUNCATE TABLE cart_items;   TRUNCATE TABLE carts;       TRUNCATE TABLE product_images;
-- TRUNCATE TABLE products;     TRUNCATE TABLE categories;  TRUNCATE TABLE brands;
-- TRUNCATE TABLE users;

-- ---------- USERS ----------
INSERT INTO users (user_id, email, username, phone, password, full_name, address, status, role, created_at, last_login) VALUES
                                                                                                                            (UUID_TO_BIN('a0000000-0000-0000-0000-000000000001'), 'manager@nova.vn', 'manager', '0901000001', '$2b$12$bmJpRaUsP//diFv48QNIJeWRtP87DobS0.NDVnRUEVDunspak2lWe', 'Quản Trị Viên', '12 Nguyễn Văn Bảo, Gò Vấp, Hồ Chí Minh', 'ACTIVE', 'MANAGER', '2026-08-01 08:00:00', '2026-11-02 21:00:00'),
                                                                                                                            (UUID_TO_BIN('a0000000-0000-0000-0000-000000000002'), 'an.nguyen@gmail.com', 'an.nguyen', '0902000002', '$2b$12$bmJpRaUsP//diFv48QNIJeWRtP87DobS0.NDVnRUEVDunspak2lWe', 'Nguyễn Văn An', '45 Lê Lợi, Quận 1, Hồ Chí Minh', 'ACTIVE', 'CUSTOMER', '2026-08-15 09:30:00', '2026-11-02 21:00:00'),
                                                                                                                            (UUID_TO_BIN('a0000000-0000-0000-0000-000000000003'), 'binh.tran@gmail.com', 'binh.tran', '0903000003', '$2b$12$bmJpRaUsP//diFv48QNIJeWRtP87DobS0.NDVnRUEVDunspak2lWe', 'Trần Thị Bình', '88 Trần Hưng Đạo, Hoàn Kiếm, Hà Nội', 'ACTIVE', 'CUSTOMER', '2026-09-02 14:10:00', '2026-11-02 21:00:00'),
                                                                                                                            (UUID_TO_BIN('a0000000-0000-0000-0000-000000000004'), 'chi.le@gmail.com', 'chi.le', '0904000004', '$2b$12$bmJpRaUsP//diFv48QNIJeWRtP87DobS0.NDVnRUEVDunspak2lWe', 'Lê Minh Chi', '21 Nguyễn Văn Linh, Hải Châu, Đà Nẵng', 'ACTIVE', 'CUSTOMER', '2026-09-20 19:45:00', '2026-11-02 21:00:00');

-- ---------- BRANDS ----------
INSERT INTO brands (brand_id, brand_name, logo, description, brand_status, created_at, updated_at) VALUES
                                                                                                       (UUID_TO_BIN('b0000000-0000-0000-0000-000000000001'), 'Apple', 'https://placehold.co/200x200?text=Apple', 'Thương hiệu công nghệ Mỹ', 'ACTIVE', '2026-08-01 08:00:00', '2026-08-01 08:00:00'),
                                                                                                       (UUID_TO_BIN('b0000000-0000-0000-0000-000000000002'), 'Samsung', 'https://placehold.co/200x200?text=Samsung', 'Thương hiệu điện tử Hàn Quốc', 'ACTIVE', '2026-08-01 08:00:00', '2026-08-01 08:00:00'),
                                                                                                       (UUID_TO_BIN('b0000000-0000-0000-0000-000000000003'), 'Xiaomi', 'https://placehold.co/200x200?text=Xiaomi', 'Thương hiệu công nghệ Trung Quốc', 'ACTIVE', '2026-08-01 08:00:00', '2026-08-01 08:00:00'),
                                                                                                       (UUID_TO_BIN('b0000000-0000-0000-0000-000000000004'), 'Sony', 'https://placehold.co/200x200?text=Sony', 'Thương hiệu điện tử Nhật Bản', 'ACTIVE', '2026-08-01 08:00:00', '2026-08-01 08:00:00'),
                                                                                                       (UUID_TO_BIN('b0000000-0000-0000-0000-000000000005'), 'Logitech', 'https://placehold.co/200x200?text=Logitech', 'Thiết bị ngoại vi máy tính', 'ACTIVE', '2026-08-01 08:00:00', '2026-08-01 08:00:00'),
                                                                                                       (UUID_TO_BIN('b0000000-0000-0000-0000-000000000006'), 'Dell', 'https://placehold.co/200x200?text=Dell', 'Máy tính và laptop', 'ACTIVE', '2026-08-01 08:00:00', '2026-08-01 08:00:00');

-- ---------- CATEGORIES ----------
INSERT INTO categories (category_id, category_name, description, status) VALUES
                                                                             (UUID_TO_BIN('c0000000-0000-0000-0000-000000000001'), 'Điện thoại', 'Điện thoại thông minh các hãng', 'ACTIVE'),
                                                                             (UUID_TO_BIN('c0000000-0000-0000-0000-000000000002'), 'Laptop', 'Máy tính xách tay', 'ACTIVE'),
                                                                             (UUID_TO_BIN('c0000000-0000-0000-0000-000000000003'), 'Tai nghe', 'Tai nghe có dây và không dây', 'ACTIVE'),
                                                                             (UUID_TO_BIN('c0000000-0000-0000-0000-000000000004'), 'Phụ kiện', 'Sạc, chuột, cáp và phụ kiện khác', 'ACTIVE');

-- ---------- PRODUCTS ----------
INSERT INTO products (product_id, name, description, price, stock, created_at, status, brand_id, category_id) VALUES
                                                                                                                  (UUID_TO_BIN('d0000000-0000-0000-0000-000000000001'), 'iPhone 18 Pro Max 256GB', 'Màn hình 6.9 inch Super Retina XDR OLED 120Hz, chip A20 Pro 2nm, hệ ba camera 48MP với khẩu độ thay đổi, pin xem video tới 45 giờ.', 41990000, 25, '2026-09-20 10:00:00', 'ACTIVE', UUID_TO_BIN('b0000000-0000-0000-0000-000000000001'), UUID_TO_BIN('c0000000-0000-0000-0000-000000000001')),
                                                                                                                  (UUID_TO_BIN('d0000000-0000-0000-0000-000000000002'), 'iPhone 17 256GB', 'Màn hình 6.3 inch Super Retina XDR OLED 120Hz, chip A19, camera chính 48MP, bộ nhớ khởi điểm 256GB.', 28990000, 40, '2026-09-20 10:00:00', 'ACTIVE', UUID_TO_BIN('b0000000-0000-0000-0000-000000000001'), UUID_TO_BIN('c0000000-0000-0000-0000-000000000001')),
                                                                                                                  (UUID_TO_BIN('d0000000-0000-0000-0000-000000000003'), 'Samsung Galaxy S26 Ultra 256GB', 'Flagship Samsung 2026, thân máy mỏng 7.9mm, bút S Pen tích hợp, Galaxy AI thế hệ mới, bảo mật phần cứng cho màn hình.', 29990000, 18, '2026-09-20 10:00:00', 'ACTIVE', UUID_TO_BIN('b0000000-0000-0000-0000-000000000002'), UUID_TO_BIN('c0000000-0000-0000-0000-000000000001')),
                                                                                                                  (UUID_TO_BIN('d0000000-0000-0000-0000-000000000004'), 'Samsung Galaxy A57 5G 8GB/128GB', 'Chip Exynos 1680 4nm, màn hình Super AMOLED+ 6.7 inch 120Hz, camera chính 50MP OIS, pin 5000mAh, mặt lưng kính nhám.', 11990000, 50, '2026-09-20 10:00:00', 'ACTIVE', UUID_TO_BIN('b0000000-0000-0000-0000-000000000002'), UUID_TO_BIN('c0000000-0000-0000-0000-000000000001')),
                                                                                                                  (UUID_TO_BIN('d0000000-0000-0000-0000-000000000005'), 'Xiaomi Redmi Note 15 Pro 5G 8GB/256GB', 'Màn hình AMOLED cong 6.83 inch, chip Dimensity 7400 Ultra, camera chính 200MP, pin 6580mAh, sạc nhanh 45W.', 7499000, 60, '2026-09-20 10:00:00', 'ACTIVE', UUID_TO_BIN('b0000000-0000-0000-0000-000000000003'), UUID_TO_BIN('c0000000-0000-0000-0000-000000000001')),
                                                                                                                  (UUID_TO_BIN('d0000000-0000-0000-0000-000000000006'), 'MacBook Air M5 13 inch 16GB/512GB', 'Chip Apple M5 10 lõi, RAM 16GB, SSD 512GB, màn hình Liquid Retina 13.6 inch độ phân giải 2560x1664, pin tới 18 giờ.', 29990000, 15, '2026-09-20 10:00:00', 'ACTIVE', UUID_TO_BIN('b0000000-0000-0000-0000-000000000001'), UUID_TO_BIN('c0000000-0000-0000-0000-000000000002')),
                                                                                                                  (UUID_TO_BIN('d0000000-0000-0000-0000-000000000007'), 'Dell XPS 13 2026 Core Series 3 8GB/512GB', 'Laptop XPS 13 phiên bản 2026: vỏ nhôm nguyên khối nặng dưới 1kg, vi xử lý Intel Core Series 3, RAM 8GB, SSD 512GB, màn hình 2.5K 120Hz, pin 52Wh.', 15800000, 8, '2026-09-20 10:00:00', 'ACTIVE', UUID_TO_BIN('b0000000-0000-0000-0000-000000000006'), UUID_TO_BIN('c0000000-0000-0000-0000-000000000002')),
                                                                                                                  (UUID_TO_BIN('d0000000-0000-0000-0000-000000000008'), 'AirPods Pro 3', 'Chip H2, chống ồn chủ động, cảm biến nhịp tim, chuẩn kháng nước bụi IP57, pin khoảng 8 giờ khi bật chống ồn.', 5990000, 35, '2026-09-20 10:00:00', 'ACTIVE', UUID_TO_BIN('b0000000-0000-0000-0000-000000000001'), UUID_TO_BIN('c0000000-0000-0000-0000-000000000003')),
                                                                                                                  (UUID_TO_BIN('d0000000-0000-0000-0000-000000000009'), 'Sony WH-1000XM6', 'Tai nghe chụp tai chống ồn chủ động đầu bảng của Sony, 12 micro thu âm, kết nối Bluetooth, thiết kế gập gọn.', 11990000, 20, '2026-09-20 10:00:00', 'ACTIVE', UUID_TO_BIN('b0000000-0000-0000-0000-000000000004'), UUID_TO_BIN('c0000000-0000-0000-0000-000000000003')),
                                                                                                                  (UUID_TO_BIN('d0000000-0000-0000-0000-000000000010'), 'Chuột Logitech MX Master 4', 'Chuột không dây công thái học, phản hồi xúc giác haptic, menu Action Ring, nhấp chuột giảm ồn, cảm biến Darkfield 8000 DPI, pin 650mAh sạc nhanh USB-C.', 2890000, 45, '2026-09-20 10:00:00', 'ACTIVE', UUID_TO_BIN('b0000000-0000-0000-0000-000000000005'), UUID_TO_BIN('c0000000-0000-0000-0000-000000000004')),
                                                                                                                  (UUID_TO_BIN('d0000000-0000-0000-0000-000000000011'), 'Củ sạc nhanh Apple 20W USB-C', 'Sạc nhanh 20W chuẩn USB-C Power Delivery cho iPhone và iPad, chính hãng Apple.', 538000, 100, '2026-09-20 10:00:00', 'ACTIVE', UUID_TO_BIN('b0000000-0000-0000-0000-000000000001'), UUID_TO_BIN('c0000000-0000-0000-0000-000000000004')),
                                                                                                                  (UUID_TO_BIN('d0000000-0000-0000-0000-000000000012'), 'Samsung Galaxy Z Flip8 256GB', 'Điện thoại gập vỏ sò, chip Exynos 2600 2nm, màn hình ngoài FlexWindow 4.1 inch, pin 4300mAh, mỏng 6.1mm khi mở.', 27990000, 0, '2026-09-20 10:00:00', 'OUT_OF_STOCK', UUID_TO_BIN('b0000000-0000-0000-0000-000000000002'), UUID_TO_BIN('c0000000-0000-0000-0000-000000000001'));

-- ---------- PRODUCT_IMAGES ----------
-- Thay image_url bằng link ảnh thật (vd: chuột phải vào ảnh trên trang chính hãng > Sao chép địa chỉ hình ảnh).
INSERT INTO product_images (image_id, image_url, public_id, is_primary, product_id) VALUES
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000001'), 'https://placehold.co/600x600?text=iPhone+18+Pro+Max+256GB', 'nova/products/p1_1', 1, UUID_TO_BIN('d0000000-0000-0000-0000-000000000001')),
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000002'), 'https://placehold.co/600x600?text=iPhone+18+Pro+Max+256GB+-+2', 'nova/products/p1_2', 0, UUID_TO_BIN('d0000000-0000-0000-0000-000000000001')),
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000003'), 'https://placehold.co/600x600?text=iPhone+17+256GB', 'nova/products/p2_1', 1, UUID_TO_BIN('d0000000-0000-0000-0000-000000000002')),
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000004'), 'https://placehold.co/600x600?text=iPhone+17+256GB+-+2', 'nova/products/p2_2', 0, UUID_TO_BIN('d0000000-0000-0000-0000-000000000002')),
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000005'), 'https://placehold.co/600x600?text=Samsung+Galaxy+S26+Ultra+256GB', 'nova/products/p3_1', 1, UUID_TO_BIN('d0000000-0000-0000-0000-000000000003')),
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000006'), 'https://placehold.co/600x600?text=Samsung+Galaxy+S26+Ultra+256GB+-+2', 'nova/products/p3_2', 0, UUID_TO_BIN('d0000000-0000-0000-0000-000000000003')),
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000007'), 'https://placehold.co/600x600?text=Samsung+Galaxy+A57+5G+8GB%2F128GB', 'nova/products/p4_1', 1, UUID_TO_BIN('d0000000-0000-0000-0000-000000000004')),
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000008'), 'https://placehold.co/600x600?text=Samsung+Galaxy+A57+5G+8GB%2F128GB+-+2', 'nova/products/p4_2', 0, UUID_TO_BIN('d0000000-0000-0000-0000-000000000004')),
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000009'), 'https://placehold.co/600x600?text=Xiaomi+Redmi+Note+15+Pro+5G+8GB%2F256GB', 'nova/products/p5_1', 1, UUID_TO_BIN('d0000000-0000-0000-0000-000000000005')),
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000010'), 'https://placehold.co/600x600?text=Xiaomi+Redmi+Note+15+Pro+5G+8GB%2F256GB+-+2', 'nova/products/p5_2', 0, UUID_TO_BIN('d0000000-0000-0000-0000-000000000005')),
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000011'), 'https://placehold.co/600x600?text=MacBook+Air+M5+13+inch+16GB%2F512GB', 'nova/products/p6_1', 1, UUID_TO_BIN('d0000000-0000-0000-0000-000000000006')),
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000012'), 'https://placehold.co/600x600?text=MacBook+Air+M5+13+inch+16GB%2F512GB+-+2', 'nova/products/p6_2', 0, UUID_TO_BIN('d0000000-0000-0000-0000-000000000006')),
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000013'), 'https://placehold.co/600x600?text=Dell+XPS+13+2026+Core+Series+3+8GB%2F512GB', 'nova/products/p7_1', 1, UUID_TO_BIN('d0000000-0000-0000-0000-000000000007')),
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000014'), 'https://placehold.co/600x600?text=Dell+XPS+13+2026+Core+Series+3+8GB%2F512GB+-+2', 'nova/products/p7_2', 0, UUID_TO_BIN('d0000000-0000-0000-0000-000000000007')),
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000015'), 'https://placehold.co/600x600?text=AirPods+Pro+3', 'nova/products/p8_1', 1, UUID_TO_BIN('d0000000-0000-0000-0000-000000000008')),
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000016'), 'https://placehold.co/600x600?text=AirPods+Pro+3+-+2', 'nova/products/p8_2', 0, UUID_TO_BIN('d0000000-0000-0000-0000-000000000008')),
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000017'), 'https://placehold.co/600x600?text=Sony+WH-1000XM6', 'nova/products/p9_1', 1, UUID_TO_BIN('d0000000-0000-0000-0000-000000000009')),
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000018'), 'https://placehold.co/600x600?text=Sony+WH-1000XM6+-+2', 'nova/products/p9_2', 0, UUID_TO_BIN('d0000000-0000-0000-0000-000000000009')),
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000019'), 'https://placehold.co/600x600?text=Chu%E1%BB%99t+Logitech+MX+Master+4', 'nova/products/p10_1', 1, UUID_TO_BIN('d0000000-0000-0000-0000-000000000010')),
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000020'), 'https://placehold.co/600x600?text=Chu%E1%BB%99t+Logitech+MX+Master+4+-+2', 'nova/products/p10_2', 0, UUID_TO_BIN('d0000000-0000-0000-0000-000000000010')),
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000021'), 'https://placehold.co/600x600?text=C%E1%BB%A7+s%E1%BA%A1c+nhanh+Apple+20W+USB-C', 'nova/products/p11_1', 1, UUID_TO_BIN('d0000000-0000-0000-0000-000000000011')),
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000022'), 'https://placehold.co/600x600?text=C%E1%BB%A7+s%E1%BA%A1c+nhanh+Apple+20W+USB-C+-+2', 'nova/products/p11_2', 0, UUID_TO_BIN('d0000000-0000-0000-0000-000000000011')),
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000023'), 'https://placehold.co/600x600?text=Samsung+Galaxy+Z+Flip8+256GB', 'nova/products/p12_1', 1, UUID_TO_BIN('d0000000-0000-0000-0000-000000000012')),
                                                                                        (UUID_TO_BIN('e0000000-0000-0000-0000-000000000024'), 'https://placehold.co/600x600?text=Samsung+Galaxy+Z+Flip8+256GB+-+2', 'nova/products/p12_2', 0, UUID_TO_BIN('d0000000-0000-0000-0000-000000000012'));

-- ---------- CARTS ----------
INSERT INTO carts (cart_id, created_at, updated_at, user_id) VALUES
                                                                 (UUID_TO_BIN('f0000000-0000-0000-0000-000000000002'), '2026-10-30 10:00:00', '2026-11-02 20:00:00', UUID_TO_BIN('a0000000-0000-0000-0000-000000000002')),
                                                                 (UUID_TO_BIN('f0000000-0000-0000-0000-000000000003'), '2026-10-30 10:00:00', '2026-11-02 20:00:00', UUID_TO_BIN('a0000000-0000-0000-0000-000000000003')),
                                                                 (UUID_TO_BIN('f0000000-0000-0000-0000-000000000004'), '2026-10-30 10:00:00', '2026-11-02 20:00:00', UUID_TO_BIN('a0000000-0000-0000-0000-000000000004'));

-- ---------- CART_ITEMS ----------
INSERT INTO cart_items (cart_item_id, quantity, unit_price, cart_id, product_id) VALUES
                                                                                     (UUID_TO_BIN('10000000-0000-0000-0000-000000000001'), 1, 5990000, UUID_TO_BIN('f0000000-0000-0000-0000-000000000002'), UUID_TO_BIN('d0000000-0000-0000-0000-000000000008')),
                                                                                     (UUID_TO_BIN('10000000-0000-0000-0000-000000000002'), 1, 538000, UUID_TO_BIN('f0000000-0000-0000-0000-000000000002'), UUID_TO_BIN('d0000000-0000-0000-0000-000000000011')),
                                                                                     (UUID_TO_BIN('10000000-0000-0000-0000-000000000003'), 2, 7499000, UUID_TO_BIN('f0000000-0000-0000-0000-000000000003'), UUID_TO_BIN('d0000000-0000-0000-0000-000000000005')),
                                                                                     (UUID_TO_BIN('10000000-0000-0000-0000-000000000004'), 1, 11990000, UUID_TO_BIN('f0000000-0000-0000-0000-000000000004'), UUID_TO_BIN('d0000000-0000-0000-0000-000000000009'));

-- ---------- ORDERS ----------
INSERT INTO orders (order_id, order_date, total_amount, status, user_id) VALUES
                                                                             ('ORD-05102026-00001', '2026-10-05 09:15:00', 28990000, 'DELIVERED', UUID_TO_BIN('a0000000-0000-0000-0000-000000000004')),
                                                                             ('ORD-15102026-00001', '2026-10-15 14:30:00', 43066000, 'DELIVERED', UUID_TO_BIN('a0000000-0000-0000-0000-000000000002')),
                                                                             ('ORD-20102026-00001', '2026-10-20 11:00:00', 35980000, 'SHIPPING', UUID_TO_BIN('a0000000-0000-0000-0000-000000000003')),
                                                                             ('ORD-25102026-00001', '2026-10-25 16:45:00', 29990000, 'CONFIRMED', UUID_TO_BIN('a0000000-0000-0000-0000-000000000004')),
                                                                             ('ORD-28102026-00001', '2026-10-28 20:10:00', 14880000, 'PENDING', UUID_TO_BIN('a0000000-0000-0000-0000-000000000002')),
                                                                             ('ORD-01102026-00001', '2026-10-01 08:40:00', 14998000, 'CANCELLED', UUID_TO_BIN('a0000000-0000-0000-0000-000000000003'));

-- ---------- ORDER_DETAILS ----------
INSERT INTO order_details (order_detail_id, quantity, unit_price, subtotal, order_id, product_id) VALUES
                                                                                                      (UUID_TO_BIN('20000000-0000-0000-0000-000000000001'), 1, 28990000, 28990000, 'ORD-05102026-00001', UUID_TO_BIN('d0000000-0000-0000-0000-000000000002')),
                                                                                                      (UUID_TO_BIN('20000000-0000-0000-0000-000000000002'), 1, 41990000, 41990000, 'ORD-15102026-00001', UUID_TO_BIN('d0000000-0000-0000-0000-000000000001')),
                                                                                                      (UUID_TO_BIN('20000000-0000-0000-0000-000000000003'), 2, 538000, 1076000, 'ORD-15102026-00001', UUID_TO_BIN('d0000000-0000-0000-0000-000000000011')),
                                                                                                      (UUID_TO_BIN('20000000-0000-0000-0000-000000000004'), 1, 29990000, 29990000, 'ORD-20102026-00001', UUID_TO_BIN('d0000000-0000-0000-0000-000000000003')),
                                                                                                      (UUID_TO_BIN('20000000-0000-0000-0000-000000000005'), 1, 5990000, 5990000, 'ORD-20102026-00001', UUID_TO_BIN('d0000000-0000-0000-0000-000000000008')),
                                                                                                      (UUID_TO_BIN('20000000-0000-0000-0000-000000000006'), 1, 29990000, 29990000, 'ORD-25102026-00001', UUID_TO_BIN('d0000000-0000-0000-0000-000000000006')),
                                                                                                      (UUID_TO_BIN('20000000-0000-0000-0000-000000000007'), 1, 11990000, 11990000, 'ORD-28102026-00001', UUID_TO_BIN('d0000000-0000-0000-0000-000000000009')),
                                                                                                      (UUID_TO_BIN('20000000-0000-0000-0000-000000000008'), 1, 2890000, 2890000, 'ORD-28102026-00001', UUID_TO_BIN('d0000000-0000-0000-0000-000000000010')),
                                                                                                      (UUID_TO_BIN('20000000-0000-0000-0000-000000000009'), 2, 7499000, 14998000, 'ORD-01102026-00001', UUID_TO_BIN('d0000000-0000-0000-0000-000000000005'));

-- ---------- PAYMENTS ----------
INSERT INTO payments (payment_id, amount, payment_date, payment_method, status, order_id) VALUES
                                                                                              (UUID_TO_BIN('30000000-0000-0000-0000-000000000001'), 28990000, '2026-10-05 09:15:00', 'CASH', 'PAYMENT_SUCCESS', 'ORD-05102026-00001'),
                                                                                              (UUID_TO_BIN('30000000-0000-0000-0000-000000000002'), 43066000, '2026-10-15 14:30:00', 'CREDIT_CARD', 'PAYMENT_SUCCESS', 'ORD-15102026-00001'),
                                                                                              (UUID_TO_BIN('30000000-0000-0000-0000-000000000003'), 35980000, NULL, 'CASH', 'UNPAID', 'ORD-20102026-00001'),
                                                                                              (UUID_TO_BIN('30000000-0000-0000-0000-000000000004'), 29990000, '2026-10-25 16:45:00', 'CREDIT_CARD', 'PAYMENT_SUCCESS', 'ORD-25102026-00001'),
                                                                                              (UUID_TO_BIN('30000000-0000-0000-0000-000000000005'), 14880000, NULL, 'CASH', 'UNPAID', 'ORD-28102026-00001'),
                                                                                              (UUID_TO_BIN('30000000-0000-0000-0000-000000000006'), 14998000, NULL, 'CASH', 'UNPAID', 'ORD-01102026-00001');

-- ---------- RECEIPTS (chỉ cho payment đã thanh toán) ----------
INSERT INTO receipts (receipt_id, amount, note, payment_id) VALUES
                                                                (UUID_TO_BIN('40000000-0000-0000-0000-000000000001'), 28990000, 'Thanh toán qua CASH', UUID_TO_BIN('30000000-0000-0000-0000-000000000001')),
                                                                (UUID_TO_BIN('40000000-0000-0000-0000-000000000002'), 43066000, 'Thanh toán qua CREDIT_CARD', UUID_TO_BIN('30000000-0000-0000-0000-000000000002')),
                                                                (UUID_TO_BIN('40000000-0000-0000-0000-000000000004'), 29990000, 'Thanh toán qua CREDIT_CARD', UUID_TO_BIN('30000000-0000-0000-0000-000000000004'));

-- ---------- SHIPPINGS ----------
INSERT INTO shippings (shipping_id, recipient_name, recipient_phone, shipping_address, shipping_method, shipping_fee, tracking_number, estimated_delivery_date, actual_delivery_date, status, order_id) VALUES
                                                                                                                                                                                                            (UUID_TO_BIN('50000000-0000-0000-0000-000000000001'), 'Lê Minh Chi', '0904000004', '21 Nguyễn Văn Linh, Hải Châu, Đà Nẵng', 'STANDARD', 15000, 'NT1760086400000', '2026-10-10 09:15:00', '2026-10-09 15:20:00', 'DELIVERED', 'ORD-05102026-00001'),
                                                                                                                                                                                                            (UUID_TO_BIN('50000000-0000-0000-0000-000000000002'), 'Nguyễn Văn An', '0902000002', '45 Lê Lợi, Quận 1, Hồ Chí Minh', 'STANDARD', 15000, 'NT1760172800000', '2026-10-20 14:30:00', '2026-10-19 10:05:00', 'DELIVERED', 'ORD-15102026-00001'),
                                                                                                                                                                                                            (UUID_TO_BIN('50000000-0000-0000-0000-000000000003'), 'Trần Thị Bình', '0903000003', '88 Trần Hưng Đạo, Hoàn Kiếm, Hà Nội', 'EXPRESS', 35000, 'NT1760259200000', '2026-10-22 11:00:00', NULL, 'SHIPPING', 'ORD-20102026-00001'),
                                                                                                                                                                                                            (UUID_TO_BIN('50000000-0000-0000-0000-000000000004'), 'Lê Minh Chi', '0904000004', '12 Hùng Vương, Ninh Kiều, Cần Thơ', 'STANDARD', 25000, 'NT1760345600000', '2026-10-30 16:45:00', NULL, 'PENDING', 'ORD-25102026-00001'),
                                                                                                                                                                                                            (UUID_TO_BIN('50000000-0000-0000-0000-000000000005'), 'Nguyễn Văn An', '0902000002', '45 Lê Lợi, Quận 1, Hồ Chí Minh', 'STANDARD', 15000, 'NT1760432000000', '2026-11-02 20:10:00', NULL, 'PENDING', 'ORD-28102026-00001'),
                                                                                                                                                                                                            (UUID_TO_BIN('50000000-0000-0000-0000-000000000006'), 'Trần Thị Bình', '0903000003', '88 Trần Hưng Đạo, Hoàn Kiếm, Hà Nội', 'STANDARD', 15000, 'NT1760518400000', '2026-10-06 08:40:00', NULL, 'CANCELLED', 'ORD-01102026-00001');

-- ---------- AUDIT_LOGS ----------
INSERT INTO audit_logs (log_id, user_id, action, entity_name, description, ip_address, created_at) VALUES
                                                                                                       (UUID_TO_BIN('60000000-0000-0000-0000-000000000001'), UUID_TO_BIN('a0000000-0000-0000-0000-000000000001'), 'LOGIN', 'User', 'Manager đăng nhập hệ thống', '127.0.0.1', '2026-11-02 21:00:00'),
                                                                                                       (UUID_TO_BIN('60000000-0000-0000-0000-000000000002'), UUID_TO_BIN('a0000000-0000-0000-0000-000000000001'), 'CREATE', 'Product', 'Thêm sản phẩm iPhone 18 Pro Max 256GB', '127.0.0.1', '2026-09-20 10:00:00'),
                                                                                                       (UUID_TO_BIN('60000000-0000-0000-0000-000000000003'), UUID_TO_BIN('a0000000-0000-0000-0000-000000000001'), 'UPDATE', 'Order', 'Cập nhật đơn ORD-20102026-00001 sang SHIPPING', '127.0.0.1', '2026-10-21 08:00:00'),
                                                                                                       (UUID_TO_BIN('60000000-0000-0000-0000-000000000004'), UUID_TO_BIN('a0000000-0000-0000-0000-000000000002'), 'LOGIN', 'User', 'Khách hàng đăng nhập', '127.0.0.1', '2026-10-28 20:00:00'),
                                                                                                       (UUID_TO_BIN('60000000-0000-0000-0000-000000000005'), UUID_TO_BIN('a0000000-0000-0000-0000-000000000002'), 'CREATE', 'Order', 'Tạo đơn hàng ORD-28102026-00001', '127.0.0.1', '2026-10-28 20:10:00');

SET FOREIGN_KEY_CHECKS = 1;

-- ---------- KIỂM TRA NHANH ----------
SELECT 'users' AS bang, COUNT(*) AS so_dong FROM users
UNION ALL SELECT 'brands', COUNT(*) FROM brands
UNION ALL SELECT 'categories', COUNT(*) FROM categories
UNION ALL SELECT 'products', COUNT(*) FROM products
UNION ALL SELECT 'product_images', COUNT(*) FROM product_images
UNION ALL SELECT 'orders', COUNT(*) FROM orders
UNION ALL SELECT 'order_details', COUNT(*) FROM order_details
UNION ALL SELECT 'payments', COUNT(*) FROM payments
UNION ALL SELECT 'shippings', COUNT(*) FROM shippings;