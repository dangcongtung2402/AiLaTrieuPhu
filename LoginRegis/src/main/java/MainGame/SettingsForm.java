package MainGame;

import utils.MusicPlayer;
import config.Settings;

import javax.swing.*;
import java.awt.*;

public class SettingsForm extends JFrame {
    private JCheckBox musicCheckbox;
    private JCheckBox sfxCheckbox;
    private JComboBox<String> fontSizeComboBox;
    private MusicPlayer musicPlayer;

    public SettingsForm(String username, MusicPlayer musicPlayer) {
        this.musicPlayer = musicPlayer;
        setTitle("Cài Đặt");
        setSize(400, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(new Color(40, 44, 52));
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("Cài Đặt", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        musicCheckbox = new JCheckBox("🎵 Bật nhạc nền");
        musicCheckbox.setSelected(Settings.isMusicEnabled);
        musicCheckbox.setFont(new Font("Arial", Font.PLAIN, 18));
        musicCheckbox.setBackground(new Color(40, 44, 52));
        musicCheckbox.setForeground(Color.WHITE);
        musicCheckbox.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(musicCheckbox);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        sfxCheckbox = new JCheckBox("🔊 Bật hiệu ứng âm thanh");
        sfxCheckbox.setSelected(Settings.isSoundEnabled);
        sfxCheckbox.setFont(new Font("Arial", Font.PLAIN, 18));
        sfxCheckbox.setBackground(new Color(40, 44, 52));
        sfxCheckbox.setForeground(Color.WHITE);
        sfxCheckbox.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(sfxCheckbox);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        JLabel fontSizeLabel = new JLabel("🔠 Cỡ chữ:");
        fontSizeLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        fontSizeLabel.setForeground(Color.WHITE);
        fontSizeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(fontSizeLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        String[] fontSizes = {"Nhỏ", "Vừa", "Lớn"};
        fontSizeComboBox = new JComboBox<>(fontSizes);
        fontSizeComboBox.setSelectedItem(Settings.fontSize);
        fontSizeComboBox.setMaximumSize(new Dimension(150, 30));
        fontSizeComboBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(fontSizeComboBox);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        JButton saveButton = new JButton("💾 Lưu");
        saveButton.setFont(new Font("Arial", Font.BOLD, 16));
        saveButton.setBackground(new Color(0, 123, 255));
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusPainted(false);
        saveButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        saveButton.addActionListener(e -> {
            // Cập nhật cài đặt toàn cục
            Settings.isMusicEnabled = musicCheckbox.isSelected();
            Settings.isSoundEnabled = sfxCheckbox.isSelected();
            Settings.fontSize = (String) fontSizeComboBox.getSelectedItem();

            // Áp dụng trực tiếp
            MusicPlayer.setMusicEnabled(Settings.isMusicEnabled);
            MusicPlayer.setSfxEnabled(Settings.isSoundEnabled);

            if (Settings.isMusicEnabled) {
                musicPlayer.resumeMusic();
            } else {
                musicPlayer.pauseMusic();
            }

            JOptionPane.showMessageDialog(this,
                    "✅ Đã lưu cài đặt:\n" +
                            "Nhạc nền: " + (Settings.isMusicEnabled ? "Bật" : "Tắt") + "\n" +
                            "Hiệu ứng: " + (Settings.isSoundEnabled ? "Bật" : "Tắt") + "\n" +
                            "Cỡ chữ: " + Settings.fontSize,
                    "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        });

        mainPanel.add(saveButton);
        add(mainPanel);
        setVisible(true);
    }
}
