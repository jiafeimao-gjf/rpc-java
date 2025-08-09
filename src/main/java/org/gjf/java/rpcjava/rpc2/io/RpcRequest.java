package org.gjf.java.rpcjava.rpc2.io;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

// RPC请求对象
@Data
public class RpcRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = 1234567890L;
    private String serviceName;     // 服务名称
    private String methodName;      // 方法名称
    private Class<?>[] parameterTypes; // 参数类型数组
    private Object[] parameters;    // 参数值数组
    private String requestId;       // 请求ID

    // 构造函数
    public RpcRequest() {}

    public RpcRequest(String serviceName, String methodName,
                      Class<?>[] parameterTypes, Object[] parameters) {
        this.serviceName = serviceName;
        this.methodName = methodName;
        this.parameterTypes = parameterTypes;
        this.parameters = parameters;
        this.requestId = UUID.randomUUID().toString();
    }
}
