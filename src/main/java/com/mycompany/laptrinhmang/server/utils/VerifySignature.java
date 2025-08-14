package com.mycompany.laptrinhmang.server.utils;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public class VerifySignature {
    public static boolean verify(String publicKeyPEMString, String message, byte[] signatureFromClient) throws Exception {

        String publicKeyPEM = publicKeyPEMString.replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", ""); // Loại bỏ tất cả khoảng trắng, bao gồm xuống dòng

        byte[] publicKeyPEMBytes = Base64.getDecoder().decode(publicKeyPEM);

        X509EncodedKeySpec publicKeySpec = new X509EncodedKeySpec(publicKeyPEMBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PublicKey publicKey = keyFactory.generatePublic(publicKeySpec);

        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initVerify(publicKey);
        signature.update(message.getBytes());

        return signature.verify(signatureFromClient);
    }
}