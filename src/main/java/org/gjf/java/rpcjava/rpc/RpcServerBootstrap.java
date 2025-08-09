package org.gjf.java.rpcjava.rpc;

import org.gjf.java.rpcjava.rpc.server.RpcServer;
import org.gjf.java.rpcjava.rpc.server.ServiceRegistry;
import org.gjf.java.rpcjava.service.HelloService;
import org.gjf.java.rpcjava.service.impl.HelloServiceImpl;

// 服务启动类
public class RpcServerBootstrap {
    public static void main(String[] args) {
        // 启动服务提供者
        HelloService helloService = new HelloServiceImpl();
        ServiceRegistry.register("org.gjf.java.rpcjava.service.HelloService", helloService);

        // 启动服务
        RpcServer server = new RpcServer(8080);
        try {
            server.start();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

