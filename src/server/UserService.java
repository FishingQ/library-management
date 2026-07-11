package server;

import common.User;
import dbConnect.DataConnect;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.*;
import java.util.Base64;

public class UserService {

    private static final String SALT_PREFIX = "library_salt_2024";

    public static String hashPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt.getBytes("UTF-8"));
            md.update(password.getBytes("UTF-8"));
            byte[] digest = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("密码哈希失败", e);
        }
    }
    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    public boolean register(User user) {
        String sql = "INSERT INTO users (username, password_hash, email, role) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DataConnect.getConnection();
            if (conn == null) return false;

            String salt = generateSalt();
            String hashed = hashPassword(user.getPasswordHash(), salt);
            String storedPassword = salt + "$" + hashed;

            ps = conn.prepareStatement(sql);
            ps.setString(1, user.getUsername());
            ps.setString(2, storedPassword);
            ps.setString(3, user.getEmail() != null ? user.getEmail() : "");
            ps.setString(4, user.getRole() != null ? user.getRole() : "user");
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062 || (e.getMessage() != null && e.getMessage().contains("Duplicate"))) {
                System.err.println("[UserService] 用户名已存在: " + user.getUsername());
                return false;
            }
            e.printStackTrace();
            return false;
        } finally {
            DataConnect.close(conn, ps, null);
        }
    }
    public User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DataConnect.getConnection();
            if (conn == null) return null;

            ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            rs = ps.executeQuery();

            if (rs.next()) {
                String storedPassword = rs.getString("password_hash");

                boolean passwordMatch = false;

                if (storedPassword.contains("$")) {
                    String[] parts = storedPassword.split("\\$", 2);
                    String salt = parts[0];
                    String hash = parts[1];
                    String computedHash = hashPassword(password, salt);
                    passwordMatch = computedHash.equals(hash);
                } else {
                    String computedHash = hashPassword(password, SALT_PREFIX);
                    passwordMatch = computedHash.equals(storedPassword);
                }

                if (passwordMatch) {
                    User user = new User();
                    user.setId(rs.getInt("id"));
                    user.setUsername(rs.getString("username"));
                    user.setEmail(rs.getString("email"));
                    user.setRole(rs.getString("role"));
                    user.setPasswordHash("");
                    return user;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DataConnect.close(conn, ps, rs);
        }
        return null;
    }

    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DataConnect.getConnection();
            if (conn == null) return null;
            ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            rs = ps.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setRole(rs.getString("role"));
                user.setPasswordHash("");
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DataConnect.close(conn, ps, rs);
        }
        return null;
    }
}
