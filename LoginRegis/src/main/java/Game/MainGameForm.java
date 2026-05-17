package Game;

import onePlayer.PracticeGameFrame;
import MainGame.SettingsForm;
import MainGame.TwoPlayerGameFrame;
import MainGame.TwoPlayerServer;
import onePlayer.GameFrame;
import utils.MusicPlayer;
import Lore.LoginForm;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import MainGame.TwoPlayerGameFrame;
import MainGame.TwoPlayerServer;

public class MainGameForm extends JFrame {
    private final String username;
    private JLabel marqueeLabel;
    private int marqueeX;
    private MusicPlayer musicPlayer = new MusicPlayer();

    public MainGameForm(String username) {
        this.username = username;
        setTitle("Hành Trình Triệu Phú - Trang Chủ");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel marqueePanel = new JPanel(null);
        marqueePanel.setOpaque(false);

        ImageIcon logoIcon = null;
        try {
            logoIcon = new ImageIcon(getClass().getResource("/ALTP/logo1.png"));
            if (logoIcon == null || logoIcon.getImage() == null) {
                throw new Exception("Hình ảnh logo1.png không tải được từ /ALTP/logo1.png");
            }
        } catch (Exception e) {
            System.err.println("Lỗi tải logo: " + e.getMessage());
            e.printStackTrace();
        }

        JLabel logoLabel;
        if (logoIcon != null && logoIcon.getImage() != null) {
            Image scaledLogo = logoIcon.getImage().getScaledInstance(300, 300, Image.SCALE_SMOOTH);
            logoLabel = new JLabel(new ImageIcon(scaledLogo));
        } else {
            logoLabel = new JLabel("Logo không tải được");
            logoLabel.setForeground(Color.WHITE);
            logoLabel.setFont(new Font("Arial", Font.BOLD, 16));
        }
        logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        marqueePanel.add(logoLabel);
        logoLabel.setBounds(390, 90, 300, 300);

        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth(), h = getHeight();
                Color color1 = new Color(0, 105, 148);
                Color color2 = new Color(34, 139, 34);
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, h, color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Hành Trình Triệu Phú", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 48));
        titleLabel.setForeground(Color.WHITE);
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JLabel userLabel = new JLabel("Chào " + username + "!");
        userLabel.setFont(new Font("Arial", Font.PLAIN, 20));
        userLabel.setForeground(Color.YELLOW);
        userLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 0));
        mainPanel.add(userLabel, BorderLayout.WEST);

        marqueeLabel = new JLabel("Chào mừng bạn đến với hành trình triệu phú!");
        marqueeLabel.setFont(new Font("Arial", Font.BOLD, 26));
        marqueeLabel.setForeground(Color.ORANGE);
        marqueePanel.add(marqueeLabel);
        mainPanel.add(marqueePanel, BorderLayout.CENTER);

        marqueeX = Toolkit.getDefaultToolkit().getScreenSize().width;
        marqueeLabel.setBounds(marqueeX, 0, 600, 30);

        JPanel finalMarqueePanel = marqueePanel;
        Timer marqueeTimer = new Timer(30, e -> {
            marqueeX -= 5;
            if (marqueeX < -marqueeLabel.getWidth()) {
                marqueeX = getWidth();
            }
            marqueeLabel.setBounds(marqueeX, 0, 600, 30);
            finalMarqueePanel.repaint();
        });
        marqueeTimer.start();

        JPanel buttonPanel = new JPanel(new GridBagLayout());
        buttonPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;

        JButton btnPlay = createButton("Chơi Ngay");
        JButton btnLeaderboard = createButton("Bảng Xếp Hạng");
        JButton btnPractice = createButton("Luyện Tập");
        JButton btnTwoPlayer = createButton("Chơi 2 Người");
        JButton btnGuide = createButton("Hướng Dẫn");
        JButton btnLogout = createButton("Thoát");
        JButton btnTheme = createButton("Chơi Theo Chủ Đề");
        JButton btnSettings = createButton("Cài Đặt");



        gbc.gridx = 0;
        gbc.gridy = 0;
        buttonPanel.add(btnPlay, gbc);

        gbc.gridx = 1;
        buttonPanel.add(btnTwoPlayer, gbc);

        gbc.gridx = 2;
        buttonPanel.add(btnLeaderboard, gbc);

        gbc.gridx = 3;
        buttonPanel.add(btnGuide, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        buttonPanel.add(btnTheme, gbc);

        gbc.gridx = 1;
        buttonPanel.add(btnPractice, gbc);

        gbc.gridx = 2;
        buttonPanel.add(btnSettings, gbc);

        gbc.gridx = 3;
        buttonPanel.add(btnLogout, gbc);


        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        btnPlay.addActionListener(e -> {
            new GameFrame(username, null);
            dispose();
        });

        btnPractice.addActionListener(e -> {
            new PracticeGameFrame(username);
            dispose();
        });

        btnLeaderboard.addActionListener(e -> {
            new LeaderboardForm();
        });



        btnTwoPlayer.addActionListener(e -> {
            String[] options = {"Tạo phòng", "Tham gia phòng"};
            int choice = JOptionPane.showOptionDialog(this,
                    "Bạn muốn tạo phòng mới hay tham gia một phòng đã có?",
                    "Chơi 2 Người",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                    null, options, options[0]);

            if (choice == 0) {
                new Thread(() -> TwoPlayerServer.main(null)).start();
                try {
                    Thread.sleep(500);
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                }

                new TwoPlayerGameFrame(username);
                dispose();

            } else if (choice == 1) {
                new TwoPlayerGameFrame(username);
                dispose();
            }
        });



        btnGuide.addActionListener(e -> showGuide());

        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Bạn có chắc chắn muốn thoát khỏi trò chơi?",
                    "Xác nhận thoát",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
        btnTheme.addActionListener(e -> {
            String[] themes = {
                    "Công nghệ", "Khoa học tự nhiên", "Thể thao",
                    "Thể thao điện tử", "Nghệ thuật", "Văn hóa-Lịch sử-Địa lý"
            };
            String selectedTheme = (String) JOptionPane.showInputDialog(
                    this,
                    "Chọn chủ đề:",
                    "Chơi theo chủ đề",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    themes,
                    themes[0]
            );
            if (selectedTheme != null) {
                if (QuestionDAO.hasEnoughQuestionsForTheme(selectedTheme)) {
                    new GameFrame(username, selectedTheme);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "❌ Chủ đề \"" + selectedTheme + "\" chưa đủ câu hỏi!\n" +
                                    "Yêu cầu ít nhất 5 câu hỏi cho mỗi mức độ (Dễ, Vừa, Khó).",
                            "Thiếu câu hỏi", JOptionPane.WARNING_MESSAGE);
                }
            }
        });



        btnSettings.addActionListener(e -> new SettingsForm(username, musicPlayer));

        add(mainPanel);
        setVisible(true);
        musicPlayer.playBackgroundMusic("/sounds/nen.wav", true);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setBackground(new Color(0, 102, 204));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        button.setPreferredSize(new Dimension(200, 60));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(0, 150, 255));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(0, 102, 204));
            }
        });
        return button;
    }

    private void showGuide() {
        JOptionPane.showMessageDialog(this,
                "Hướng dẫn chơi Hành Trình Triệu Phú\n" +
                        "Chế độ 1 người chơi:\n" +
                        "1. Trả lời 15 câu hỏi với độ khó tăng dần.\n" +
                        "2. Sử dụng 3 quyền trợ giúp: 50:50, Hỏi ý kiến khán giả, Gọi điện thoại.\n" +
                        "3. Mỗi câu hỏi có thời gian trả lời giới hạn.\n" +
                        "4. Giải thưởng tăng theo từng câu hỏi đúng.\n" +
                        "Chế độ 2 người chơi:\n" +
                        "1. Chơi song song 2 giao diện:\n" +
                        "2. Sau khi kết thúc 15 câu hỏi thống kê điểm và hiển thị người chiến thắng\n" +
                        "Chế độ chơi theo chủ đề\n" +
                        "1. Chọn 1 trong số các chủ đề và chơi theo chủ đề đó\n" +
                        "Chúc bạn chơi vui và trở thành triệu phú!",
                "Hướng Dẫn Chơi", JOptionPane.INFORMATION_MESSAGE);
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainGameForm("Admin Tùng sói"));
    }
}
