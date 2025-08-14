package com.mycompany.laptrinhmang.server;

import com.mycompany.laptrinhmang.server.handlers.RequestProcessingHandler;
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

public class ServerChannelInitializer extends ChannelInitializer<SocketChannel> {
    private final boolean startTls;
    private final SslContext sslContext;

    public ServerChannelInitializer(SslContext sslContext, boolean startTls) {
        this.startTls = startTls;
        this.sslContext = sslContext;
    }

    @Override
    protected void initChannel(SocketChannel socketChannel) throws Exception {
        ChannelPipeline p = socketChannel.pipeline();

        if (startTls) {
            SSLEngine sslEngine = sslContext.newEngine(socketChannel.alloc());
            p.addLast("ssl", new SslHandler(sslEngine));
        }

        // Add a frame decoder to handle message boundaries (JSON objects can be long)
        // We assume each JSON message is terminated by a newline.
        p.addLast("framer", new DelimiterBasedFrameDecoder(8192, Delimiters.lineDelimiter()));

        // Decodes ByteBuf to String (UTF-8 by default in StringDecoder, but explicit is good)
        p.addLast("stringDecoder", new StringDecoder(StandardCharsets.UTF_8));

        // Encodes String to ByteBuf (UTF-8 by default in StringEncoder, but explicit is good)
        p.addLast("stringEncoder", new StringEncoder(StandardCharsets.UTF_8));

        // The RequestProcessingHandler now expects a String (JSON) as input
        p.addLast("requestProcessingHandler", new RequestProcessingHandler());
    }
}