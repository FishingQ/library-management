package server;

import common.Book;
import dbConnect.DataConnect;

import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class BookService {
    public boolean addBook(Book book) {
        String sql = "INSERT INTO book (bookname, author, price, isbn, publisher, quantity) VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DataConnect.getConnection();
            if (conn == null) return false;
            ps = conn.prepareStatement(sql);
            ps.setString(1, book.getBookname());
            ps.setString(2, book.getAuthor());
            ps.setDouble(3, book.getPrice());
            ps.setString(4, book.getIsbn());
            ps.setString(5, book.getPublisher());
            ps.setInt(6, book.getQuantity());
            boolean ok = ps.executeUpdate() > 0;
            if (ok) saveToFile();
            return ok;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DataConnect.close(conn, ps, null);
        }
    }

    public boolean deleteBookById(int id) {
        String sql = "DELETE FROM book WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DataConnect.getConnection();
            if (conn == null) return false;
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            boolean ok = ps.executeUpdate() > 0;
            if (ok) saveToFile();
            return ok;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DataConnect.close(conn, ps, null);
        }
    }
    public boolean deleteBookByName(String bookname) {
        String sql = "DELETE FROM book WHERE bookname = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DataConnect.getConnection();
            if (conn == null) return false;
            ps = conn.prepareStatement(sql);
            ps.setString(1, bookname);
            boolean ok = ps.executeUpdate() > 0;
            if (ok) saveToFile();
            return ok;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DataConnect.close(conn, ps, null);
        }
    }
    public boolean updateBook(Book book) {
        String sql = "UPDATE book SET bookname=?, author=?, price=?, isbn=?, publisher=?, quantity=? WHERE id=?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DataConnect.getConnection();
            if (conn == null) return false;
            ps = conn.prepareStatement(sql);
            ps.setString(1, book.getBookname());
            ps.setString(2, book.getAuthor());
            ps.setDouble(3, book.getPrice());
            ps.setString(4, book.getIsbn());
            ps.setString(5, book.getPublisher());
            ps.setInt(6, book.getQuantity());
            ps.setInt(7, book.getId());
            boolean ok = ps.executeUpdate() > 0;
            if (ok) saveToFile();
            return ok;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DataConnect.close(conn, ps, null);
        }
    }
    public List<Book> searchAll() throws SQLException {
        List<Book> list = new ArrayList<>();
        String sql = "SELECT * FROM book";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DataConnect.getConnection();
            if (conn == null) throw new SQLException("无法获取数据库连接，请检查MySQL服务是否启动、数据库library是否存在");
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rowToBook(rs));
            }
        } catch (SQLException e) {
            System.err.println("[BookService] 查询全部图书失败: " + e.getMessage());
            throw e;  // 向上抛出，让ClientHandler感知到错误
        } finally {
            DataConnect.close(conn, ps, rs);
        }
        return list;
    }
    public Book searchById(int id) {
        String sql = "SELECT * FROM book WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DataConnect.getConnection();
            if (conn == null) return null;
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rowToBook(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DataConnect.close(conn, ps, rs);
        }
        return null;
    }

    public List<Book> searchByName(String keyword) {
        List<Book> list = new ArrayList<>();
        String sql = "SELECT * FROM book WHERE bookname LIKE ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DataConnect.getConnection();
            if (conn == null) return list;
            ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + keyword + "%");
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rowToBook(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DataConnect.close(conn, ps, rs);
        }
        return list;
    }
    // ── 批量添加图书 ──
    public int batchAddBooks(List<Book> books) {
        String sql = "INSERT INTO book (bookname, author, price, isbn, publisher, quantity) VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DataConnect.getConnection();
            if (conn == null) return 0;
            conn.setAutoCommit(false);
            ps = conn.prepareStatement(sql);
            for (Book book : books) {
                ps.setString(1, book.getBookname());
                ps.setString(2, book.getAuthor());
                ps.setDouble(3, book.getPrice());
                ps.setString(4, book.getIsbn());
                ps.setString(5, book.getPublisher());
                ps.setInt(6, book.getQuantity());
                ps.addBatch();
            }
            int[] results = ps.executeBatch();
            conn.commit();
            int count = 0;
            for (int r : results) {
                if (r > 0) count++;
            }
            if (count > 0) saveToFile();
            return count;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            e.printStackTrace();
            return 0;
        } finally {
            DataConnect.close(conn, ps, null);
        }
    }

    // ── 批量删除图书 ──
    public int batchDeleteBooks(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) return 0;
        StringBuilder sqlBuilder = new StringBuilder("DELETE FROM book WHERE id IN (");
        for (int i = 0; i < ids.size(); i++) {
            sqlBuilder.append(i == 0 ? "?" : ",?");
        }
        sqlBuilder.append(")");
        String sql = sqlBuilder.toString();

        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DataConnect.getConnection();
            if (conn == null) return 0;
            ps = conn.prepareStatement(sql);
            for (int i = 0; i < ids.size(); i++) {
                ps.setInt(i + 1, ids.get(i));
            }
            int count = ps.executeUpdate();
            if (count > 0) saveToFile();
            return count;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        } finally {
            DataConnect.close(conn, ps, null);
        }
    }

    // ── Excel 导出 ──
    public boolean exportToExcel(String filePath) {
        try {
            List<Book> books = searchAll();
            ExcelUtil.exportToExcel(books, filePath);
            System.out.println("[BookService] Excel 导出成功: " + filePath + "，共 " + books.size() + " 条");
            return true;
        } catch (Exception e) {
            System.err.println("[BookService] Excel 导出失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ── Excel 导入 ──
    public int importFromExcel(String filePath) {
        try {
            List<Book> books = ExcelUtil.importFromExcel(filePath);
            if (books.isEmpty()) return 0;
            return batchAddBooks(books);
        } catch (Exception e) {
            System.err.println("[BookService] Excel 导入失败: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }

    public List<Book> searchByAuthor(String keyword) {
        List<Book> list = new ArrayList<>();
        String sql = "SELECT * FROM book WHERE author LIKE ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DataConnect.getConnection();
            if (conn == null) return list;
            ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + keyword + "%");
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rowToBook(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DataConnect.close(conn, ps, rs);
        }
        return list;
    }
    private Book rowToBook(ResultSet rs) throws SQLException {
        Book b = new Book();
        b.setId(rs.getInt("id"));
        b.setBookname(rs.getString("bookname"));
        b.setAuthor(rs.getString("author"));
        b.setPrice(rs.getDouble("price"));
        b.setIsbn(rs.getString("isbn"));
        b.setPublisher(rs.getString("publisher"));
        b.setQuantity(rs.getInt("quantity"));
        return b;
    }

    private void saveToFile() {
        try {
            List<Book> books = searchAll();
            try (BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(
                        new FileOutputStream(System.getProperty("user.dir") + "/booklist.txt"), "UTF-8"))) {
                for (Book b : books) {
                    writer.write(b.getBookname() + "," + b.getAuthor() + "," + b.getPrice());
                    writer.newLine();
                }
            }
            System.out.println("[BookService] booklist.txt 已更新，共 " + books.size() + " 条记录");
        } catch (Exception e) {
            System.err.println("[BookService] 导出 booklist.txt 失败: " + e.getMessage());
        }
    }
}
