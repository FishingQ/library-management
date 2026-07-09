package UI;

import common.Book;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SearchFrame extends JDialog {

    private static final Font LABEL_FONT = new Font(Font.DIALOG, Font.PLAIN, 16);
    private static final Font FIELD_FONT = new Font(Font.DIALOG, Font.PLAIN, 16);
    private static final Font BUTTON_FONT = new Font(Font.DIALOG, Font.BOLD, 16);
    private static final Font TABLE_FONT = new Font(Font.DIALOG, Font.PLAIN, 15);
    private static final Font HEADER_FONT = new Font(Font.DIALOG, Font.BOLD, 15);
    private static final Font COUNT_FONT = new Font(Font.DIALOG, Font.PLAIN, 14);

    private MainFrame parent;
    private JTable resultTable;
    private DefaultTableModel tableModel;
    private JTextField txtKeyword;
    private JComboBox<String> searchTypeCombo;
    private JLabel countLabel;

    public SearchFrame(MainFrame parent) {
        super(parent, "查找图书", false);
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
        searchPanel.setBackground(new Color(245, 245, 245));

        JLabel typeLabel = new JLabel("查询方式:");
        typeLabel.setFont(LABEL_FONT);
        searchPanel.add(typeLabel);

        searchTypeCombo = new JComboBox<>(new String[]{"按书名模糊查询", "按作者模糊查询", "按ID精确查询"});
        searchTypeCombo.setFont(FIELD_FONT);
        searchPanel.add(searchTypeCombo);

        JLabel kwLabel = new JLabel("关键字:");
        kwLabel.setFont(LABEL_FONT);
        searchPanel.add(kwLabel);

        txtKeyword = new JTextField(15);
        txtKeyword.setFont(FIELD_FONT);
        searchPanel.add(txtKeyword);

        JButton btnSearch = new JButton(" 搜索 ");
        btnSearch.setFont(BUTTON_FONT);
        btnSearch.setBackground(new Color(49, 105, 155));
        btnSearch.setForeground(Color.WHITE); btnSearch.setContentAreaFilled(false); btnSearch.setOpaque(true);
        btnSearch.setFocusPainted(false);
        searchPanel.add(btnSearch);

        JButton btnClear = new JButton(" 清空 ");
        btnClear.setFont(BUTTON_FONT);
        btnClear.setBackground(new Color(130, 130, 130));
        btnClear.setForeground(Color.WHITE); btnClear.setContentAreaFilled(false); btnClear.setOpaque(true);
        btnClear.setFocusPainted(false);
        searchPanel.add(btnClear);

        countLabel = new JLabel("请输入关键字搜索");
        countLabel.setFont(COUNT_FONT);
        countLabel.setForeground(Color.GRAY);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(searchPanel, BorderLayout.CENTER);
        topPanel.add(countLabel, BorderLayout.SOUTH);
        panel.add(topPanel, BorderLayout.NORTH);

        // 结果表格
        String[] columns = {"ID", "书名", "作者", "价格", "ISBN", "出版社", "库存"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        resultTable = new JTable(tableModel);
        resultTable.setRowHeight(30);
        resultTable.setFont(TABLE_FONT);
        resultTable.getTableHeader().setFont(HEADER_FONT);
        resultTable.getTableHeader().setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            {
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(HEADER_FONT);
                setOpaque(true);
            }
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                setText(v != null ? v.toString() : "");
                setBackground(new Color(70, 130, 180));
                setForeground(Color.WHITE);
                setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
                return this;
            }
        });

        resultTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        resultTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        resultTable.getColumnModel().getColumn(2).setPreferredWidth(130);
        resultTable.getColumnModel().getColumn(3).setPreferredWidth(70);
        resultTable.getColumnModel().getColumn(4).setPreferredWidth(140);
        resultTable.getColumnModel().getColumn(5).setPreferredWidth(130);
        resultTable.getColumnModel().getColumn(6).setPreferredWidth(50);

        JScrollPane scrollPane = new JScrollPane(resultTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("查询结果"));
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

        btnSearch.addActionListener(e -> performSearch());
        btnClear.addActionListener(e -> {
            txtKeyword.setText("");
            tableModel.setRowCount(0);
            countLabel.setText("请输入关键字搜索");
            txtKeyword.requestFocus();
        });
        txtKeyword.addActionListener(e -> performSearch());
        getRootPane().setDefaultButton(btnSearch);
    }

    private void performSearch() {
        String keyword = txtKeyword.getText().trim();
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入搜索关键字！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int type = searchTypeCombo.getSelectedIndex();
        tableModel.setRowCount(0);
        List<Book> results = null;

        switch (type) {
            case 0: results = parent.getClient().searchByName(keyword); break;
            case 1: results = parent.getClient().searchByAuthor(keyword); break;
            case 2:
                try {
                    int id = Integer.parseInt(keyword);
                    Book b = parent.getClient().searchById(id);
                    results = b != null ? java.util.Collections.singletonList(b) : java.util.Collections.emptyList();
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "ID必须为数字！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                break;
        }

        if (results != null) {
            for (Book b : results) {
                tableModel.addRow(new Object[]{
                    b.getId(), b.getBookname(), b.getAuthor(), b.getPrice(),
                    b.getIsbn(), b.getPublisher(), b.getQuantity()
                });
            }
            countLabel.setText("  搜索完成 - 找到 " + results.size() + " 条结果");
            countLabel.setForeground(results.isEmpty() ? Color.RED : new Color(0, 120, 0));
        }
    }
}
