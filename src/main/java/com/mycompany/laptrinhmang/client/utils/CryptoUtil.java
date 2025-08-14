package com.mycompany.laptrinhmang.client.utils; // Có thể di chuyển sang package shared.utils nếu bạn muốn dùng ở cả server

import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import javax.crypto.Cipher; // <-- Thêm import này

public class CryptoUtil { // Đổi tên class để phản ánh các hàm RSA mới

    // --- Hàm tải khóa ---
    public static PrivateKey loadPrivateKey(String filePath) throws Exception {
        String keyPem = new String(Files.readAllBytes(Paths.get(filePath)), StandardCharsets.UTF_8);
        keyPem = keyPem.replace("-----BEGIN PRIVATE KEY-----", "")
                       .replace("-----END PRIVATE KEY-----", "")
                       .replaceAll("\\s", "");
        byte[] keyBytes = Base64.getDecoder().decode(keyPem);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return kf.generatePrivate(spec);
    }

    public static PublicKey loadPublicKey(String filePath) throws Exception {
        String keyPem = new String(Files.readAllBytes(Paths.get(filePath)), StandardCharsets.UTF_8);
        keyPem = keyPem.replace("-----BEGIN PUBLIC KEY-----", "")
                       .replace("-----END PUBLIC KEY-----", "")
                       .replaceAll("\\s", "");
        byte[] keyBytes = Base64.getDecoder().decode(keyPem);
        X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return kf.generatePublic(spec);
    }

    // Hàm này dùng để tải Public Key của Server từ file chứng chỉ (Certificate)
    public static PublicKey loadPublicKeyFromCert(String certFilePath) throws Exception {
        try (FileInputStream fis = new FileInputStream(certFilePath)) {
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            X509Certificate cert = (X509Certificate) cf.generateCertificate(fis);
            return cert.getPublicKey();
        }
    }

    // --- Hàm ký/xác minh chữ ký ---
    public static byte[] sign(String privateKeyFilePath, String data) throws Exception {
        PrivateKey privateKey = loadPrivateKey(privateKeyFilePath);
        Signature rsa = Signature.getInstance("SHA256withRSA");
        rsa.initSign(privateKey);
        rsa.update(data.getBytes(StandardCharsets.UTF_8));
        return rsa.sign();
    }

    public static boolean verify(String publicKeyPem, String data, byte[] signature) throws Exception {
        PublicKey publicKey = pemToPublicKey(publicKeyPem);
        Signature rsa = Signature.getInstance("SHA256withRSA");
        rsa.initVerify(publicKey);
        rsa.update(data.getBytes(StandardCharsets.UTF_8));
        return rsa.verify(signature);
    }

    // --- Hàm mã hóa/giải mã RSA (cho AES Key) ---
    // Nên dùng padding an toàn hơn như OAEP. Yêu cầu Bouncy Castle provider hoặc Java 8+.
    public static byte[] encryptWithRSA(byte[] data, PublicKey publicKey) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        return cipher.doFinal(data);
    }

    public static byte[] decryptWithRSA(byte[] encryptedData, PrivateKey privateKey) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
        cipher.init(Cipher.DECRYPT_MODE, privateKey);
        return cipher.doFinal(encryptedData);
    }

    // --- Hàm tiện ích cho Public Key PEM ---
    public static String publicKeyToPem(PublicKey publicKey) {
        String publicKeyPem = Base64.getEncoder().encodeToString(publicKey.getEncoded());
        return "-----BEGIN PUBLIC KEY-----\n" + publicKeyPem + "\n-----END PUBLIC KEY-----\n";
    }

    public static PublicKey pemToPublicKey(String publicKeyPem) throws Exception {
        publicKeyPem = publicKeyPem.replace("-----BEGIN PUBLIC KEY-----", "")
                                   .replace("-----END PUBLIC KEY-----", "")
                                   .replaceAll("\\s", "");
        byte[] keyBytes = Base64.getDecoder().decode(publicKeyPem);
        X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return kf.generatePublic(spec);
    }
}