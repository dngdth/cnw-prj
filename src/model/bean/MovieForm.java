package model.bean;

import java.util.LinkedHashMap;
import java.util.Map;

/** Dữ liệu form và lỗi kiểm tra được BO trả về cho Controller/View. */
public class MovieForm {
    private int id;
    private Map<String, String> values = new LinkedHashMap<>();
    private Map<String, String> errors = new LinkedHashMap<>();
    private boolean valid;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Map<String, String> getValues() { return values; }
    public void setValues(Map<String, String> values) { this.values = values; }
    public Map<String, String> getErrors() { return errors; }
    public void setErrors(Map<String, String> errors) { this.errors = errors; }
    public boolean isValid() { return valid; }
    public void setValid(boolean valid) { this.valid = valid; }
}
