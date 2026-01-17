package com.example.rpcservice.rpc;

// Netty相关导入
import io.netty.bootstrap.Bootstrap;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.LineBasedFrameDecoder;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;

// 异步编程相关导入
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

/**
 * RPC服务消费者类，负责发起远程调用并获取结果
 */
public class Consumer {

    /**
     * 远程加法方法
     * @param a 第一个加数
     * @param b 第二个加数
     * @return 两数之和
     * @throws InterruptedException 线程中断异常
     * @throws ExecutionException 执行异常
     */
    public int add(int a, int b) throws InterruptedException, ExecutionException {
        // 创建异步结果容器
        CompletableFuture<Integer> addResultFuture = new CompletableFuture<>();

        // 配置Netty客户端
        Bootstrap bootstrap = new Bootstrap();
        bootstrap.group(new NioEventLoopGroup(4))  // 使用4个线程的NIO事件循环组
                .channel(NioSocketChannel.class)   // 指定NIO Socket通道
                .handler(new ChannelInitializer<NioSocketChannel>() {
                    @Override
                    protected void initChannel(NioSocketChannel ch) throws Exception {
                        System.out.println("Consumer initChannel");
                        // 配置管道处理器链
                        ch.pipeline()
                                .addLast(new LineBasedFrameDecoder(1024))  // 行解码器，最大长度1024
                                .addLast(new StringDecoder())              // 字符串解码器
                                .addLast(new StringEncoder())              // 字符串编码器
                                .addLast(new SimpleChannelInboundHandler<String>() {
                                    @Override
                                    protected void channelRead0(ChannelHandlerContext channelHandlerContext, String s) throws Exception {
                                        // 处理服务器返回的响应
                                        int result = Integer.parseInt(s);
                                        System.out.println("Consumer channelRead0 result: " + result);
                                        // 完成异步结果
                                        addResultFuture.complete(result);
                                        // 关闭连接
                                        channelHandlerContext.close();
                                    }
                                });
                    }
                });

        // 连接服务器并同步等待连接完成
        ChannelFuture channelFuture = bootstrap.connect("localhost", 8888).sync();
        // 发送加法请求(格式: "add,a,b\n")
        channelFuture.channel().writeAndFlush("add," + a + "," + b + "\n");
        // 获取异步结果
        return addResultFuture.get();
    }
}