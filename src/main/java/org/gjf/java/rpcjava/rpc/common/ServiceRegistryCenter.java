package org.gjf.java.rpcjava.rpc.common;

import java.util.List;

// 服务注册中心接口
public interface ServiceRegistryCenter {
    void register(String serviceName, String host, int port);
    List<ServiceInstance> lookup(String serviceName);
    void unregister(String serviceName, String host, int port);
    Object getService(String serviceName);
}
