package Lore;

import Game.MainGameForm;
import admin.AdminQuestionPanel;
import org.mindrot.jbcrypt.BCrypt;

import javax.swing.*;
import java.awt.*;
import java.io.InputStream;
import java.io.IOException;
import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;
import java.awt.event.*;
import java.util.Random;

public class LoginForm extends JFrame {
    private final JTextField txtUsername;
    private final JPasswordField txtPassword;
    private final Properties emailProps;
    private JButton btnShowPassword;

    public LoginForm() {
        setTitle("Đăng nhập");
        setSize(600, 400);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        emailProps = loadEmailProperties();
        getContentPane().setBackground(new Color(33, 150, 243));

        JPanel mainPanel = new JPanel();
        mainPanel.setOpaque(false);
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        JLabel titleLabel = new JLabel("ĐĂNG NHẬP", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 36));
        titleLabel.setForeground(Color.WHITE);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 15));
        formPanel.setOpaque(false);
        formPanel.setMaximumSize(new Dimension(400, 150));

        formPanel.add(createLabel("Tên tài khoản:"));
        txtUsername = new JTextField();
        formPanel.add(txtUsername);

        formPanel.add(createLabel("Mật khẩu:"));
        JPanel passwordPanel = new JPanel(new BorderLayout());
        passwordPanel.setOpaque(false);
        txtPassword = new JPasswordField();
        btnShowPassword = new JButton("👁️");
        btnShowPassword.setPreferredSize(new Dimension(30, 30));
        btnShowPassword.setBorderPainted(false);
        btnShowPassword.setContentAreaFilled(false);
        btnShowPassword.setFocusPainted(false);
        passwordPanel.add(txtPassword, BorderLayout.CENTER);
        passwordPanel.add(btnShowPassword, BorderLayout.EAST);
        formPanel.add(passwordPanel);

        mainPanel.add(formPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        // Tạo 2 nút
        JButton btnLogin = new JButton("Đăng nhập");
        btnLogin.setBackground(new Color(0, 102, 204));
        btnLogin.setForeground(Color.WHITE);

        JButton btnBack = new JButton("Quay lại");
        btnBack.setBackground(Color.LIGHT_GRAY);
        btnBack.setForeground(Color.BLACK);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0)); // 20 là khoảng cách giữa 2 nút
        buttonPanel.setOpaque(false);
        buttonPanel.add(btnLogin);
        buttonPanel.add(btnBack);

        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(buttonPanel);
        mainPanel.add(Box.createVerticalStrut(10));


        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setOpaque(false);

        JLabel registerLabel = new JLabel("Chưa có tài khoản? ");
        registerLabel.setForeground(Color.WHITE);

        JLabel registerLink = new JLabel("<HTML><U>Đăng ký ngay</U></HTML>");
        registerLink.setForeground(Color.YELLOW);
        registerLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel forgotLabel = new JLabel(" | ");
        forgotLabel.setForeground(Color.WHITE);

        JLabel forgotLink = new JLabel("<HTML><U>Quên mật khẩu?</U></HTML>");
        forgotLink.setForeground(Color.YELLOW);
        forgotLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        bottomPanel.add(registerLabel);
        bottomPanel.add(registerLink);
        bottomPanel.add(forgotLabel);
        bottomPanel.add(forgotLink);

        mainPanel.add(bottomPanel);

        btnShowPassword.addActionListener(e -> togglePasswordVisibility(txtPassword, btnShowPassword));
        btnLogin.addActionListener(e -> loginUser());
        btnBack.addActionListener(e -> {
            new MainGameForm(txtUsername.getText().trim());
            dispose();
        });
        registerLink.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                dispose();
                new RegisterForm();
            }
        });
        forgotLink.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                String username = txtUsername.getText().trim();
                if (username.isEmpty()) {
                    JOptionPane.showMessageDialog(LoginForm.this, "⚠️ Vui lòng nhập tên tài khoản để reset mật khẩu.");
                } else {
                    showResetPasswordOptions(username);
                }
            }
        });

        add(mainPanel);
        setVisible(true);
    }

    private void togglePasswordVisibility(JPasswordField passwordField, JButton showButton) {
        if (passwordField.getEchoChar() == 0) {
            passwordField.setEchoChar('•');
            showButton.setText("👁️");
        } else {
            passwordField.setEchoChar((char) 0);
            showButton.setText("👁️");
        }
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        return label;
    }

    private Properties loadEmailProperties() {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("email.properties")) {
            if (input == null) {
                JOptionPane.showMessageDialog(this, "⚠️ Không tìm thấy tệp email.properties trong classpath!");
                return props;
            }
            props.load(input);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "⚠️ Lỗi tải cấu hình email!");
            e.printStackTrace();
        }
        return props;
    }

    private void loginUser() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (!Database.usernameExists(username)) {
            JOptionPane.showMessageDialog(this, "⚠️ Username chưa tồn tại, mời đăng ký mới.");
            new RegisterForm();
            dispose();
        } else if (Database.validateLogin(username, password)) {
            String role = Database.getUserRole(username);
            JOptionPane.showMessageDialog(this, "✅ Đăng nhập thành công!");
            if ("admin".equalsIgnoreCase(role)) {
                new AdminQuestionPanel().setVisible(true);
            } else {
                new MainGameForm(username).setVisible(true);
            }
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "❌ Sai mật khẩu! Bạn có thể bấm 'Quên mật khẩu' để đặt lại.");
        }
    }



    private void showResetPasswordOptions(String username) {
        if (!Database.usernameExists(username)) {
            JOptionPane.showMessageDialog(this, "⚠️ Username không tồn tại!");
            return;
        }

        JPanel panel = new JPanel(new GridLayout(2, 1, 10, 10));
        JButton autoResetButton = new JButton("Đổi mật khẩu thủ công");
        JButton manualResetButton = new JButton("Đổi mật khẩu tự động");
        panel.add(autoResetButton);
        panel.add(manualResetButton);

        JDialog dialog = new JDialog(this, "Chọn cách đặt lại mật khẩu", true);
        dialog.setLayout(new BorderLayout());
        dialog.add(panel, BorderLayout.CENTER);
        dialog.setSize(300, 150);
        dialog.setLocationRelativeTo(this);

        autoResetButton.addActionListener(e -> {
            resetPasswordAuto(username);
            dialog.dispose();
        });

        manualResetButton.addActionListener(e -> {
            resetPasswordManual(username);
            dialog.dispose();
        });

        dialog.setVisible(true);
    }

    private void resetPasswordAuto(String username) {
        String email = Database.getEmailByUsername(username);
        if (email == null || email.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "❌ Không tìm thấy email liên kết với tài khoản này!");
            return;
        }

        String otp = generateOTP();
        boolean emailSent = sendOTPByEmail(email, otp);
        if (!emailSent) {
            JOptionPane.showMessageDialog(this, "❌ Gửi OTP thất bại, vui lòng kiểm tra cấu hình email!");
            return;
        }
        JOptionPane.showMessageDialog(this, "📧 Mã OTP đã được gửi qua email!");

        // Yêu cầu nhập OTP
        String userOTP = JOptionPane.showInputDialog(this, "Nhập mã OTP:");
        if (userOTP == null || !userOTP.trim().equals(otp)) {
            JOptionPane.showMessageDialog(this, "❌ Mã OTP không đúng!");
            return;
        }

        // Sau khi OTP hợp lệ, yêu cầu nhập mật khẩu mới
        JPasswordField newPass = new JPasswordField(20);
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.add(new JLabel("Nhập mật khẩu mới:"));
        panel.add(newPass);

        int result = JOptionPane.showConfirmDialog(this, panel, "Đặt lại mật khẩu", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String pass = new String(newPass.getPassword()).trim();
            if (isValidPassword(pass)) {
                Database.updatePassword(username, BCrypt.hashpw(pass, BCrypt.gensalt()));
                JOptionPane.showMessageDialog(this, "✅ Đổi mật khẩu thành công! Vui lòng đăng nhập lại.");
            } else {
                JOptionPane.showMessageDialog(this, "❌ Mật khẩu phải có ít nhất 6 ký tự, 1 chữ HOA, 1 số và 1 ký tự đặc biệt.");
            }
        }
    }

    private void resetPasswordManual(String username) {
        String email = Database.getEmailByUsername(username);
        if (email == null || email.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "❌ Không tìm thấy email liên kết với tài khoản này!");
            return;
        }

        String randomPassword = generateRandomPassword(10);

        Database.updatePassword(username, BCrypt.hashpw(randomPassword, BCrypt.gensalt()));

        boolean emailSent = sendNewPasswordByEmail(email, randomPassword);
        if (emailSent) {
            JOptionPane.showMessageDialog(this, "✅ Mật khẩu mới đã được gửi đến email của bạn!");
        } else {
            JOptionPane.showMessageDialog(this, "❌ Gửi email thất bại!");
        }
    }

    private String generateRandomPassword(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@#$%";
        StringBuilder password = new StringBuilder();
        Random rnd = new Random();
        for (int i = 0; i < length; i++) {
            password.append(chars.charAt(rnd.nextInt(chars.length())));
        }
        return password.toString();
    }

    private boolean sendNewPasswordByEmail(String email, String newPassword) {
        try {
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", "smtp.gmail.com");
            props.put("mail.smtp.port", "587");

            Session session = Session.getInstance(props, new Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(emailProps.getProperty("email"), emailProps.getProperty("password"));
                }
            });

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(emailProps.getProperty("email")));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(email));
            message.setSubject("Mật khẩu mới của bạn");
            message.setText("Mật khẩu mới của bạn là: " + newPassword + "\nVui lòng đăng nhập và đổi lại mật khẩu ngay.");

            Transport.send(message);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }



    private String generateOTP() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(1000000));
    }

    private boolean sendOTPByEmail(String email, String otp) {
        try {
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", "smtp.gmail.com");
            props.put("mail.smtp.port", "587");

            Session session = Session.getInstance(props, new Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(emailProps.getProperty("email"), emailProps.getProperty("password"));
                }
            });

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(emailProps.getProperty("email")));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(email));
            message.setSubject("Mã OTP để đặt lại mật khẩu");
            message.setText("Mã OTP của bạn là: " + otp);
            Transport.send(message);
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "⚠️ Gửi Email thất bại: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private boolean isValidPassword(String password) {
        return password.length() >= 6
                && password.matches(".*[A-Z].*")
                && password.matches(".*[0-9].*")
                && password.matches(".*[@#$%].*");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginForm::new);
    }
}