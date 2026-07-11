package client;

import common.*;
import java.io.*;
import java.net.Socket;
import java.util.List;

public class LibraryClient {
    private String host;
    private int port;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    public LibraryClient(String host, int port) {
        this.host = host;
        this.port = port;
    }


    public boolean connect() throws IOException {
        socket = new Socket(host, port);

        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());
        return true;
    }

    public void close() {
        try { if (in != null) in.close(); } catch (IOException ignored) {}
        try { if (out != null) out.close(); } catch (IOException ignored) {}
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
    }

    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    private Response sendRequest(Request request) throws IOException, ClassNotFoundException {
        out.writeObject(request);
        out.flush();
        return (Response) in.readObject();
    }

    public Response addBook(Book book) {
        try {
            return sendRequest(new Request(Command.ADD, book));
        } catch (Exception e) {
            return new Response(false, "网络错误: " + e.getMessage());
        }
    }

    public Response deleteBook(int id) {
        try {
            return sendRequest(new Request(Command.DELETE, id));
        } catch (Exception e) {
            return new Response(false, "网络错误: " + e.getMessage());
        }
    }
    public Response deleteBookByName(String name) {
        try {
            return sendRequest(new Request(Command.DELETE_BY_NAME, name));
        } catch (Exception e) {
            return new Response(false, "网络错误: " + e.getMessage());
        }
    }

    public Response updateBook(Book book) {
        try {
            return sendRequest(new Request(Command.UPDATE, book));
        } catch (Exception e) {
            return new Response(false, "网络错误: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public List<Book> searchAll() {
        try {
            System.out.println("[客户端] 发送 SEARCH_ALL...");
            Response resp = sendRequest(new Request(Command.SEARCH_ALL));
            System.out.println("[客户端] 收到响应: success=" + resp.isSuccess() + " msg=" + resp.getMessage() + " data=" + (resp.getData() != null ? resp.getData().getClass() : "null"));
            if (resp.isSuccess() && resp.getData() != null) {
                return (List<Book>) resp.getData();
            }
            if (!resp.isSuccess()) {
                System.err.println("[客户端] 查询失败: " + resp.getMessage());
            }
        } catch (Exception e) {
            System.err.println("[客户端] searchAll 网络异常: " + e.getMessage());
            e.printStackTrace();
        }
        return java.util.Collections.emptyList();
    }

    public Response searchAllWithResponse() {
        try {
            return sendRequest(new Request(Command.SEARCH_ALL));
        } catch (Exception e) {
            return new Response(false, "网络错误: " + e.getMessage());
        }
    }

    public Book searchById(int id) {
        try {
            Response resp = sendRequest(new Request(Command.SEARCH_BY_ID, id));
            if (resp.isSuccess() && resp.getData() != null) {
                return (Book) resp.getData();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public List<Book> searchByName(String keyword) {
        try {
            Response resp = sendRequest(new Request(Command.SEARCH_BY_NAME, keyword));
            if (resp.isSuccess() && resp.getData() != null) {
                return (List<Book>) resp.getData();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return java.util.Collections.emptyList();
    }

    @SuppressWarnings("unchecked")
    public List<Book> searchByAuthor(String keyword) {
        try {
            Response resp = sendRequest(new Request(Command.SEARCH_BY_AUTHOR, keyword));
            if (resp.isSuccess() && resp.getData() != null) {
                return (List<Book>) resp.getData();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return java.util.Collections.emptyList();
    }

    // ── 用户认证 ──

    public Response login(String username, String password) {
        try {
            return sendRequest(new Request(Command.LOGIN, new String[]{username, password}));
        } catch (Exception e) {
            return new Response(false, "网络错误: " + e.getMessage());
        }
    }

    public Response register(String username, String password, String email) {
        try {
            return sendRequest(new Request(Command.REGISTER, new String[]{username, password, email}));
        } catch (Exception e) {
            return new Response(false, "网络错误: " + e.getMessage());
        }
    }

    // ── 批量操作 ──

    public Response batchAddBooks(List<Book> books) {
        try {
            return sendRequest(new Request(Command.BATCH_ADD, books));
        } catch (Exception e) {
            return new Response(false, "网络错误: " + e.getMessage());
        }
    }

    public Response batchDeleteBooks(List<Integer> ids) {
        try {
            return sendRequest(new Request(Command.BATCH_DELETE, ids));
        } catch (Exception e) {
            return new Response(false, "网络错误: " + e.getMessage());
        }
    }

    // ── Excel 导入导出 ──

    public Response exportExcel(String filePath) {
        try {
            return sendRequest(new Request(Command.EXPORT_EXCEL, filePath));
        } catch (Exception e) {
            return new Response(false, "网络错误: " + e.getMessage());
        }
    }

    public Response importExcel(String filePath) {
        try {
            return sendRequest(new Request(Command.IMPORT_EXCEL, filePath));
        } catch (Exception e) {
            return new Response(false, "网络错误: " + e.getMessage());
        }
    }

    public void exit() {
        try {
            sendRequest(new Request(Command.EXIT));
        } catch (Exception ignored) {}
        close();
    }
}
