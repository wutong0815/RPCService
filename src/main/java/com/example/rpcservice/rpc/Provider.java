package com.example.rpcservice.rpc;

// Netty相关导入
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.LineBasedFrameDecoder;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;

/**
 * RPC服务提供者类，使用Netty框架实现
 */
public class Provider {

    /**
     * 主方法，启动RPC服务提供者
     * @param args 命令行参数
     * @throws InterruptedException 可能抛出的中断异常
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("Provider start");
        // 创建服务端启动类
        ServerBootstrap serviceBootstrap = new ServerBootstrap();
        serviceBootstrap.group(new NioEventLoopGroup(),new NioEventLoopGroup(4)) // 配置线程组
                .channel(NioServerSocketChannel.class) // 使用NIO服务端通道
                .childHandler(new ChannelInitializer<NioSocketChannel>() { // 配置子处理器
                    @Override
                    protected void initChannel(NioSocketChannel nioSocketChannel) throws Exception {
                        nioSocketChannel.pipeline()
                                .addLast(new LineBasedFrameDecoder(1024)) // 基于换行符的解码器，最大长度1024
                                .addLast(new StringDecoder())  // 字符串解码器
                                .addLast(new StringEncoder())  // 字符串编码器
                                .addLast(new SimpleChannelInboundHandler<String>() { // 自定义消息处理器
                                    @Override
                                    protected void channelRead0(ChannelHandlerContext channelhandlercontext, String message) throws Exception {
                                        System.out.println("Provider receive: " + message);
                                        // 解析消息：方法名,参数1,参数2
                                        String[] split = message.split(",");
                                        String method = split[0];
                                        int a = Integer.parseInt(split[1]);
                                        int b = Integer.parseInt(split[2]);
                                        if (method.equals("add")) { // 如果是加法请求
                                            int result = add(a, b); // 调用加法方法
                                            channelhandlercontext.writeAndFlush(result+"\n"); // 返回结果并添加换行符
                                        }
                                    }
                                });
                    }
                });
        serviceBootstrap.bind(8888).sync(); // 绑定8888端口并同步等待
        System.out.println("Provider end");
    }

    /**
     * 加法方法
     * @param a 第一个加数
     * @param b 第二个加数
     * @return 两数之和
     */
    private static int add(int a, int b) {
        return a + b;
    }
}