package org.gjf.java.rpcjava.rpc.server;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.serialization.ClassResolvers;
import io.netty.handler.codec.serialization.ObjectDecoder;
import io.netty.handler.codec.serialization.ObjectEncoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// 服务提供者
public class RpcServer {
    Logger logger = LoggerFactory.getLogger(RpcServer.class);
    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;
    private ServerBootstrap bootstrap;
    private int port;

    public RpcServer(int port) {
        this.port = port;
        init();
    }

    private void init() {
        logger.info("RPC Server initializing...");
        bossGroup = new NioEventLoopGroup(1);
        workerGroup = new NioEventLoopGroup();

        bootstrap = new ServerBootstrap();
        bootstrap.group(bossGroup, workerGroup)
                .channel(NioServerSocketChannel.class)
                .option(ChannelOption.SO_BACKLOG, 128)
                .childOption(ChannelOption.SO_KEEPALIVE, true)
                .childHandler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) throws Exception {
                        ChannelPipeline pipeline = ch.pipeline();
                        pipeline.addLast(new ObjectEncoder());
                        pipeline.addLast(new ObjectDecoder(ClassResolvers.cacheDisabled(null)));
                        pipeline.addLast(new RpcServerHandler());
                    }
                });
    }

    public void start() throws InterruptedException {
        ChannelFuture future = bootstrap.bind(port).sync();
        logger.info("RPC Server started on port {}", port);
        future.channel().closeFuture().sync();
    }

    public void stop() {
        logger.info("RPC Server stopped");
        bossGroup.shutdownGracefully();
        workerGroup.shutdownGracefully();
    }
}
