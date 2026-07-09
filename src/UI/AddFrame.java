package UI;

import common.Book;
import javax.swing.*;
import java.awt.*;

public class AddFrame extends JDialog {

    private static final Font LABEL_FONT = new Font(Font.DIALOG, Font.PLAIN, 16);
    private static final Font FIELD_FONT = new Font(Font.DIALOG, Font.PLAIN, 16);
    private static final Font BUTTON_FONT = new Font(Font.DIALOG, Font.BOLD, 16);
    private static final Font TITLE_FONT = new Font(Font.DIALOG, Font.BOLD, 20);

    private MainFrame parent;
    private JTextField txtName, txtAuthor, txtPrice, txtIsbn, txtPublisher, txtQuantity;

    public AddFrame(MainFrame parent) {
        super(parent, "添加新图书", true);
        this.parent = parent;
        initUI();
    }

    private void initUI() {
        setSize(460, 420);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("添加新图书", SwingConstants.CENTER);
        titleLabel.setFont(TITLE_FONT);
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtName = new JTextField(20);
        txtAuthor = new JTextField(20);
        txtPrice = new JTextField("0.00", 20);
        txtIsbn = new JTextField(20);
        txtPublisher = new JTextField(20);
        txtQuantity = new JTextField("1", 20);

        addRow(formPanel, gbc, 0, "书名 *", txtName);
        addRow(formPanel, gbc, 1, "作者 *", txtAuthor);
        addRow(formPanel, gbc, 2, "价格 *", txtPrice);
        addRow(formPanel, gbc, 3, "ISBN", txtIsbn);
        addRow(formPanel, gbc, 4, "出版社", txtPublisher);
        addRow(formPanel, gbc, 5, "库存数量", txtQuantity);

        panel.add(formPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton btnSubmit = new JButton(" 提交 ");
        btnSubmit.setFont(BUTTON_FONT);
        btnSubmit.setBackground(new Color(46, 139, 87));
        btnSubmit.setForeground(Color.WHITE); btnSubmit.setContentAreaFilled(false); btnSubmit.setOpaque(true);
        btnSubmit.setFocusPainted(false);
        btnSubmit.setPreferredSize(new Dimension(110, 40));

        JButton btnCancel = new JButton(" 取消 ");
        btnCancel.setFont(BUTTON_FONT);
        btnCancel.setBackground(new Color(150, 150, 150));
        btnCancel.setForeground(Color.WHITE); btnCancel.setContentAreaFilled(false); btnCancel.setOpaque(true);
        btnCancel.setFocusPainted(false);
        btnCancel.setPreferredSize(new Dimension(110, 40));

        btnPanel.add(btnSubmit);
        btnPanel.add(btnCancel);
        panel.add(btnPanel, BorderLayout.SOUTH);

        add(panel);

        btnSubmit.addActionListener(e -> submit());
        btnCancel.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnSubmit);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.25;
        JLabel lbl = new JLabel(label);
        lbl.setFont(LABEL_FONT);
        panel.add(lbl, gbc);

        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 0.75;
        field.setFont(FIELD_FONT);
        panel.add(field, gbc);
    }

    private void submit() {
        String name = txtName.getText().trim();
        String author = txtAuthor.getText().trim();
        String priceStr = txtPrice.getText().trim();
        String isbn = txtIsbn.getText().trim();
        String publisher = txtPublisher.getText().trim();
        String quantityStr = txtQuantity.getText().trim();

        if (name.isEmpty() || author.isEmpty() || priceStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "书名、作者、价格为必填项！", "验证失败", JOptionPane.WARNING_MESSAGE);
            return;
        }
        double price; int quantity;
        try {
            price = Double.parseDouble(priceStr);
            quantity = Integer.parseInt(quantityStr);
            if (price < 0 || quantity < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "价格和库存数量必须为非负数字！", "验证失败", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Book book = new Book(name, author, price, isbn, publisher, quantity);
        var resp = parent.getClient().addBook(book);
        if (resp.isSuccess()) {
            JOptionPane.showMessageDialog(this, "添加成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            parent.refreshTable();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, resp.getMessage(), "添加失败", JOptionPane.ERROR_MESSAGE);
        }
    }
}
