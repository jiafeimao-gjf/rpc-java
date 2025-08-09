package org.gjf.java.rpcjava.rpc2.server;

import org.gjf.java.rpcjava.rpc2.io.RpcRequest;
import org.gjf.java.rpcjava.rpc2.io.RpcResponse;
import org.gjf.java.rpcjava.rpc2.utils.SerializationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.lang.reflect.Method;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * RPC服务端实现类，用于接收客户端请求并调用本地服务方法。
 * 使用NIO非阻塞模型处理多个客户端连接。
 */
public class RpcServer {
    private static final Logger logger = LoggerFactory.getLogger(RpcServer.class);

    // 存储服务映射关系：服务名 -> 实现类
    private static final Map<String, Object> serviceMap = new ConcurrentHashMap<>();

    // TCP服务器
    private final ServerSocketChannel serverSocketChannel;
    private final Selector selector;

    /**
     * 构造函数，初始化服务器Socket通道和选择器
     * 配置为非阻塞模式，并注册ACCEPT事件
     *
     * @throws RuntimeException 当初始化失败时抛出运行时异常
     */
    public RpcServer() {
        try {
            // 创建选择器和通道
            this.selector = Selector.open();
            this.serverSocketChannel = ServerSocketChannel.open();
            this.serverSocketChannel.configureBlocking(false);
            this.serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);
        } catch (IOException e) {
            logger.error("Failed to initialize server", e);
            throw new RuntimeException("Server initialization failed", e);
        }
    }

    /**
     * 注册服务到服务映射表中
     *
     * @param serviceName 服务名称
     * @param serviceImpl 服务实现类实例
     */
    public void registerService(String serviceName, Object serviceImpl) {
        serviceMap.put(serviceName, serviceImpl);
        logger.info("Registered service: {}", serviceName);
    }

    /**
     * 启动RPC服务器，绑定指定端口并开始监听客户端连接
     *
     * @param port 服务器监听的端口号
     */
    public void start(int port) {
        try {
            serverSocketChannel.socket().bind(new InetSocketAddress(port));
            logger.info("RPC Server started on port: {}", port);

            // 主循环：监听并处理IO事件
            while (true) {
                int readyChannels = selector.select();
                if (readyChannels == 0) continue;

                Set<SelectionKey> selectedKeys = selector.selectedKeys();
                Iterator<SelectionKey> keyIterator = selectedKeys.iterator();

                while (keyIterator.hasNext()) {
                    SelectionKey key = keyIterator.next();
                    keyIterator.remove();

                    if (key.isAcceptable()) {
                        handleAccept(key);
                    } else if (key.isReadable()) {
                        handleRead(key);
                    }
                }
            }
        } catch (IOException e) {
            logger.error("Server error", e);
        }
    }

    /**
     * 处理客户端连接请求
     *
     * @param key SelectionKey对象，表示一个已就绪的通道
     * @throws IOException 当IO操作失败时抛出
     */
    private void handleAccept(SelectionKey key) throws IOException {
        ServerSocketChannel serverChannel = (ServerSocketChannel) key.channel();
        SocketChannel clientChannel = serverChannel.accept();

        if (clientChannel != null) {
            clientChannel.configureBlocking(false);
            clientChannel.register(selector, SelectionKey.OP_READ);
            logger.info("Client connected: {}", clientChannel.getRemoteAddress());
        }
    }

    /**
     * 处理客户端读取请求数据
     *
     * @param key SelectionKey对象，表示一个已就绪的通道
     * @throws IOException 当IO操作失败时抛出
     */
    private void handleRead(SelectionKey key) throws IOException {
        SocketChannel channel = (SocketChannel) key.channel();

        try {
            // 读取数据
            ByteBuffer buffer = ByteBuffer.allocate(1024 * 1024);
            int bytesRead = channel.read(buffer);

            // 检查连接是否已经关闭
            if (bytesRead == -1) {
                logger.info("客户端连接已关闭: {}", channel.getRemoteAddress());
                key.cancel();
                channel.close();
                return;
            }

            if (bytesRead > 0) {
                buffer.flip();
                byte[] data = new byte[buffer.remaining()];
                buffer.get(data);

                RpcRequest request = new RpcRequest();
                try {
                    // 反序列化请求
                    request = SerializationUtil.deserialize(data, RpcRequest.class);
                    logger.info("Received request: {} from {}",
                            request.getMethodName(), channel.getRemoteAddress());

                    handleRequest(channel, request);
                } catch (Exception e) {
                    logger.error("反序列化请求失败", e);
                    // 可以选择关闭连接或发送错误响应
                    key.cancel();
                    channel.close();
                    throw new RuntimeException("处理请求时发生异常", e);

                }
            }
        } catch (IOException e) {
            // 捕获连接重置等IO异常
            if (e instanceof java.net.SocketException && e.getMessage().contains("Connection reset")) {
                logger.info("客户端连接重置: {}", channel.getRemoteAddress());
            } else {
                logger.error("读取客户端数据时发生IO异常: {}", channel.getRemoteAddress(), e);
            }
            // 关闭连接
            key.cancel();
            channel.close();
        } catch (Exception e) {
            logger.error("处理客户端请求时发生未知异常: {}", channel.getRemoteAddress(), e);
            // 关闭连接
            key.cancel();
            channel.close();
        }
    }

    /**
     * 处理RPC请求并发送响应给客户端
     *
     * @param channel SocketChannel对象，用于与客户端通信
     * @param request 客户端发送的RPC请求对象
     */
    private void handleRequest(SocketChannel channel, RpcRequest request) {
        try {
            // 处理请求逻辑
            Object result = processRequest(request);

            // 构造响应
            RpcResponse response = new RpcResponse();
            response.setRequestId(request.getRequestId());
            response.setSuccess(true);
            response.setResult(result);
            // 发送响应
            byte[] responseBytes = SerializationUtil.serialize(response);
            ByteBuffer responseBuffer = ByteBuffer.wrap(responseBytes);
            channel.write(responseBuffer);
            logger.info("已发送响应: {} to {}", response.getResult(), channel.getRemoteAddress());
        } catch (Exception e) {
            // 发送错误响应
            RpcResponse response = new RpcResponse();
            response.setRequestId(request.getRequestId());
            response.setSuccess(false);
            response.setError(e.getMessage());

            try {
                byte[] responseBytes = SerializationUtil.serialize(response);
                ByteBuffer responseBuffer = ByteBuffer.wrap(responseBytes);
                channel.write(responseBuffer);
            } catch (Exception serializeException) {
                logger.error("序列化错误响应失败", serializeException);
            }
        }
    }


    /**
     * 通过反射机制调用本地服务方法处理RPC请求
     *
     * @param request 客户端发送的RPC请求对象
     * @return 方法调用结果
     * @throws Exception 当服务未找到或方法调用失败时抛出
     */
    private Object processRequest(RpcRequest request) throws Exception {
        logger.info("Processing request: {}", request.getMethodName());
        String serviceName = request.getServiceName();
        String methodName = request.getMethodName();
        Class<?>[] parameterTypes = request.getParameterTypes();
        Object[] parameters = request.getParameters();

        // 获取服务实现类
        Object serviceImpl = serviceMap.get(serviceName);
        if (serviceImpl == null) {
            throw new RuntimeException("Service not found: " + serviceName);
        }

        // 反射调用方法
        Method method = serviceImpl.getClass().getMethod(methodName, parameterTypes);
        return method.invoke(serviceImpl, parameters);
    }

    /**
     * 停止RPC服务器，关闭所有资源
     */
    public void stop() {
        logger.info("Stopping RPC Server...");
        try {
            if (serverSocketChannel != null) {
                serverSocketChannel.close();
            }
            if (selector != null) {
                selector.close();
            }
            logger.info("RPC Server stopped");
        } catch (IOException e) {
            logger.error("Error stopping server", e);
        }
    }
}
