package org.gjf.java.rpcjava.rpc2.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

// 简单的服务注册中心
public class ServiceRegistry {
    private static final Logger logger = LoggerFactory.getLogger(ServiceRegistry.class);

    // 存储服务信息
    private Map<String, List<String>> serviceMap = new ConcurrentHashMap<>();

    /**
     * 注册服务
     */
    public void registerService(String serviceName, String address) {
        serviceMap.computeIfAbsent(serviceName, k -> new ArrayList<>()).add(address);
        logger.info("Registered service: {} at {}", serviceName, address);
    }

    /**
     * 发现服务
     */
    public List<String> discoverService(String serviceName) {
        return serviceMap.getOrDefault(serviceName, Collections.emptyList());
    }

    /**
     * 获取所有服务
     */
    public Set<String> getAllServices() {
        return serviceMap.keySet();
    }
}
