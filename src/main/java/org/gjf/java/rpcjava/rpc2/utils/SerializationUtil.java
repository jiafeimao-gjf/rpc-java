package org.gjf.java.rpcjava.rpc2.utils;

import java.io.*;

/**
 * 序列化工具类 - 使用Java原生序列化
 * 提供对象的序列化和反序列化功能
 */
public class SerializationUtil {

    /**
     * 序列化对象
     * 将给定的对象转换为字节数组，用于网络传输或持久化存储
     *
     * @param obj 待序列化的对象，不能为null
     * @return 序列化后的字节数组
     * @throws RuntimeException 当对象为null或序列化过程中发生IO异常时抛出
     */
    public static byte[] serialize(Object obj) {
        if (obj == null) {
            throw new RuntimeException("Object is null");
        }

        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(bos);
            oos.writeObject(obj);
            oos.flush();
            byte[] data = bos.toByteArray();
            oos.close();
            bos.close();
            return data;
        } catch (IOException e) {
            throw new RuntimeException("Failed to serialize object", e);
        }
    }

    /**
     * 反序列化对象
     * 将字节数组转换回原始对象
     *
     * @param <T> 泛型类型参数
     * @param data 待反序列化的字节数组，可以为null或空数组
     * @param clazz 目标对象的类型Class，用于类型转换
     * @return 反序列化后的对象，如果输入数据为null或空则返回null
     * @throws RuntimeException 当反序列化过程中发生异常时抛出
     */
    public static <T> T deserialize(byte[] data, Class<T> clazz) {
        if (data == null || data.length == 0) {
            return null;
        }

        try {
            ByteArrayInputStream bis = new ByteArrayInputStream(data);
            ObjectInputStream ois = new ObjectInputStream(bis);
            Object obj = ois.readObject();
            ois.close();
            bis.close();

            return clazz.cast(obj);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize object", e);
        }
    }
}

