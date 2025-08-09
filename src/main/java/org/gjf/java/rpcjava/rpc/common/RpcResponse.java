package org.gjf.java.rpcjava.rpc.common;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

// RPC响应封装
@Data
public class RpcResponse implements Serializable {
    @Serial
    private static final long serialVersionUID = 1234567890L;

    private String requestId;
    private boolean success;
    private String errorMessage;
    private Object result;

}
