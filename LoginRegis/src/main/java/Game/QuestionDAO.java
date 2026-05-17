package Game;

import Lore.Database;
// Apache Commons CSV
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
// Apache POI
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuestionDAO {

    public static List<Question> getAllQuestions() {
        List<Question> list = new ArrayList<>();
        String sql = "SELECT * FROM questions";
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Question(rs.getInt("id"), rs.getString("question"), rs.getString("a"), rs.getString("b"), rs.getString("c"), rs.getString("d"), rs.getString("correct"), rs.getString("ghichu"), rs.getInt("level"), rs.getString("theme")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean addQuestion(Question q) {
        String sql = "INSERT INTO questions (question, a, b, c, d, correct, ghichu, level, theme) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, q.getQuestion());
            stmt.setString(2, q.getA());
            stmt.setString(3, q.getB());
            stmt.setString(4, q.getC());
            stmt.setString(5, q.getD());
            stmt.setString(6, q.getCorrect());
            stmt.setString(7, q.getGhichu());
            stmt.setInt(8, q.getLevel());
            stmt.setString(9, q.getTheme());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error khi thêm câu hỏi: " + q.getQuestion() + " - Lỗi: " + e.getMessage());
        }
        return false;
    }

    public static boolean updateQuestion(Question q) {
        String sql = "UPDATE questions SET question=?, a=?, b=?, c=?, d=?, correct=?, ghichu=?, level=?, theme=? WHERE id=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, q.getQuestion());
            stmt.setString(2, q.getA());
            stmt.setString(3, q.getB());
            stmt.setString(4, q.getC());
            stmt.setString(5, q.getD());
            stmt.setString(6, q.getCorrect());
            stmt.setString(7, q.getGhichu());
            stmt.setInt(8, q.getLevel());
            stmt.setString(9, q.getTheme());
            stmt.setInt(10, q.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteQuestionById(int id) {
        String sql = "DELETE FROM questions WHERE id=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void resetQuestions() {
        String sql = "DELETE FROM questions";
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
            stmt.executeUpdate("ALTER TABLE questions AUTO_INCREMENT = 1");
            System.out.println("Đã xóa toàn bộ câu hỏi và reset AUTO_INCREMENT.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static int importQuestionsFromCSV(File file) {
        int importedCount = 0;
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setTrim(true)
                .setIgnoreEmptyLines(true)
                .build();
        try (
                Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);
                CSVParser csvParser = new CSVParser(reader, format)
        ) {
            for (CSVRecord record : csvParser) {
                try {
                    String question = record.get("question");
                    if (question.trim().isEmpty()) continue;
                    Question q = new Question(0,
                            question,
                            record.get("a"), record.get("b"), record.get("c"), record.get("d"),
                            record.get("correct").toUpperCase(), record.get("ghichu"),
                            Integer.parseInt(record.get("level")), record.get("theme")
                    );
                    if (addQuestion(q)) importedCount++;
                } catch (Exception e) {
                    System.err.println("Lỗi xử lý dòng CSV " + record.getRecordNumber() + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return importedCount;
    }

    public static int importQuestionsFromExcel(File file) {
        int importedCount = 0;
        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fis)) {
            Sheet sheet = workbook.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                try {
                    String question = getCellValueAsString(row.getCell(0));
                    if (question.trim().isEmpty()) continue;
                    Question q = new Question(0,
                            question,
                            getCellValueAsString(row.getCell(1)),
                            getCellValueAsString(row.getCell(2)),
                            getCellValueAsString(row.getCell(3)),
                            getCellValueAsString(row.getCell(4)),
                            getCellValueAsString(row.getCell(5)).toUpperCase(),
                            getCellValueAsString(row.getCell(6)),
                            (int) Double.parseDouble(getCellValueAsString(row.getCell(7))),
                            getCellValueAsString(row.getCell(8))
                    );
                    if (addQuestion(q)) importedCount++;
                } catch (Exception e) {
                    System.err.println("Lỗi xử lý dòng Excel " + (i + 1) + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return importedCount;
    }

    // Helper method to read cell value as String regardless of its type
    private static String getCellValueAsString(org.apache.poi.ss.usermodel.Cell cell) {
        if (cell == null) return "";
        cell.setCellType(CellType.STRING);
        return cell.getStringCellValue().trim();
    }

    public static Question getQuestionByLevel(int level, String theme) {
        String sql = (theme == null || theme.trim().isEmpty())
                ? "SELECT * FROM questions WHERE level = ? ORDER BY RAND() LIMIT 1"
                : "SELECT * FROM questions WHERE level = ? AND theme = ? ORDER BY RAND() LIMIT 1";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, level);
            if (theme != null && !theme.trim().isEmpty()) {
                stmt.setString(2, theme);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Question(rs.getInt("id"), rs.getString("question"), rs.getString("a"), rs.getString("b"), rs.getString("c"), rs.getString("d"), rs.getString("correct"), rs.getString("ghichu"), rs.getInt("level"), rs.getString("theme"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean hasEnoughQuestionsForTheme(String theme) {
        String sql = "SELECT level, COUNT(*) AS total FROM questions WHERE theme = ? GROUP BY level";
        int[] count = new int[4];
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, theme);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int level = rs.getInt("level");
                    if (level >= 1 && level <= 3) {
                        count[level] = rs.getInt("total");
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return count[1] >= 5 && count[2] >= 5 && count[3] >= 5;
    }
}