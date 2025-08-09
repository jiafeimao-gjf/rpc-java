package org.gjf.java.rpcjava.rpc2;

import org.gjf.java.rpcjava.rpc2.client.RpcClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// 测试类
public class RpcClientDemo {
    static Logger logger = LoggerFactory.getLogger(RpcClientDemo.class);

    static String serviceName = "org.gjf.java.rpcjava.service.HelloService";

    public static void main(String[] args) {
        // 启动客户端
        startClient();
    }
    

    private static void startClient() {
        logger.info("Start client");
        // 方式1：直接调用
        RpcClient client = new RpcClient();

        client.setServiceAddress(serviceName, "localhost:8080");

        try {
            String result = client.call(serviceName, "sayHello",
                    String.class, new Class[]{String.class}, "World");
            logger.info("Result: {}", result);

            int sum = client.call(serviceName, "add",
                    int.class, new Class[]{int.class, int.class}, 5, 3);
            logger.info("Sum: {}", sum);
        } catch (Exception e) {
            logger.error("Client call error", e);
        }
    }
}
