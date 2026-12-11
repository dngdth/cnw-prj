package model.bean;

import java.util.LinkedHashMap;
import java.util.Map;

/** Dữ liệu form đăng nhập/đăng ký và lỗi kiểm tra do BO trả về. */
public class AuthForm {
    private Map<String, String> values = new LinkedHashMap<>();
    private Map<String, String> errors = new LinkedHashMap<>();
    private boolean valid;

    public Map<String, String> getValues() { return values; }
    public void setValues(Map<String, String> values) { this.values = values; }
    public Map<String, String> getErrors() { return errors; }
    public void setErrors(Map<String, String> errors) { this.errors = errors; }
    public boolean isValid() { return valid; }
    public void setValid(boolean valid) { this.valid = valid; }
}
