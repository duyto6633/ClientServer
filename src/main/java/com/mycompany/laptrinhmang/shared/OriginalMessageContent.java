package com.mycompany.laptrinhmang.shared;

public class OriginalMessageContent {
    private String rawMessage;
    private String signatureBase64;
    private String clientPublicKeyPemBase64; // Public Key của client (dạng PEM string)

    public OriginalMessageContent() {
    }

    public OriginalMessageContent(String rawMessage, String signatureBase64, String clientPublicKeyPemBase64) {
        this.rawMessage = rawMessage;
        this.signatureBase64 = signatureBase64;
        this.clientPublicKeyPemBase64 = clientPublicKeyPemBase64;
    }

    // Getters
    public String getRawMessage() {
        return rawMessage;
    }

    public String getSignatureBase64() {
        return signatureBase64;
    }

    public String getClientPublicKeyPemBase64() {
        return clientPublicKeyPemBase64;
    }

    // Setters (nếu cần)
    public void setRawMessage(String rawMessage) {
        this.rawMessage = rawMessage;
    }

    public void setSignatureBase64(String signatureBase64) {
        this.signatureBase64 = signatureBase64;
    }

    public void setClientPublicKeyPemBase64(String clientPublicKeyPemBase64) {
        this.clientPublicKeyPemBase64 = clientPublicKeyPemBase64;
    }
}