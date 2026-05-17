package onePlayer;

import Game.MainGameForm;
import Game.Question;
import Game.QuestionDAO;
import Lore.Database;
import Lore.LoginForm;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameFrame extends JFrame {
    private JButton btnA, btnB, btnC, btnD, btn5050, btnCall, btnAudience, btnLogout;
    private final JLabel[] scoreLabels = new JLabel[15];
    private JLabel countdownLabel;
    private JTextArea ghichuArea;
    private JLabel helpMessageLabel;
    private JTextArea questionArea;
    private JLabel lblKetQua;
    private JButton btnShowGhichu;

    private int timeLeft = 30;
    private Timer timer;
    private Timer clearMessageTimer;

    private int currentLevel = 1;
    private Question currentQuestion;

    private final String username;
    private final String theme;

    private boolean used5050 = false;
    private boolean usedCall = false;
    private boolean usedAudience = false;

    private final long[] prizeValues = {
            200_000, 400_000, 600_000, 1_000_000, 2_000_000,
            3_000_000, 6_000_000, 10_000_000, 14_000_000, 22_000_000,
            30_000_000, 40_000_000, 60_000_000, 85_000_000, 150_000_000
    };

    public GameFrame(String username, String theme) {
        this.username = username;
        this.theme = theme;
        setTitle("Ai Là Triệu Phú - Người chơi: " + username + (theme != null ? " - Chủ đề: " + theme : ""));
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screenSize.width, screenSize.height);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        highlightQuestion(currentLevel);
        loadQuestion(currentLevel);
        setVisible(true);
    }

    private void initComponents() {
        getContentPane().setBackground(new Color(0, 51, 153));
        setLayout(null);

        lblKetQua = new JLabel("", SwingConstants.CENTER);
        lblKetQua.setFont(new Font("Arial", Font.BOLD, 32));
        lblKetQua.setForeground(Color.GREEN);
        lblKetQua.setBackground(new Color(30, 50, 40));
        lblKetQua.setOpaque(true);
        lblKetQua.setBounds(300, 370, 500, 40);
        lblKetQua.setVisible(false);
        add(lblKetQua);

        questionArea = new JTextArea("Câu hỏi sẽ hiển thị ở đây");
        questionArea.setBounds(120, 450, 800, 80);
        questionArea.setFont(new Font("Arial", Font.BOLD, 22));
        questionArea.setForeground(Color.WHITE);
        questionArea.setBackground(new Color(0, 102, 204));
        questionArea.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        questionArea.setEditable(false);
        add(questionArea);

        Font answerFont = new Font("Arial", Font.BOLD, 18);
        btnA = new JButton("A. ");
        btnB = new JButton("B. ");
        btnC = new JButton("C. ");
        btnD = new JButton("D. ");
        JButton[] buttons = {btnA, btnB, btnC, btnD};

        for (JButton btn : buttons) {
            btn.setFont(answerFont);
            btn.setBackground(new Color(0, 76, 153));
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
        }

        btnA.setBounds(20, 600, 500, 50);
        btnB.setBounds(620, 600, 500, 50);
        btnC.setBounds(20, 700, 500, 50);
        btnD.setBounds(620, 700, 500, 50);

        add(btnA);
        add(btnB);
        add(btnC);
        add(btnD);

        btnA.addActionListener(e -> handleAnswer("A", btnA));
        btnB.addActionListener(e -> handleAnswer("B", btnB));
        btnC.addActionListener(e -> handleAnswer("C", btnC));
        btnD.addActionListener(e -> handleAnswer("D", btnD));

        JPanel scorePanel = new JPanel();
        scorePanel.setLayout(new GridLayout(15, 1));
        scorePanel.setBounds(1190, 70, 350, 720);
        scorePanel.setBackground(new Color(0, 102, 204));
        add(scorePanel);

        String[] prizeLevels = {
                "Câu 15 - 150 triệu", "Câu 14 - 85 triệu", "Câu 13 - 60 triệu",
                "Câu 12 - 40 triệu", "Câu 11 - 30 triệu", "Câu 10 - 22 triệu",
                "Câu 9 - 14 triệu", "Câu 8 - 10 triệu", "Câu 7 - 6 triệu",
                "Câu 6 - 3 triệu", "Câu 5 - 2 triệu", "Câu 4 - 1 triệu",
                "Câu 3 - 600 ngàn", "Câu 2 - 400 ngàn", "Câu 1 - 200 ngàn"
        };

        for (int i = 0; i < 15; i++) {
            scoreLabels[i] = new JLabel(prizeLevels[i], SwingConstants.CENTER);
            scoreLabels[i].setFont(new Font("Arial", Font.BOLD, 16));
            scoreLabels[i].setForeground(Color.WHITE);
            scoreLabels[i].setOpaque(true);
            scoreLabels[i].setBackground(new Color(0, 102, 204));
            scorePanel.add(scoreLabels[i]);
        }

        btn5050 = new JButton("50:50");
        btnCall = new JButton("Gọi điện");
        btnAudience = new JButton("Hỏi khán giả");

        JButton[] helpButtons = {btn5050, btnCall, btnAudience};
        for (JButton btn : helpButtons) {
            btn.setFont(new Font("Arial", Font.BOLD, 14));
            btn.setBackground(new Color(0, 102, 204));
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
        }

        btn5050.setBounds(1190, 20, 100, 40);
        btnCall.setBounds(1295, 20, 100, 40);
        btnAudience.setBounds(1400, 20, 120, 40);
        add(btn5050);
        add(btnCall);
        add(btnAudience);

        btnLogout = new JButton("Thoát");
        btnLogout.setFont(new Font("Arial", Font.BOLD, 14));
        btnLogout.setBackground(new Color(150, 150, 150));
        btnLogout.setForeground(Color.BLACK);
        btnLogout.setBounds(0, 0, 120, 40);
        btnLogout.addActionListener(e -> {
            new MainGameForm(username);
            dispose();
        });
        add(btnLogout);

        ghichuArea = new JTextArea("");
        ghichuArea.setBounds(20, 300, 1100, 60);
        ghichuArea.setFont(new Font("Arial", Font.ITALIC, 16));
        ghichuArea.setForeground(Color.WHITE);
        ghichuArea.setBackground(new Color(0, 76, 153));
        ghichuArea.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.YELLOW), "Giải thích", 0, 0, new Font("Arial", Font.BOLD, 14), Color.YELLOW));
        ghichuArea.setLineWrap(true);
        ghichuArea.setWrapStyleWord(true);
        ghichuArea.setEditable(false);
        ghichuArea.setVisible(false);
        add(ghichuArea);

        btnShowGhichu = new JButton("Xem giải thích");
        btnShowGhichu.setFont(new Font("Arial", Font.BOLD, 14));
        btnShowGhichu.setBackground(new Color(255, 165, 0));
        btnShowGhichu.setForeground(Color.BLACK);
        btnShowGhichu.setFocusPainted(false);
        btnShowGhichu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnShowGhichu.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        btnShowGhichu.setBounds(20, 660, 200, 30);
        add(btnShowGhichu);

        btnShowGhichu.addActionListener(e -> {
            if (timer != null && timer.isRunning()) {
                JOptionPane.showMessageDialog(this, "Vui lòng trả lời câu hỏi trước khi xem giải thích!");
                return;
            }
            if (currentQuestion != null && currentQuestion.getGhichu() != null && !currentQuestion.getGhichu().isEmpty()) {
                ghichuArea.setText(currentQuestion.getGhichu());
            } else {
                ghichuArea.setText("Câu hỏi này không có giải thích chi tiết.");
            }
            if (ghichuArea.isVisible()) {
                ghichuArea.setVisible(false);
                btnShowGhichu.setText("Xem giải thích");
            } else {
                ghichuArea.setVisible(true);
                btnShowGhichu.setText("Ẩn giải thích");
            }
        });

        helpMessageLabel = new JLabel("", SwingConstants.CENTER);
        helpMessageLabel.setBounds(670, 120, 500, 40);
        helpMessageLabel.setFont(new Font("Arial", Font.BOLD, 16));
        helpMessageLabel.setForeground(Color.WHITE);
        helpMessageLabel.setBackground(new Color(0, 102, 204));
        helpMessageLabel.setOpaque(true);
        add(helpMessageLabel);

        countdownLabel = new JLabel("Thời gian: 30s");
        countdownLabel.setFont(new Font("Arial", Font.BOLD, 16));
        countdownLabel.setForeground(Color.WHITE);
        countdownLabel.setHorizontalAlignment(SwingConstants.CENTER);
        countdownLabel.setBounds(720, 550, 150, 30);
        countdownLabel.setOpaque(true);
        countdownLabel.setBackground(new Color(0, 102, 204));
        add(countdownLabel);

        btn5050.addActionListener(e -> use5050());
        btnCall.addActionListener(e -> useCallSupport());
        btnAudience.addActionListener(e -> useAudienceSupport());
    }

    public void highlightQuestion(int currentQuestion) {
        for (int i = 0; i < 15; i++) {
            if (i == 15 - currentQuestion) {
                scoreLabels[i].setBackground(Color.YELLOW);
                scoreLabels[i].setForeground(Color.BLACK);
            } else {
                scoreLabels[i].setBackground(new Color(0, 102, 204));
                scoreLabels[i].setForeground(Color.WHITE);
            }
        }
    }

    public void startCountdown() {
        timeLeft = 30;
        countdownLabel.setText("Thời gian: 30s");

        if (timer != null && timer.isRunning()) {
            timer.stop();
        }

        timer = new Timer(1000, e -> {
            timeLeft--;
            countdownLabel.setText("Thời gian: " + timeLeft + "s");
            if (timeLeft <= 0) {
                timer.stop();
                countdownLabel.setText("Hết giờ!");
                helpMessageLabel.setText("⏰ Hết giờ! Bạn đã thua.");
                long finalPrize = calculateFinalPrize(currentLevel);
                saveScore(finalPrize);
                showGameOverDialog();
            }
        });
        timer.start();
    }

    private void saveScore(long prize) {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO scores (username, prize) VALUES (?, ?)")) {
            ps.setString(1, username);
            ps.setLong(2, prize);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "⚠️ Lỗi khi lưu điểm số!");
        }
    }

    private void showGameOverDialog() {
        long finalPrize = calculateFinalPrize(currentLevel);
        JOptionPane optionPane = new JOptionPane(
                "Bạn đã trả lời sai!\nTiền thưởng nhận được: " + formatPrize(finalPrize) + "\nBạn muốn chơi lại không?",
                JOptionPane.QUESTION_MESSAGE,
                JOptionPane.YES_NO_OPTION,
                null,
                new Object[]{"Chơi lại", "Thoát"},
                "Chơi lại"
        );
        JDialog dialog = optionPane.createDialog(this, "Kết thúc trò chơi");
        dialog.setVisible(true);

        Object selectedValue = optionPane.getValue();
        if ("Chơi lại".equals(selectedValue)) {
            new GameFrame(username, theme);
            dispose();
        } else {
            new MainGameForm(username);
            dispose();
        }
    }

    private long calculateFinalPrize(int level) {
        if (level <= 5) return 0;
        if (level <= 10) return prizeValues[4]; // 2 triệu
        return prizeValues[9]; // 22 triệu
    }

    private String formatPrize(long prize) {
        if (prize >= 1_000_000) {
            return (prize / 1_000_000) + " triệu VND";
        } else if (prize >= 1_000) {
            return (prize / 1_000) + " ngàn VND";
        }
        return prize + " VND";
    }

    private void loadQuestion(int level) {
        currentQuestion = QuestionDAO.getQuestionByLevel(getQuestionLevel(level), theme);
        if (currentQuestion == null) {
            JOptionPane.showMessageDialog(this, "⚠️ Không còn câu hỏi ở cấp độ này!" +
                    (theme != null ? " (Chủ đề: " + theme + ")" : "") +
                    "\nTrò chơi sẽ kết thúc.");
            long finalPrize = calculateFinalPrize(currentLevel);
            saveScore(finalPrize);
            showGameOverDialog();
            return;
        }

        questionArea.setText(currentQuestion.getQuestion());
        btnA.setText("A. " + currentQuestion.getA());
        btnB.setText("B. " + currentQuestion.getB());
        btnC.setText("C. " + currentQuestion.getC());
        btnD.setText("D. " + currentQuestion.getD());

        resetButtonColors();
        startCountdown();

        // Tự động ẩn giải thích khi qua câu mới
        ghichuArea.setVisible(false);
        btnShowGhichu.setText("Xem giải thích");
    }

    private int getQuestionLevel(int questionNumber) {
        if (questionNumber <= 5) return 1;
        if (questionNumber <= 10) return 2;
        return 3;
    }

    private void resetButtonColors() {
        Color bg = new Color(0, 76, 153);
        Color fg = Color.WHITE;
        JButton[] buttons = {btnA, btnB, btnC, btnD};
        for (JButton btn : buttons) {
            btn.setBackground(bg);
            btn.setForeground(fg);
            btn.setEnabled(true);
        }
    }

    private void handleAnswer(String selectedAnswer, JButton selectedButton) {
        if (timer != null) {
            timer.stop();
        }

        selectedButton.setBackground(new Color(255, 215, 0));
        selectedButton.setForeground(new Color(30, 30, 70));

        Timer delayTimer = new Timer(1000, e -> {
            if (selectedAnswer.equalsIgnoreCase(currentQuestion.getCorrect())) {
                selectedButton.setBackground(Color.GREEN);
                lblKetQua.setText("ĐÚNG!");
                lblKetQua.setVisible(true);

                Timer correctTimer = new Timer(1000, evt -> {
                    lblKetQua.setVisible(false);
                    currentLevel++;
                    if (currentLevel > 15) {
                        JOptionPane.showMessageDialog(this,
                                "🎉 Chúc mừng bạn đã hoàn thành 15 câu hỏi!\nTiền thưởng: " + formatPrize(prizeValues[14]));
                        saveScore(prizeValues[14]);
                        new LoginForm();
                        dispose();
                    } else {
                        highlightQuestion(currentLevel);
                        loadQuestion(currentLevel);
                    }
                });
                correctTimer.setRepeats(false);
                correctTimer.start();
            } else {
                selectedButton.setBackground(Color.RED);
                lblKetQua.setText("SAI!");
                lblKetQua.setVisible(true);
                highlightCorrectAnswer();

                Timer wrongTimer = new Timer(1000, evt -> {
                    lblKetQua.setVisible(false);
                    long finalPrize = calculateFinalPrize(currentLevel);
                    saveScore(finalPrize);
                    showGameOverDialog();
                });
                wrongTimer.setRepeats(false);
                wrongTimer.start();
            }
        });

        delayTimer.setRepeats(false);
        delayTimer.start();
    }

    private void highlightCorrectAnswer() {
        switch (currentQuestion.getCorrect().toUpperCase()) {
            case "A": btnA.setBackground(Color.GREEN); break;
            case "B": btnB.setBackground(Color.GREEN); break;
            case "C": btnC.setBackground(Color.GREEN); break;
            case "D": btnD.setBackground(Color.GREEN); break;
        }
    }

    private void use5050() {
        if (used5050) {
            JOptionPane.showMessageDialog(this, "Bạn đã sử dụng quyền trợ giúp 50:50!");
            return;
        }
        used5050 = true;
        btn5050.setEnabled(false);
        btn5050.setBackground(Color.DARK_GRAY);

        List<JButton> wrongButtons = new ArrayList<>();
        if (!currentQuestion.getCorrect().equalsIgnoreCase("A")) wrongButtons.add(btnA);
        if (!currentQuestion.getCorrect().equalsIgnoreCase("B")) wrongButtons.add(btnB);
        if (!currentQuestion.getCorrect().equalsIgnoreCase("C")) wrongButtons.add(btnC);
        if (!currentQuestion.getCorrect().equalsIgnoreCase("D")) wrongButtons.add(btnD);

        Collections.shuffle(wrongButtons);
        for (int i = 0; i < 2 && i < wrongButtons.size(); i++) {
            wrongButtons.get(i).setEnabled(false);
            wrongButtons.get(i).setText("");
            wrongButtons.get(i).setBackground(new Color(100, 100, 100));
        }
        helpMessageLabel.setText("Đã loại bỏ 2 đáp án sai!");
        clearHelpMessage();
    }

    private void useCallSupport() {
        if (usedCall) {
            JOptionPane.showMessageDialog(this, "Bạn đã sử dụng quyền gọi điện thoại!");
            return;
        }
        usedCall = true;
        btnCall.setEnabled(false);
        btnCall.setBackground(Color.DARK_GRAY);

        // Logic gọi điện đơn giản, chỉ đưa ra đáp án đúng
        String correctAnswer = currentQuestion.getCorrect();
        helpMessageLabel.setText("Người thân của bạn nghĩ đáp án là " + correctAnswer);
        clearHelpMessage();
    }

    private void useAudienceSupport() {
        if (usedAudience) {
            JOptionPane.showMessageDialog(this, "Bạn đã sử dụng quyền hỏi khán giả!");
            return;
        }
        usedAudience = true;
        btnAudience.setEnabled(false);
        btnAudience.setBackground(Color.DARK_GRAY);

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        String correctAnswer = currentQuestion.getCorrect().toUpperCase();

        // Tạo tỷ lệ % ngẫu nhiên cho các đáp án
        int correctPercent = 40 + (int)(Math.random() * 50); // 40-89%
        int remainingPercent = 100 - correctPercent;
        List<String> options = new ArrayList<>();
        options.add("A");
        options.add("B");
        options.add("C");
        options.add("D");
        options.remove(correctAnswer);

        int percent1 = (int)(Math.random() * remainingPercent);
        int percent2 = (int)(Math.random() * (remainingPercent - percent1));
        int percent3 = remainingPercent - percent1 - percent2;

        dataset.addValue(correctAnswer.equals("A") ? correctPercent : (options.get(0).equals("A") ? percent1 : (options.get(1).equals("A") ? percent2 : percent3)), "Vote", "A");
        dataset.addValue(correctAnswer.equals("B") ? correctPercent : (options.get(0).equals("B") ? percent1 : (options.get(1).equals("B") ? percent2 : percent3)), "Vote", "B");
        dataset.addValue(correctAnswer.equals("C") ? correctPercent : (options.get(0).equals("C") ? percent1 : (options.get(1).equals("C") ? percent2 : percent3)), "Vote", "C");
        dataset.addValue(correctAnswer.equals("D") ? correctPercent : (options.get(0).equals("D") ? percent1 : (options.get(1).equals("D") ? percent2 : percent3)), "Vote", "D");

        JFreeChart chart = ChartFactory.createBarChart("Biểu đồ ý kiến khán giả", "Đáp án", "Phần trăm (%)", dataset, PlotOrientation.VERTICAL, false, true, false);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setSeriesPaint(0, new Color(0, 102, 204));
        renderer.setMaximumBarWidth(0.2);

        CategoryAxis domainAxis = plot.getDomainAxis();
        domainAxis.setCategoryMargin(0.3);
        ValueAxis rangeAxis = plot.getRangeAxis();
        rangeAxis.setRange(0, 100);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(450, 300));

        JOptionPane.showMessageDialog(this, chartPanel, "Ý kiến khán giả", JOptionPane.PLAIN_MESSAGE);
        helpMessageLabel.setText("Khán giả đã đưa ra ý kiến!");
        clearHelpMessage();
    }

    private void clearHelpMessage() {
        if (clearMessageTimer != null && clearMessageTimer.isRunning()) {
            clearMessageTimer.stop();
        }
        clearMessageTimer = new Timer(3000, e -> helpMessageLabel.setText(""));
        clearMessageTimer.setRepeats(false);
        clearMessageTimer.start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameFrame("TestUser", null));
    }
}
