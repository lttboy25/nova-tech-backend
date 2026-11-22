package nhom11.nova.util;

import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;

import java.util.regex.Pattern;

/**
 * nova
 * Author: Vien Thieu
 * Date: 18/11/2026
 *
 * Kiểm tra định dạng mã đơn hàng (orderId là chuỗi, không phải UUID).
 * Mã do OrderServiceImpl sinh ra có dạng ORD-ddMMyyyy-xxxxx, ví dụ ORD-18112026-00001.
 */
public final class OrderIdValidator {

    /** Dùng chung cho @Pattern trong DTO và kiểm tra path variable. */
    public static final String REGEX = "^[A-Z]{2,5}-\\d{8}-\\d{3,6}$";
    public static final String MESSAGE = "Mã đơn hàng không đúng định dạng (ví dụ: ORD-18112026-00001)";

    private static final Pattern PATTERN = Pattern.compile(REGEX);

    private OrderIdValidator() {
    }

    /** Mã sai định dạng (vd: "abc", "123") -> 400 thay vì đi tìm rồi trả 404. */
    public static void requireValid(String orderId) {
        if (orderId == null || !PATTERN.matcher(orderId.trim()).matches()) {
            throw new AppException(ErrorCode.INVALID_KEY, MESSAGE);
        }
    }
}
