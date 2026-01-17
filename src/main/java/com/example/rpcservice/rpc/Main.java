// 定义包路径，表示该文件属于com.example.rpcservice.rpc包
package com.example.rpcservice.rpc;

// 导入需要的异常类
import java.util.concurrent.ExecutionException;

// 主类定义
public class Main {
    // 主方法，程序入口
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        // 创建Consumer对象实例
        Consumer consumer = new Consumer();
        // 调用consumer的add方法并获取结果
        int result = consumer.add(1, 2);
        // 打印计算结果
        System.out.println(result);
    }
}