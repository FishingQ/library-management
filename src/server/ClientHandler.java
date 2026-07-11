package server;

import common.*;
import java.io.*;
import java.net.Socket;
import java.util.List;

public class ClientHandler implements Runnable {
    private Socket socket;
    private BookService bookService;
    private UserService userService;
    private int clientId;

    public ClientHandler(Socket socket, BookService bookService, UserService userService, int clientId) {
        this.socket = socket;
        this.bookService = bookService;
        this.userService = userService;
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

                case LOGIN: {
                    // data 是 String[]: [username, password]
                    String[] credentials = (String[]) request.getData();
                    User user = userService.login(credentials[0], credentials[1]);
                    if (user != null) {
                        return new Response(true, "登录成功！欢迎 " + user.getUsername(), user);
                    } else {
                        return new Response(false, "登录失败，用户名或密码错误！");
                    }
                }

                case REGISTER: {
                    // data 是 String[]: [username, password, email]
                    String[] regInfo = (String[]) request.getData();
                    User newUser = new User();
                    newUser.setUsername(regInfo[0]);
                    newUser.setPasswordHash(regInfo[1]); // 原始密码，UserService 会哈希
                    newUser.setEmail(regInfo.length > 2 ? regInfo[2] : "");
                    boolean ok = userService.register(newUser);
                    return new Response(ok, ok ? "注册成功！请登录。" : "注册失败，用户名可能已存在！");
                }

                case BATCH_ADD: {
                    @SuppressWarnings("unchecked")
                    List<Book> books = (List<Book>) request.getData();
                    int count = bookService.batchAddBooks(books);
                    return new Response(count > 0, "成功添加 " + count + " 本图书，共 " + books.size() + " 本");
                }

                case BATCH_DELETE: {
                    @SuppressWarnings("unchecked")
                    List<Integer> ids = (List<Integer>) request.getData();
                    int count = bookService.batchDeleteBooks(ids);
                    return new Response(count > 0, "成功删除 " + count + " 本图书");
                }

                case EXPORT_EXCEL: {
                    String filePath = (String) request.getData();
                    boolean ok = bookService.exportToExcel(filePath);
                    return new Response(ok, ok ? "Excel 导出成功！" : "Excel 导出失败，请检查文件路径");
                }

                case IMPORT_EXCEL: {
                    String filePath = (String) request.getData();
                    int count = bookService.importFromExcel(filePath);
                    return new Response(count > 0, "成功从 Excel 导入 " + count + " 本图书", count);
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
