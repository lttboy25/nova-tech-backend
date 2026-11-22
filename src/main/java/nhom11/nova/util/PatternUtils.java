package nhom11.nova.util;

public class PatternUtils {
    public final static String PASSWORD_PATTERN = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s])[A-Za-z0-9!-/:-@\\[-`{-~]+$";
    public final static String EMAIL_PATTERN = "^[A-Za-z0-9._%+-]+@gmail\\.com$";
    public final static String FULL_NAME_PATTERN = "^[\\p{L}\\p{M}]+(?:[\\p{L}\\p{M} .'-]*[\\p{L}\\p{M}])?$";
    public final static String CATEGORY_NAME_PATTERN = "^[\\p{L}\\p{M}]+(?:[\\p{L}\\p{M} .'-]*[\\p{L}\\p{M}])?$";
    public final static String PHONE_PATTERN = "^(0|\\+84)(3[2-9]|5[25689]|7[06-9]|8[1-9]|9[0-9])[0-9]{7}$";
    public static final String TOKEN_PATTERN = "^[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+$";
}
