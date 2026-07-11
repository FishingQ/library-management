package launcher;

import server.LibraryServer;
import UI.LoginFrame;

import javax.swing.*;
import java.awt.*;
import java.io.PrintStream;


public class Launcher extends JFrame {

    private static final Font TITLE_FONT = new Font(Font.DIALOG, Font.BOLD, 22);
    private static final Font BUTTON_FONT = new Font(Font.DIALOG, Font.BOLD, 15);
    private static final Font STATUS_FONT = new Font(Font.DIALOG, Font.PLAIN, 14);

    private JLabel serverStatusLabel, clientStatusLabel;
    private JButton startServerBtn, stopServerBtn;
    private JButton startClientBtn;
    private JButton startAllBtn;
    private JTextField portField;
    private JTextArea logArea;

    private LibraryServer server;
    private Thread serverThread;

    public Launcher() {
        initUI();
    }

    private void initUI() {
        setTitle("📚 图书管理系统 - 启动器 V8.0");
        setSize(700, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(new Color(240, 245, 255));

        // ── 标题 ──
        JLabel titleLabel = new JLabel("📚 图书管理系统 V8.0", SwingConstants.CENTER);
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(new Color(49, 105, 155));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // ── 控制面板 ──
        JPanel controlPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        controlPanel.setBackground(new Color(240, 245, 255));

        // 服务端控制
        JPanel serverPanel = new JPanel();
        serverPanel.setBorder(BorderFactory.createTitledBorder("服务端"));
        serverPanel.setBackground(Color.WHITE);
        serverPanel.setLayout(new BoxLayout(serverPanel, BoxLayout.Y_AXIS));

        JPanel portPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        portPanel.setBackground(Color.WHITE);
        portPanel.add(new JLabel("端口:"));
        portField = new JTextField("8888", 5);
        portField.setFont(STATUS_FONT);
        portPanel.add(portField);
        serverPanel.add(portPanel);

        JPanel serverBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        serverBtnPanel.setBackground(Color.WHITE);
        startServerBtn = createButton("启动服务端", new Color(46, 139, 87));
        stopServerBtn = createButton("停止服务端", new Color(200, 60, 60));
        stopServerBtn.setEnabled(false);
        startServerBtn.addActionListener(e -> startServer());
        stopServerBtn.addActionListener(e -> stopServer());
        serverBtnPanel.add(startServerBtn);
        serverBtnPanel.add(stopServerBtn);
        serverPanel.add(serverBtnPanel);

        serverStatusLabel = new JLabel("状态: 未启动");
        serverStatusLabel.setFont(STATUS_FONT);
        serverStatusLabel.setForeground(Color.GRAY);
        serverStatusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        serverPanel.add(serverStatusLabel);

        controlPanel.add(serverPanel);

        // 客户端控制
        JPanel clientPanel = new JPanel();
        clientPanel.setBorder(BorderFactory.createTitledBorder("客户端"));
        clientPanel.setBackground(Color.WHITE);
        clientPanel.setLayout(new BoxLayout(clientPanel, BoxLayout.Y_AXIS));

        clientPanel.add(Box.createVerticalStrut(35));
        JPanel clientBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        clientBtnPanel.setBackground(Color.WHITE);
        startClientBtn = createButton("打开客户端", new Color(49, 105, 155));
        startClientBtn.addActionListener(e -> startClient());
        clientBtnPanel.add(startClientBtn);
        clientPanel.add(clientBtnPanel);

        clientStatusLabel = new JLabel("状态: 未启动");
        clientStatusLabel.setFont(STATUS_FONT);
        clientStatusLabel.setForeground(Color.GRAY);
        clientStatusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        clientPanel.add(clientStatusLabel);

        controlPanel.add(clientPanel);
        mainPanel.add(controlPanel, BorderLayout.CENTER);

        // ── 一键启动 ──
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        bottomPanel.setBackground(new Color(240, 245, 255));

        startAllBtn = createButton("🚀 一键启动全部", new Color(25, 80, 140));
        startAllBtn.setPreferredSize(new Dimension(220, 45));
        startAllBtn.addActionListener(e -> startAll());
        bottomPanel.add(startAllBtn);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        // ── 日志区域 ──
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBorder(BorderFactory.createTitledBorder("运行日志"));
        logArea = new JTextArea(8, 50);
        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane logScroll = new JScrollPane(logArea);
        logPanel.add(logScroll, BorderLayout.CENTER);

        // 重定向 System.out 到日志区域
        PrintStream logStream = new PrintStream(new LogOutputStream(logArea));
        System.setOut(logStream);
        System.setErr(logStream);

        add(mainPanel, BorderLayout.NORTH);
        add(logPanel, BorderLayout.CENTER);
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
        return btn;
    }

    private void startServer() {
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "端口号格式错误！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        startServerBtn.setEnabled(false);
        server = new LibraryServer(port);
        serverThread = new Thread(() -> server.start());
        serverThread.setDaemon(true);
        serverThread.start();

        // 等待服务端启动
        try { Thread.sleep(500); } catch (InterruptedException ignored) {}

        serverStatusLabel.setText("状态: ✅ 运行中 (端口: " + port + ")");
        serverStatusLabel.setForeground(new Color(0, 120, 0));
        stopServerBtn.setEnabled(true);
        portField.setEnabled(false);
        log("服务端已启动，监听端口: " + port);
    }

    private void stopServer() {
        if (server != null) {
            server.shutdown();
            server = null;
        }
        serverStatusLabel.setText("状态: ⛔ 已停止");
        serverStatusLabel.setForeground(Color.RED);
        startServerBtn.setEnabled(true);
        stopServerBtn.setEnabled(false);
        portField.setEnabled(true);
        log("服务端已停止");
    }

    private void startClient() {
        log("正在启动客户端...");
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        clientStatusLabel.setText("状态: ✅ 已打开");
        clientStatusLabel.setForeground(new Color(0, 120, 0));
    }

    private void startAll() {
        startServer();
        // 延迟 2 秒等服务器就绪后打开客户端
        new Thread(() -> {
            try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
            SwingUtilities.invokeLater(() -> {
                startClient();
                log("一键启动完成：服务端 + 客户端均已启动");
            });
        }).start();
    }

    private void log(String msg) {
        logArea.append("[" + java.time.LocalTime.now().toString().substring(0, 8) + "] " + msg + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    // ── 自定义 OutputStream，将 System.out 重定向到 JTextArea ──
    static class LogOutputStream extends java.io.OutputStream {
        private JTextArea textArea;
        public LogOutputStream(JTextArea textArea) { this.textArea = textArea; }
        @Override
        public void write(int b) {
            SwingUtilities.invokeLater(() -> {
                textArea.append(String.valueOf((char) b));
                textArea.setCaretPosition(textArea.getDocument().getLength());
            });
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new Launcher().setVisible(true));
    }
}
