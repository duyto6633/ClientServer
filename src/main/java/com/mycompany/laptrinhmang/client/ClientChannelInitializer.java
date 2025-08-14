package com.mycompany.laptrinhmang.client;

import com.mycompany.laptrinhmang.client.handlers.SendAndReceiveMessageHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.DelimiterBasedFrameDecoder; // Import this
import io.netty.handler.codec.Delimiters; // Import this
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslHandler;

import javax.net.ssl.SSLEngine;
import java.nio.charset.StandardCharsets; // Import this

public class ClientChannelInitializer extends ChannelInitializer<SocketChannel> {
    private final boolean startTls;
    private final SslContext sslContext;

    public ClientChannelInitializer(SslContext sslContext, boolean startTls) {
        this.startTls = startTls;
        this.sslContext = sslContext;
    }

    public ClientChannelInitializer(SslContext sslContext, SendAndReceiveMessageHandler handler) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    protected void initChannel(SocketChannel socketChannel) throws Exception {
        ChannelPipeline p = socketChannel.pipeline();

        if (startTls) {
            SSLEngine sslEngine = sslContext.newEngine(socketChannel.alloc());
            sslEngine.setUseClientMode(true); // Crucial for client-side SSL
            p.addLast("ssl", new SslHandler(sslEngine));
        }

        // Encoder to send String (JSON) messages to the server
        p.addLast("stringEncoder", new StringEncoder(StandardCharsets.UTF_8));

        // Decoder to read String responses from the server.
        // Needs a frame decoder to ensure complete lines are passed.
        p.addLast("framer", new DelimiterBasedFrameDecoder(8192, Delimiters.lineDelimiter()));
        p.addLast("stringDecoder", new StringDecoder(StandardCharsets.UTF_8));

        // The SendAndReceiveMessageHandler now expects and sends Strings
        p.addLast("sendAndReceiveHandler", new SendAndReceiveMessageHandler());
    }
}