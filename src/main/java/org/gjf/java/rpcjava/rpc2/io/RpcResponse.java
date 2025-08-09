package org.gjf.java.rpcjava.rpc2.io;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

// RPC响应对象
@Data
public class RpcResponse implements Serializable {
    @Serial
    private static final long serialVersionUID = 1234567890L;
    private String requestId;       // 请求ID
    private Object result;          // 返回结果
    private String error;           // 错误信息
    private boolean success;

    // 构造函数
    public RpcResponse() {}

    public RpcResponse(String requestId) {
        this.requestId = requestId;
    }
}
