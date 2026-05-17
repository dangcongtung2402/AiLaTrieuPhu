package Game;

public class Question {
    private int id;
    private String question;
    private String a;
    private String b;
    private String c;
    private String d;
    private String correct;
    private String ghichu;
    private int level;
    private String theme;

    public Question(int id, String question, String a, String b, String c, String d, String correct, String ghichu, int level, String theme) {
        this.id = id;
        this.question = question;
        this.a = a;
        this.b = b;
        this.c = c;
        this.d = d;
        this.correct = correct;
        this.ghichu = ghichu;
        this.level = level;
        this.theme = theme;
    }

    public int getId() {
        return id;
    }

    public String getQuestion() { // Thêm phương thức getQuestion()
        return question;
    }

    public String getContent() { // Giữ getContent() cho đồng bộ
        return question;
    }

    public String getA() {
        return a;
    }

    public String getB() {
        return b;
    }

    public String getC() {
        return c;
    }

    public String getD() {
        return d;
    }

    public String getCorrect() {
        return correct;
    }

    public String getCorrectAnswer() {
        switch (correct.toUpperCase()) {
            case "A": return a;
            case "B": return b;
            case "C": return c;
            case "D": return d;
            default: return "";
        }
    }

    public String getGhichu() {
        return ghichu;
    }

    public int getLevel() {
        return level;
    }

    public String getTheme() {
        return theme;
    }
}