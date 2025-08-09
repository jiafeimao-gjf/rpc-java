package org.gjf.java.rpcjava.service.impl;

import org.gjf.java.rpcjava.rpc.User;
import org.gjf.java.rpcjava.service.HelloService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class HelloServiceImpl implements HelloService {
    private int userCount = 0;
    Logger logger = LoggerFactory.getLogger(HelloServiceImpl.class);
    List<User> users =  new ArrayList<>();
    public HelloServiceImpl() {
        users.add(new User(1, "user1"));
        users.add(new User(2, "user2"));
        users.add(new User(3, "user3"));
        users.add(new User(4, "user4"));
        logger.info("HelloServiceImpl init");
    }

    @Override
    public String sayHello(String name) {
        logger.info("Receive request name: {}", name);
        return "Hello " + name;
    }

    @Override
    public User getUser(int id) {
        logger.info("Receive request id: {}", id);
        if (id >= users.size()) {
            return null;
        }
        return users.get(id);
    }

    @Override
    public int add(int a, int b) {
        logger.info("Receive request: {} + {}", a, b);
        return a + b;
    }

}
