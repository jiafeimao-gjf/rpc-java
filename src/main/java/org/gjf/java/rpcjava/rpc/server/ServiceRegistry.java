package org.gjf.java.rpcjava.rpc.server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// 服务注册器
public class ServiceRegistry {
    static Logger logger = LoggerFactory.getLogger(ServiceRegistry.class);
    private static final Map<String, Object> serviceMap = new ConcurrentHashMap<>();

    public static void register(String serviceName, Object service) {
        logger.info("Register service: {} -> {}", serviceName, service);
        serviceMap.put(serviceName, service);
    }

    public static Object getService(String serviceName) {
        logger.info("Get service: {}", serviceName);
        return serviceMap.get(serviceName);
    }

    public static Map<String, Object> getAllServices() {
        return new HashMap<>(serviceMap);
    }
}
