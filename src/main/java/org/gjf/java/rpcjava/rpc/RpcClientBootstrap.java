package org.gjf.java.rpcjava.rpc;

import org.gjf.java.rpcjava.rpc.client.RpcClient;
import org.gjf.java.rpcjava.service.HelloService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.security.SecurityProperties;

// 客户端调用示例
public class RpcClientBootstrap {
    static Logger logger = LoggerFactory.getLogger(RpcClientBootstrap.class);
    public static void main(String[] args) {
        // 获取服务代理
        HelloService helloService = RpcClient.getProxy(
                HelloService.class, "localhost", 8080);

        // 调用服务
        String result = helloService.sayHello("World");
        logger.info(result);

        User user = helloService.getUser(1);
        if (user == null) {
            logger.info("User not found");
        } else {
            logger.info("User name: {}", user.getName());
        }

        int sum = helloService.add(1, 2);
        logger.info("Sum: {}", sum);

        user = helloService.getUser(9);
        if (user == null) {
            logger.info("User not found");
        } else {
            logger.info("User name: {}", user.getName());
        }
    }
}
