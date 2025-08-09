package org.gjf.java.rpcjava.rpc.common;

import lombok.Data;

// 服务实例
@Data
public class ServiceInstance {
    private String serviceName;
    private String host;
    private int port;
    private long timestamp;

    public ServiceInstance(String serviceName, String host, int port) {
        this.serviceName = serviceName;
        this.host = host;
        this.port = port;
        this.timestamp = System.currentTimeMillis();
    }

    // getter和setter方法...
}
