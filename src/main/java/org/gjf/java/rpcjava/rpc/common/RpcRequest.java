package org.gjf.java.rpcjava.rpc.common;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class RpcRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = 1234567890L;

    private String requestId;
    private String serviceName;
    private String methodName;
    private Class<?>[] parameterTypes;
    private Object[] parameters;

}