package org.gjf.java.rpcjava.rpc.client;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.gjf.java.rpcjava.rpc.common.RpcResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;


@ChannelHandler.Sharable
public class RpcClientHandler extends SimpleChannelInboundHandler<RpcResponse> {
    private static final Logger logger = LoggerFactory.getLogger(RpcClientHandler.class);

    // 存储请求ID与对应CompletableFuture的映射关系
    private final Map<String, CompletableFuture<RpcResponse>> pendingRequests = new ConcurrentHashMap<>();

    /**
     * 添加待处理的请求
     *
     * @param requestId 请求ID
     * @param future    CompletableFuture
     */
    public void addPendingRequest(String requestId, CompletableFuture<RpcResponse> future) {
        pendingRequests.put(requestId, future);
    }

    /**
     * 处理服务器返回的响应
     *
     * @param ctx      ChannelHandlerContext
     * @param response 服务器返回的RpcResponse
     */
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RpcResponse response) throws Exception {
        logger.info("接收到服务器响应: {}", response);

        String requestId = response.getRequestId();
        CompletableFuture<RpcResponse> future = pendingRequests.remove(requestId);

        if (future != null) {
            // 完成future，将响应结果传递给等待的线程
            future.complete(response);
        } else {
            logger.warn("未找到对应的请求future，可能已超时或已处理，requestId: {}", requestId);
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        logger.error("客户端处理异常", cause);
        ctx.close();
    }
}

