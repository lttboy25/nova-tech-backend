package nhom11.nova.util;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;

/**
 * nova
 * Author: Vien Thieu
 * Date: 18/11/2026
 *
 * Mặc định Jackson tự đổi số/boolean thành chuỗi (123 -> "123") nên gửi sai kiểu vẫn lọt qua.
 * Gắn @JsonDeserialize(using = StrictStringDeserializer.class) lên field String để chỉ nhận chuỗi JSON;
 * sai kiểu -> HttpMessageNotReadableException -> GlobalExceptionHandler trả 400.
 */
public class StrictStringDeserializer extends JsonDeserializer<String> {

    @Override
    public String deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        if (p.currentToken() == JsonToken.VALUE_STRING) {
            return p.getText();
        }
        return (String) ctxt.reportInputMismatch(String.class,
                "Truong '%s' phai la chuoi ky tu", p.currentName());
    }
}
