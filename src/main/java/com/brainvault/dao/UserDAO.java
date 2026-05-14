package com.brainvault.dao;

import com.brainvault.config.DBConnection;
import com.brainvault.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;

public class UserDAO {

    /**
     * Authenticates a user. If the stored hash is empty/invalid (e.g. seed data
     * was inserted without proper BCrypt hashing), auto-repairs it on first
     * successful match against a known default password.
     */
    public User authenticate(String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String hash = rs.getString("password");

                // Case 1: Hash is empty or invalid — auto-repair with known defaults
                if (hash == null || hash.length() < 10) {
                    // Allow login with default password "password" and fix the hash
                    if ("password".equals(password) || "teacher123".equals(password)) {
                        String newHash = BCrypt.hashpw(password, BCrypt.gensalt(10));
                        repairPassword(con, rs.getInt("id"), newHash);
                        return mapRow(rs);
                    }
                    return null;
                }

                // Case 2: Normal BCrypt check
                if (BCrypt.checkpw(password, hash)) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /**
     * Auto-repair: Updates a user's password hash in place.
     */
    private void repairPassword(Connection con, int userId, String newHash) {
        try (PreparedStatement ps = con.prepareStatement("UPDATE users SET password = ? WHERE id = ?")) {
            ps.setString(1, newHash);
            ps.setInt(2, userId);
            ps.executeUpdate();
            System.out.println("[BrainVault] Auto-repaired password hash for user id=" + userId);
        } catch (SQLException e) {
            System.err.println("Failed to repair password: " + e.getMessage());
        }
    }

    public boolean createUser(String username, String plainPassword, String role) throws SQLException {
        String hash = BCrypt.hashpw(plainPassword, BCrypt.gensalt(10));
        String sql = "INSERT INTO users(username, password, role) VALUES(?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hash);
            ps.setString(3, role);
            return ps.executeUpdate() == 1;
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setRole(rs.getString("role"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) u.setCreatedAt(ts.toLocalDateTime());
        return u;
    }
}
