package Game;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class LeaderboardForm extends JFrame {
    private JTable table;

    public LeaderboardForm() {
        setTitle("Bảng Xếp Hạng Người Chơi");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        String[] columnNames = {"STT", "Tên Người Chơi", "Điểm", "Thời Gian"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        table = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        loadScores(model);

        JButton btnClose = new JButton("Thoát");
        btnClose.addActionListener(e -> dispose());
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(btnClose);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void loadScores(DefaultTableModel model) {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3307/relo", "tungdcit", "");
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT username, prize, played_at FROM scores ORDER BY prize DESC, played_at ASC LIMIT 10");
             ResultSet rs = stmt.executeQuery()) {

            int index = 1;
            while (rs.next()) {
                String username = rs.getString("username");
                int prize = rs.getInt("prize");
                Timestamp time = rs.getTimestamp("played_at");

                model.addRow(new Object[]{index++, username, prize, time.toString()});
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải bảng xếp hạng: " + e.getMessage());
        }
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(LeaderboardForm::new);
    }
}

