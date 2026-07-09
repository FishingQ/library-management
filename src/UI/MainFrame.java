package UI;

import client.LibraryClient;
import common.Book;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.IOException;
import java.util.List;

public class MainFrame extends JFrame {

    private static final Font LABEL_FONT = new Font(Font.DIALOG, Font.PLAIN, 16);
    private static final Font FIELD_FONT = new Font(Font.DIALOG, Font.PLAIN, 16);
    private static final Font BUTTON_FONT = new Font(Font.DIALOG, Font.BOLD, 16);
    private static final Font TABLE_FONT = new Font(Font.DIALOG, Font.PLAIN, 16);
    private static final Font TABLE_HEADER_FONT = new Font(Font.DIALOG, Font.BOLD, 16);
    private static final Font STATUS_FONT = new Font(Font.DIALOG, Font.PLAIN, 14);

    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private JLabel connStatusLabel;
    private JTextField hostField;
    private JTextField portField;
    private JButton connectBtn;
    private JButton disconnectBtn;
    private JButton btnAdd, btnDelete, btnChange, btnSearch, btnRefresh;

    private LibraryClient client;

    public MainFrame() {
        initUI();
        updateButtonState(false);
    }

    private void initUI() {
        setTitle("图书管理系统 V7.0");
        setSize(1100, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(100, 100, 100)),
                "服务器连接", 0, 0,
                new Font(Font.DIALOG, Font.BOLD, 16), Color.BLACK));
        topPanel.setBackground(new Color(240, 245, 255));

        JPanel connPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        connPanel.setBackground(new Color(240, 245, 255));

        JLabel hostLabel = new JLabel("服务器地址:");
        hostLabel.setFont(LABEL_FONT);
        connPanel.add(hostLabel);
        hostField = new JTextField("localhost", 10);
        hostField.setFont(FIELD_FONT);
        connPanel.add(hostField);

        JLabel portLabel = new JLabel("端口:");
        portLabel.setFont(LABEL_FONT);
        connPanel.add(portLabel);
        portField = new JTextField("8888", 5);
        portField.setFont(FIELD_FONT);
        connPanel.add(portField);

        connectBtn = new JButton(" 连接服务器 ");
        connectBtn.setFont(BUTTON_FONT);
        connectBtn.setBackground(new Color(46, 139, 87));
        connectBtn.setForeground(Color.WHITE); connectBtn.setContentAreaFilled(false); connectBtn.setOpaque(true);
        connPanel.add(connectBtn);

        disconnectBtn = new JButton(" 断开 ");
        disconnectBtn.setFont(BUTTON_FONT);
        disconnectBtn.setBackground(new Color(200, 60, 60));
        disconnectBtn.setForeground(Color.WHITE); disconnectBtn.setContentAreaFilled(false); disconnectBtn.setOpaque(true);
        connPanel.add(disconnectBtn);

        connStatusLabel = new JLabel(" 未连接");
        connStatusLabel.setFont(new Font(Font.DIALOG, Font.BOLD, 16));
        connStatusLabel.setForeground(Color.DARK_GRAY);
        connPanel.add(connStatusLabel);

        topPanel.add(connPanel, BorderLayout.NORTH);

        // 操作按钮区
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        btnPanel.setBackground(new Color(250, 250, 250));

        btnAdd    = createButton("添加图书", new Color(49, 105, 155));
        btnDelete = createButton("删除图书", new Color(180, 55, 55));
        btnChange = createButton("修改信息", new Color(180, 130, 20));
        btnSearch = createButton("查找图书", new Color(60, 90, 30));
        btnRefresh = createButton("刷新列表", new Color(70, 120, 200));

        btnPanel.add(btnAdd);
        btnPanel.add(btnDelete);
        btnPanel.add(btnChange);
        btnPanel.add(btnSearch);
        btnPanel.add(btnRefresh);
        topPanel.add(btnPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // ── 中间表格 ──
        String[] columns = {"ID", "书名", "作者", "价格", "ISBN", "出版社", "库存"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(32);
        table.setFont(TABLE_FONT);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(new Color(200, 200, 200));

        JTableHeader header = table.getTableHeader();
        header.setFont(TABLE_HEADER_FONT);
        header.setPreferredSize(new Dimension(0, 36));
        // 自定义渲染器保证颜色不受 LookAndFeel 覆盖
        header.setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            {
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(TABLE_HEADER_FONT);
                setOpaque(true);
            }
            @Override
            public java.awt.Component getTableCellRendererComponent(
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
                "图书列表", 0, 0,
                new Font(Font.DIALOG, Font.BOLD, 16), Color.BLACK));
        add(scrollPane, BorderLayout.CENTER);

        // ── 底部状态栏 ──
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createLoweredSoftBevelBorder());
        statusLabel = new JLabel(" 就绪 - 请先连接服务器");
        statusLabel.setFont(STATUS_FONT);
        statusLabel.setForeground(Color.DARK_GRAY);
        bottomPanel.add(statusLabel, BorderLayout.WEST);
        add(bottomPanel, BorderLayout.SOUTH);

        // ── 事件 ──
        connectBtn.addActionListener(e -> connectToServer());
        disconnectBtn.addActionListener(e -> disconnectFromServer());
        btnAdd.addActionListener(e -> { if (checkConnection()) new AddFrame(this).setVisible(true); });
        btnDelete.addActionListener(e -> { if (checkConnection()) new DeleteFrame(this).setVisible(true); });
        btnChange.addActionListener(e -> { if (checkConnection()) openChangeFrame(); });
        btnSearch.addActionListener(e -> { if (checkConnection()) new SearchFrame(this).setVisible(true); });
        btnRefresh.addActionListener(e -> { if (checkConnection()) refreshTable(); });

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
        btn.setForeground(Color.WHITE); btn.setContentAreaFilled(false); btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(130, 38));
        return btn;
    }

    private void connectToServer() {
        String host = hostField.getText().trim();
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "端口号格式错误！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        setStatus("正在连接 " + host + ":" + port + " ...");
        connectBtn.setEnabled(false);

        new Thread(() -> {
            try {
                client = new LibraryClient(host, port);
                client.connect();
                // 先更新连接状态UI
                SwingUtilities.invokeLater(() -> {
                    connStatusLabel.setText(" 已连接 " + host + ":" + port);
                    connStatusLabel.setForeground(new Color(0, 120, 0));
                    updateButtonState(true);
                    connectBtn.setEnabled(false);
                    disconnectBtn.setEnabled(true);
                    hostField.setEnabled(false);
                    portField.setEnabled(false);
                    setStatus("正在加载数据...");
                });
                // 在后台线程加载数据，状态更新由 refreshTable() 内部处理
                refreshTable();
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(MainFrame.this,
                        "无法连接到服务器！\n请确认服务端已启动。\n\n" + e.getMessage(),
                        "连接失败", JOptionPane.ERROR_MESSAGE);
                    connStatusLabel.setText(" 连接失败");
                    connStatusLabel.setForeground(Color.RED);
                    connectBtn.setEnabled(true);
                    setStatus("连接失败: " + e.getMessage());
                });
            }
        }).start();
    }

    private void disconnectFromServer() {
        if (client != null) {
            client.exit();
            client = null;
        }
        tableModel.setRowCount(0);
        connStatusLabel.setText(" 未连接");
        connStatusLabel.setForeground(Color.DARK_GRAY);
        updateButtonState(false);
        connectBtn.setEnabled(true);
        disconnectBtn.setEnabled(false);
        hostField.setEnabled(true);
        portField.setEnabled(true);
        setStatus("已断开连接");
    }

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

    private void openChangeFrame() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先在表格中选择要修改的图书！（也可双击行打开）", "提示", JOptionPane.WARNING_MESSAGE);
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
            // 使用带响应对象的方法，可以获取错误信息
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
                    // 显示服务端返回的错误信息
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

    private boolean checkConnection() {
        if (client == null || !client.isConnected()) {
            JOptionPane.showMessageDialog(this, "请先连接到服务器！", "未连接", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void updateButtonState(boolean connected) {
        btnAdd.setEnabled(connected);
        btnDelete.setEnabled(connected);
        btnChange.setEnabled(connected);
        btnSearch.setEnabled(connected);
        btnRefresh.setEnabled(connected);
    }

    private void setStatus(String msg) {
        statusLabel.setText(" " + msg);
    }

    public LibraryClient getClient() {
        return client;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
