package org.gjf.java.rpcjava.rpc2;

import org.gjf.java.rpcjava.rpc2.server.RpcServer;
import org.gjf.java.rpcjava.service.impl.HelloServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


// 测试类
public class RpcServerDemo {
    static Logger logger = LoggerFactory.getLogger(RpcServerDemo.class);

    static String serviceName = "org.gjf.java.rpcjava.service.HelloService";

    public static void main(String[] args) {
        // 启动服务端
        startServer();
    }

    private static void startServer() {
        logger.info("Start server");
        // 创建服务提供者

        // 注册服务
        HelloServiceImpl helloService = new HelloServiceImpl();
        RpcServer server = new RpcServer();
        server.registerService(serviceName, helloService);

        // 启动服务器（在单独线程中运行）
        new Thread(() -> {
            try {
                server.start(8080);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();

        System.out.println("Server started on port 8080");
    }

}
