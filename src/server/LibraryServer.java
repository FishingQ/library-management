package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class LibraryServer {
    private int port;
    private ServerSocket serverSocket;
    private ExecutorService threadPool;
    private BookService bookService;
    private UserService userService;
    private AtomicInteger clientCounter;
    private volatile boolean running;

    public LibraryServer(int port) {
        this.port = port;
        this.threadPool = Executors.newCachedThreadPool();
        this.bookService = new BookService();
        this.userService = new UserService();
        this.clientCounter = new AtomicInteger(0);
    }

    public void start() {
        try {
            serverSocket = new ServerSocket(port);
            running = true;
            System.out.println("╔══════════════════════════════════════════════╗");
            System.out.println("║       📚 图书管理系统 — 服务端已启动              ║");
            System.out.println("║       监听端口: " + port + "                   ║");
            System.out.println("║       等待客户端连接...                         ║");
            System.out.println("╚══════════════════════════════════════════════╝");

            while (running) {
                Socket clientSocket = serverSocket.accept();
                int cid = clientCounter.incrementAndGet();
                threadPool.execute(new ClientHandler(clientSocket, bookService, userService, cid));
            }
        } catch (IOException e) {
            if (running) {
                System.err.println("[服务端] 启动失败: " + e.getMessage());
                e.printStackTrace();
            }
        } finally {
            shutdown();
        }
    }

    public void shutdown() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException ignored) {}
        threadPool.shutdown();
        System.out.println("[服务端] 服务已停止");
    }

    public static void main(String[] args) {
        int port = 8888;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("端口号格式错误，使用默认端口 8888");
            }
        }
        new LibraryServer(port).start();
    }
}
