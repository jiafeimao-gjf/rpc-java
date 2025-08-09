package org.gjf.java.rpcjava.rpc2.client;

import org.gjf.java.rpcjava.rpc2.io.RpcRequest;
import org.gjf.java.rpcjava.rpc2.io.RpcResponse;
import org.gjf.java.rpcjava.rpc2.utils.SerializationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * RPC客户端类，用于与远程服务进行通信。
 * 提供服务地址配置、远程方法调用、连接管理等功能。
 */
public class RpcClient {
    private static final Logger logger = LoggerFactory.getLogger(RpcClient.class);

    // 连接池：缓存已建立的Socket连接
    private final Map<String, SocketChannel> connectionPool = new ConcurrentHashMap<>();

    // 服务地址映射：存储服务名称到服务地址的映射关系
    private final Map<String, String> serviceAddressMap = new ConcurrentHashMap<>();

    /**
     * 设置服务地址
     *
     * @param serviceName 服务名称
     * @param address     服务地址，格式为 host:port
     */
    public void setServiceAddress(String serviceName, String address) {
        serviceAddressMap.put(serviceName, address);
        getConnection(serviceAddressMap.get(serviceName));
        logger.info("Set service address - {} -> {}", serviceName, address);
    }

    /**
     * 发送RPC请求并接收响应
     *
     * @param request RPC请求对象
     * @return 远程方法调用结果
     */
    public Object call(RpcRequest request) {
        int bytesRead = 0;
        ByteBuffer responseBuffer = ByteBuffer.allocate(1024 * 1024); // 1MB缓冲区

        try {
            // 序列化请求
            byte[] requestBytes = SerializationUtil.serialize(request);
            SocketChannel socketChannel = getConnection(serviceAddressMap.get(request.getServiceName()));
            // 检查连接状态
            if (!socketChannel.isOpen() || !socketChannel.isConnected()) {
                throw new RuntimeException("与服务端的连接已断开");
            }
            // 发送请求（增加重试机制）
            ByteBuffer buffer = ByteBuffer.wrap(requestBytes);
            socketChannel.write(buffer);

            // 等待响应（增加超时机制）

            // 设置超时时间（例如5秒）
            long startTime = System.currentTimeMillis();
            long timeout = 5000; // 5秒超时

            // 循环读取响应数据直到超时或读取到数据
            while (bytesRead == 0 && (System.currentTimeMillis() - startTime) < timeout) {
                bytesRead = socketChannel.read(responseBuffer);
                if (bytesRead == 0) {
                    // 等待一小段时间再重试
                    Thread.sleep(10);
                }
            }
        } catch (Exception e) {
            logger.error("Client call error", e);
            throw new RuntimeException("Client call error", e);
        }

        if (bytesRead > 0) {
            responseBuffer.flip();
            byte[] responseData = new byte[responseBuffer.remaining()];
            responseBuffer.get(responseData);

            RpcResponse response = SerializationUtil.deserialize(responseData, RpcResponse.class);
            if (response.isSuccess()) {
                logger.info("Received response: {}", response);
                return response.getResult();
            } else {
                throw new RuntimeException("RPC调用失败: " + response.getError());
            }
        } else {
            // 超时后可以尝试重试
            throw new RuntimeException("接收响应超时，未收到服务端响应");
        }
    }

    /**
     * 调用远程方法
     *
     * @param serviceName     服务名称
     * @param methodName      方法名称
     * @param returnType      返回值类型
     * @param parameterTypes  参数类型数组
     * @param parameters      参数值数组
     * @param <T>             返回值泛型类型
     * @return 远程方法调用结果
     */
    @SuppressWarnings("unchecked")
    public <T> T call(String serviceName, String methodName,
                      Class<T> returnType, Class<?>[] parameterTypes, Object... parameters) {

        // 构造请求
        RpcRequest request = new RpcRequest(serviceName, methodName, parameterTypes, parameters);

        return (T) call(request);
    }

    /**
     * 获取连接
     *
     * @param address 服务地址，格式为 host:port
     * @return SocketChannel连接对象
     */
    private SocketChannel getConnection(String address) {
        // 简单的连接池实现，实际项目中需要更复杂的管理
        if (connectionPool.containsKey(address)) {
            return connectionPool.get(address);
        }
        SocketChannel channel = null;
        try {
            String[] parts = address.split(":");
            String host = parts[0];
            int port = Integer.parseInt(parts[1]);

            channel = SocketChannel.open();
            channel.configureBlocking(false);
            channel.connect(new InetSocketAddress(host, port));

            // 等待连接完成
            while (!channel.finishConnect()) {
                try {
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            logger.error("Failed to connect to {}: {}", address, e.getMessage());
            throw new RuntimeException("Failed to connect to " + address, e);
        }

        connectionPool.put(address, channel);
        logger.info("Connected to {}", address);
        return channel;
    }

    /**
     * 动态代理生成器 - 用于创建服务接口的代理对象
     *
     * @param serviceInterface 服务接口类
     * @param <T>              接口泛型类型
     * @return 代理对象实例
     */
    public <T> T getProxy(Class<T> serviceInterface) {
        return (T) Proxy.newProxyInstance(
                serviceInterface.getClassLoader(),
                new Class[]{serviceInterface},
                (proxy, method, args) -> {
                    // 构造请求参数
                    String serviceName = serviceInterface.getSimpleName();
                    String methodName = method.getName();
                    Class<?>[] parameterTypes = method.getParameterTypes();

                    return call(serviceName, methodName, method.getReturnType(),
                            parameterTypes, args);
                }
        );
    }
}
