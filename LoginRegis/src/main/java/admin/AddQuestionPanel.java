package admin;

import Game.Question;
import Game.QuestionDAO;
import javax.swing.*;
import java.awt.*;

public class AddQuestionPanel extends JFrame {
    private final JTextField questionField, aField, bField, cField, dField, correctField, ghichuField;
    private final JComboBox<String> levelCombo, themeCombo;
    private final AdminQuestionPanel parentPanel;

    public AddQuestionPanel(AdminQuestionPanel parentPanel) {
        this.parentPanel = parentPanel;

        setTitle("➕ Thêm câu hỏi");
        setSize(500, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        questionField = new JTextField();
        aField = new JTextField();
        bField = new JTextField();
        cField = new JTextField();
        dField = new JTextField();
        correctField = new JTextField();
        ghichuField = new JTextField();

        levelCombo = new JComboBox<>(new String[]{"Dễ", "Trung bình", "Khó"});
        themeCombo = new JComboBox<>(new String[]{"Công nghệ", "Thể thao", "Sức khỏe", "Âm nhạc", "Khoa học"});

        JPanel panel = new JPanel(new GridLayout(10, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        panel.add(new JLabel("Câu hỏi:"));
        panel.add(questionField);
        panel.add(new JLabel("A:"));
        panel.add(aField);
        panel.add(new JLabel("B:"));
        panel.add(bField);
        panel.add(new JLabel("C:"));
        panel.add(cField);
        panel.add(new JLabel("D:"));
        panel.add(dField);
        panel.add(new JLabel("Đáp án đúng (A/B/C/D):"));
        panel.add(correctField);
        panel.add(new JLabel("Ghi chú:"));
        panel.add(ghichuField);
        panel.add(new JLabel("Mức độ:"));
        panel.add(levelCombo);
        panel.add(new JLabel("Chủ đề:"));
        panel.add(themeCombo);

        JButton btnAdd = new JButton("💾 Lưu");
        btnAdd.setBackground(new Color(46, 204, 113));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.addActionListener(e -> addQuestion());

        JButton btnCancel = new JButton("❌ Hủy");
        btnCancel.setBackground(new Color(231, 76, 60));
        btnCancel.setForeground(Color.WHITE);
        btnCancel.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnCancel);

        setLayout(new BorderLayout(10, 10));
        add(panel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void addQuestion() {
        String question = questionField.getText().trim();
        String a = aField.getText().trim();
        String b = bField.getText().trim();
        String c = cField.getText().trim();
        String d = dField.getText().trim();
        String correct = correctField.getText().trim().toUpperCase();
        String ghichu = ghichuField.getText().trim();
        int level = mapLevel((String) levelCombo.getSelectedItem());
        String theme = (String) themeCombo.getSelectedItem();

        if (question.isEmpty() || a.isEmpty() || b.isEmpty() || c.isEmpty() || d.isEmpty()
                || !(correct.equals("A") || correct.equals("B") || correct.equals("C") || correct.equals("D"))) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ và chính xác thông tin.");
            return;
        }

        Question q = new Question(0, question, a, b, c, d, correct, ghichu, level, theme);
        boolean success = QuestionDAO.addQuestion(q);

        if (success) {
            JOptionPane.showMessageDialog(this, "✅ Đã thêm câu hỏi thành công.");
            parentPanel.loadQuestions();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "❌ Có lỗi khi thêm câu hỏi.");
        }
    }

    private int mapLevel(String text) {
        switch (text) {
            case "Dễ": return 1;
            case "Trung bình": return 2;
            case "Khó": return 3;
            default: return 1;
        }
    }
}
