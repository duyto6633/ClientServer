package com.mycompany.laptrinhmang.shared;

// ClientMessage này chỉ chứa các trường của tin nhắn ĐÃ MÃ HÓA
public class ClientMessage {
    private String encryptedContentAesBase64;  // Nội dung JSON gốc (OriginalMessageContent) đã mã hóa AES, Base64
    private String encryptedAesKeyRsaBase64;   // AES Session Key đã mã hóa bằng Public Key của Server (RSA), Base64
    private String aesIvBase64;                // IV dùng cho mã hóa AES của encryptedContentAesBase64, Base64

    public ClientMessage() {
    }

    public ClientMessage(String encryptedContentAesBase64, String encryptedAesKeyRsaBase64, String aesIvBase64) {
        this.encryptedContentAesBase64 = encryptedContentAesBase64;
        this.encryptedAesKeyRsaBase64 = encryptedAesKeyRsaBase64;
        this.aesIvBase64 = aesIvBase64;
    }

    // Getters
    public String getEncryptedContentAesBase64() {
        return encryptedContentAesBase64;
    }

    public String getEncryptedAesKeyRsaBase64() {
        return encryptedAesKeyRsaBase64;
    }

    public String getAesIvBase64() {
        return aesIvBase64;
    }

    // Setters
    public void setEncryptedContentAesBase64(String encryptedContentAesBase64) {
        this.encryptedContentAesBase64 = encryptedContentAesBase64;
    }

    public void setEncryptedAesKeyRsaBase64(String encryptedAesKeyRsaBase64) {
        this.encryptedAesKeyRsaBase64 = encryptedAesKeyRsaBase64;
    }

    public void setAesIvBase64(String aesIvBase64) {
        this.aesIvBase64 = aesIvBase64;
    }
}