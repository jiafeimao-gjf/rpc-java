package org.gjf.java.rpcjava.rpc.client;

import org.gjf.java.rpcjava.rpc.common.RpcRequest;
import org.gjf.java.rpcjava.rpc.common.RpcResponse;
import org.slf4j.Logger;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.UUID;

// 动态代理处理器
public class RpcInvocationHandler implements InvocationHandler {
    Logger logger = org.slf4j.LoggerFactory.getLogger(RpcInvocationHandler.class);

    private final String host;
    private final int port;

    public RpcInvocationHandler(String host, int port) {
        this.host = host;
        this.port = port;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // 创建RPC请求
        logger.info("Invoking method: {} with args: {}", method.getName(), args);
        RpcRequest request = new RpcRequest();
        request.setRequestId(UUID.randomUUID().toString());
        request.setServiceName(method.getDeclaringClass().getName());
        request.setMethodName(method.getName());
        request.setParameterTypes(method.getParameterTypes());
        request.setParameters(args);

        // 发送请求
        RpcNettyClient client = RpcClient.getClient(host, port);
        RpcResponse response = client.sendRequest(request);

        if (response.isSuccess()) {
            return response.getResult();
        } else {
            throw new RuntimeException("RPC call failed: " + response.getErrorMessage());
        }
    }
}

