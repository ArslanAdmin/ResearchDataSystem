package com.research.services;

import com.research.models.Researcher;
import com.research.models.Experiment;
import com.research.models.Dataset;

import javax.swing.*;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReportGenerator {

    public static void generateCSVReport(List<Researcher> researchers, String filePath) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            // Заголовок CSV
            writer.println("Исследователь,Отдел,Эксперимент,Статус,Датасет,Тип данных,Измерений,Аномалий,Анализов");

            // Данные
            for (Researcher researcher : researchers) {
                for (Experiment experiment : researcher.getExperiments()) {
                    for (Dataset dataset : experiment.getDatasets()) {
                        writer.printf("%s,%s,%s,%s,%s,%s,%d,%d,%d%n",
                                escapeCSV(researcher.getName()),
                                escapeCSV(researcher.getDepartment()),
                                escapeCSV(experiment.getTitle()),
                                experiment.getStatus(),
                                escapeCSV(dataset.getName()),
                                dataset.getDataType(),
                                dataset.getMeasurements().size(),
                                dataset.getAnomalyCount(),
                                dataset.getAnalyses().size()
                        );
                    }
                }
            }

            JOptionPane.showMessageDialog(null,
                    "CSV отчет сохранен в:\n" + filePath,
                    "Экспорт завершен",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    "Ошибка при экспорте CSV:\n" + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String escapeCSV(String value) {
        if (value == null) return "";
        // Если есть запятые или кавычки, заключаем в кавычки
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    public static void generateTextReport(List<Researcher> researchers, String filePath) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("=== ОТЧЕТ ПО НАУЧНЫМ ИССЛЕДОВАНИЯМ ===");
            writer.println("Сгенерирован: " + LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")));
            writer.println();

            int totalExperiments = 0;
            int totalDatasets = 0;
            int totalMeasurements = 0;
            int totalAnomalies = 0;

            for (Researcher researcher : researchers) {
                writer.println("=".repeat(60));
                writer.println("ИССЛЕДОВАТЕЛЬ: " + researcher.getName());
                writer.println("Отдел: " + researcher.getDepartment());
                writer.println("Специализация: " + researcher.getSpecialization());
                writer.println("Экспериментов: " + researcher.getExperiments().size());
                writer.println();

                totalExperiments += researcher.getExperiments().size();

                for (Experiment experiment : researcher.getExperiments()) {
                    writer.println("  Эксперимент: " + experiment.getTitle());
                    writer.println("    Статус: " + experiment.getStatus());
                    writer.println("    Гипотеза: " + experiment.getHypothesis());
                    writer.println("    Датасетов: " + experiment.getDatasets().size());
                    writer.println();

                    totalDatasets += experiment.getDatasets().size();

                    for (Dataset dataset : experiment.getDatasets()) {
                        int anomalies = (int) dataset.getAnomalyCount();
                        writer.println("    - " + dataset.getName() +
                                " (" + dataset.getDataType() + "):");
                        writer.println("      Измерений: " + dataset.getMeasurements().size());
                        writer.println("      Аномалий: " + anomalies);
                        writer.println("      Анализов: " + dataset.getAnalyses().size());
                        writer.println();

                        totalMeasurements += dataset.getMeasurements().size();
                        totalAnomalies += anomalies;
                    }
                }
            }

            writer.println("=".repeat(60));
            writer.println("ИТОГО:");
            writer.println("- Исследователей: " + researchers.size());
            writer.println("- Экспериментов: " + totalExperiments);
            writer.println("- Датасетов: " + totalDatasets);
            writer.println("- Измерений: " + totalMeasurements);
            writer.println("- Аномалий: " + totalAnomalies);
            writer.println("- Процент аномалий: " +
                    (totalMeasurements > 0 ? String.format("%.1f%%", (totalAnomalies * 100.0 / totalMeasurements)) : "0%"));

            JOptionPane.showMessageDialog(null,
                    "Текстовый отчет сохранен в:\n" + filePath,
                    "Экспорт завершен",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    "Ошибка при экспорте текстового отчета:\n" + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}