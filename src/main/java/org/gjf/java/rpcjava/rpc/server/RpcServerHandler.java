package org.gjf.java.rpcjava.rpc.server;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import org.apache.logging.log4j.Logger;
import org.gjf.java.rpcjava.rpc.common.RpcRequest;
import org.gjf.java.rpcjava.rpc.common.RpcResponse;

import java.lang.reflect.Method;

// 服务端处理器
public class RpcServerHandler extends ChannelInboundHandlerAdapter {
    Logger logger = org.apache.logging.log4j.LogManager.getLogger(RpcServerHandler.class);
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof RpcRequest request) {
            RpcResponse response = handleRequest(request);
            ctx.writeAndFlush(response).sync();
        }
    }

    private RpcResponse handleRequest(RpcRequest request) {
        logger.info("Received request: " + request);
        RpcResponse response = new RpcResponse();
        response.setRequestId(request.getRequestId());

        try {
            Object service = ServiceRegistry.getService(request.getServiceName());
            if (service == null) {
                throw new RuntimeException("Service not found: " + request.getServiceName());
            }

            Method method = service.getClass().getMethod(
                    request.getMethodName(),
                    request.getParameterTypes()
            );

            Object result = method.invoke(service, request.getParameters());
            response.setSuccess(true);
            response.setResult(result);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setErrorMessage(e.getMessage());
        }

        return response;
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        cause.printStackTrace();
        ctx.close();
    }
}
