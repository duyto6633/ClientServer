package com.mycompany.laptrinhmang.shared;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

public class AESCBC {

    // Loại bỏ SECRET_KEY cứng. Key sẽ được tạo ngẫu nhiên và truyền vào.

    // Hàm mã hóa: Nhận dữ liệu (byte[]), AES key (byte[]), và IV (byte[])
    // Trả về chuỗi Base64 của dữ liệu đã mã hóa
    public static String encrypt(byte[] dataToEncrypt, byte[] aesKeyBytes, byte[] ivBytes) throws Exception {
        SecretKeySpec secretKeySpec = new SecretKeySpec(aesKeyBytes, "AES");
        IvParameterSpec ivParameterSpec = new IvParameterSpec(ivBytes);

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivParameterSpec);
        byte[] encryptedBytes = cipher.doFinal(dataToEncrypt);

        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    // Hàm giải mã: Nhận chuỗi Base64 đã mã hóa, AES key (byte[]), và IV (byte[])
    // Trả về byte[] của dữ liệu đã giải mã
    public static byte[] decrypt(String encryptedTextBase64, byte[] aesKeyBytes, byte[] ivBytes) throws Exception {
        byte[] encryptedBytes = Base64.getDecoder().decode(encryptedTextBase64);

        SecretKeySpec secretKeySpec = new SecretKeySpec(aesKeyBytes, "AES");
        IvParameterSpec ivParameterSpec = new IvParameterSpec(ivBytes);

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivParameterSpec);
        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

        return decryptedBytes;
    }

    // Hàm tiện ích: Tạo một AES Key ngẫu nhiên 256-bit (32 bytes)
    public static byte[] generateAesKey() throws Exception {
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(256);
        SecretKey secretKey = keyGen.generateKey();
        return secretKey.getEncoded();
    }

    // Hàm tiện ích: Tạo một IV ngẫu nhiên 16 bytes
    public static byte[] generateIv() {
        byte[] ivBytes = new byte[16];
        new SecureRandom().nextBytes(ivBytes);
        return ivBytes;
    }
}