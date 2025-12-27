package com.research.ui;

import com.research.models.Researcher;
import com.research.models.Dataset;
import com.research.models.Sensor;
import com.research.models.Measurement;
import com.research.services.StatisticsAnalyzer;
import com.research.services.DataQualityAnalyzer;
import com.research.services.LinearRegressionAnalyzer;
import com.research.services.DataVisualizer;
import com.research.services.ReportGenerator;
import com.research.services.SensorUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Comparator;
import java.util.Collections;
import java.util.stream.Collectors;

public class AnalysisPanel extends JPanel {
    private ResearcherPanel researcherPanel;
    private SensorPanel sensorPanel;
    private JComboBox<String> analysisTypeCombo;
    private JTextArea resultArea;
    private DefaultTableModel resultTableModel;
    private JTable resultTable;
    private JButton exportCSVBtn;
    private JButton exportTextBtn;
    private JButton showChartsBtn;
    private JButton sensorAnalysisBtn;
    private JButton regressionBtn;

    public AnalysisPanel(ResearcherPanel researcherPanel) {
        this.researcherPanel = researcherPanel;

        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        // Панель управления
        JPanel controlPanel = createControlPanel();

        // Панель экспорта
        JPanel exportPanel = createExportPanel();

        // Область результатов
        JTabbedPane resultTabs = createResultTabs();

        // Сборка
        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.setBackground(Color.WHITE);
        northPanel.add(controlPanel, BorderLayout.NORTH);
        northPanel.add(exportPanel, BorderLayout.SOUTH);

        add(northPanel, BorderLayout.NORTH);
        add(resultTabs, BorderLayout.CENTER);
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 3, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Настройки анализа"));
        panel.setBackground(Color.WHITE);

        JLabel typeLabel = new JLabel("Тип анализа:");
        typeLabel.setForeground(Color.BLACK);
        panel.add(typeLabel);

        analysisTypeCombo = new JComboBox<>(new String[]{
                "Статистический анализ",
                "Анализ качества данных",
                "Анализ сенсоров",
                "Комплексный анализ",
                "Линейная регрессия"
        });
        panel.add(analysisTypeCombo);

        JButton analyzeBtn = new JButton("Выполнить анализ");
        analyzeBtn.setBackground(new Color(220, 220, 220));
        analyzeBtn.setForeground(Color.BLACK);
        analyzeBtn.setFont(new Font("Arial", Font.BOLD, 12));
        analyzeBtn.addActionListener(e -> performAnalysis());
        panel.add(analyzeBtn);

        JButton clearBtn = new JButton("Очистить");
        clearBtn.setBackground(new Color(220, 220, 220));
        clearBtn.setForeground(Color.BLACK);
        clearBtn.setFont(new Font("Arial", Font.BOLD, 12));
        clearBtn.addActionListener(e -> {
            resultArea.setText("");
            resultTableModel.setRowCount(0);
        });
        panel.add(clearBtn);

        return panel;
    }

    private JPanel createExportPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Экспорт и визуализация"));
        panel.setBackground(Color.WHITE);

        exportCSVBtn = new JButton("Экспорт в CSV");
        exportTextBtn = new JButton("Экспорт в TXT");
        showChartsBtn = new JButton("Показать таблицы");
        sensorAnalysisBtn = new JButton("Анализ сенсоров");
        regressionBtn = new JButton("Быстрая регрессия");

        // Стили для кнопок
        JButton[] buttons = {exportCSVBtn, exportTextBtn, showChartsBtn, sensorAnalysisBtn, regressionBtn};
        for (JButton btn : buttons) {
            btn.setBackground(new Color(220, 220, 220));
            btn.setForeground(Color.BLACK);
            btn.setFont(new Font("Arial", Font.BOLD, 12));
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

            btn.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    btn.setBackground(new Color(200, 200, 200));
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    btn.setBackground(new Color(220, 220, 220));
                }
            });
        }

        exportCSVBtn.addActionListener(e -> exportToCSV());
        exportTextBtn.addActionListener(e -> exportToText());
        showChartsBtn.addActionListener(e -> showTables());
        sensorAnalysisBtn.addActionListener(e -> performSensorAnalysis());
        regressionBtn.addActionListener(e -> performQuickRegression());

        // Изначально отключаем кнопки экспорта
        exportCSVBtn.setEnabled(false);
        exportTextBtn.setEnabled(false);
        showChartsBtn.setEnabled(false);
        sensorAnalysisBtn.setEnabled(true);
        regressionBtn.setEnabled(true);

        panel.add(exportCSVBtn);
        panel.add(exportTextBtn);
        panel.add(showChartsBtn);
        panel.add(sensorAnalysisBtn);
        panel.add(regressionBtn);

        return panel;
    }

    private JTabbedPane createResultTabs() {
        resultArea = new JTextArea(20, 80);
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setForeground(Color.BLACK);
        resultArea.setBackground(Color.WHITE);

        // Таблица результатов
        String[] columns = {"Параметр", "Значение", "Описание"};
        resultTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        resultTable = new JTable(resultTableModel);
        resultTable.setRowHeight(25);
        resultTable.setForeground(Color.BLACK);
        resultTable.setBackground(Color.WHITE);
        resultTable.setGridColor(new Color(220, 220, 220));

        resultTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        resultTable.getTableHeader().setBackground(new Color(240, 240, 240));
        resultTable.getTableHeader().setForeground(Color.BLACK);
        resultTable.getTableHeader().setBorder(BorderFactory.createLineBorder(Color.GRAY));

        resultTable.setSelectionBackground(new Color(200, 220, 255));
        resultTable.setSelectionForeground(Color.BLACK);

        resultTable.getColumnModel().getColumn(0).setPreferredWidth(200);
        resultTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        resultTable.getColumnModel().getColumn(2).setPreferredWidth(300);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(Color.WHITE);
        tabs.setForeground(Color.BLACK);

        JScrollPane textScroll = new JScrollPane(resultArea);
        textScroll.getViewport().setBackground(Color.WHITE);

        JScrollPane tableScroll = new JScrollPane(resultTable);
        tableScroll.getViewport().setBackground(Color.WHITE);

        tabs.addTab("Текстовый вывод", textScroll);
        tabs.addTab("Табличные данные", tableScroll);

        return tabs;
    }

    private void performAnalysis() {
        if (researcherPanel == null || researcherPanel.getResearchers() == null ||
                researcherPanel.getResearchers().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Нет данных для анализа! Сначала загрузите или создайте данные.",
                    "Ошибка",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String analysisType = (String) analysisTypeCombo.getSelectedItem();

        try {
            Map<String, Object> results = null;
            String analyzerName = "";

            switch (analysisType) {
                case "Статистический анализ":
                    StatisticsAnalyzer statsAnalyzer = new StatisticsAnalyzer();
                    results = statsAnalyzer.analyze(researcherPanel.getResearchers());
                    analyzerName = statsAnalyzer.getName();
                    break;

                case "Анализ качества данных":
                    List<Dataset> allDatasets = researcherPanel.getResearchers().stream()
                            .flatMap(r -> r.getExperiments().stream())
                            .flatMap(e -> e.getDatasets().stream())
                            .collect(Collectors.toList());

                    if (allDatasets.isEmpty()) {
                        JOptionPane.showMessageDialog(this,
                                "Нет данных для анализа качества! Создайте датасеты с измерениями.",
                                "Нет данных",
                                JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }

                    DataQualityAnalyzer qualityAnalyzer = new DataQualityAnalyzer();
                    results = qualityAnalyzer.analyze(allDatasets);
                    analyzerName = qualityAnalyzer.getName();
                    break;

                case "Анализ сенсоров":
                    performSensorAnalysis();
                    return;

                case "Комплексный анализ":
                    performComprehensiveAnalysis();
                    return;

                case "Линейная регрессия":
                    List<Dataset> datasetsForRegression = researcherPanel.getResearchers().stream()
                            .flatMap(r -> r.getExperiments().stream())
                            .flatMap(e -> e.getDatasets().stream())
                            .collect(Collectors.toList());

                    if (datasetsForRegression.isEmpty()) {
                        JOptionPane.showMessageDialog(this,
                                "Нет данных для линейной регрессии!",
                                "Нет данных",
                                JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }

                    LinearRegressionAnalyzer regressionAnalyzer = new LinearRegressionAnalyzer();
                    results = regressionAnalyzer.analyze(datasetsForRegression);
                    analyzerName = regressionAnalyzer.getName();
                    break;
            }

            if (results != null && !results.isEmpty()) {
                displayResults(results, analyzerName);

                // Активируем кнопки экспорта
                exportCSVBtn.setEnabled(true);
                exportTextBtn.setEnabled(true);
                showChartsBtn.setEnabled(true);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Ошибка при выполнении анализа:\n" + e.getMessage(),
                    "Ошибка анализа",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void performQuickRegression() {
        if (researcherPanel == null || researcherPanel.getResearchers() == null) {
            JOptionPane.showMessageDialog(this, "Нет данных для анализа!");
            return;
        }

        // Собираем все датасеты
        List<Dataset> allDatasets = researcherPanel.getResearchers().stream()
                .flatMap(r -> r.getExperiments().stream())
                .flatMap(e -> e.getDatasets().stream())
                .collect(Collectors.toList());

        if (allDatasets.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Нет датасетов для анализа!");
            return;
        }

        // Выбираем датасет с наибольшим количеством измерений
        Dataset bestDataset = allDatasets.stream()
                .max(Comparator.comparingInt(d -> d.getMeasurements().size()))
                .orElse(null);

        if (bestDataset == null || bestDataset.getMeasurements().size() < 3) {
            JOptionPane.showMessageDialog(this,
                    "Недостаточно измерений для линейной регрессии (требуется минимум 3)",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Выполняем регрессию
        LinearRegressionAnalyzer analyzer = new LinearRegressionAnalyzer();
        List<Dataset> singleDataset = java.util.Collections.singletonList(bestDataset);
        Map<String, Object> results = analyzer.analyze(singleDataset);

        // Отображаем результаты
        displayRegressionResults(bestDataset, results);
    }

    private void displayRegressionResults(Dataset dataset, Map<String, Object> results) {
        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════════════════════╗\n");
        sb.append("║             ЛИНЕЙНАЯ РЕГРЕССИЯ - РЕЗУЛЬТАТЫ           ║\n");
        sb.append("╚══════════════════════════════════════════════════════╝\n\n");

        sb.append("Датасет: ").append(dataset.getName()).append("\n");
        sb.append("Тип данных: ").append(dataset.getDataType()).append("\n");
        sb.append("Измерений: ").append(dataset.getMeasurements().size()).append("\n");
        sb.append("Аномалий: ").append(dataset.getAnomalyCount()).append("\n\n");

        sb.append("РЕЗУЛЬТАТЫ РЕГРЕССИИ:\n");
        sb.append("─".repeat(50)).append("\n");

        for (Map.Entry<String, Object> entry : results.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            if (value instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> innerMap = (Map<String, Object>) value;
                sb.append("\n").append(key).append(":\n");

                for (Map.Entry<String, Object> innerEntry : innerMap.entrySet()) {
                    sb.append(String.format("  %-30s: %s\n",
                            innerEntry.getKey(), innerEntry.getValue()));
                }
            } else {
                sb.append(String.format("%-30s: %s\n", key, value));
            }
        }

        resultArea.setText(sb.toString());
        resultArea.setCaretPosition(0);

        // Очищаем таблицу и заполняем результатами
        resultTableModel.setRowCount(0);

        for (Map.Entry<String, Object> entry : results.entrySet()) {
            if (entry.getValue() instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> innerMap = (Map<String, Object>) entry.getValue();
                for (Map.Entry<String, Object> innerEntry : innerMap.entrySet()) {
                    resultTableModel.addRow(new Object[]{
                            innerEntry.getKey(),
                            innerEntry.getValue(),
                            getRegressionDescription(innerEntry.getKey())
                    });
                }
            }
        }

        // Активируем кнопки экспорта
        exportCSVBtn.setEnabled(true);
        exportTextBtn.setEnabled(true);
        showChartsBtn.setEnabled(true);
    }

    private String getRegressionDescription(String key) {
        switch (key) {
            case "Уравнение регрессии": return "Математическая модель зависимости y = a + b*x";
            case "Коэффициент b (наклон)": return "Скорость изменения значений во времени";
            case "Коэффициент a (свободный член)": return "Начальное значение при x=0";
            case "Коэффициент детерминации R²": return "Мера точности модели (0-1, чем ближе к 1 тем лучше)";
            case "Тренд": return "Общая направленность изменений значений";
            case "Прогноз следующего значения": return "Ожидаемое следующее измерение на основе модели";
            case "Качество модели": return "Оценка точности регрессионной модели";
            case "Минимальное значение": return "Наименьшее измеренное значение";
            case "Максимальное значение": return "Наибольшее измеренное значение";
            case "Диапазон значений": return "Разница между max и min значениями";
            case "Количество измерений": return "Общее число измерений в датасете";
            case "Аномальных измерений": return "Количество выявленных аномалий";
            case "Средняя абсолютная ошибка (MAE)": return "Средняя величина ошибок прогноза";
            case "Рекомендация": return "Совет по улучшению анализа";
            default: return "";
        }
    }

    private void performSensorAnalysis() {
        if (sensorPanel == null) {
            // Пытаемся найти SensorPanel
            findSensorPanel();
        }

        if (sensorPanel == null || sensorPanel.getSensors() == null ||
                sensorPanel.getSensors().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Нет данных сенсоров для анализа!\nПерейдите на вкладку 'Сенсоры' и создайте сенсоры.",
                    "Нет данных",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<Sensor> sensors = sensorPanel.getSensors();

        StringBuilder analysis = new StringBuilder();
        analysis.append("╔══════════════════════════════════════════════════════╗\n");
        analysis.append("║                 АНАЛИЗ СЕНСОРОВ                     ║\n");
        analysis.append("╚══════════════════════════════════════════════════════╝\n\n");

        // Основная статистика
        analysis.append("ОСНОВНАЯ СТАТИСТИКА:\n");
        analysis.append("─".repeat(50)).append("\n");
        analysis.append("Всего сенсоров: ").append(sensors.size()).append("\n");

        long needCalibration = sensors.stream()
                .filter(Sensor::needsCalibration)
                .count();
        analysis.append("Требуют калибровки: ").append(needCalibration).append("\n");

        long totalMeasurements = sensors.stream()
                .mapToInt(s -> s.getMeasurements().size())
                .sum();
        analysis.append("Всего измерений: ").append(totalMeasurements).append("\n");

        long totalAnomalies = sensors.stream()
                .mapToLong(Sensor::getAnomalyCount)
                .sum();
        analysis.append("Всего аномалий: ").append(totalAnomalies).append("\n");

        double anomalyRate = totalMeasurements > 0 ?
                (double) totalAnomalies / totalMeasurements * 100 : 0;
        analysis.append(String.format("Процент аномалий: %.2f%%\n", anomalyRate));

        // Распределение по типам
        analysis.append("\nРАСПРЕДЕЛЕНИЕ ПО ТИПАМ:\n");
        analysis.append("─".repeat(50)).append("\n");
        Map<String, Long> sensorsByType = SensorUtils.countSensorsByType(sensors);
        for (Map.Entry<String, Long> entry : sensorsByType.entrySet()) {
            analysis.append(String.format("  %-15s: %d сенсоров\n", entry.getKey(), entry.getValue()));
        }

        // Средняя точность по типам
        analysis.append("\nСРЕДНЯЯ ТОЧНОСТЬ ПО ТИПАМ:\n");
        analysis.append("─".repeat(50)).append("\n");
        Map<String, Double> avgPrecisionByType = SensorUtils.getAvgPrecisionByType(sensors);
        for (Map.Entry<String, Double> entry : avgPrecisionByType.entrySet()) {
            analysis.append(String.format("  %-15s: %.3f\n", entry.getKey(), entry.getValue()));
        }

        // Сенсоры, требующие калибровки
        analysis.append("\nСЕНСОРЫ, ТРЕБУЮЩИЕ КАЛИБРОВКИ:\n");
        analysis.append("─".repeat(50)).append("\n");
        List<Sensor> sensorsNeedCalibration = SensorUtils.getSensorsNeedCalibration(sensors);
        if (sensorsNeedCalibration.isEmpty()) {
            analysis.append("  Все сенсоры откалиброваны ✓\n");
        } else {
            for (Sensor sensor : sensorsNeedCalibration) {
                int days = SensorUtils.getDaysSinceCalibration(sensor);
                analysis.append(String.format("  %-30s: %d дней без калибровки\n",
                        sensor.getName(), days));
            }
        }

        // Наиболее надежный сенсор
        analysis.append("\nСТАТИСТИКА НАДЕЖНОСТИ:\n");
        analysis.append("─".repeat(50)).append("\n");
        Sensor mostReliable = SensorUtils.findMostReliableSensor(sensors);
        if (mostReliable != null) {
            double reliableRate = SensorUtils.getAnomalyRate(mostReliable);
            analysis.append("Наиболее надежный сенсор:\n");
            analysis.append(String.format("  %s (тип: %s)\n", mostReliable.getName(), mostReliable.getType()));
            analysis.append(String.format("  Точность: %.3f, Аномалий: %.2f%%\n",
                    mostReliable.getPrecision(), reliableRate * 100));
        }

        // Сенсор с наибольшим количеством аномалий
        Sensor mostAnomalies = SensorUtils.findSensorWithMostAnomalies(sensors);
        if (mostAnomalies != null && mostAnomalies.getAnomalyCount() > 0) {
            double anomalyRateSensor = SensorUtils.getAnomalyRate(mostAnomalies);
            analysis.append("\nСенсор с наибольшим количеством аномалий:\n");
            analysis.append(String.format("  %s (тип: %s)\n", mostAnomalies.getName(), mostAnomalies.getType()));
            analysis.append(String.format("  Аномалий: %d (%.2f%% от всех измерений)\n",
                    mostAnomalies.getAnomalyCount(), anomalyRateSensor * 100));
        }

        // Анализ трендов сенсоров (линейная регрессия)
        analysis.append("\nАНАЛИЗ ТРЕНДОВ СЕНСОРОВ:\n");
        analysis.append("─".repeat(50)).append("\n");
        int sensorsWithTrend = 0;
        for (Sensor sensor : sensors) {
            if (sensor.getMeasurements().size() >= 3) {
                Map<String, Double> regression = SensorUtils.performSensorLinearRegression(sensor);
                if (!regression.isEmpty()) {
                    double slope = regression.get("slope");
                    double rSquared = regression.get("r_squared");
                    analysis.append(String.format("  %-30s: %s, Качество: %s\n",
                            sensor.getName(),
                            SensorUtils.getTrendInterpretation(slope),
                            SensorUtils.getModelQuality(rSquared)));
                    sensorsWithTrend++;
                }
            }
        }
        if (sensorsWithTrend == 0) {
            analysis.append("  Недостаточно данных для анализа трендов (требуется ≥3 измерений на сенсор)\n");
        }

        // Рекомендации
        analysis.append("\nРЕКОМЕНДАЦИИ:\n");
        analysis.append("─".repeat(50)).append("\n");
        if (needCalibration > 0) {
            analysis.append("1. Откалибруйте ").append(needCalibration).append(" сенсоров\n");
        }
        if (anomalyRate > 10) {
            analysis.append("2. Высокий процент аномалий (").append(String.format("%.1f%%", anomalyRate))
                    .append("). Проверьте сенсоры на неисправности\n");
        }
        if (totalMeasurements < sensors.size() * 10) {
            analysis.append("3. Недостаточно измерений. Рекомендуется увеличить сбор данных\n");
        }
        analysis.append("4. Регулярно проверяйте калибровку сенсоров (раз в год)\n");

        resultArea.setText(analysis.toString());
        resultArea.setCaretPosition(0);

        // Очищаем таблицу и заполняем новыми данными
        resultTableModel.setRowCount(0);

        // Добавляем основные статистики в таблицу
        resultTableModel.addRow(new Object[]{"Всего сенсоров", sensors.size(), "Общее количество сенсоров в системе"});
        resultTableModel.addRow(new Object[]{"Требуют калибровки", needCalibration, "Количество сенсоров, требующих калибровки"});
        resultTableModel.addRow(new Object[]{"Всего измерений", totalMeasurements, "Общее количество измерений"});
        resultTableModel.addRow(new Object[]{"Процент аномалий", String.format("%.2f%%", anomalyRate), "Доля аномальных измерений"});

        // Активируем кнопки экспорта
        exportCSVBtn.setEnabled(true);
        exportTextBtn.setEnabled(true);
        showChartsBtn.setEnabled(true);
    }

    private void performComprehensiveAnalysis() {
        if (researcherPanel == null || researcherPanel.getResearchers() == null ||
                researcherPanel.getResearchers().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Нет данных для анализа!",
                    "Ошибка",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<Researcher> researchers = researcherPanel.getResearchers();

        StringBuilder analysis = new StringBuilder();
        analysis.append("╔══════════════════════════════════════════════════════╗\n");
        analysis.append("║              КОМПЛЕКСНЫЙ АНАЛИЗ СИСТЕМЫ              ║\n");
        analysis.append("╚══════════════════════════════════════════════════════╝\n\n");

        // Статистика исследователей
        analysis.append("СТАТИСТИКА ИССЛЕДОВАТЕЛЕЙ:\n");
        analysis.append("─".repeat(50)).append("\n");
        analysis.append("Всего исследователей: ").append(researchers.size()).append("\n");

        int totalExperiments = researchers.stream()
                .mapToInt(Researcher::getExperimentCount)
                .sum();
        analysis.append("Всего экспериментов: ").append(totalExperiments).append("\n");

        double avgExperiments = researchers.stream()
                .mapToInt(Researcher::getExperimentCount)
                .average()
                .orElse(0.0);
        analysis.append(String.format("Среднее на исследователя: %.2f\n", avgExperiments));

        // Статистика экспериментов
        analysis.append("\nСТАТИСТИКА ЭКСПЕРИМЕНТОВ:\n");
        analysis.append("─".repeat(50)).append("\n");
        Map<String, Long> experimentsByStatus = researchers.stream()
                .flatMap(r -> r.getExperiments().stream())
                .collect(Collectors.groupingBy(
                        e -> e.getStatus(),
                        Collectors.counting()
                ));

        for (Map.Entry<String, Long> entry : experimentsByStatus.entrySet()) {
            double percent = totalExperiments > 0 ? (double) entry.getValue() / totalExperiments * 100 : 0;
            analysis.append(String.format("  %-15s: %d (%.1f%%)\n",
                    entry.getKey(), entry.getValue(), percent));
        }

        // Статистика датасетов
        analysis.append("\nСТАТИСТИКА ДАТАСЕТОВ:\n");
        analysis.append("─".repeat(50)).append("\n");
        List<Dataset> allDatasets = researchers.stream()
                .flatMap(r -> r.getExperiments().stream())
                .flatMap(e -> e.getDatasets().stream())
                .collect(Collectors.toList());

        analysis.append("Всего датасетов: ").append(allDatasets.size()).append("\n");

        long totalMeasurements = allDatasets.stream()
                .mapToLong(d -> d.getMeasurements().size())
                .sum();
        analysis.append("Всего измерений: ").append(totalMeasurements).append("\n");

        long totalAnomalies = allDatasets.stream()
                .mapToLong(Dataset::getAnomalyCount)
                .sum();
        analysis.append("Всего аномалий: ").append(totalAnomalies).append("\n");

        double overallAnomalyRate = totalMeasurements > 0 ?
                (double) totalAnomalies / totalMeasurements * 100 : 0;
        analysis.append(String.format("Процент аномалий: %.2f%%\n", overallAnomalyRate));

        // Распределение по типам датасетов
        analysis.append("\nТИПЫ ДАННЫХ В ДАТАСЕТАХ:\n");
        analysis.append("─".repeat(50)).append("\n");
        Map<String, Long> datasetsByType = allDatasets.stream()
                .collect(Collectors.groupingBy(
                        Dataset::getDataType,
                        Collectors.counting()
                ));

        for (Map.Entry<String, Long> entry : datasetsByType.entrySet()) {
            double percent = allDatasets.size() > 0 ?
                    (double) entry.getValue() / allDatasets.size() * 100 : 0;
            analysis.append(String.format("  %-15s: %d (%.1f%%)\n",
                    entry.getKey(), entry.getValue(), percent));
        }

        // Статистика сенсоров (если доступна)
        if (sensorPanel != null && sensorPanel.getSensors() != null) {
            List<Sensor> sensors = sensorPanel.getSensors();
            analysis.append("\nСТАТИСТИКА СЕНСОРОВ:\n");
            analysis.append("─".repeat(50)).append("\n");
            analysis.append("Всего сенсоров: ").append(sensors.size()).append("\n");

            long needCalibration = sensors.stream()
                    .filter(Sensor::needsCalibration)
                    .count();
            analysis.append("Требуют калибровки: ").append(needCalibration).append("\n");

            // Оценка качества данных
            analysis.append("\nОЦЕНКА КАЧЕСТВА ДАННЫХ:\n");
            analysis.append("─".repeat(50)).append("\n");

            if (overallAnomalyRate < 5) {
                analysis.append("✓ Качество данных: ОТЛИЧНОЕ (аномалий < 5%)\n");
            } else if (overallAnomalyRate < 10) {
                analysis.append("✓ Качество данных: ХОРОШЕЕ (аномалий < 10%)\n");
            } else if (overallAnomalyRate < 20) {
                analysis.append("⚠ Качество данных: УДОВЛЕТВОРИТЕЛЬНОЕ (аномалий < 20%)\n");
            } else {
                analysis.append("✗ Качество данных: НИЗКОЕ (аномалий > 20%)\n");
            }

            if (needCalibration > 0) {
                analysis.append("⚠ ").append(needCalibration).append(" сенсоров требуют калибровки\n");
            }

            if (totalExperiments == 0) {
                analysis.append("⚠ Нет активных экспериментов\n");
            }
        }

        // Рекомендации
        analysis.append("\nРЕКОМЕНДАЦИИ ПО УЛУЧШЕНИЮ СИСТЕМЫ:\n");
        analysis.append("─".repeat(50)).append("\n");

        if (overallAnomalyRate > 10) {
            analysis.append("1. Улучшите контроль качества данных (текущий процент аномалий: ")
                    .append(String.format("%.1f%%", overallAnomalyRate)).append(")\n");
        }

        if (researchers.size() > 0 && avgExperiments < 2) {
            analysis.append("2. Увеличьте активность исследователей (в среднем ")
                    .append(String.format("%.1f", avgExperiments)).append(" эксперимента на человека)\n");
        }

        analysis.append("3. Регулярно обновляйте и калибруйте сенсоры\n");
        analysis.append("4. Добавляйте больше измерений в каждый датасет\n");
        analysis.append("5. Используйте линейную регрессию для прогнозирования трендов\n");
        analysis.append("6. Проводите регулярный анализ данных для выявления тенденций\n");

        resultArea.setText(analysis.toString());
        resultArea.setCaretPosition(0);

        // Очищаем таблицу и заполняем новыми данными
        resultTableModel.setRowCount(0);

        // Добавляем основные статистики в таблицу
        resultTableModel.addRow(new Object[]{"Исследователей", researchers.size(), "Количество ученых в системе"});
        resultTableModel.addRow(new Object[]{"Экспериментов", totalExperiments, "Общее количество экспериментов"});
        resultTableModel.addRow(new Object[]{"Датасетов", allDatasets.size(), "Количество наборов данных"});
        resultTableModel.addRow(new Object[]{"Измерений", totalMeasurements, "Общее количество измерений"});
        resultTableModel.addRow(new Object[]{"Процент аномалий", String.format("%.2f%%", overallAnomalyRate),
                "Доля аномальных измерений в системе"});

        // Активируем кнопки экспорта
        exportCSVBtn.setEnabled(true);
        exportTextBtn.setEnabled(true);
        showChartsBtn.setEnabled(true);
    }

    private void findSensorPanel() {
        // Пытаемся найти SensorPanel через родительские компоненты
        Container parent = getParent();
        while (parent != null) {
            if (parent instanceof JTabbedPane) {
                JTabbedPane tabbedPane = (JTabbedPane) parent;
                for (int i = 0; i < tabbedPane.getTabCount(); i++) {
                    Component comp = tabbedPane.getComponentAt(i);
                    if (comp instanceof SensorPanel) {
                        sensorPanel = (SensorPanel) comp;
                        return;
                    }
                }
            }
            parent = parent.getParent();
        }
    }

    private void displayResults(Map<String, Object> results, String analyzerName) {
        resultArea.setText("");
        resultTableModel.setRowCount(0);

        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════════════════════╗\n");
        sb.append("║ ").append(centerText(analyzerName, 52)).append(" ║\n");
        sb.append("╚══════════════════════════════════════════════════════╝\n\n");

        int resultNumber = 1;

        for (Map.Entry<String, Object> entry : results.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            sb.append("┌────────────────────────────────────────────────────────┐\n");
            sb.append("│ Результат ").append(resultNumber++).append(": ").append(key).append("\n");
            sb.append("└────────────────────────────────────────────────────────┘\n");

            if (value instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) value;

                for (Map.Entry<String, Object> innerEntry : map.entrySet()) {
                    String innerKey = innerEntry.getKey();
                    Object innerValue = innerEntry.getValue();

                    String line = String.format("  • %-40s : %s", innerKey, innerValue);
                    sb.append(line).append("\n");

                    // Добавляем в таблицу
                    resultTableModel.addRow(new Object[]{
                            key,
                            innerKey,
                            innerValue.toString()
                    });
                }
            } else if (value instanceof List) {
                @SuppressWarnings("unchecked")
                List<Object> list = (List<Object>) value;
                for (Object item : list) {
                    sb.append("  • ").append(item).append("\n");
                    resultTableModel.addRow(new Object[]{key, "", item.toString()});
                }
            } else {
                sb.append("  ").append(value).append("\n");
                resultTableModel.addRow(new Object[]{
                        key,
                        value.toString(),
                        getDescriptionForKey(key)
                });
            }

            sb.append("\n");
        }

        sb.append("══════════════════════════════════════════════════════════\n");
        sb.append("Всего результатов: ").append(results.size()).append("\n");
        sb.append("Анализ завершен успешно!\n");

        resultArea.setText(sb.toString());
        resultArea.setCaretPosition(0);
    }

    private String centerText(String text, int width) {
        if (text.length() >= width) {
            return text.substring(0, width);
        }

        int padding = (width - text.length()) / 2;
        return " ".repeat(padding) + text + " ".repeat(width - text.length() - padding);
    }

    private String getDescriptionForKey(String key) {
        switch (key) {
            case "1. Количество экспериментов по исследователям":
                return "Количество экспериментов, проводимых каждым исследователем";
            case "2. Сенсоры, требующие калибровки":
                return "Статус калибровки сенсоров (true - требует калибровки)";
            case "3. Эксперименты по статусам":
                return "Распределение экспериментов по статусам выполнения";
            case "4. Средняя точность по типам сенсоров":
                return "Средняя точность измерений для каждого типа сенсоров";
            case "5. Аномальные измерения по датасетам":
                return "Количество аномальных измерений в каждом датасете";
            case "6. Количество аномалий по сенсорам":
                return "Количество аномальных показаний для каждого сенсора";
            case "7. Средние значения по времени":
                return "Средние значения измерений по временным интервалам";
            case "8. Средняя достоверность по методам анализа":
                return "Средняя достоверность результатов для каждого метода анализа";
            default:
                return "";
        }
    }

    private void exportToCSV() {
        if (researcherPanel == null || researcherPanel.getResearchers() == null ||
                researcherPanel.getResearchers().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Нет данных для экспорта!");
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Экспорт в CSV");
        fileChooser.setSelectedFile(new File("research_report.csv"));

        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            ReportGenerator.generateCSVReport(
                    researcherPanel.getResearchers(),
                    file.getAbsolutePath()
            );
        }
    }

    private void exportToText() {
        if (researcherPanel == null || researcherPanel.getResearchers() == null ||
                researcherPanel.getResearchers().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Нет данных для экспорта!");
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Экспорт в текстовый файл");
        fileChooser.setSelectedFile(new File("research_report.txt"));

        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            ReportGenerator.generateTextReport(
                    researcherPanel.getResearchers(),
                    file.getAbsolutePath()
            );
        }
    }

    private void showTables() {
        if (researcherPanel == null || researcherPanel.getResearchers() == null ||
                researcherPanel.getResearchers().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Нет данных для визуализации!");
            return;
        }

        JDialog tableDialog = new JDialog();
        tableDialog.setTitle("Табличная визуализация данных");
        tableDialog.setSize(1000, 700);
        tableDialog.setLocationRelativeTo(this);
        tableDialog.setModal(false);
        tableDialog.getContentPane().setBackground(Color.WHITE);

        JTabbedPane tableTabs = new JTabbedPane();
        tableTabs.setBackground(Color.WHITE);
        tableTabs.setForeground(Color.BLACK);

        try {
            // 1. Таблица распределения экспериментов по статусам
            StatisticsAnalyzer statsAnalyzer = new StatisticsAnalyzer();
            Map<String, Object> statsResults = statsAnalyzer.analyze(researcherPanel.getResearchers());

            if (statsResults.containsKey("3. Эксперименты по статусам")) {
                @SuppressWarnings("unchecked")
                Map<String, Long> statusData = (Map<String, Long>) statsResults.get("3. Эксперименты по статусам");
                JPanel statusTable = DataVisualizer.createExperimentsByStatusChart(statusData);
                tableTabs.addTab("Эксперименты по статусам", statusTable);
            }

            // 2. Таблица аномалий по сенсорам
            List<Dataset> allDatasets = researcherPanel.getResearchers().stream()
                    .flatMap(r -> r.getExperiments().stream())
                    .flatMap(e -> e.getDatasets().stream())
                    .collect(Collectors.toList());

            if (!allDatasets.isEmpty()) {
                DataQualityAnalyzer qualityAnalyzer = new DataQualityAnalyzer();
                Map<String, Object> qualityResults = qualityAnalyzer.analyze(allDatasets);

                if (qualityResults.containsKey("6. Количество аномалий по сенсорам")) {
                    @SuppressWarnings("unchecked")
                    Map<String, Integer> anomaliesData = (Map<String, Integer>) qualityResults.get("6. Количество аномалий по сенсорам");
                    JPanel anomaliesTable = DataVisualizer.createAnomaliesBySensorChart(anomaliesData);
                    tableTabs.addTab("Аномалии по сенсорам", anomaliesTable);
                }

                if (qualityResults.containsKey("7. Средние значения по времени")) {
                    @SuppressWarnings("unchecked")
                    Map<String, Double> timeData = (Map<String, Double>) qualityResults.get("7. Средние значения по времени");
                    JPanel timeTable = DataVisualizer.createTimeSeriesChart(timeData);
                    tableTabs.addTab("Динамика измерений", timeTable);
                }
            }

            // 3. Таблица количества экспериментов по исследователям
            if (statsResults.containsKey("1. Количество экспериментов по исследователям")) {
                @SuppressWarnings("unchecked")
                Map<String, Integer> experimentsPerResearcher = (Map<String, Integer>)
                        statsResults.get("1. Количество экспериментов по исследователям");

                JPanel researcherTable = DataVisualizer.createBarChart(
                        experimentsPerResearcher,
                        "Количество экспериментов по исследователям",
                        "Исследователь",
                        "Количество экспериментов"
                );
                tableTabs.addTab("Эксперименты по исследователям", researcherTable);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(tableDialog,
                    "Ошибка при создании таблиц: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            tableDialog.dispose();
            return;
        }

        if (tableTabs.getTabCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Нет данных для визуализации",
                    "Информация",
                    JOptionPane.INFORMATION_MESSAGE);
            tableDialog.dispose();
            return;
        }

        tableDialog.add(tableTabs);
        tableDialog.setVisible(true);
    }

    public void setResearcherPanel(ResearcherPanel researcherPanel) {
        this.researcherPanel = researcherPanel;
    }

    public void setSensorPanel(SensorPanel sensorPanel) {
        this.sensorPanel = sensorPanel;
    }
}