package com.mycompany.laptrinhmang.server.handlers;

import com.mycompany.laptrinhmang.server.utils.SubdomainScanner;
import com.mycompany.laptrinhmang.server.utils.DatabaseManager;
import com.mycompany.laptrinhmang.client.utils.CryptoUtil;
import com.mycompany.laptrinhmang.shared.AESCBC;
import com.mycompany.laptrinhmang.shared.ClientMessage;
import com.mycompany.laptrinhmang.shared.OriginalMessageContent;
import com.google.gson.Gson;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors; // Add this import

// Server handler sẽ nhận vào JSON string từ client (vì client gửi gson.toJson(ClientMessage))
public class RequestProcessingHandler extends SimpleChannelInboundHandler<String> {

    private static final String SERVER_PRIVATE_KEY_FILE_PATH = "src/main/java/certs/server-private.key";
    private final Gson gson = new Gson();

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, String jsonMessage) throws Exception {
        System.out.println("\n--- Server Received Message ---");
        System.out.println("Raw JSON received (first 200 chars): " + jsonMessage.substring(0, Math.min(jsonMessage.length(), 200)) + "...");

        String response;

        try {
            ClientMessage receivedEncryptedMessage = gson.fromJson(jsonMessage, ClientMessage.class);

            PrivateKey serverPrivateKey = CryptoUtil.loadPrivateKey(SERVER_PRIVATE_KEY_FILE_PATH);

            byte[] encryptedAesKeyRsaBytes = Base64.getDecoder().decode(receivedEncryptedMessage.getEncryptedAesKeyRsaBase64());
            byte[] decryptedAesKeyBytes = CryptoUtil.decryptWithRSA(encryptedAesKeyRsaBytes, serverPrivateKey);
            System.out.println("AES Session Key đã giải mã (Base64, for debug): " + Base64.getEncoder().encodeToString(decryptedAesKeyBytes));

            byte[] aesIvForContent = Base64.getDecoder().decode(receivedEncryptedMessage.getAesIvBase64());
            byte[] decryptedOriginalJsonBytes = AESCBC.decrypt(
                receivedEncryptedMessage.getEncryptedContentAesBase64(),
                decryptedAesKeyBytes,
                aesIvForContent
            );
            String originalJsonString = new String(decryptedOriginalJsonBytes, StandardCharsets.UTF_8);
            System.out.println("Decrypted Original JSON String (first 200 chars): " + originalJsonString.substring(0, Math.min(originalJsonString.length(), 200)) + "...");

            OriginalMessageContent originalContent = gson.fromJson(originalJsonString, OriginalMessageContent.class);

            String domainToScan = originalContent.getRawMessage();
            byte[] signatureFromClient = Base64.getDecoder().decode(originalContent.getSignatureBase64());
            String clientPublicKeyPem = originalContent.getClientPublicKeyPemBase64();

            System.out.println("Decrypted Raw Message (Domain to Scan): " + domainToScan);

            String clientId = generateClientId(clientPublicKeyPem);

            boolean isSignatureValid = CryptoUtil.verify(clientPublicKeyPem, domainToScan, signatureFromClient);

            if (isSignatureValid) {
                System.out.println("Signature Verification: SUCCESS");

                boolean savedToDb = DatabaseManager.saveOrUpdateClientKey(clientId, clientPublicKeyPem, receivedEncryptedMessage.getAesIvBase64());
                if (savedToDb) {
                    System.out.println("Client Public Key and IV saved/updated to database for client_id: " + clientId);
                } else {
                    System.err.println("Failed to save/update Client Public Key and IV to database for client_id: " + clientId);
                }

                if (domainToScan != null && !domainToScan.trim().isEmpty()) {
                    System.out.println("Đang thực hiện quét subdomain cho: " + domainToScan + "...");
                    SubdomainScanner scanner = new SubdomainScanner();
                    List<String> foundSubdomainsList = scanner.scanSubdomains(domainToScan);

                    // --- START MODIFICATION ---
                    if (!foundSubdomainsList.isEmpty()) {
                        // Join all subdomains with a newline to form a single block
                        String subdomainsString = foundSubdomainsList.stream()
                                .collect(Collectors.joining("\n"));
                        response = "VERIFICATION_SUCCESS\nSubdomains found:\n" + subdomainsString;
                    } else {
                        response = "VERIFICATION_SUCCESS\nNo subdomains found for " + domainToScan + ".";
                    }
                    // --- END MODIFICATION ---

                } else {
                    response = "VERIFICATION_SUCCESS\nDomain to scan is empty.";
                }

            } else {
                response = "VERIFICATION_FAILED: Signature mismatch.";
                System.out.println(response);
            }
        } catch (Exception e) {
            System.err.println("Error processing message: " + e.getMessage());
            e.printStackTrace();
            response = "VERIFICATION_FAILED: Server error during processing. " + e.getMessage();
        }
        System.out.println("Server responding: " + response);
        ctx.writeAndFlush(response + "\n");
        System.out.println("---------------------------------");
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        cause.printStackTrace();
        ctx.close();
    }

    private String generateClientId(String publicKeyPem) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(publicKeyPem.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (Exception e) {
            System.err.println("Error generating client ID: " + e.getMessage());
            return "UNKNOWN_CLIENT_" + System.currentTimeMillis();
        }
    }
}