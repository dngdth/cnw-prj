package model.bo;

import model.bean.AuthForm;
import model.bean.User;
import model.dao.DataAccessException;
import model.dao.UserDAO;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Locale;

/** Nghiệp vụ xác thực và băm mật khẩu PBKDF2; không phụ thuộc Servlet/JSP/JDBC. */
public class AuthBO {
    private static final String HASH_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String HASH_PREFIX = "pbkdf2";
    private static final int ITERATIONS = 600000;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserDAO userDAO = new UserDAO();

    public AuthForm register(String rawFullName, String rawUsername, String password, String confirmPassword) {
        AuthForm form = new AuthForm();
        String fullName = rawFullName == null ? "" : rawFullName.trim().replaceAll("\\s+", " ");
        String username = normalizeUsername(rawUsername);
        form.getValues().put("fullName", fullName);
        form.getValues().put("username", username);

        int nameLength = fullName.codePointCount(0, fullName.length());
        if (fullName.isEmpty()) {
            form.getErrors().put("fullName", "Họ tên không được để trống.");
        } else if (nameLength < 2 || nameLength > 100) {
            form.getErrors().put("fullName", "Họ tên phải từ 2 đến 100 ký tự.");
        }

        if (username.isEmpty()) {
            form.getErrors().put("username", "Tên đăng nhập không được để trống.");
        } else if (!username.matches("[a-z0-9_]{3,30}")) {
            form.getErrors().put("username", "Tên đăng nhập gồm 3–30 ký tự chữ, số hoặc dấu gạch dưới.");
        }

        if (password == null || password.isEmpty()) {
            form.getErrors().put("password", "Mật khẩu không được để trống.");
        } else if (password.length() < 8 || password.length() > 128) {
            form.getErrors().put("password", "Mật khẩu phải từ 8 đến 128 ký tự.");
        }

        if (confirmPassword == null || !confirmPassword.equals(password)) {
            form.getErrors().put("confirmPassword", "Xác nhận mật khẩu không khớp.");
        }

        if (!form.getErrors().isEmpty()) {
            form.setValid(false);
            return form;
        }

        try {
            if (userDAO.existsByUsername(username)) {
                form.getErrors().put("username", "Tên đăng nhập đã được sử dụng.");
                form.setValid(false);
                return form;
            }
            User user = new User();
            user.setFullName(fullName);
            user.setUsername(username);
            user.setPasswordHash(hashPassword(password));
            user.setRole(User.ROLE_USER);
            userDAO.insert(user);
            form.setValid(true);
            return form;
        } catch (DataAccessException e) {
            if (e.isDuplicateKey()) {
                form.getErrors().put("username", "Tên đăng nhập đã được sử dụng.");
                form.setValid(false);
                return form;
            }
            throw new CatalogException(e);
        }
    }

    public User authenticate(String rawUsername, String password) {
        String username = normalizeUsername(rawUsername);
        if (username.isEmpty() || password == null || password.isEmpty() || password.length() > 128) {
            return null;
        }
        try {
            User user = userDAO.findByUsername(username);
            if (user == null || !verifyPassword(password, user.getPasswordHash())) {
                return null;
            }
            user.setPasswordHash(null);
            return user;
        } catch (DataAccessException e) { throw new CatalogException(e); }
    }

    public static String hashPassword(String password) {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] derived = pbkdf2(password.toCharArray(), salt, ITERATIONS, KEY_BITS);
        return HASH_PREFIX + "$" + ITERATIONS + "$"
            + Base64.getEncoder().encodeToString(salt) + "$"
            + Base64.getEncoder().encodeToString(derived);
    }

    public static boolean verifyPassword(String password, String storedHash) {
        if (password == null || storedHash == null) { return false; }
        String[] parts = storedHash.split("\\$");
        if (parts.length != 4 || !HASH_PREFIX.equals(parts[0])) { return false; }
        try {
            int iterations = Integer.parseInt(parts[1]);
            if (iterations < 10000) { return false; }
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expected = Base64.getDecoder().decode(parts[3]);
            byte[] actual = pbkdf2(password.toCharArray(), salt, iterations, expected.length * 8);
            return MessageDigest.isEqual(expected, actual);
        } catch (IllegalArgumentException e) { return false; }
    }

    private static byte[] pbkdf2(char[] password, byte[] salt, int iterations, int keyBits) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, keyBits);
        try {
            return SecretKeyFactory.getInstance(HASH_ALGORITHM).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 unavailable", e);
        } finally {
            spec.clearPassword();
        }
    }

    private String normalizeUsername(String rawUsername) {
        return rawUsername == null ? "" : rawUsername.trim().toLowerCase(Locale.ROOT);
    }
}
