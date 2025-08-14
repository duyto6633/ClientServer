package com.mycompany.laptrinhmang.client.handlers;

import com.google.gson.Gson;
import com.mycompany.laptrinhmang.client.utils.CryptoUtil;
import com.mycompany.laptrinhmang.shared.AESCBC;
import com.mycompany.laptrinhmang.shared.ClientMessage;
import com.mycompany.laptrinhmang.shared.OriginalMessageContent;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

import javax.swing.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.PublicKey;
import java.util.Base64;

public class SendAndReceiveMessageHandler extends SimpleChannelInboundHandler<String> {

    private static final String CLIENT_PRIVATE_KEY_FILE_PATH = "src/main/java/certs/client-private.key";
    private static final String CLIENT_PUBLIC_KEY_FILE_PATH = "src/main/java/certs/client-public.pem";
    private static final String SERVER_PUBLIC_KEY_CERT_PATH = "src/main/java/certs/server-cert.pem";

    private final Gson gson = new Gson();

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        SwingUtilities.invokeLater(() -> {
            String rawMessage = JOptionPane.showInputDialog(null,
                    "Enter domain name to check (ex: huflit.edu.vn):",
                    "Client Input",
                    JOptionPane.PLAIN_MESSAGE);

            if (rawMessage == null || rawMessage.trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Không có dữ liệu được nhập.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                ctx.close();
                return;
            }

            try {
                if (!Files.exists(Paths.get(CLIENT_PRIVATE_KEY_FILE_PATH)) ||
                        !Files.exists(Paths.get(CLIENT_PUBLIC_KEY_FILE_PATH)) ||
                        !Files.exists(Paths.get(SERVER_PUBLIC_KEY_CERT_PATH))) {
                    JOptionPane.showMessageDialog(null,
                            "Không tìm thấy file khóa hoặc chứng chỉ cần thiết.",
                            "Lỗi File", JOptionPane.ERROR_MESSAGE);
                    ctx.close();
                    return;
                }

                byte[] signatureBytes = CryptoUtil.sign(CLIENT_PRIVATE_KEY_FILE_PATH, rawMessage);
                String signatureBase64 = Base64.getEncoder().encodeToString(signatureBytes);

                String clientPublicKeyPem = CryptoUtil.publicKeyToPem(CryptoUtil.loadPublicKey(CLIENT_PUBLIC_KEY_FILE_PATH));

                OriginalMessageContent originalContent = new OriginalMessageContent(rawMessage, signatureBase64, clientPublicKeyPem);
                String originalJsonString = gson.toJson(originalContent);

                byte[] aesSessionKey = AESCBC.generateAesKey();
                byte[] aesIv = AESCBC.generateIv();
                String encryptedContentAesBase64 = AESCBC.encrypt(originalJsonString.getBytes(StandardCharsets.UTF_8), aesSessionKey, aesIv);

                PublicKey serverPublicKey = CryptoUtil.loadPublicKeyFromCert(SERVER_PUBLIC_KEY_CERT_PATH);
                byte[] encryptedAesKeyRsaBytes = CryptoUtil.encryptWithRSA(aesSessionKey, serverPublicKey);
                String encryptedAesKeyRsaBase64 = Base64.getEncoder().encodeToString(encryptedAesKeyRsaBytes);

                ClientMessage finalMessageToSend = new ClientMessage(
                        encryptedContentAesBase64,
                        encryptedAesKeyRsaBase64,
                        Base64.getEncoder().encodeToString(aesIv)
                );

                ctx.writeAndFlush(gson.toJson(finalMessageToSend) + "\n");

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Lỗi xử lý: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                ctx.close();
            }
        });
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, String msg) throws Exception {
        if (msg.startsWith("\"") && msg.endsWith("\"")) {
            msg = msg.substring(1, msg.length() - 1);
        }
        msg = msg.replace("\\n", "\n");

        StringBuilder response = new StringBuilder();

        if (msg.startsWith("VERIFICATION_SUCCESS")) {
            response.append("Xác minh thành công!\n");
            if (msg.contains("Subdomains found:")) {
                String[] parts = msg.split("\nSubdomains found:\n", 2);
                if (parts.length > 1) {
                    response.append("Các tên miền phụ:\n");
                    String[] subdomains = parts[1].split("\n");
                    for (String subdomain : subdomains) {
                        if (!subdomain.trim().isEmpty()) {
                            response.append("- ").append(subdomain.trim()).append("\n");
                        }
                    }
                } else {
                    response.append("Kết quả: ").append(msg.replace("VERIFICATION_SUCCESS", "").trim());
                }
            } else {
                response.append(msg.replace("VERIFICATION_SUCCESS", "").trim());
            }
        } else if (msg.startsWith("VERIFICATION_FAILED")) {
            response.append("Xác minh thất bại.\n");
            response.append("Lý do: ").append(msg.substring("VERIFICATION_FAILED: ".length()));
        } else {
            response.append(msg);
        }

        JOptionPane.showMessageDialog(null, response.toString(), "Phản hồi từ Server", JOptionPane.INFORMATION_MESSAGE);
        ctx.close();
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        cause.printStackTrace();
        JOptionPane.showMessageDialog(null, "Lỗi kết nối: " + cause.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        ctx.close();
    }
}