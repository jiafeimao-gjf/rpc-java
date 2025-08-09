package org.gjf.java.rpcjava.rpc;

import lombok.Data;

import java.io.Serializable;

// 用户实体类
@Data
public class User implements Serializable {
    private int id;
    private String name;

    // 构造函数、getter、setter
    public User() {}

    public User(int id, String name) {
        this.id = id;
        this.name = name;
    }

    // getter和setter方法...
}
