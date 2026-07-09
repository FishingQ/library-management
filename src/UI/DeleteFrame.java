package UI;

import common.Book;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DeleteFrame extends JDialog {

    private static final Font LABEL_FONT = new Font(Font.DIALOG, Font.PLAIN, 16);
    private static final Font FIELD_FONT = new Font(Font.DIALOG, Font.PLAIN, 16);
    private static final Font BUTTON_FONT = new Font(Font.DIALOG, Font.BOLD, 16);
    private static final Font TABLE_FONT = new Font(Font.DIALOG, Font.PLAIN, 15);
    private static final Font HEADER_FONT = new Font(Font.DIALOG, Font.BOLD, 15);
    private static final Font STATUS_FONT = new Font(Font.DIALOG, Font.PLAIN, 14);

    private MainFrame parent;
    private JTable bookTable;
    private DefaultTableModel tableModel;
    private JTextField txtKeyword;
    private JComboBox<String> deleteTypeCombo;
    private JLabel statusLabel;

    public DeleteFrame(MainFrame parent) {
        super(parent, "删除图书", false);
        this.parent = parent;
        initUI();
    }

    private void initUI() {
        setSize(800, 530);
        setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 搜索栏
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        searchPanel.setBackground(new Color(255, 245, 240));

        JLabel typeLabel = new JLabel("删除方式:");
        typeLabel.setFont(LABEL_FONT);
        searchPanel.add(typeLabel);

        deleteTypeCombo = new JComboBox<>(new String[]{"按书名删除", "按ID删除"});
        deleteTypeCombo.setFont(FIELD_FONT);
        searchPanel.add(deleteTypeCombo);

        JLabel kwLabel = new JLabel("输入:");
        kwLabel.setFont(LABEL_FONT);
        searchPanel.add(kwLabel);

        txtKeyword = new JTextField(15);
        txtKeyword.setFont(FIELD_FONT);
        searchPanel.add(txtKeyword);

        JButton btnSearch = new JButton(" 查找 ");
        btnSearch.setFont(BUTTON_FONT);
        btnSearch.setBackground(new Color(180, 55, 55));
        btnSearch.setForeground(Color.WHITE); btnSearch.setContentAreaFilled(false); btnSearch.setOpaque(true);
        btnSearch.setFocusPainted(false);
        searchPanel.add(btnSearch);

        JButton btnDeleteSelected = new JButton(" 删除选中 ");
        btnDeleteSelected.setFont(BUTTON_FONT);
        btnDeleteSelected.setBackground(new Color(160, 30, 30));
        btnDeleteSelected.setForeground(Color.WHITE); btnDeleteSelected.setContentAreaFilled(false); btnDeleteSelected.setOpaque(true);
        btnDeleteSelected.setFocusPainted(false);
        searchPanel.add(btnDeleteSelected);

        statusLabel = new JLabel("输入书名或ID搜索后选择删除");
        statusLabel.setFont(STATUS_FONT);
        statusLabel.setForeground(Color.GRAY);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(searchPanel, BorderLayout.CENTER);
        topPanel.add(statusLabel, BorderLayout.SOUTH);
        panel.add(topPanel, BorderLayout.NORTH);

        // 表格
        String[] columns = {"ID", "书名", "作者", "价格", "ISBN", "出版社", "库存"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        bookTable = new JTable(tableModel);
        bookTable.setRowHeight(30);
        bookTable.setFont(TABLE_FONT);
        bookTable.getTableHeader().setFont(HEADER_FONT);
        bookTable.getTableHeader().setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            {
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(HEADER_FONT);
                setOpaque(true);
            }
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                setText(v != null ? v.toString() : "");
                setBackground(new Color(180, 55, 55));
                setForeground(Color.WHITE);
                setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
                return this;
            }
        });

        bookTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        bookTable.getColumnModel().getColumn(1).setPreferredWidth(220);
        bookTable.getColumnModel().getColumn(2).setPreferredWidth(140);
        bookTable.getColumnModel().getColumn(3).setPreferredWidth(70);
        bookTable.getColumnModel().getColumn(4).setPreferredWidth(130);
        bookTable.getColumnModel().getColumn(5).setPreferredWidth(140);
        bookTable.getColumnModel().getColumn(6).setPreferredWidth(50);

        JScrollPane scrollPane = new JScrollPane(bookTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("搜索结果（选中要删除的行）"));
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnClose = new JButton(" 关闭 ");
        btnClose.setFont(BUTTON_FONT);
        btnClose.setBackground(new Color(130, 130, 130));
        btnClose.setForeground(Color.WHITE); btnClose.setContentAreaFilled(false); btnClose.setOpaque(true);
        btnClose.setFocusPainted(false);
        btnClose.addActionListener(e -> dispose());
        bottomPanel.add(btnClose);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        add(panel);

        btnSearch.addActionListener(e -> searchBooks());
        btnDeleteSelected.addActionListener(e -> deleteSelected());
        txtKeyword.addActionListener(e -> searchBooks());
        getRootPane().setDefaultButton(btnSearch);
    }

    private void searchBooks() {
        String keyword = txtKeyword.getText().trim();
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入书名或ID！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        tableModel.setRowCount(0);
        List<Book> results;
        int type = deleteTypeCombo.getSelectedIndex();
        if (type == 0) {
            results = parent.getClient().searchByName(keyword);
        } else {
            try {
                int id = Integer.parseInt(keyword);
                Book b = parent.getClient().searchById(id);
                results = b != null ? java.util.Collections.singletonList(b) : java.util.Collections.emptyList();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "ID必须为数字！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        for (Book b : results) {
            tableModel.addRow(new Object[]{
                b.getId(), b.getBookname(), b.getAuthor(), b.getPrice(),
                b.getIsbn(), b.getPublisher(), b.getQuantity()
            });
        }
        statusLabel.setText("  找到 " + results.size() + " 条匹配记录");
        statusLabel.setForeground(results.isEmpty() ? Color.RED : new Color(0, 100, 0));
    }

    private void deleteSelected() {
        int row = bookTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的行！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
            "确定要删除以下图书吗？\n\n《" + name + "》(ID: " + id + ")\n\n此操作不可恢复！",
            "确认删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            var resp = parent.getClient().deleteBook(id);
            if (resp.isSuccess()) {
                JOptionPane.showMessageDialog(this, "删除成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                tableModel.removeRow(row);
                parent.refreshTable();
                statusLabel.setText("  已删除: 《" + name + "》");
                statusLabel.setForeground(new Color(0, 120, 0));
            } else {
                JOptionPane.showMessageDialog(this, resp.getMessage(), "删除失败", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
