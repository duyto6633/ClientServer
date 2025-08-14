package com.mycompany.laptrinhmang;

import com.mycompany.laptrinhmang.server.ServerChannelInitializer;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;

import java.io.File;
import java.net.InetSocketAddress;

public class Server {
    public static void main(String[] args) throws Exception {
        int port = 2004;
        start(port);
    }

    public static void start(int port) throws Exception {
        EventLoopGroup group = new NioEventLoopGroup();

        File cert = new File("src/main/java/certs/server-cert.pem");
        File privateKey = new File("src/main/java/certs/server-private.key");

        if (!cert.exists()) {
            System.err.println("ERROR: Server certificate file not found at " + cert.getAbsolutePath());
            System.err.println("Please create 'server-cert.pem' and 'server-private.key' in the 'certs' folder " +
                               "or update the file paths in Server.java.");
            return;
        }
        if (!privateKey.exists()) {
            System.err.println("ERROR: Server private key file not found at " + privateKey.getAbsolutePath());
            System.err.println("Please create 'server-cert.pem' and 'server-private.key' in the 'certs' folder " +
                               "or update the file paths in Server.java.");
            return;
        }


        SslContext sslContext = SslContextBuilder
                .forServer(cert, privateKey)
                .build();
        try {
            ServerBootstrap serverBootstrap = new ServerBootstrap();
            serverBootstrap.group(group)
                    .channel(NioServerSocketChannel.class)
                    .localAddress(new InetSocketAddress(port))
                    .childHandler(new ServerChannelInitializer(sslContext, true));

            ChannelFuture channelFuture = serverBootstrap.bind().sync();
            System.out.println("Server started on port " + port + " with TLS.");
            channelFuture.channel().closeFuture().sync();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            group.shutdownGracefully().sync();
        }
    }
}