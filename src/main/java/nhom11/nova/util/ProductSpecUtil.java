package nhom11.nova.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Chuyển thông số kỹ thuật của sản phẩm giữa Map (API) và chuỗi JSON (cột products.specifications).
 * Dùng LinkedHashMap để giữ đúng thứ tự các dòng thông số khi hiển thị.
 */
public final class ProductSpecUtil {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final TypeReference<LinkedHashMap<String, String>> TYPE = new TypeReference<>() {};

    private ProductSpecUtil() {}

    /** Map -> JSON. Bỏ dòng có tên trống, cắt khoảng trắng; trả null nếu không còn dòng nào. */
    public static String toJson(Map<String, String> specs) {
        if (specs == null) return null;
        Map<String, String> clean = new LinkedHashMap<>();
        specs.forEach((k, v) -> {
            if (k != null && !k.isBlank()) {
                clean.put(k.trim(), v == null ? "" : v.trim());
            }
        });
        if (clean.isEmpty()) return null;
        try {
            return MAPPER.writeValueAsString(clean);
        } catch (Exception e) {
            throw new IllegalArgumentException("Thông số kỹ thuật không hợp lệ", e);
        }
    }

    /** JSON -> Map. Dữ liệu trống hoặc lỗi thì trả Map rỗng (FE hiển thị "Chưa có thông số kỹ thuật"). */
    public static Map<String, String> fromJson(String json) {
        if (json == null || json.isBlank()) return new LinkedHashMap<>();
        try {
            return MAPPER.readValue(json, TYPE);
        } catch (Exception e) {
            return new LinkedHashMap<>();
        }
    }
}
