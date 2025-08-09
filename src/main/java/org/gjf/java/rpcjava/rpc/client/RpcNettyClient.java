package org.gjf.java.rpcjava.rpc.client;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.serialization.ClassResolvers;
import io.netty.handler.codec.serialization.ObjectDecoder;
import io.netty.handler.codec.serialization.ObjectEncoder;

import org.gjf.java.rpcjava.rpc.common.RpcRequest;
import org.gjf.java.rpcjava.rpc.common.RpcResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

// TCP网络通信器
public class RpcNettyClient {
    Logger logger = LoggerFactory.getLogger(RpcNettyClient.class);
    private EventLoopGroup group;
    private Bootstrap bootstrap;
    private Channel channel;
    private final String host;
    private final int port;
    // 添加成员变量
    private final Map<String, CompletableFuture<RpcResponse>> responseMap = new ConcurrentHashMap<>();
    private final RpcClientHandler clientHandler = new RpcClientHandler();

    public RpcNettyClient(String host, int port) {
        this.host = host;
        this.port = port;
        init();
    }

    private void init() {
        logger.info("初始化RpcNettyClient");
        group = new NioEventLoopGroup();
        bootstrap = new Bootstrap();
        bootstrap.group(group)
                .channel(NioSocketChannel.class)
                .option(ChannelOption.SO_KEEPALIVE, true)
                .option(ChannelOption.TCP_NODELAY, true)
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        ChannelPipeline pipeline = ch.pipeline();
                        pipeline.addLast(new ObjectEncoder());
                        pipeline.addLast(new ObjectDecoder(ClassResolvers.cacheDisabled(null)));
                        pipeline.addLast(clientHandler);
                    }
                });
    }

    public RpcResponse sendRequest(RpcRequest request) throws Exception {
        logger.info("发送请求: {}", request);

        // 1. 建立连接
        ChannelFuture future = bootstrap.connect(host, port).sync();
        channel = future.channel();

        // 2. 创建用于等待响应的CompletableFuture
        CompletableFuture<RpcResponse> responseFuture = new CompletableFuture<>();

        // 3. 调用addPendingRequest注册请求
        clientHandler.addPendingRequest(request.getRequestId(), responseFuture);

        // 4. 发送请求
        ChannelFuture sendFuture = channel.writeAndFlush(request).sync();

        // 5. 等待响应结果
        return responseFuture.get(5, TimeUnit.SECONDS);
    }


    public void close() {
        if (group != null) {
            group.shutdownGracefully();
        }
    }
}