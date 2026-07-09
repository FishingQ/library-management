package server;

import common.*;
import java.io.*;
import java.net.Socket;
import java.util.List;

public class ClientHandler implements Runnable {
    private Socket socket;
    private BookService bookService;
    private int clientId;

    public ClientHandler(Socket socket, BookService bookService, int clientId) {
        this.socket = socket;
        this.bookService = bookService;
        this.clientId = clientId;
    }

    @Override
    public void run() {
        System.out.println("[服务端] 客户端 #" + clientId + " 已连接: " + socket.getInetAddress());
        try (
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream())
        ) {
            while (true) {
                Request request = (Request) in.readObject();
                System.out.println("[服务端] 收到命令: " + request.getCommand() + " 来自客户端 #" + clientId);

                Response response = processRequest(request);
                out.writeObject(response);
                out.flush();

                if (request.getCommand() == Command.EXIT) {
                    break;
                }
            }
        } catch (EOFException e) {
            System.out.println("[服务端] 客户端 #" + clientId + " 断开连接");
        } catch (Exception e) {
            System.out.println("[服务端] 客户端 #" + clientId + " 异常: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
            System.out.println("[服务端] 客户端 #" + clientId + " 连接已关闭");
        }
    }

    private Response processRequest(Request request) {
        Command cmd = request.getCommand();
        try {
            switch (cmd) {
                case ADD: {
                    Book book = (Book) request.getData();
                    boolean ok = bookService.addBook(book);
                    return new Response(ok, ok ? "添加成功！" : "添加失败，请检查数据库连接");
                }

                case DELETE: {
                    int id = (Integer) request.getData();
                    boolean ok = bookService.deleteBookById(id);
                    return new Response(ok, ok ? "删除成功！" : "删除失败，未找到该ID");
                }

                case DELETE_BY_NAME: {
                    String name = (String) request.getData();
                    boolean ok = bookService.deleteBookByName(name);
                    return new Response(ok, ok ? "删除成功！" : "删除失败，未找到该书名");
                }

                case UPDATE: {
                    Book book = (Book) request.getData();
                    boolean ok = bookService.updateBook(book);
                    return new Response(ok, ok ? "修改成功！" : "修改失败，请重试");
                }

                case SEARCH_ALL: {
                    List<Book> list = bookService.searchAll();
                    return new Response(true, "查询到 " + list.size() + " 条记录", list);
                }

                case SEARCH_BY_ID: {
                    int id = (Integer) request.getData();
                    Book book = bookService.searchById(id);
                    if (book != null) {
                        return new Response(true, "查询成功", book);
                    } else {
                        return new Response(false, "未找到ID为 " + id + " 的图书");
                    }
                }

                case SEARCH_BY_NAME: {
                    String keyword = (String) request.getData();
                    List<Book> list = bookService.searchByName(keyword);
                    return new Response(true, "查询到 " + list.size() + " 条记录", list);
                }

                case SEARCH_BY_AUTHOR: {
                    String keyword = (String) request.getData();
                    List<Book> list = bookService.searchByAuthor(keyword);
                    return new Response(true, "查询到 " + list.size() + " 条记录", list);
                }

                case EXIT:
                    return new Response(true, "再见！");

                default:
                    return new Response(false, "未知命令: " + cmd);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new Response(false, "服务端处理异常: " + e.getMessage());
        }
    }
}
