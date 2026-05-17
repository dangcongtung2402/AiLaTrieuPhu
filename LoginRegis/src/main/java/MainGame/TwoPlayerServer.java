package MainGame;

import Game.Question;
import Game.QuestionDAO;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TwoPlayerServer {
    public static final int PORT = 12345;
    private static List<PlayerHandler> players = Collections.synchronizedList(new ArrayList<>());
    private static GameSession gameSession;

    public static void main(String[] args) {
        System.out.println("Server 'Ai là triệu phú' đang khởi động...");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server đã sẵn sàng trên cổng " + PORT);

            while (true) {
                if (players.size() < 2) {
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("Người chơi mới đã kết nối: " + clientSocket.getInetAddress());
                    try {
                        PlayerHandler playerHandler = new PlayerHandler(clientSocket);
                        players.add(playerHandler);
                        new Thread(playerHandler).start();

                        if (players.size() == 1) {
                            playerHandler.sendMessage("MSG:Chờ đối thủ kết nối...");
                        } else if (players.size() == 2) {
                            System.out.println("Đã đủ 2 người chơi. Bắt đầu trận đấu!");
                            gameSession = new GameSession(players.get(0), players.get(1));
                            new Thread(gameSession).start();
                        }
                    } catch (IOException e) {
                        System.err.println("Không thể khởi tạo handler cho client: " + e.getMessage());
                        clientSocket.close();
                    }
                } else {
                    Thread.sleep(1000);
                }
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Lỗi Server: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static synchronized void broadcast(String message) {
        for (PlayerHandler player : players) {
            player.sendMessage(message);
        }
    }

    public static synchronized void removePlayer(PlayerHandler player) {
        boolean wasInGame = players.remove(player);
        if (!wasInGame) {
            return; // Người chơi không có trong danh sách, không cần làm gì
        }
        System.out.println("Người chơi " + (player.getUsername() != null ? player.getUsername() : "") + " đã ngắt kết nối.");

        if (gameSession != null && gameSession.isRunning()) {
            System.out.println("Game đang chạy, dừng game do người chơi thoát.");
            gameSession.stopGame();

            for (PlayerHandler remainingPlayer : players) {
                remainingPlayer.sendMessage("END_CONNECTION:Đối thủ của bạn đã thoát khỏi trận đấu.");
            }
            players.clear();
            gameSession = null;
        }
    }
}

class PlayerHandler implements Runnable {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String username;
    private volatile String currentAnswer;
    private volatile String rematchVote = null;

    public PlayerHandler(Socket socket) throws IOException {
        this.socket = socket;
        this.out = new PrintWriter(socket.getOutputStream(), true);
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    }

    @Override
    public void run() {
        try {
            this.username = in.readLine();
            System.out.println((username != null ? username : "Một người chơi") + " đã tham gia.");

            String clientMessage;
            while ((clientMessage = in.readLine()) != null) {
                if (clientMessage.startsWith("ANSWER:")) {
                    this.currentAnswer = clientMessage.substring(7);
                } else if (clientMessage.startsWith("REMATCH:")) {
                    this.rematchVote = clientMessage.substring(8);
                }
            }
        } catch (IOException e) {
            System.out.println("Người chơi " + (username != null ? username : "") + " đã ngắt kết nối.");
        } finally {
            TwoPlayerServer.removePlayer(this);
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public String getRematchVote() { return this.rematchVote; }
    public void clearRematchVote() { this.rematchVote = null; }
    public String getAnswer() { return this.currentAnswer; }
    public void clearAnswerForNewRound() { this.currentAnswer = null; }
    public void sendMessage(String message) { out.println(message); }
    public String getUsername() { return username; }
}

class GameSession implements Runnable {
    private PlayerHandler player1;
    private PlayerHandler player2;
    private int p1Score = 0;
    private int p2Score = 0;
    private int currentQuestionIndex = 0;
    private volatile boolean isRunning = false;
    private final int[] PRIZE_MONEY = {0, 200, 400, 600, 1000, 2000, 3000, 6000, 10000, 14000, 22000, 30000, 40000, 60000, 85000, 150000};

    public GameSession(PlayerHandler p1, PlayerHandler p2) {
        this.player1 = p1;
        this.player2 = p2;
    }

    public boolean isRunning() { return isRunning; }
    public void stopGame() { this.isRunning = false; }

    @Override
    public void run() {
        isRunning = true;
        try {
            player1.sendMessage("START_GAME:" + player2.getUsername());
            player2.sendMessage("START_GAME:" + player1.getUsername());
            Thread.sleep(1000);

            for (currentQuestionIndex = 1; currentQuestionIndex <= 15 && isRunning; currentQuestionIndex++) {
                player1.clearAnswerForNewRound();
                player2.clearAnswerForNewRound();

                int level = (currentQuestionIndex <= 5) ? 1 : (currentQuestionIndex <= 10) ? 2 : 3;
                Question q = QuestionDAO.getQuestionByLevel(level, null);
                if (q == null) {
                    TwoPlayerServer.broadcast("GAMEOVER:Lỗi: Hết câu hỏi trong CSDL.");
                    break;
                }
                String questionData = String.join(";", String.valueOf(currentQuestionIndex), q.getQuestion(), q.getA(), q.getB(), q.getC(), q.getD());
                TwoPlayerServer.broadcast("QUESTION:" + questionData);

                long startTime = System.currentTimeMillis();
                long timeLimit = 15000;
                String p1Answer = null;
                String p2Answer = null;
                while (System.currentTimeMillis() - startTime < timeLimit && isRunning) {
                    p1Answer = player1.getAnswer();
                    p2Answer = player2.getAnswer();
                    if (p1Answer != null && p2Answer != null) break;
                    Thread.sleep(100);
                }

                if(!isRunning) return; // Thoát nếu game bị dừng giữa chừng

                boolean p1Correct = (p1Answer != null && p1Answer.equals(q.getCorrect()));
                boolean p2Correct = (p2Answer != null && p2Answer.equals(q.getCorrect()));
                if (p1Correct) p1Score = PRIZE_MONEY[currentQuestionIndex];
                if (p2Correct) p2Score = PRIZE_MONEY[currentQuestionIndex];
                String resultData = String.join(";", player1.getUsername(), String.valueOf(p1Correct), String.valueOf(p1Score), player2.getUsername(), String.valueOf(p2Correct), String.valueOf(p2Score), q.getCorrect());
                TwoPlayerServer.broadcast("RESULT:" + resultData);
                Thread.sleep(4000);
            }

            if (!isRunning) return; // Thoát nếu game bị dừng

            String finalMessage;
            if (p1Score > p2Score) finalMessage = "GAMEOVER:Người chiến thắng là " + player1.getUsername() + "!";
            else if (p2Score > p1Score) finalMessage = "GAMEOVER:Người chiến thắng là " + player2.getUsername() + "!";
            else finalMessage = "GAMEOVER:Kết quả hòa!";
            TwoPlayerServer.broadcast(finalMessage);
            Thread.sleep(1000);

            System.out.println("Đang chờ lựa chọn chơi lại từ người chơi...");
            long voteStartTime = System.currentTimeMillis();
            while (System.currentTimeMillis() - voteStartTime < 20000 && isRunning) {
                if (player1.getRematchVote() != null && player2.getRematchVote() != null) break;
                Thread.sleep(200);
            }

            if(!isRunning) return; // Thoát nếu game bị dừng

            if ("YES".equals(player1.getRematchVote()) && "YES".equals(player2.getRematchVote())) {
                System.out.println("Cả hai đồng ý chơi lại. Khởi động lại ván đấu...");
                TwoPlayerServer.broadcast("RESTART");
                Thread.sleep(1000);
                this.p1Score = 0;
                this.p2Score = 0;
                this.currentQuestionIndex = 0;
                player1.clearRematchVote();
                player2.clearRematchVote();
                this.run();
                return;
            } else {
                System.out.println("Kết thúc phiên chơi.");
                TwoPlayerServer.broadcast("END_CONNECTION:Một trong hai người chơi đã chọn thoát.");
                this.isRunning = false;
            }

        } catch (InterruptedException e) {
            System.out.println("Trận đấu bị gián đoạn.");
            if(isRunning) TwoPlayerServer.broadcast("END_CONNECTION:Có lỗi xảy ra trong trận đấu.");
            this.isRunning = false;
        } finally {
            if (!isRunning) {
                TwoPlayerServer.removePlayer(player1);
                TwoPlayerServer.removePlayer(player2);
            }
        }
    }
}