package com.mycompany.laptrinhmang.server.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;

public class DatabaseManager {

        private static final String DB_URL = "jdbc:mysql://localhost:3306/subdomain";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "2004";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found!");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    public static boolean saveOrUpdateClientKey(String clientId, String publicKeyPem, String aesIvBase64) {
        String insertSql = "INSERT INTO client_keys (client_id, public_key_pem, aes_iv_base64) VALUES (?, ?, ?) " +
                           "ON DUPLICATE KEY UPDATE public_key_pem = ?, aes_iv_base64 = ?, received_at = CURRENT_TIMESTAMP;";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(insertSql)) {

            pstmt.setString(1, clientId);
            pstmt.setString(2, publicKeyPem);
            pstmt.setString(3, aesIvBase64);
            pstmt.setString(4, publicKeyPem);
            pstmt.setString(5, aesIvBase64);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error saving client key to database: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public static String[] getClientKey(String clientId) {
        String selectSql = "SELECT public_key_pem, aes_iv_base64 FROM client_keys WHERE client_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(selectSql)) {

            pstmt.setString(1, clientId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String publicKeyPem = rs.getString("public_key_pem");
                String aesIvBase64 = rs.getString("aes_iv_base64");
                return new String[]{publicKeyPem, aesIvBase64};
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving client key from database: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public static void main(String[] args) {
        String testClientId = "ahkhoa204";
        String testPublicKey = "-----BEGIN PUBLIC KEY-----\n...\n-----END PUBLIC KEY-----";
        String testIv = "A1B2C3D4E5F6G7H8I9F10G";

        if (saveOrUpdateClientKey(testClientId, testPublicKey, testIv)) {
            System.out.println("Test client key saved/updated successfully.");
        } else {
            System.out.println("Failed to save/update test client key.");
        }

        String[] retrievedKey = getClientKey(testClientId);
        if (retrievedKey != null) {
            System.out.println("Retrieved Public Key: " + retrievedKey[0].substring(0, 30) + "...");
            System.out.println("Retrieved IV: " + retrievedKey[1]);
        } else {
            System.out.println("Client key not found for ID: " + testClientId);
        }
    }
}