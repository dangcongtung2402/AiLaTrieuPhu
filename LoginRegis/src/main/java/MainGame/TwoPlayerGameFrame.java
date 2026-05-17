package MainGame;

import Game.MainGameForm;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;

public class TwoPlayerGameFrame extends JFrame {
    private String username;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    private JLabel lblStatus, lblQuestion, lblPlayer1, lblPlayer2, lblTimer;
    private JButton[] btnAnswers = new JButton[4];
    private JPanel answerPanel;

    private JButton selectedButton = null;
    private final Color COLOR_CORRECT = new Color(0, 204, 102);
    private final Color COLOR_WRONG = new Color(255, 51, 51);
    private final Color COLOR_SELECTED = new Color(255, 153, 0);

    private Thread currentTimerThread = null;

    public TwoPlayerGameFrame(String username) {
        this.username = username;
        setupUI();
        connectToServer();
    }

    private void setupUI() {
        setTitle("Hành Trình Triệu Phú - 2 Người Chơi");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setUndecorated(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                Color color1 = new Color(2, 0, 36);
                Color color2 = new Color(9, 9, 121);
                GradientPaint gp = new GradientPaint(0, 0, color1, getWidth() / 2, getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        lblStatus = createLabel("Đang kết nối tới server...", 32, Color.ORANGE, SwingConstants.CENTER);
        lblTimer = createLabel("15", 48, Color.WHITE, SwingConstants.CENTER);
        lblTimer.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));
        topPanel.add(lblStatus, BorderLayout.CENTER);
        topPanel.add(lblTimer, BorderLayout.EAST);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        JPanel questionContainer = new JPanel(new GridBagLayout());
        questionContainer.setOpaque(false);
        lblQuestion = createLabel("Câu hỏi sẽ xuất hiện ở đây", 28, Color.WHITE, SwingConstants.CENTER);
        lblQuestion.setPreferredSize(new Dimension(1200, 200));
        questionContainer.add(lblQuestion);
        mainPanel.add(questionContainer, BorderLayout.CENTER);

        JPanel playersInfoPanel = new JPanel(new BorderLayout());
        playersInfoPanel.setOpaque(false);
        playersInfoPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        lblPlayer1 = createLabel(this.username + ": $0", 24, Color.CYAN, SwingConstants.LEFT);
        lblPlayer2 = createLabel("Đối thủ: $0", 24, Color.PINK, SwingConstants.RIGHT);
        playersInfoPanel.add(lblPlayer1, BorderLayout.NORTH);
        playersInfoPanel.add(lblPlayer2, BorderLayout.SOUTH);
        mainPanel.add(playersInfoPanel, BorderLayout.WEST);

        answerPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        answerPanel.setOpaque(false);
        answerPanel.setBorder(BorderFactory.createEmptyBorder(10, 100, 30, 100));
        String[] options = {"A", "B", "C", "D"};
        for (int i = 0; i < 4; i++) {
            btnAnswers[i] = new JButton();
            btnAnswers[i].setFont(new Font("Arial", Font.BOLD, 22));
            btnAnswers[i].setBackground(new Color(23, 23, 122));
            btnAnswers[i].setForeground(Color.WHITE);
            btnAnswers[i].setFocusPainted(false);
            btnAnswers[i].setBorder(BorderFactory.createLineBorder(new Color(0, 212, 255), 2));
            final String option = options[i];
            btnAnswers[i].addActionListener(e -> sendAnswer(option));
            answerPanel.add(btnAnswers[i]);
        }
        mainPanel.add(answerPanel, BorderLayout.SOUTH);

        setAnswerButtonsEnabled(false);
        add(mainPanel);
        setVisible(true);
    }

    private JLabel createLabel(String text, int fontSize, Color color, int alignment) {
        JLabel label = new JLabel(text, alignment);
        label.setFont(new Font("Arial", Font.BOLD, fontSize));
        label.setForeground(color);
        return label;
    }

    private void connectToServer() {
        try {
            socket = new Socket("localhost", TwoPlayerServer.PORT);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out.println(username);
            new Thread(new ServerListener()).start();
        } catch (UnknownHostException e) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy server.", "Lỗi kết nối", JOptionPane.ERROR_MESSAGE);
            goBackToMenu();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Không thể kết nối đến server.", "Lỗi kết nối", JOptionPane.ERROR_MESSAGE);
            goBackToMenu();
        }
    }

    private void sendAnswer(String answer) {
        for (JButton btn : btnAnswers) {
            if (btn.getText().startsWith(answer)) {
                selectedButton = btn;
                break;
            }
        }
        if (selectedButton != null) {
            selectedButton.setBackground(COLOR_SELECTED);
        }
        out.println("ANSWER:" + answer);
        lblStatus.setText("Đã trả lời. Chờ kết quả từ đối thủ...");
        setAnswerButtonsEnabled(false);
    }

    private void setAnswerButtonsEnabled(boolean enabled) {
        for (JButton btn : btnAnswers) {
            btn.setEnabled(enabled);
        }
    }

    class ServerListener implements Runnable {
        @Override
        public void run() {
            try {
                String serverMessage;
                while ((serverMessage = in.readLine()) != null) {
                    final String message = serverMessage;
                    SwingUtilities.invokeLater(() -> processServerMessage(message));
                }
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> {
                    if (socket.isClosed()) return;
                    JOptionPane.showMessageDialog(TwoPlayerGameFrame.this, "Mất kết nối với server.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    goBackToMenu();
                });
            }
        }
    }

    private void processServerMessage(String message) {
        System.out.println("CLIENT NHẬN: " + message);
        String[] parts = message.split(":", 2);
        String command = parts[0];
        String data = (parts.length > 1) ? parts[1] : "";

        switch (command) {
            case "MSG":
                lblStatus.setText(data);
                break;
            case "START_GAME":
                lblPlayer2.setText(data + ": $0");
                break;
            case "QUESTION":
                displayQuestion(data);
                startTimer();
                break;
            case "RESULT":
                displayResult(data);
                break;
            case "GAMEOVER":
                setAnswerButtonsEnabled(false);
                lblStatus.setText("TRÒ CHƠI KẾT THÚC!");
                JOptionPane.showMessageDialog(this, data, "Kết quả chung cuộc", JOptionPane.INFORMATION_MESSAGE);
                String[] options = {"Chơi lại", "Thoát"};
                int choice = JOptionPane.showOptionDialog(this, "Bạn muốn làm gì tiếp theo?", "Trò chơi kết thúc", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
                if (choice == 0) {
                    out.println("REMATCH:YES");
                    lblStatus.setText("Đã gửi yêu cầu Chơi lại. Chờ đối thủ...");
                } else {
                    out.println("REMATCH:NO");
                    lblStatus.setText("Bạn đã chọn thoát. Đang chờ đóng kết nối...");
                }
                break;
            case "RESTART":
                lblStatus.setText("Cả hai đã đồng ý! Chuẩn bị bắt đầu ván mới...");
                if (lblPlayer1.getText().startsWith(this.username)) {
                    lblPlayer1.setText(this.username + ": $0");
                    lblPlayer2.setText(lblPlayer2.getText().split(":")[0] + ": $0");
                } else {
                    lblPlayer1.setText(lblPlayer1.getText().split(":")[0] + ": $0");
                    lblPlayer2.setText(this.username + ": $0");
                }
                break;
            case "END_CONNECTION":
                String endMsg = data.isEmpty() ? "Kết nối đã kết thúc." : data;
                if (currentTimerThread != null && currentTimerThread.isAlive()) currentTimerThread.interrupt();
                JOptionPane.showMessageDialog(this, endMsg, "Kết thúc", JOptionPane.INFORMATION_MESSAGE);
                goBackToMenu();
                break;
        }
    }

    private void displayQuestion(String data) {
        String[] qParts = data.split(";", 6);
        lblStatus.setText("Câu " + qParts[0]);
        lblQuestion.setText("<html><body style='width: 900px; text-align: center;'>" + qParts[1] + "</body></html>");
        btnAnswers[0].setText("A. " + qParts[2]);
        btnAnswers[1].setText("B. " + qParts[3]);
        btnAnswers[2].setText("C. " + qParts[4]);
        btnAnswers[3].setText("D. " + qParts[5]);
        for (JButton btn : btnAnswers) {
            btn.setBackground(new Color(23, 23, 122));
        }
        setAnswerButtonsEnabled(true);
    }

    private void displayResult(String data) {
        if (currentTimerThread != null && currentTimerThread.isAlive()) currentTimerThread.interrupt();
        lblTimer.setVisible(false);

        String[] rParts = data.split(";", 7);
        String p1_user = rParts[0]; boolean p1_correct = Boolean.parseBoolean(rParts[1]); String p1_score = rParts[2];
        String p2_user = rParts[3]; boolean p2_correct = Boolean.parseBoolean(rParts[4]); String p2_score = rParts[5];
        String correctAnswer = rParts[6];

        boolean myChoiceWasCorrect;
        if (this.username.equals(p1_user)) {
            myChoiceWasCorrect = p1_correct;
            lblPlayer1.setText(p1_user + ": $" + p1_score);
            lblPlayer2.setText(p2_user + ": $" + p2_score);
        } else {
            myChoiceWasCorrect = p2_correct;
            lblPlayer1.setText(p1_user + ": $" + p1_score);
            lblPlayer2.setText(p2_user + ": $" + p2_score);
        }

        for (JButton btn : btnAnswers) {
            if (btn.getText().startsWith(correctAnswer + ".")) {
                btn.setBackground(COLOR_CORRECT);
            }
        }

        if (selectedButton != null && !myChoiceWasCorrect) {
            selectedButton.setBackground(COLOR_WRONG);
        }

        if (myChoiceWasCorrect) lblStatus.setText("Bạn đã trả lời ĐÚNG!");
        else {
            if (selectedButton == null) lblStatus.setText("Hết giờ! Bạn không trả lời.");
            else lblStatus.setText("Bạn đã trả lời SAI!");
        }
        selectedButton = null;
    }

    private void startTimer() {
        if (currentTimerThread != null && currentTimerThread.isAlive()) {
            currentTimerThread.interrupt();
        }
        lblTimer.setVisible(true);
        currentTimerThread = new Thread(() -> {
            try {
                for (int i = 15; i >= 0; i--) {
                    final int count = i;
                    SwingUtilities.invokeLater(() -> lblTimer.setText(String.valueOf(count)));
                    Thread.sleep(1000);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            SwingUtilities.invokeLater(() -> {
                lblTimer.setVisible(false);
                setAnswerButtonsEnabled(false);
            });
        });
        currentTimerThread.start();
    }

    private void goBackToMenu() {
        if (socket != null && !socket.isClosed()) {
            try {
                socket.close();
            } catch (IOException ioException) {
                // ignore
            }
        }
        new MainGameForm(username);
        this.dispose();
    }
}