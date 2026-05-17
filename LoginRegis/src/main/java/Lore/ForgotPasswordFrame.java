package Lore;

import org.mindrot.jbcrypt.BCrypt;

import javax.swing.*;
import java.awt.*;
import java.io.InputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Properties;
import java.util.Random;
import javax.mail.*;
import javax.mail.internet.*;

public class ForgotPasswordFrame extends JFrame {
    private JTextField contactField;
    private JTextField otpField;
    private JTextField captchaField;
    private JPasswordField newPasswordField;
    private JLabel captchaDisplayLabel;
    private JButton sendOtpBtn, confirmBtn, backBtn;
    private String generatedCaptcha = "";
    private String generatedOTP = "";
    private long otpTimestamp = 0;
    private String matchedUsername = "";
    private String matchedEmail = "";
    private final Properties emailProps;

    public ForgotPasswordFrame() {
        setTitle("Khôi phục mật khẩu qua Email");
        setSize(600, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(3, 169, 244));

        emailProps = loadEmailProperties();

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("QUÊN MẬT KHẨU", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 36));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(titleLabel, gbc);

        JLabel contactLabel = new JLabel("Nhập Email:");
        contactLabel.setForeground(Color.WHITE);
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(contactLabel, gbc);

        contactField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(contactField, gbc);

        sendOtpBtn = new JButton("Gửi mã xác thực");
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(sendOtpBtn, gbc);

        JLabel otpLabel = new JLabel("Mã OTP:");
        otpLabel.setForeground(Color.WHITE);
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(otpLabel, gbc);

        otpField = new JTextField(20);
        otpField.setEnabled(false);
        gbc.gridx = 1;
        panel.add(otpField, gbc);

        JLabel captchaTextLabel = new JLabel("Nhập CAPTCHA:");
        captchaTextLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(captchaTextLabel, gbc);

        captchaField = new JTextField(20);
        captchaField.setEnabled(false);
        gbc.gridx = 1;
        panel.add(captchaField, gbc);

        captchaDisplayLabel = new JLabel("", SwingConstants.CENTER);
        captchaDisplayLabel.setFont(new Font("Consolas", Font.BOLD, 24));
        captchaDisplayLabel.setForeground(Color.YELLOW);
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 5;
        panel.add(captchaDisplayLabel, gbc);

        JLabel newPassLabel = new JLabel("Mật khẩu mới:");
        newPassLabel.setForeground(Color.WHITE);
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 6;
        panel.add(newPassLabel, gbc);

        newPasswordField = new JPasswordField(20);
        newPasswordField.setEnabled(false);
        gbc.gridx = 1;
        panel.add(newPasswordField, gbc);

        confirmBtn = new JButton("Xác nhận");
        confirmBtn.setEnabled(false);
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 7;
        panel.add(confirmBtn, gbc);

        backBtn = new JButton("Quay lại");
        gbc.gridx = 1;
        panel.add(backBtn, gbc);

        sendOtpBtn.addActionListener(e -> sendOtp());
        confirmBtn.addActionListener(e -> verifyOtpAndCaptcha());
        backBtn.addActionListener(e -> {
            dispose();
            new LoginForm();
        });

        add(panel);
        setVisible(true);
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

    private void sendOtp() {
        String email = contactField.getText().trim();

        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Vui lòng nhập Email!");
            return;
        }

        boolean isEmail = email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,6}$");

        if (!isEmail) {
            JOptionPane.showMessageDialog(this, "⚠️ Định dạng Email không hợp lệ!");
            return;
        }

        try (Connection conn = Database.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT username, email FROM users WHERE email = ?");
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                matchedUsername = rs.getString("username");
                matchedEmail = rs.getString("email");

                generatedOTP = generateOTP();
                generatedCaptcha = generateRandomCaptcha(5);
                otpTimestamp = System.currentTimeMillis();

                sendEmail(matchedEmail, generatedOTP);

                captchaDisplayLabel.setText(generatedCaptcha);
                otpField.setEnabled(true);
                captchaField.setEnabled(true);
                newPasswordField.setEnabled(true);
                confirmBtn.setEnabled(true);

                JOptionPane.showMessageDialog(this, "✅ Mã xác thực đã gửi vào email!");
            } else {
                JOptionPane.showMessageDialog(this, "❌ Không tìm thấy tài khoản với thông tin đã nhập!");
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "⚠️ Lỗi kết nối CSDL!");
        }
    }

    private void verifyOtpAndCaptcha() {
        String enteredOtp = otpField.getText().trim();
        String enteredCaptcha = captchaField.getText().trim();
        String newPass = String.valueOf(newPasswordField.getPassword());

        if (System.currentTimeMillis() - otpTimestamp > 5 * 60 * 1000) {
            JOptionPane.showMessageDialog(this, "❌ Mã OTP đã hết hạn!");
            return;
        }

        if (!enteredOtp.equals(generatedOTP)) {
            JOptionPane.showMessageDialog(this, "❌ Mã OTP không đúng!");
            return;
        }

        if (!enteredCaptcha.equalsIgnoreCase(generatedCaptcha)) {
            JOptionPane.showMessageDialog(this, "❌ CAPTCHA không đúng!");
            return;
        }

        if (!isValidPassword(newPass)) {
            JOptionPane.showMessageDialog(this, "❌ Mật khẩu phải có ít nhất 6 ký tự, 1 chữ HOA, 1 số và 1 ký tự đặc biệt.");
            return;
        }

        try (Connection conn = Database.getConnection()) {
            PreparedStatement update = conn.prepareStatement("UPDATE users SET password = ? WHERE username = ?");
            update.setString(1, BCrypt.hashpw(newPass, BCrypt.gensalt()));
            update.setString(2, matchedUsername);
            update.executeUpdate();

            JOptionPane.showMessageDialog(this, "✅ Đặt lại mật khẩu thành công!");
            dispose();
            new LoginForm();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "⚠️ Đặt lại mật khẩu thất bại!");
        }
    }

    private boolean isValidPassword(String password) {
        return password.length() >= 6
                && password.matches(".*[A-Z].*")
                && password.matches(".*[0-9].*")
                && password.matches(".*[!@#$%^&*(),.?\":{}|<>].*");
    }

    private String generateOTP() {
        Random rnd = new Random();
        int number = 100000 + rnd.nextInt(900000);
        return String.valueOf(number);
    }

    private String generateRandomCaptcha(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder captcha = new StringBuilder();
        Random rnd = new Random();
        for (int i = 0; i < length; i++) {
            captcha.append(chars.charAt(rnd.nextInt(chars.length())));
        }
        return captcha.toString();
    }

    private void sendEmail(String toEmail, String otpCode) {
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
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("Mã OTP đặt lại mật khẩu");
            message.setText("Mã OTP của bạn là: " + otpCode + "\nLưu ý: Mã có hiệu lực trong 5 phút.");

            Transport.send(message);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "⚠️ Gửi Email thất bại!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ForgotPasswordFrame::new);
    }
}