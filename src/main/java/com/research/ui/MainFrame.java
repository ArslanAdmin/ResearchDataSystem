package com.research.ui;

import com.research.models.Researcher;
import com.research.models.Experiment;
import com.research.models.Dataset;
import com.research.models.Sensor;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class MainFrame extends JFrame {
    private ResearcherPanel researcherPanel;
    private SensorPanel sensorPanel;

    public MainFrame() {
        setTitle("Система управления научными исследованиями");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        // Создаем панели
        researcherPanel = new ResearcherPanel();
        sensorPanel = new SensorPanel();

        // Создаем вкладки
        JTabbedPane tabbedPane = new JTabbedPane();

        // Добавляем все панели
        tabbedPane.addTab("Исследователи", researcherPanel);

        ExperimentPanel experimentPanel = new ExperimentPanel(researcherPanel);
        tabbedPane.addTab("Эксперименты", experimentPanel);

        AnalysisPanel analysisPanel = new AnalysisPanel(researcherPanel);
        analysisPanel.setSensorPanel(sensorPanel); // Передаем ссылку на sensorPanel
        tabbedPane.addTab("Анализ", analysisPanel);

        // Добавляем новую вкладку сенсоров
        tabbedPane.addTab("Сенсоры", sensorPanel);

        // Меню
        JMenuBar menuBar = createMenuBar();
        setJMenuBar(menuBar);

        add(tabbedPane);
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // Меню Файл
        JMenu fileMenu = new JMenu("Файл");
        fileMenu.setForeground(Color.BLACK);

        JMenuItem saveItem = new JMenuItem("Сохранить данные");
        saveItem.addActionListener(e -> {
            if (researcherPanel != null) {
                researcherPanel.saveResearchers();
            }
        });

        JMenuItem loadItem = new JMenuItem("Загрузить данные");
        loadItem.addActionListener(e -> {
            if (researcherPanel != null) {
                researcherPanel.loadResearchers();
            }
        });

        JMenuItem exitItem = new JMenuItem("Выход");
        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // Меню Сенсоры
        JMenu sensorMenu = new JMenu("Сенсоры");
        sensorMenu.setForeground(Color.BLACK);

        JMenuItem calibrateAllItem = new JMenuItem("Калибровать все сенсоры");
        calibrateAllItem.addActionListener(e -> calibrateAllSensors());

        JMenuItem sensorReportItem = new JMenuItem("Отчет по сенсорам");
        sensorReportItem.addActionListener(e -> generateSensorReport());

        JMenuItem addTestSensorsItem = new JMenuItem("Добавить тестовые сенсоры");
        addTestSensorsItem.addActionListener(e -> addTestSensors());

        sensorMenu.add(calibrateAllItem);
        sensorMenu.add(sensorReportItem);
        sensorMenu.addSeparator();
        sensorMenu.add(addTestSensorsItem);

        // Меню Анализ
        JMenu analysisMenu = new JMenu("Анализ");
        analysisMenu.setForeground(Color.BLACK);

        JMenuItem quickAnalysisItem = new JMenuItem("Быстрый анализ");
        quickAnalysisItem.addActionListener(e -> showQuickAnalysis());

        analysisMenu.add(quickAnalysisItem);

        // Добавляем все меню
        menuBar.add(fileMenu);
        menuBar.add(sensorMenu);
        menuBar.add(analysisMenu);

        return menuBar;
    }

    private void calibrateAllSensors() {
        if (sensorPanel != null) {
            List<Sensor> sensors = sensorPanel.getSensors();
            int count = 0;

            for (Sensor sensor : sensors) {
                if (sensor.needsCalibration()) {
                    sensor.setCalibrationDate(LocalDate.now());
                    // Немного улучшаем точность при калибровке
                    double currentPrecision = sensor.getPrecision();
                    sensor.setPrecision(Math.min(0.99, currentPrecision + 0.02));
                    count++;
                }
            }

            // Используем публичный метод для обновления таблицы
            sensorPanel.updateTablePublic();

            JOptionPane.showMessageDialog(this,
                    "Откалибровано сенсоров: " + count + "\n" +
                            "Все сенсоры теперь имеют актуальную калибровку.",
                    "Калибровка завершена",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void generateSensorReport() {
        if (sensorPanel != null) {
            List<Sensor> sensors = sensorPanel.getSensors();

            StringBuilder report = new StringBuilder();
            report.append("=== ОТЧЕТ ПО СЕНСОРАМ ===\n\n");
            report.append("Всего сенсоров: ").append(sensors.size()).append("\n");

            long needCalibration = sensors.stream()
                    .filter(Sensor::needsCalibration)
                    .count();
            report.append("Требуют калибровки: ").append(needCalibration).append("\n");

            long totalMeasurements = sensors.stream()
                    .mapToInt(s -> s.getMeasurements().size())
                    .sum();
            report.append("Всего измерений: ").append(totalMeasurements).append("\n");

            long totalAnomalies = sensors.stream()
                    .mapToLong(Sensor::getAnomalyCount)
                    .sum();
            report.append("Всего аномалий: ").append(totalAnomalies).append("\n");

            double anomalyRate = totalMeasurements > 0 ?
                    (double) totalAnomalies / totalMeasurements * 100 : 0;
            report.append(String.format("Процент аномалий: %.2f%%\n", anomalyRate));

            report.append("\n=== СТАТИСТИКА ПО ТИПАМ ===\n");
            sensors.stream()
                    .collect(java.util.stream.Collectors.groupingBy(Sensor::getType, java.util.stream.Collectors.counting()))
                    .forEach((type, count) -> {
                        report.append(type).append(": ").append(count).append(" сенсоров\n");
                    });

            JTextArea textArea = new JTextArea(20, 60);
            textArea.setText(report.toString());
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            textArea.setForeground(Color.BLACK);
            textArea.setBackground(Color.WHITE);

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.getViewport().setBackground(Color.WHITE);

            JOptionPane.showMessageDialog(this,
                    scrollPane,
                    "Отчет по сенсорам",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void addTestSensors() {
        if (sensorPanel != null) {
            List<Sensor> sensors = sensorPanel.getSensors();

            // Добавляем дополнительные тестовые сенсоры
            long nextId = sensors.isEmpty() ? 1 :
                    sensors.stream()
                            .mapToLong(Sensor::getSensorId)
                            .max()
                            .orElse(0) + 1;

            Sensor newSensor1 = new Sensor(nextId++, "Электрический сенсор E-700", "ELECTRICAL", 0.93);
            newSensor1.setCalibrationDate(LocalDate.now().minusMonths(3));

            Sensor newSensor2 = new Sensor(nextId++, "Механический сенсор M-800", "MECHANICAL", 0.87);
            newSensor2.setCalibrationDate(LocalDate.now().minusMonths(20)); // Требует калибровки

            Sensor newSensor3 = new Sensor(nextId++, "Радиационный сенсор R-900", "RADIATION", 0.96);
            newSensor3.setCalibrationDate(LocalDate.now().minusMonths(1));

            sensors.add(newSensor1);
            sensors.add(newSensor2);
            sensors.add(newSensor3);

            sensorPanel.updateTablePublic();

            JOptionPane.showMessageDialog(this,
                    "Добавлено 3 тестовых сенсора:\n" +
                            "1. Электрический сенсор E-700\n" +
                            "2. Механический сенсор M-800 (требует калибровки)\n" +
                            "3. Радиационный сенсор R-900",
                    "Тестовые сенсоры добавлены",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showQuickAnalysis() {
        StringBuilder analysis = new StringBuilder();
        analysis.append("=== БЫСТРЫЙ АНАЛИЗ СИСТЕМЫ ===\n\n");

        if (researcherPanel != null && researcherPanel.getResearchers() != null) {
            List<Researcher> researchers = researcherPanel.getResearchers();
            analysis.append("Исследователей: ").append(researchers.size()).append("\n");

            int totalExperiments = researchers.stream()
                    .mapToInt(r -> r.getExperiments().size())
                    .sum();
            analysis.append("Экспериментов: ").append(totalExperiments).append("\n");

            int totalDatasets = researchers.stream()
                    .flatMap(r -> r.getExperiments().stream())
                    .mapToInt(e -> e.getDatasets().size())
                    .sum();
            analysis.append("Датасетов: ").append(totalDatasets).append("\n");
        }

        if (sensorPanel != null) {
            List<Sensor> sensors = sensorPanel.getSensors();
            analysis.append("\nСенсоров: ").append(sensors.size()).append("\n");

            long needCalibration = sensors.stream()
                    .filter(Sensor::needsCalibration)
                    .count();
            analysis.append("Требуют калибровки: ").append(needCalibration).append("\n");

            if (needCalibration > 0) {
                analysis.append("⚠ ВНИМАНИЕ: ").append(needCalibration)
                        .append(" сенсоров требуют срочной калибровки!\n");
            }
        }

        analysis.append("\n=== РЕКОМЕНДАЦИИ ===\n");
        analysis.append("1. Проверьте сенсоры, требующие калибровки\n");
        analysis.append("2. Добавьте измерения в датасеты\n");
        analysis.append("3. Проведите анализ данных для получения статистики\n");

        JTextArea textArea = new JTextArea(15, 50);
        textArea.setText(analysis.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setForeground(Color.BLACK);
        textArea.setBackground(Color.WHITE);

        JOptionPane.showMessageDialog(this,
                new JScrollPane(textArea),
                "Быстрый анализ системы",
                JOptionPane.INFORMATION_MESSAGE);
    }
}