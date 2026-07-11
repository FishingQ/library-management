package UI;

import client.LibraryClient;
import common.Book;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BatchAddFrame extends JDialog {

    private static final Font BUTTON_FONT = new Font(Font.DIALOG, Font.BOLD, 15);
    private static final Font TABLE_FONT = new Font(Font.DIALOG, Font.PLAIN, 15);

    private JTable table;
    private DefaultTableModel tableModel;
    private MainFrame parent;
    private LibraryClient client;

    public BatchAddFrame(MainFrame parent) {
        super(parent, "批量添加图书", true);
        this.parent = parent;
        this.client = parent.getClient();
        initUI();
    }

    private void initUI() {
        setSize(960, 520);
        setLocationRelativeTo(parent);

        JPanel mainPanel = new JPanel(new BorderLayout(8, 8));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ── 工具栏 ──
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        toolBar.add(createToolButton("添加行", new Color(49, 105, 155), e -> addRow()));
        toolBar.add(createToolButton("删除选中行", new Color(180, 55, 55), e -> deleteSelectedRows()));
        toolBar.add(createToolButton("清空全部", new Color(180, 130, 20), e -> clearAll()));
        toolBar.add(Box.createHorizontalStrut(30));
        toolBar.add(createToolButton("提交全部到服务器", new Color(46, 139, 87), e -> submitAll()));
        mainPanel.add(toolBar, BorderLayout.NORTH);

        // ── 可编辑表格 ──
        String[] columns = {"书名*", "作者*", "价格", "ISBN", "出版社", "库存"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return true; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setFont(TABLE_FONT);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        table.setGridColor(new Color(200, 200, 200));
        table.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font(Font.DIALOG, Font.BOLD, 15));
        header.setPreferredSize(new Dimension(0, 34));
        header.setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            {
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(new Font(Font.DIALOG, Font.BOLD, 15));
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

        // 列宽
        table.getColumnModel().getColumn(0).setPreferredWidth(180);
        table.getColumnModel().getColumn(1).setPreferredWidth(140);
        table.getColumnModel().getColumn(2).setPreferredWidth(80);
        table.getColumnModel().getColumn(3).setPreferredWidth(140);
        table.getColumnModel().getColumn(4).setPreferredWidth(150);
        table.getColumnModel().getColumn(5).setPreferredWidth(60);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("图书信息录入（书名和作者为必填，标*列）"));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // ── 提示 ──
        JLabel hintLabel = new JLabel("提示：点击【添加行】增加空行，双击单元格编辑内容，选中行后可按 Delete 键删除");
        hintLabel.setFont(new Font(Font.DIALOG, Font.PLAIN, 13));
        hintLabel.setForeground(Color.GRAY);
        mainPanel.add(hintLabel, BorderLayout.SOUTH);

        add(mainPanel);

        // 键盘快捷键：Delete 删除选中行
        table.getInputMap(JComponent.WHEN_FOCUSED).put(
            KeyStroke.getKeyStroke("DELETE"), "deleteRow");
        table.getActionMap().put("deleteRow", new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                deleteSelectedRows();
            }
        });

        // 初始添加 3 行
        addRow(); addRow(); addRow();
    }

    private JButton createToolButton(String text, Color bg, java.awt.event.ActionListener action) {
        JButton btn = new JButton(text);
        btn.setFont(BUTTON_FONT);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(action);
        return btn;
    }

    private void addRow() {
        tableModel.addRow(new Object[]{"", "", "0.0", "", "", "1"});
        // 滚动到底部
        table.scrollRectToVisible(table.getCellRect(tableModel.getRowCount() - 1, 0, true));
    }

    private void deleteSelectedRows() {
        int[] rows = table.getSelectedRows();
        if (rows.length == 0) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的行！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // 倒序删除避免索引错乱
        for (int i = rows.length - 1; i >= 0; i--) {
            tableModel.removeRow(rows[i]);
        }
    }

    private void clearAll() {
        if (tableModel.getRowCount() == 0) return;
        int confirm = JOptionPane.showConfirmDialog(this,
            "确定要清空所有行吗？", "确认清空", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            tableModel.setRowCount(0);
        }
    }

    private void submitAll() {
        // 停止编辑，确保最新值被读取
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }

        List<Book> books = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String name = getString(i, 0);
            String author = getString(i, 1);
            String priceStr = getString(i, 2);
            String isbn = getString(i, 3);
            String publisher = getString(i, 4);
            String qtyStr = getString(i, 5);

            // 校验
            if (name.isEmpty() && author.isEmpty() && priceStr.equals("0.0") && isbn.isEmpty()) {
                continue; // 完全空行，跳过
            }
            if (name.isEmpty() || author.isEmpty()) {
                errors.add("第 " + (i + 1) + " 行：书名和作者不能为空");
                continue;
            }
            double price;
            try {
                price = priceStr.isEmpty() ? 0.0 : Double.parseDouble(priceStr);
            } catch (NumberFormatException e) {
                errors.add("第 " + (i + 1) + " 行：价格格式错误");
                continue;
            }
            int qty;
            try {
                qty = qtyStr.isEmpty() ? 1 : Integer.parseInt(qtyStr);
            } catch (NumberFormatException e) {
                errors.add("第 " + (i + 1) + " 行：库存数量格式错误");
                continue;
            }

            Book book = new Book(name, author, price, isbn, publisher, qty);
            books.add(book);
        }

        if (!errors.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "数据校验未通过：\n" + String.join("\n", errors),
                "校验错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (books.isEmpty()) {
            JOptionPane.showMessageDialog(this, "没有可提交的图书数据！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "确认提交 " + books.size() + " 本图书到服务器？",
            "确认提交", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        // 提交到服务器
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new Thread(() -> {
            var resp = client.batchAddBooks(books);
            SwingUtilities.invokeLater(() -> {
                setCursor(Cursor.getDefaultCursor());
                if (resp.isSuccess()) {
                    JOptionPane.showMessageDialog(BatchAddFrame.this,
                        resp.getMessage(), "提交成功", JOptionPane.INFORMATION_MESSAGE);
                    tableModel.setRowCount(0);
                    parent.refreshTable();
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(BatchAddFrame.this,
                        resp.getMessage(), "提交失败", JOptionPane.ERROR_MESSAGE);
                }
            });
        }).start();
    }

    private String getString(int row, int col) {
        Object val = tableModel.getValueAt(row, col);
        return val == null ? "" : val.toString().trim();
    }
}
