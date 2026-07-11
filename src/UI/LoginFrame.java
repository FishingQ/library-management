package UI;

import client.LibraryClient;
import common.User;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class LoginFrame extends JFrame {

    private static final Font LABEL_FONT = new Font(Font.DIALOG, Font.PLAIN, 16);
    private static final Font FIELD_FONT = new Font(Font.DIALOG, Font.PLAIN, 16);
    private static final Font BUTTON_FONT = new Font(Font.DIALOG, Font.BOLD, 16);
    private static final Font TITLE_FONT = new Font(Font.DIALOG, Font.BOLD, 28);

    private JTextField hostField, portField;
    private JTextField loginUserField, regUserField, regEmailField;
    private JPasswordField loginPassField, regPassField, regPassConfirmField;
    private JButton connectBtn, loginBtn, regBtn;
    private JLabel connStatusLabel;

    private LibraryClient client;
    private CardLayout cardLayout;
    private JPanel cardPanel;

    public LoginFrame() {
        initUI();
        updateConnectionUI(false);
    }

    private void initUI() {
        setTitle("图书管理系统 - 用户认证");
        setSize(520, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        mainPanel.setBackground(new Color(240, 245, 255));

        // ── 标题 ──
        JLabel titleLabel = new JLabel("📚 图书管理系统", SwingConstants.CENTER);
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(new Color(49, 105, 155));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // ── 连接面板 ──
        JPanel connPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        connPanel.setBackground(new Color(240, 245, 255));
        connPanel.setBorder(BorderFactory.createTitledBorder("服务器连接"));

        connPanel.add(new JLabel("地址:"));
        hostField = new JTextField("localhost", 8);
        hostField.setFont(FIELD_FONT);
        connPanel.add(hostField);

        connPanel.add(new JLabel("端口:"));
        portField = new JTextField("8888", 5);
        portField.setFont(FIELD_FONT);
        connPanel.add(portField);

        connectBtn = createButton("连接服务器", new Color(46, 139, 87));
        connectBtn.addActionListener(e -> connectToServer());
        connPanel.add(connectBtn);

        connStatusLabel = new JLabel(" 未连接");
        connStatusLabel.setFont(new Font(Font.DIALOG, Font.BOLD, 14));
        connStatusLabel.setForeground(Color.DARK_GRAY);
        connPanel.add(connStatusLabel);

        mainPanel.add(connPanel, BorderLayout.CENTER);

        // ── 卡片面板：登录 / 注册 ──
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setBackground(new Color(240, 245, 255));
        cardPanel.add(createLoginPanel(), "login");
        cardPanel.add(createRegisterPanel(), "register");
        mainPanel.add(cardPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // 默认显示登录
        cardLayout.show(cardPanel, "login");
    }

    // ── 登录面板 ──
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(240, 245, 255));
        panel.setBorder(BorderFactory.createTitledBorder("用户登录"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel userLabel = new JLabel("用户名:");
        userLabel.setFont(LABEL_FONT);
        panel.add(userLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        loginUserField = new JTextField(15);
        loginUserField.setFont(FIELD_FONT);
        panel.add(loginUserField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel passLabel = new JLabel("密  码:");
        passLabel.setFont(LABEL_FONT);
        panel.add(passLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1.0;
        loginPassField = new JPasswordField(15);
        loginPassField.setFont(FIELD_FONT);
        panel.add(loginPassField, gbc);

        // 登录按钮
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        loginBtn = createButton("登  录", new Color(49, 105, 155));
        loginBtn.setEnabled(false);
        loginBtn.addActionListener(e -> doLogin());
        panel.add(loginBtn, gbc);

        // 切换到注册
        gbc.gridy = 3;
        JButton toRegBtn = new JButton("没有账号？点击注册");
        toRegBtn.setFont(new Font(Font.DIALOG, Font.PLAIN, 13));
        toRegBtn.setForeground(new Color(49, 105, 155));
        toRegBtn.setBorderPainted(false);
        toRegBtn.setContentAreaFilled(false);
        toRegBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        toRegBtn.addActionListener(e -> cardLayout.show(cardPanel, "register"));
        panel.add(toRegBtn, gbc);

        return panel;
    }

    // ── 注册面板 ──
    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(240, 245, 255));
        panel.setBorder(BorderFactory.createTitledBorder("用户注册"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createLabel("用户名:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        regUserField = new JTextField(15);
        regUserField.setFont(FIELD_FONT);
        panel.add(regUserField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panel.add(createLabel("密  码:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        regPassField = new JPasswordField(15);
        regPassField.setFont(FIELD_FONT);
        panel.add(regPassField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        panel.add(createLabel("确认密码:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        regPassConfirmField = new JPasswordField(15);
        regPassConfirmField.setFont(FIELD_FONT);
        panel.add(regPassConfirmField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        panel.add(createLabel("邮  箱:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        regEmailField = new JTextField(15);
        regEmailField.setFont(FIELD_FONT);
        panel.add(regEmailField, gbc);

        // 注册按钮
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        regBtn = createButton("注  册", new Color(46, 139, 87));
        regBtn.setEnabled(false);
        regBtn.addActionListener(e -> doRegister());
        panel.add(regBtn, gbc);

        // 切换到登录
        gbc.gridy = 5;
        JButton toLoginBtn = new JButton("已有账号？返回登录");
        toLoginBtn.setFont(new Font(Font.DIALOG, Font.PLAIN, 13));
        toLoginBtn.setForeground(new Color(49, 105, 155));
        toLoginBtn.setBorderPainted(false);
        toLoginBtn.setContentAreaFilled(false);
        toLoginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        toLoginBtn.addActionListener(e -> cardLayout.show(cardPanel, "login"));
        panel.add(toLoginBtn, gbc);

        return panel;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        return label;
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

    // ── 连接服务器 ──
    private void connectToServer() {
        String host = hostField.getText().trim();
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "端口号格式错误！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        connectBtn.setEnabled(false);
        connStatusLabel.setText(" 正在连接...");

        new Thread(() -> {
            try {
                client = new LibraryClient(host, port);
                client.connect();
                SwingUtilities.invokeLater(() -> {
                    updateConnectionUI(true);
                    connStatusLabel.setText(" 已连接 " + host + ":" + port);
                    connStatusLabel.setForeground(new Color(0, 120, 0));
                    connectBtn.setEnabled(false);
                    hostField.setEnabled(false);
                    portField.setEnabled(false);
                });
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(LoginFrame.this,
                        "无法连接到服务器！\n请确认服务端已启动。\n\n" + e.getMessage(),
                        "连接失败", JOptionPane.ERROR_MESSAGE);
                    connStatusLabel.setText(" 连接失败");
                    connStatusLabel.setForeground(Color.RED);
                    connectBtn.setEnabled(true);
                });
            }
        }).start();
    }

    private void updateConnectionUI(boolean connected) {
        loginBtn.setEnabled(connected);
        regBtn.setEnabled(connected);
    }

    // ── 登录 ──
    private void doLogin() {
        String username = loginUserField.getText().trim();
        String password = new String(loginPassField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入用户名和密码！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        loginBtn.setEnabled(false);
        new Thread(() -> {
            var resp = client.login(username, password);
            SwingUtilities.invokeLater(() -> {
                if (resp.isSuccess()) {
                    User user = (User) resp.getData();
                    this.setVisible(false);
                    new MainFrame(client, user).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(LoginFrame.this,
                        resp.getMessage(), "登录失败", JOptionPane.ERROR_MESSAGE);
                    loginBtn.setEnabled(true);
                }
            });
        }).start();
    }

    // ── 注册 ──
    private void doRegister() {
        String username = regUserField.getText().trim();
        String password = new String(regPassField.getPassword());
        String passConfirm = new String(regPassConfirmField.getPassword());
        String email = regEmailField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "用户名和密码不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!password.equals(passConfirm)) {
            JOptionPane.showMessageDialog(this, "两次输入的密码不一致！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "密码长度不能少于6位！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        regBtn.setEnabled(false);
        new Thread(() -> {
            var resp = client.register(username, password, email);
            SwingUtilities.invokeLater(() -> {
                if (resp.isSuccess()) {
                    JOptionPane.showMessageDialog(LoginFrame.this,
                        "注册成功！请切换到登录页面登录。", "注册成功", JOptionPane.INFORMATION_MESSAGE);
                    cardLayout.show(cardPanel, "login");
                    loginUserField.setText(username);
                    // 清空注册表单
                    regUserField.setText("");
                    regPassField.setText("");
                    regPassConfirmField.setText("");
                    regEmailField.setText("");
                } else {
                    JOptionPane.showMessageDialog(LoginFrame.this,
                        resp.getMessage(), "注册失败", JOptionPane.ERROR_MESSAGE);
                }
                regBtn.setEnabled(true);
            });
        }).start();
    }
}
