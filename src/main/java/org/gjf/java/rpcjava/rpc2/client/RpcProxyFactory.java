package org.gjf.java.rpcjava.rpc2.client;

import java.lang.reflect.Proxy;

// 动态代理工厂类
public class RpcProxyFactory {

    private static final RpcClient rpcClient = new RpcClient();

    /**
     * 创建服务代理
     */
    public static <T> T createProxy(Class<T> serviceInterface, String serverAddress) {
        // 设置服务地址
        rpcClient.setServiceAddress(serviceInterface.getSimpleName(), serverAddress);

        // 使用动态代理创建实例
        return (T) Proxy.newProxyInstance(
                serviceInterface.getClassLoader(),
                new Class[]{serviceInterface},
                (proxy, method, args) -> {
                    String serviceName = serviceInterface.getSimpleName();
                    String methodName = method.getName();
                    Class<?>[] parameterTypes = method.getParameterTypes();

                    // 调用RPC客户端方法
                    return rpcClient.call(serviceName, methodName,
                            method.getReturnType(), parameterTypes, args);
                }
        );
    }

    /**
     * 获取代理实例（简化版本）
     */
    public static <T> T getProxy(Class<T> serviceInterface) {
        return rpcClient.getProxy(serviceInterface);
    }
}
