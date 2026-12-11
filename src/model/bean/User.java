package model.bean;

import java.io.Serializable;
import java.sql.Timestamp;

/** JavaBean lưu thông tin tài khoản người dùng; không truy vấn database. */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";

    private int id;
    private String username;
    private String fullName;
    private String passwordHash;
    private String role;
    private Timestamp createdAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public boolean isAdmin() { return ROLE_ADMIN.equals(role); }
}
