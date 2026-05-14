package com.brainvault;

import org.mindrot.jbcrypt.BCrypt;

/**
 * One-time utility to generate a BCrypt hash and update the admin user.
 */
public class HashUtil {
    public static void main(String[] args) {
        String hash = BCrypt.hashpw("password", BCrypt.gensalt(10));
        System.out.println("HASH=" + hash);

        // Also generate for teacher1
        String hash2 = BCrypt.hashpw("teacher123", BCrypt.gensalt(10));
        System.out.println("HASH2=" + hash2);

        // Update database directly
        try (var con = com.brainvault.config.DBConnection.getConnection();
             var ps1 = con.prepareStatement("UPDATE users SET password = ? WHERE username = 'admin'");
             var ps2 = con.prepareStatement("UPDATE users SET password = ? WHERE username = 'teacher1'")) {
            ps1.setString(1, hash);
            ps1.executeUpdate();
            ps2.setString(1, hash2);
            ps2.executeUpdate();
            System.out.println("Database updated successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
