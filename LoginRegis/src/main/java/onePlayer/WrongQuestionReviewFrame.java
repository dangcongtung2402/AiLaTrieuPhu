package onePlayer;

import Game.Question;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class WrongQuestionReviewFrame extends JFrame {
    public WrongQuestionReviewFrame(List<Question> wrongQuestions) {
        setTitle("Các Câu Hỏi Trả Lời Sai");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        String[] columns = {"Câu hỏi", "Đáp án đúng"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        table.setRowHeight(60);
        table.getColumnModel().getColumn(0).setPreferredWidth(500);

        for (Question q : wrongQuestions) {
            model.addRow(new Object[]{q.getQuestion(), q.getCorrect() + ". " + q.getCorrectAnswer()});
        }

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        JButton btnClose = new JButton("Đóng");
        btnClose.addActionListener(e -> dispose());
        JPanel panel = new JPanel();
        panel.add(btnClose);
        add(panel, BorderLayout.SOUTH);

        setVisible(true);
    }
}
