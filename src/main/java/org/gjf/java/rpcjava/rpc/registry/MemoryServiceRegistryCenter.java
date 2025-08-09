package org.gjf.java.rpcjava.rpc.registry;

import org.gjf.java.rpcjava.rpc.common.ServiceInstance;
import org.gjf.java.rpcjava.rpc.common.ServiceRegistryCenter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// 基于内存的注册中心实现
public class MemoryServiceRegistryCenter implements ServiceRegistryCenter {

    private static final Map<String, List<ServiceInstance>> serviceMap = new ConcurrentHashMap<>();

    @Override
    public void register(String serviceName, String host, int port) {
        ServiceInstance instance = new ServiceInstance(serviceName, host, port);
        serviceMap.computeIfAbsent(serviceName, k -> new ArrayList<>()).add(instance);
        System.out.println("Registered service: " + serviceName + " at " + host + ":" + port);
    }

    @Override
    public List<ServiceInstance> lookup(String serviceName) {
        return serviceMap.getOrDefault(serviceName, Collections.emptyList());
    }

    @Override
    public void unregister(String serviceName, String host, int port) {
        List<ServiceInstance> instances = serviceMap.get(serviceName);
        if (instances != null) {
            instances.removeIf(instance ->
                    instance.getHost().equals(host) && instance.getPort() == port);
        }
    }

    @Override
    public ServiceInstance getService(String serviceName) {
        return serviceMap.get(serviceName).get(0);
    }
}
