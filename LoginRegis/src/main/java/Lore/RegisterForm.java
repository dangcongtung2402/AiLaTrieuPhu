package Lore;

import org.mindrot.jbcrypt.BCrypt;

import javax.swing.*;
import java.awt.*;

public class RegisterForm extends JFrame {
    private JTextField txtUsername, txtContact;
    private JPasswordField txtPassword, txtConfirmPassword;
    private JButton btnShowPassword, btnShowConfirmPassword;

    public RegisterForm() {
        setTitle("Đăng ký tài khoản");
        setSize(600, 450);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(76, 175, 80)); // Xanh lá

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createLineBorder(new Color(56, 142, 60), 2));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("TẠO TÀI KHOẢN", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 36));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(titleLabel, gbc);

        JLabel userLabel = new JLabel("Tên tài khoản:");
        userLabel.setForeground(Color.WHITE);
        userLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(userLabel, gbc);

        txtUsername = new JTextField(20);
        txtUsername.setBorder(BorderFactory.createLineBorder(new Color(56, 142, 60), 1));
        gbc.gridx = 1;
        panel.add(txtUsername, gbc);

        JLabel contactLabel = new JLabel("Email:");
        contactLabel.setForeground(Color.WHITE);
        contactLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(contactLabel, gbc);

        txtContact = new JTextField(20);
        txtContact.setBorder(BorderFactory.createLineBorder(new Color(56, 142, 60), 1));
        gbc.gridx = 1;
        panel.add(txtContact, gbc);

        JLabel passLabel = new JLabel("Mật khẩu:");
        passLabel.setForeground(Color.WHITE);
        passLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(passLabel, gbc);

        JPanel passwordPanel = new JPanel(new BorderLayout());
        passwordPanel.setOpaque(false);
        txtPassword = new JPasswordField(20);
        txtPassword.setBorder(BorderFactory.createLineBorder(new Color(56, 142, 60), 1));
        btnShowPassword = new JButton("👁️");
        btnShowPassword.setPreferredSize(new Dimension(30, 30));
        btnShowPassword.setBorderPainted(false);
        btnShowPassword.setContentAreaFilled(false);
        btnShowPassword.setFocusPainted(false);
        passwordPanel.add(txtPassword, BorderLayout.CENTER);
        passwordPanel.add(btnShowPassword, BorderLayout.EAST);
        gbc.gridx = 1;
        panel.add(passwordPanel, gbc);

        JLabel confirmPassLabel = new JLabel("Xác nhận mật khẩu:");
        confirmPassLabel.setForeground(Color.WHITE);
        confirmPassLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(confirmPassLabel, gbc);

        JPanel confirmPasswordPanel = new JPanel(new BorderLayout());
        confirmPasswordPanel.setOpaque(false);
        txtConfirmPassword = new JPasswordField(20);
        txtConfirmPassword.setBorder(BorderFactory.createLineBorder(new Color(56, 142, 60), 1));
        btnShowConfirmPassword = new JButton("👁️");
        btnShowConfirmPassword.setPreferredSize(new Dimension(30, 30));
        btnShowConfirmPassword.setBorderPainted(false);
        btnShowConfirmPassword.setContentAreaFilled(false);
        btnShowConfirmPassword.setFocusPainted(false);
        confirmPasswordPanel.add(txtConfirmPassword, BorderLayout.CENTER);
        confirmPasswordPanel.add(btnShowConfirmPassword, BorderLayout.EAST);
        gbc.gridx = 1;
        panel.add(confirmPasswordPanel, gbc);

        JButton btnRegister = new JButton("Đăng ký");
        btnRegister.setBackground(new Color(40, 120, 40));
        btnRegister.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 5;
        panel.add(btnRegister, gbc);

        JButton btnBack = new JButton("Quay lại");
        btnBack.setBackground(new Color(150, 150, 150));
        btnBack.setForeground(Color.BLACK);
        gbc.gridx = 1;
        panel.add(btnBack, gbc);

        btnShowPassword.addActionListener(e -> togglePasswordVisibility(txtPassword, btnShowPassword));
        btnShowConfirmPassword.addActionListener(e -> togglePasswordVisibility(txtConfirmPassword, btnShowConfirmPassword));
        btnRegister.addActionListener(e -> registerUser());
        btnBack.addActionListener(e -> {
            dispose();
            new LoginForm();
        });

        add(panel);
        setVisible(true);
    }

    private void togglePasswordVisibility(JPasswordField passwordField, JButton showButton) {
        if (passwordField.getEchoChar() == 0) {
            passwordField.setEchoChar('•'); // Ẩn mật khẩu
            showButton.setText("👁️");
        } else {
            passwordField.setEchoChar((char) 0); // Hiện mật khẩu
            showButton.setText("👁️");
        }
    }

    private void registerUser() {
        String username = txtUsername.getText().trim();
        String email = txtContact.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String confirmPassword = new String(txtConfirmPassword.getPassword()).trim();

        // Kiểm tra thông tin bắt buộc
        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "❗ Vui lòng điền đầy đủ thông tin.");
            return;
        }

        // Kiểm tra định dạng email (phải chứa @gmail.com)
        boolean isEmail = email.matches("^[\\w-\\.]+@gmail\\.com$");
        if (!isEmail) {
            JOptionPane.showMessageDialog(this, "❌ Email phải thuộc miền @gmail.com!");
            return;
        }

        // Kiểm tra password
        if (!isValidPassword(password)) {
            JOptionPane.showMessageDialog(this, "❌ Password phải có ít nhất 6 ký tự, 1 chữ HOA, 1 ký tự đặc biệt và 1 số.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "❌ Mật khẩu xác nhận không khớp.");
            return;
        }

        // Kiểm tra username hoặc email đã tồn tại
        if (Database.usernameExists(username)) {
            JOptionPane.showMessageDialog(this, "⚠️ Username đã tồn tại!");
            return;
        }

        if (Database.emailExists(email)) {
            JOptionPane.showMessageDialog(this, "⚠️ Email đã được sử dụng!");
            return;
        }

        // Kiểm tra lại email trước khi chèn
        if (email == null || email.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "❗ Email không hợp lệ để lưu vào cơ sở dữ liệu!");
            return;
        }

        // Lưu người dùng vào cơ sở dữ liệu
        Database.insertUser(username, email, BCrypt.hashpw(password, BCrypt.gensalt()));
        JOptionPane.showMessageDialog(this, "✅ Đăng ký thành công!");
        new LoginForm();
        dispose();
    }

    private boolean isValidPassword(String password) {
        return password.length() >= 6
                && password.matches(".*[A-Z].*")
                && password.matches(".*[0-9].*")
                && password.matches(".*[!@#$%^&*(),.?\":{}|<>].*");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(RegisterForm::new);
    }
}