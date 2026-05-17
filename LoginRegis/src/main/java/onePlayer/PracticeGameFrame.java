package onePlayer;

import Game.Question;
import Game.QuestionDAO;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

public class PracticeGameFrame extends JFrame {
    private final String username;
    private JTextArea questionArea, ghichuArea;
    private JButton btnA, btnB, btnC, btnD, btnNext, btnExit;
    private JLabel statusLabel;

    private List<Question> questionPool;
    private Question currentQuestion;
    private int selectedLevel;

    // Các biến để thống kê và làm lại câu sai
    private List<Question> wrongQuestions = new ArrayList<>();
    private int questionsAnswered = 0;
    private int correctAnswers = 0;

    public PracticeGameFrame(String username) {
        this.username = username;
        setTitle("Chế độ Luyện Tập - " + username);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(25, 118, 210));

        initUI();
        promptDifficulty();
    }

    private void initUI() {
        questionArea = new JTextArea();
        questionArea.setBounds(50, 30, 780, 80);
        questionArea.setWrapStyleWord(true);
        questionArea.setLineWrap(true);
        questionArea.setEditable(false);
        questionArea.setFont(new Font("Arial", Font.BOLD, 20));
        questionArea.setForeground(Color.WHITE);
        questionArea.setBackground(new Color(25, 118, 210));
        add(questionArea);

        btnA = createAnswerButton("A", 50, 130);
        btnB = createAnswerButton("B", 460, 130);
        btnC = createAnswerButton("C", 50, 200);
        btnD = createAnswerButton("D", 460, 200);
        add(btnA); add(btnB); add(btnC); add(btnD);

        ghichuArea = new JTextArea();
        ghichuArea.setBounds(50, 270, 780, 80);
        ghichuArea.setFont(new Font("Arial", Font.ITALIC, 16));
        ghichuArea.setWrapStyleWord(true);
        ghichuArea.setLineWrap(true);
        ghichuArea.setEditable(false);
        ghichuArea.setForeground(Color.YELLOW);
        ghichuArea.setBackground(new Color(25, 118, 210));
        add(ghichuArea);

        btnNext = new JButton("Câu tiếp theo");
        btnNext.setBounds(360, 370, 180, 40);
        btnNext.setFont(new Font("Arial", Font.BOLD, 16));
        btnNext.setEnabled(false);
        btnNext.addActionListener(e -> loadNextQuestion());
        add(btnNext);

        btnExit = new JButton("Kết thúc");
        btnExit.setBounds(50, 500, 120, 40);
        btnExit.setFont(new Font("Arial", Font.BOLD, 16));
        btnExit.setBackground(new Color(220, 53, 69)); // Màu đỏ
        btnExit.setForeground(Color.WHITE);
        btnExit.addActionListener(e -> showSummaryAndExit());
        add(btnExit);

        statusLabel = new JLabel("", SwingConstants.CENTER);
        statusLabel.setBounds(50, 420, 780, 30);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        statusLabel.setForeground(Color.WHITE);
        add(statusLabel);
    }

    private JButton createAnswerButton(String label, int x, int y) {
        JButton btn = new JButton();
        btn.setBounds(x, y, 350, 50);
        btn.setFont(new Font("Arial", Font.BOLD, 16));
        btn.setBackground(new Color(0, 102, 204));
        btn.setForeground(Color.WHITE);
        btn.addActionListener(e -> handleAnswer(label, btn));
        return btn;
    }

    private void promptDifficulty() {
        String[] levels = {"Dễ", "Trung bình", "Khó"};
        String selected = (String) JOptionPane.showInputDialog(
                this,
                "Chọn mức độ luyện tập:",
                "Chế độ luyện tập",
                JOptionPane.QUESTION_MESSAGE,
                null,
                levels,
                levels[0]
        );
        if (selected == null) {
            dispose(); // Nếu người dùng hủy, đóng cửa sổ
            return;
        }

        if ("Dễ".equals(selected)) selectedLevel = 1;
        else if ("Trung bình".equals(selected)) selectedLevel = 2;
        else if ("Khó".equals(selected)) selectedLevel = 3;

        questionPool = QuestionDAO.getAllQuestions().stream()
                .filter(q -> q.getLevel() == selectedLevel)
                .collect(Collectors.toList());

        if (questionPool.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không có câu hỏi nào cho mức độ này.");
            dispose();
            return;
        }

        // Bắt đầu game sau khi chọn độ khó
        setVisible(true);
        loadNextQuestion();
    }

    private void loadNextQuestion() {
        if (questionPool.isEmpty()) {
            showSummaryAndExit(); // Khi hết câu hỏi, hiển thị thống kê
            return;
        }
        resetUI();
        currentQuestion = questionPool.remove(new Random().nextInt(questionPool.size()));
        questionArea.setText(currentQuestion.getQuestion());
        btnA.setText("A. " + currentQuestion.getA());
        btnB.setText("B. " + currentQuestion.getB());
        btnC.setText("C. " + currentQuestion.getC());
        btnD.setText("D. " + currentQuestion.getD());
    }

    private void handleAnswer(String answer, JButton btn) {
        disableAnswerButtons();
        questionsAnswered++;

        if (answer.equalsIgnoreCase(currentQuestion.getCorrect())) {
            btn.setBackground(Color.GREEN);
            statusLabel.setText("✅ Chính xác!");
            correctAnswers++;
        } else {
            btn.setBackground(Color.RED);
            statusLabel.setText("❌ Sai rồi! Đáp án đúng: " + currentQuestion.getCorrect());
            highlightCorrectAnswer();
            wrongQuestions.add(currentQuestion); // Lưu câu sai
        }

        ghichuArea.setText("📘 Giải thích: " + currentQuestion.getGhichu());
        btnNext.setEnabled(true);
    }

    private void disableAnswerButtons() {
        btnA.setEnabled(false);
        btnB.setEnabled(false);
        btnC.setEnabled(false);
        btnD.setEnabled(false);
    }

    private void highlightCorrectAnswer() {
        switch (currentQuestion.getCorrect().toUpperCase()) {
            case "A": btnA.setBackground(Color.GREEN); break;
            case "B": btnB.setBackground(Color.GREEN); break;
            case "C": btnC.setBackground(Color.GREEN); break;
            case "D": btnD.setBackground(Color.GREEN); break;
        }
    }

    private void resetUI() {
        ghichuArea.setText("");
        statusLabel.setText("");
        btnNext.setEnabled(false);

        JButton[] buttons = {btnA, btnB, btnC, btnD};
        for (JButton btn : buttons) {
            btn.setEnabled(true);
            btn.setBackground(new Color(0, 102, 204));
            btn.setForeground(Color.WHITE);
        }
    }

    private void showSummaryAndExit() {
        // Vô hiệu hóa các nút để tránh người dùng bấm thêm
        disableAnswerButtons();
        btnNext.setEnabled(false);
        btnExit.setEnabled(false);

        int wrongAnswers = questionsAnswered - correctAnswers;
        StringBuilder summary = new StringBuilder();
        summary.append("Tổng kết phiên luyện tập:\n\n");
        summary.append("Tổng số câu đã làm: ").append(questionsAnswered).append("\n");
        summary.append("✅ Số câu đúng: ").append(correctAnswers).append("\n");
        summary.append("❌ Số câu sai: ").append(wrongAnswers).append("\n\n");

        Object[] options;
        if (!wrongQuestions.isEmpty()) {
            summary.append("Bạn có muốn làm lại các câu đã trả lời sai không?");
            options = new Object[]{"Làm lại câu sai", "Kết thúc"};
        } else {
            summary.append("Bạn đã làm rất tốt!");
            options = new Object[]{"Kết thúc"};
        }

        int choice = JOptionPane.showOptionDialog(
                this,
                summary.toString(),
                "Kết thúc luyện tập",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (options.length > 1 && choice == 0) {
            reviewWrongQuestions();
        } else {
            dispose(); // Đóng cửa sổ
        }
    }

    private void reviewWrongQuestions() {
        questionPool = new ArrayList<>(wrongQuestions);
        wrongQuestions.clear();
        questionsAnswered = 0;
        correctAnswers = 0;

        setTitle("Làm lại các câu sai - " + username);
        statusLabel.setText("Bắt đầu làm lại các câu sai.");
        btnExit.setEnabled(true);

        loadNextQuestion();
    }
}