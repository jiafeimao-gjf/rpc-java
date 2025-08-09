package org.gjf.java.rpcjava.rpc.client;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// RPC客户端
public class RpcClient {
    static Logger logger = LoggerFactory.getLogger(RpcClient.class);
    private static final Map<String, RpcNettyClient> clientMap = new ConcurrentHashMap<>();

    public static <T> T getProxy(Class<T> interfaceClass, String host, int port) {
        return (T) Proxy.newProxyInstance(
                interfaceClass.getClassLoader(),
                new Class[]{interfaceClass},
                new RpcInvocationHandler(host, port)
        );
    }

    static RpcNettyClient getClient(String host, int port) {
        String key = host + ":" + port;
        logger.info("Get RpcNettyClient for {}", key);
        return clientMap.computeIfAbsent(key, k -> new RpcNettyClient(host, port));
    }
}
