package admin;

import Game.Question;
import Game.QuestionDAO;
import Lore.LoginForm;

// Các import cần thiết
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardCategoryToolTipGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


public class AdminQuestionPanel extends JFrame {
    private final JTable table;
    private final DefaultTableModel model;
    private final JTextField searchField;
    private final JComboBox<String> levelFilter;
    private final JComboBox<String> themeFilter;
    private final JCheckBox selectAllCheckbox;
    private final JLabel statsLabel;
    private int currentPage = 1;
    private final int pageSize = 50;
    private List<Question> allQuestions = new ArrayList<>();

    public AdminQuestionPanel() {
        setTitle("🎯 Quản lý Câu hỏi - Admin");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        model = new DefaultTableModel(new Object[]{"Chọn", "ID", "Câu hỏi", "A", "B", "C", "D", "Đáp án", "Ghi chú", "Level", "Chủ đề"}, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Boolean.class : String.class;
            }

            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 0 || (col >= 2 && col <= 10);
            }
        };

        table = new JTable(model);
        setupTableStyle();
        applyRowColorRenderer(); // Áp dụng tô màu hàng
        JScrollPane scrollPane = new JScrollPane(table);

        searchField = new JTextField(20);
        JButton btnSearch = createButton("🔍 Tìm", new Color(72, 149, 239), e -> searchQuestions());
        JButton btnRefresh = createButton("🔄 Làm mới", new Color(72, 149, 239), e -> loadQuestions());

        levelFilter = new JComboBox<>(new String[]{"Tất cả", "Dễ", "Trung bình", "Khó"});
        levelFilter.addActionListener(e -> filterQuestions());

        themeFilter = new JComboBox<>(new String[]{"Tất cả", "Công nghệ", "Khoa học tự nhiên", "Thể thao", "Thể thao điện tử", "Nghệ thuật", "Văn hóa-Lịch sử-Địa lý"});
        themeFilter.addActionListener(e -> filterQuestions());

        selectAllCheckbox = new JCheckBox("Chọn tất cả");
        selectAllCheckbox.addActionListener(e -> {
            boolean selected = selectAllCheckbox.isSelected();
            for (int i = 0; i < model.getRowCount(); i++) {
                model.setValueAt(selected, i, 0);
            }
        });

        statsLabel = new JLabel();

        JButton btnExit = createButton("🚪 Thoát", new Color(108, 117, 125), e -> {
            new LoginForm();
            dispose();
        });

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.add(btnExit);
        topPanel.add(new JSeparator(SwingConstants.VERTICAL));
        topPanel.add(statsLabel);
        topPanel.add(new JLabel("Tìm kiếm:"));
        topPanel.add(searchField);
        topPanel.add(btnSearch);
        topPanel.add(new JLabel("Lọc Level:"));
        topPanel.add(levelFilter);
        topPanel.add(new JLabel("Chủ đề:"));
        topPanel.add(themeFilter);
        topPanel.add(selectAllCheckbox);
        topPanel.add(btnRefresh);

        JButton btnAdd = createButton("➕ Thêm", new Color(46, 204, 113), e -> addQuestion());
        JButton btnSaveEdit = createButton("💾 Lưu sửa", new Color(241, 196, 15), e -> saveEdits());
        JButton btnDelete = createButton("🗑 Xóa", new Color(231, 76, 60), e -> deleteQuestion());
        JButton btnImportCSV = createButton("📥 Import CSV", new Color(155, 89, 182), e -> importFromCSV());
        JButton btnExportCSV = createButton("📤 Xuất CSV", new Color(142, 68, 173), e -> exportToCSV());
        JButton btnImportExcel = createButton("📥 Import Excel", new Color(33, 131, 88), e -> importFromExcel());
        JButton btnExportExcel = createButton("📤 Xuất Excel", new Color(27, 122, 100), e -> exportToExcel());
        JButton btnChart = createButton("📊 Biểu đồ", new Color(230, 126, 34), e -> showChart());
        JButton btnReset = createButton("🚨 Reset tất cả", new Color(192, 57, 43), e -> resetAllQuestions());

        JButton btnPrev = new JButton("⬅ Trang trước");
        JButton btnNext = new JButton("Trang sau ➡");
        btnPrev.addActionListener(e -> paginate(-1));
        btnNext.addActionListener(e -> paginate(1));

        JPanel navPanel = new JPanel();
        navPanel.add(btnPrev);
        navPanel.add(btnNext);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        actionPanel.add(btnAdd);
        actionPanel.add(btnSaveEdit);
        actionPanel.add(btnDelete);
        actionPanel.add(btnImportCSV);
        actionPanel.add(btnExportCSV);
        actionPanel.add(btnImportExcel);
        actionPanel.add(btnExportExcel);
        actionPanel.add(btnChart);
        actionPanel.add(btnReset);

        JPanel bottomWrapper = new JPanel(new BorderLayout());
        bottomWrapper.add(navPanel, BorderLayout.NORTH);
        bottomWrapper.add(actionPanel, BorderLayout.SOUTH);

        setLayout(new BorderLayout(10, 10));
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomWrapper, BorderLayout.SOUTH);

        loadQuestions();
        setVisible(true);
    }

    private void setupTableStyle() {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 15));
        ((DefaultTableCellRenderer) table.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(1).setMaxWidth(60);
        table.getColumnModel().getColumn(2).setPreferredWidth(400);
    }

    private void applyRowColorRenderer() {
        Color easyColor = new Color(225, 245, 224);
        Color mediumColor = new Color(255, 248, 225);
        Color hardColor = new Color(255, 228, 225);
        Color defaultColor = UIManager.getColor("Table.background");
        Color selectionColor = UIManager.getColor("Table.selectionBackground");

        TableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    int modelRow = table.convertRowIndexToModel(row);
                    String level = (String) table.getModel().getValueAt(modelRow, 9);
                    switch (level) {
                        case "Dễ":
                            c.setBackground(easyColor);
                            break;
                        case "Trung bình":
                            c.setBackground(mediumColor);
                            break;
                        case "Khó":
                            c.setBackground(hardColor);
                            break;
                        default:
                            c.setBackground(defaultColor);
                            break;
                    }
                } else {
                    c.setBackground(selectionColor);
                }
                return c;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }

    private JButton createButton(String text, Color bg, ActionListener action) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setPreferredSize(new Dimension(140, 35));
        btn.addActionListener(action);
        return btn;
    }

    public void loadQuestions() {
        allQuestions = QuestionDAO.getAllQuestions();
        currentPage = 1;
        updateStats();
        paginate(0);
    }

    private void resetAllQuestions() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "⚠️ Bạn có chắc muốn xóa TẤT CẢ câu hỏi và đặt ID về 1?",
                "Xác nhận", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            QuestionDAO.resetQuestions();
            loadQuestions();
            JOptionPane.showMessageDialog(this, "✅ Đã xóa toàn bộ và reset ID về 1.");
        }
    }

    private void updateStats() {
        if (allQuestions == null) return;
        long easy = allQuestions.stream().filter(q -> q.getLevel() == 1).count();
        long medium = allQuestions.stream().filter(q -> q.getLevel() == 2).count();
        long hard = allQuestions.stream().filter(q -> q.getLevel() == 3).count();
        statsLabel.setText("📊 Tổng: " + allQuestions.size() + " | Dễ: " + easy + " | TB: " + medium + " | Khó: " + hard);
    }

    private void paginate(int direction) {
        int totalQuestions = allQuestions.size();
        if (totalQuestions == 0) {
            model.setRowCount(0);
            return;
        }
        int totalPage = (int) Math.ceil((double) totalQuestions / pageSize);
        currentPage += direction;
        if (currentPage < 1) currentPage = 1;
        if (currentPage > totalPage) currentPage = totalPage;

        int start = (currentPage - 1) * pageSize;
        int end = Math.min(start + pageSize, totalQuestions);

        List<Question> pageData = allQuestions.subList(start, end);
        updateTable(pageData);
    }

    private void searchQuestions() {
        String keyword = searchField.getText().trim().toLowerCase();
        List<Question> filtered = allQuestions.stream()
                .filter(q -> q.getQuestion() != null && q.getQuestion().toLowerCase().contains(keyword))
                .collect(Collectors.toList());
        updateTable(filtered);
    }

    private void filterQuestions() {
        String levelSelected = (String) levelFilter.getSelectedItem();
        String themeSelected = (String) themeFilter.getSelectedItem();
        List<Question> filtered = allQuestions;

        if (levelSelected != null && !"Tất cả".equals(levelSelected)) {
            int mappedLevel = Integer.parseInt(reverseMapLevel(levelSelected));
            filtered = filtered.stream().filter(q -> q.getLevel() == mappedLevel).collect(Collectors.toList());
        }
        if (themeSelected != null && !"Tất cả".equals(themeSelected)) {
            filtered = filtered.stream().filter(q -> q.getTheme() != null && q.getTheme().equalsIgnoreCase(themeSelected)).collect(Collectors.toList());
        }
        updateTable(filtered);
    }

    private void updateTable(List<Question> questions) {
        model.setRowCount(0);
        questions.forEach(q ->
                model.addRow(new Object[]{
                        false, q.getId(), q.getQuestion(), q.getA(), q.getB(), q.getC(), q.getD(),
                        q.getCorrect(), q.getGhichu(), mapLevel(q.getLevel()), q.getTheme()
                })
        );
    }

    private void addQuestion() {
        new AddQuestionPanel(this);
    }

    private void saveEdits() {
        int updatedCount = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            try {
                int id = Integer.parseInt(model.getValueAt(i, 1).toString());
                String question = (String) model.getValueAt(i, 2);
                String a = (String) model.getValueAt(i, 3);
                String b = (String) model.getValueAt(i, 4);
                String c = (String) model.getValueAt(i, 5);
                String d = (String) model.getValueAt(i, 6);
                String correct = (String) model.getValueAt(i, 7);
                String ghichu = (String) model.getValueAt(i, 8);
                int level = Integer.parseInt(reverseMapLevel((String) model.getValueAt(i, 9)));
                String theme = (String) model.getValueAt(i, 10);

                Question q = new Question(id, question, a, b, c, d, correct, ghichu, level, theme);
                if (QuestionDAO.updateQuestion(q)) {
                    updatedCount++;
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi ở hàng " + (i + 1) + ": " + ex.getMessage(), "Lỗi dữ liệu", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "Đã lưu " + updatedCount + " chỉnh sửa.");
        loadQuestions();
    }

    private void deleteQuestion() {
        List<Integer> idsToDelete = new ArrayList<>();
        for (int i = 0; i < model.getRowCount(); i++) {
            if ((Boolean) model.getValueAt(i, 0)) {
                idsToDelete.add((Integer) model.getValueAt(i, 1));
            }
        }
        if (idsToDelete.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hãy chọn ít nhất một câu hỏi để xóa.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa " + idsToDelete.size() + " câu hỏi đã chọn?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            idsToDelete.forEach(QuestionDAO::deleteQuestionById);
            JOptionPane.showMessageDialog(this, "Đã xóa câu hỏi thành công.");
            loadQuestions();
        }
    }

    private void importFromCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files", "csv"));
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            int imported = QuestionDAO.importQuestionsFromCSV(file);
            JOptionPane.showMessageDialog(this, "Đã import " + imported + " câu hỏi từ file CSV.");
            loadQuestions();
        }
    }

    private void exportToCSV() {
        if (allQuestions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không có dữ liệu để xuất.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Chọn nơi để lưu file CSV");
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files", "csv"));
        fileChooser.setSelectedFile(new File("questions_export.csv"));
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".csv")) {
                fileToSave = new File(fileToSave.getParentFile(), fileToSave.getName() + ".csv");
            }
            try (
                    BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(fileToSave), StandardCharsets.UTF_8));
                    CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT.withHeader("question", "a", "b", "c", "d", "correct", "ghichu", "level", "theme"))
            ) {
                for (Question q : allQuestions) {
                    csvPrinter.printRecord(q.getQuestion(), q.getA(), q.getB(), q.getC(), q.getD(), q.getCorrect(), q.getGhichu(), q.getLevel(), q.getTheme());
                }
                csvPrinter.flush();
                JOptionPane.showMessageDialog(this, "✅ Đã xuất thành công " + allQuestions.size() + " câu hỏi ra file:\n" + fileToSave.getAbsolutePath(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "❌ Có lỗi xảy ra khi xuất file CSV:\n" + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void importFromExcel() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Excel Files", "xlsx"));
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            int imported = QuestionDAO.importQuestionsFromExcel(file);
            JOptionPane.showMessageDialog(this, "Đã import " + imported + " câu hỏi từ file Excel.");
            loadQuestions();
        }
    }

    private void exportToExcel() {
        if (allQuestions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không có dữ liệu để xuất.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Chọn nơi để lưu file Excel");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Excel Files", "xlsx"));
        fileChooser.setSelectedFile(new File("questions_export.xlsx"));
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".xlsx")) {
                fileToSave = new File(fileToSave.getParentFile(), fileToSave.getName() + ".xlsx");
            }
            try (Workbook workbook = new XSSFWorkbook()) {
                Sheet sheet = workbook.createSheet("Questions");
                String[] headers = {"question", "a", "b", "c", "d", "correct", "ghichu", "level", "theme"};
                Row headerRow = sheet.createRow(0);
                for (int i = 0; i < headers.length; i++) {
                    headerRow.createCell(i).setCellValue(headers[i]);
                }
                int rowNum = 1;
                for (Question q : allQuestions) {
                    Row row = sheet.createRow(rowNum++);
                    row.createCell(0).setCellValue(q.getQuestion());
                    row.createCell(1).setCellValue(q.getA());
                    row.createCell(2).setCellValue(q.getB());
                    row.createCell(3).setCellValue(q.getC());
                    row.createCell(4).setCellValue(q.getD());
                    row.createCell(5).setCellValue(q.getCorrect());
                    row.createCell(6).setCellValue(q.getGhichu());
                    row.createCell(7).setCellValue(q.getLevel());
                    row.createCell(8).setCellValue(q.getTheme());
                }
                try (FileOutputStream fileOut = new FileOutputStream(fileToSave)) {
                    workbook.write(fileOut);
                }
                JOptionPane.showMessageDialog(this, "✅ Đã xuất thành công " + allQuestions.size() + " câu hỏi ra file Excel:\n" + fileToSave.getAbsolutePath(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "❌ Có lỗi xảy ra khi xuất file Excel:\n" + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showChart() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        dataset.addValue(allQuestions.stream().filter(q -> q.getLevel() == 1).count(), "Câu hỏi", "Dễ");
        dataset.addValue(allQuestions.stream().filter(q -> q.getLevel() == 2).count(), "Câu hỏi", "Trung bình");
        dataset.addValue(allQuestions.stream().filter(q -> q.getLevel() == 3).count(), "Câu hỏi", "Khó");
        JFreeChart barChart = ChartFactory.createBarChart("Biểu đồ số lượng câu hỏi theo mức độ", "Mức độ", "Số lượng", dataset, PlotOrientation.VERTICAL, false, true, false);
        CategoryPlot plot = barChart.getCategoryPlot();
        plot.setRangeGridlinePaint(Color.GRAY);
        plot.setBackgroundPaint(Color.WHITE);
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setDefaultToolTipGenerator(new StandardCategoryToolTipGenerator("{1}: {2} câu hỏi", java.text.NumberFormat.getInstance()));
        renderer.setSeriesPaint(0, new Color(72, 149, 239));
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setShadowVisible(false);
        ChartPanel chartPanel = new ChartPanel(barChart);
        chartPanel.setPreferredSize(new Dimension(600, 400));
        chartPanel.setMouseWheelEnabled(true);
        JFrame chartFrame = new JFrame("📊 Thống kê câu hỏi");
        chartFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        chartFrame.add(chartPanel);
        chartFrame.pack();
        chartFrame.setLocationRelativeTo(this);
        chartFrame.setVisible(true);
    }

    private String mapLevel(int level) {
        switch (level) {
            case 1: return "Dễ";
            case 2: return "Trung bình";
            case 3: return "Khó";
            default: return "Không rõ";
        }
    }

    private String reverseMapLevel(String text) {
        if (text == null) return "";
        switch (text) {
            case "Dễ": return "1";
            case "Trung bình": return "2";
            case "Khó": return "3";
            default: return "";
        }
    }
}