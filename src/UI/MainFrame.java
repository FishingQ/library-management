package UI;

import client.LibraryClient;
import common.Book;
import common.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {

    private static final Font LABEL_FONT = new Font(Font.DIALOG, Font.PLAIN, 16);
    private static final Font BUTTON_FONT = new Font(Font.DIALOG, Font.BOLD, 16);
    private static final Font TABLE_FONT = new Font(Font.DIALOG, Font.PLAIN, 16);
    private static final Font TABLE_HEADER_FONT = new Font(Font.DIALOG, Font.BOLD, 16);
    private static final Font STATUS_FONT = new Font(Font.DIALOG, Font.PLAIN, 14);

    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private JLabel userLabel;
    private JButton btnAdd, btnBatchAdd, btnDelete, btnBatchDelete, btnChange, btnSearch, btnRefresh;
    private JButton btnExportExcel, btnImportExcel;

    private LibraryClient client;
    private User currentUser;

    public MainFrame(LibraryClient client, User user) {
        this.client = client;
        this.currentUser = user;
        initUI();
        refreshTable();
    }

    private void initUI() {
        setTitle("图书管理系统 V8.0 - 当前用户: " + currentUser.getUsername()
                + (currentUser.getRole().equals("admin") ? " (管理员)" : ""));
        setSize(1200, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // ── 顶部面板：用户信息 + 操作按钮 ──
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(100, 100, 100)),
                "图书管理操作", 0, 0,
                new Font(Font.DIALOG, Font.BOLD, 16), Color.BLACK));
        topPanel.setBackground(new Color(240, 245, 255));

        // 用户信息栏
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        userPanel.setBackground(new Color(240, 245, 255));
        userLabel = new JLabel("👤 当前用户: " + currentUser.getUsername()
                + " | 角色: " + currentUser.getRole() + " | 邮箱: " + currentUser.getEmail());
        userLabel.setFont(new Font(Font.DIALOG, Font.BOLD, 14));
        userLabel.setForeground(new Color(49, 105, 155));
        userPanel.add(userLabel);

        JButton logoutBtn = new JButton("退出登录");
        logoutBtn.setFont(new Font(Font.DIALOG, Font.BOLD, 13));
        logoutBtn.setBackground(new Color(200, 60, 60));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setContentAreaFilled(false);
        logoutBtn.setOpaque(true);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> logout());
        userPanel.add(logoutBtn);

        topPanel.add(userPanel, BorderLayout.NORTH);

        // 操作按钮区 — 第一行：单条操作
        JPanel btnPanel1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        btnPanel1.setBackground(new Color(250, 250, 250));

        btnAdd       = createButton("添加图书", new Color(49, 105, 155));
        btnBatchAdd  = createButton("批量添加", new Color(30, 80, 140));
        btnDelete    = createButton("删除图书", new Color(180, 55, 55));
        btnBatchDelete = createButton("批量删除", new Color(160, 35, 35));
        btnChange    = createButton("修改信息", new Color(180, 130, 20));
        btnSearch    = createButton("查找图书", new Color(60, 90, 30));
        btnRefresh   = createButton("刷新列表", new Color(70, 120, 200));

        btnPanel1.add(btnAdd);
        btnPanel1.add(btnBatchAdd);
        btnPanel1.add(btnDelete);
        btnPanel1.add(btnBatchDelete);
        btnPanel1.add(btnChange);
        btnPanel1.add(btnSearch);
        btnPanel1.add(btnRefresh);

        // 操作按钮区 — 第二行：Excel 操作
        JPanel btnPanel2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        btnPanel2.setBackground(new Color(250, 250, 250));

        btnExportExcel = createButton("📥 导出Excel", new Color(34, 139, 34));
        btnImportExcel = createButton("📤 导入Excel", new Color(25, 100, 25));

        btnPanel2.add(btnExportExcel);
        btnPanel2.add(btnImportExcel);

        JPanel btnContainer = new JPanel(new GridLayout(2, 1));
        btnContainer.add(btnPanel1);
        btnContainer.add(btnPanel2);
        topPanel.add(btnContainer, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // ── 中间表格 ──
        String[] columns = {"ID", "书名", "作者", "价格", "ISBN", "出版社", "库存"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(32);
        table.setFont(TABLE_FONT);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        table.setGridColor(new Color(200, 200, 200));

        JTableHeader header = table.getTableHeader();
        header.setFont(TABLE_HEADER_FONT);
        header.setPreferredSize(new Dimension(0, 36));
        header.setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            {
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(TABLE_HEADER_FONT);
                setOpaque(true);
            }
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                setText(v != null ? v.toString() : "");
                setBackground(new Color(49, 105, 155));
                setForeground(Color.WHITE);
                setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
                return this;
            }
        });

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(220);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(150);
        table.getColumnModel().getColumn(5).setPreferredWidth(160);
        table.getColumnModel().getColumn(6).setPreferredWidth(60);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(100, 100, 100)),
                "图书列表（按住 Ctrl 多选，支持批量操作）", 0, 0,
                new Font(Font.DIALOG, Font.BOLD, 16), Color.BLACK));
        add(scrollPane, BorderLayout.CENTER);

        // ── 底部状态栏 ──
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createLoweredSoftBevelBorder());
        statusLabel = new JLabel(" 就绪");
        statusLabel.setFont(STATUS_FONT);
        statusLabel.setForeground(Color.DARK_GRAY);
        bottomPanel.add(statusLabel, BorderLayout.WEST);
        add(bottomPanel, BorderLayout.SOUTH);

        // ── 事件绑定 ──
        btnAdd.addActionListener(e -> new AddFrame(this).setVisible(true));
        btnBatchAdd.addActionListener(e -> new BatchAddFrame(this).setVisible(true));
        btnDelete.addActionListener(e -> deleteSelectedBook());
        btnBatchDelete.addActionListener(e -> batchDeleteBooks());
        btnChange.addActionListener(e -> openChangeFrame());
        btnSearch.addActionListener(e -> new SearchFrame(this).setVisible(true));
        btnRefresh.addActionListener(e -> refreshTable());
        btnExportExcel.addActionListener(e -> exportToExcel());
        btnImportExcel.addActionListener(e -> importFromExcel());

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) openChangeFrame();
            }
        });
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(BUTTON_FONT);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(140, 38));
        return btn;
    }

    // ── 单条删除 ──
    private void deleteSelectedBook() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先在表格中选择要删除的图书！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
            "确定要删除以下图书吗？\n\n《" + name + "》(ID: " + id + ")",
            "确认删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            var resp = client.deleteBook(id);
            if (resp.isSuccess()) {
                JOptionPane.showMessageDialog(this, "删除成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, resp.getMessage(), "删除失败", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ── 批量删除 ──
    private void batchDeleteBooks() {
        int[] rows = table.getSelectedRows();
        if (rows.length == 0) {
            JOptionPane.showMessageDialog(this,
                "请先在表格中多选要删除的图书！（按住 Ctrl 点击多行）",
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<Integer> ids = new ArrayList<>();
        StringBuilder nameList = new StringBuilder();
        for (int i = 0; i < Math.min(rows.length, 10); i++) {
            int row = rows[i];
            ids.add((int) tableModel.getValueAt(row, 0));
            nameList.append("《").append(tableModel.getValueAt(row, 1)).append("》\n");
        }
        if (rows.length > 10) {
            nameList.append("……及其他 ").append(rows.length - 10).append(" 本");
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "确定要删除以下 " + rows.length + " 本图书吗？\n\n" + nameList.toString(),
            "确认批量删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            // 收集所有选中行的 ID
            for (int i = 0; i < rows.length; i++) {
                if (i >= 10) {
                    ids.add((int) tableModel.getValueAt(rows[i], 0));
                }
            }
            new Thread(() -> {
                var resp = client.batchDeleteBooks(ids);
                SwingUtilities.invokeLater(() -> {
                    if (resp.isSuccess()) {
                        JOptionPane.showMessageDialog(MainFrame.this,
                            resp.getMessage(), "批量删除成功", JOptionPane.INFORMATION_MESSAGE);
                        refreshTable();
                    } else {
                        JOptionPane.showMessageDialog(MainFrame.this,
                            resp.getMessage(), "批量删除失败", JOptionPane.ERROR_MESSAGE);
                    }
                });
            }).start();
        }
    }

    // ── 导出 Excel ──
    private void exportToExcel() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出 Excel 文件");
        fileChooser.setSelectedFile(new java.io.File("图书列表_导出.xlsx"));
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Excel 文件 (*.xlsx)", "xlsx"));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();
            if (!filePath.endsWith(".xlsx")) {
                filePath += ".xlsx";
            }
            final String finalPath = filePath;
            setStatus("正在导出 Excel...");
            new Thread(() -> {
                var resp = client.exportExcel(finalPath);
                SwingUtilities.invokeLater(() -> {
                    if (resp.isSuccess()) {
                        JOptionPane.showMessageDialog(MainFrame.this,
                            "Excel 导出成功！\n文件: " + finalPath, "导出成功",
                            JOptionPane.INFORMATION_MESSAGE);
                        setStatus("就绪 - Excel 已导出到 " + finalPath);
                    } else {
                        JOptionPane.showMessageDialog(MainFrame.this,
                            resp.getMessage(), "导出失败", JOptionPane.ERROR_MESSAGE);
                        setStatus("导出失败: " + resp.getMessage());
                    }
                });
            }).start();
        }
    }

    // ── 导入 Excel ──
    private void importFromExcel() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导入 Excel 文件");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Excel 文件 (*.xlsx, *.xls)", "xlsx", "xls"));

        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();
            setStatus("正在导入 Excel...");
            new Thread(() -> {
                var resp = client.importExcel(filePath);
                SwingUtilities.invokeLater(() -> {
                    if (resp.isSuccess()) {
                        JOptionPane.showMessageDialog(MainFrame.this,
                            resp.getMessage(), "导入成功", JOptionPane.INFORMATION_MESSAGE);
                        refreshTable();
                    } else {
                        JOptionPane.showMessageDialog(MainFrame.this,
                            resp.getMessage(), "导入失败", JOptionPane.ERROR_MESSAGE);
                        setStatus("导入失败: " + resp.getMessage());
                    }
                });
            }).start();
        }
    }

    private void openChangeFrame() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                "请先在表格中选择要修改的图书！（也可双击行打开）",
                "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);
        String author = (String) tableModel.getValueAt(row, 2);
        double price = (double) tableModel.getValueAt(row, 3);
        String isbn = (String) tableModel.getValueAt(row, 4);
        String publisher = (String) tableModel.getValueAt(row, 5);
        int quantity = (int) tableModel.getValueAt(row, 6);

        new ChangeFrame(this, id, name, author, price, isbn, publisher, quantity).setVisible(true);
    }

    public void refreshTable() {
        if (client == null || !client.isConnected()) return;
        new Thread(() -> {
            var resp = client.searchAllWithResponse();
            SwingUtilities.invokeLater(() -> {
                if (resp.isSuccess() && resp.getData() != null) {
                    @SuppressWarnings("unchecked")
                    List<Book> list = (List<Book>) resp.getData();
                    tableModel.setRowCount(0);
                    for (Book b : list) {
                        tableModel.addRow(new Object[]{
                            b.getId(), b.getBookname(), b.getAuthor(), b.getPrice(),
                            b.getIsbn(), b.getPublisher(), b.getQuantity()
                        });
                    }
                    setStatus("就绪 - 共 " + list.size() + " 条记录");
                } else {
                    tableModel.setRowCount(0);
                    setStatus("⚠ " + resp.getMessage());
                    JOptionPane.showMessageDialog(MainFrame.this,
                        "加载图书数据失败！\n\n" + resp.getMessage()
                        + "\n\n请检查：\n1. MySQL服务是否已启动\n2. 数据库 library 是否存在\n3. 用户名密码是否正确",
                        "数据加载失败", JOptionPane.ERROR_MESSAGE);
                }
                table.getTableHeader().resizeAndRepaint();
                table.revalidate();
                table.repaint();
            });
        }).start();
    }

    private void setStatus(String msg) {
        statusLabel.setText(" " + msg);
    }

    private void logout() {
        if (client != null) {
            client.exit();
            client = null;
        }
        this.dispose();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    public LibraryClient getClient() {
        return client;
    }

    // ── 兼容旧入口（无登录模式，直接连接） ──
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            // 如果是从 start-client.bat 直接启动，显示 LoginFrame
            new LoginFrame().setVisible(true);
        });
    }
}
