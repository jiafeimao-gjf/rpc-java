package org.gjf.java.rpcjava.service;

import org.gjf.java.rpcjava.rpc.User;

public interface HelloService {
    String sayHello(String name);
    User getUser(int id);
    int add(int a, int b);
}
