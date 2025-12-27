package com.research.services;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;

public class DataVisualizer {

    public static JPanel createExperimentsByStatusChart(Map<String, Long> data) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Распределение экспериментов по статусам"));

        String[] columns = {"Статус", "Количество"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (Map.Entry<String, Long> entry : data.entrySet()) {
            model.addRow(new Object[]{entry.getKey(), entry.getValue()});
        }

        JTable table = new JTable(model);
        table.setRowHeight(30);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    public static JPanel createAnomaliesBySensorChart(Map<String, Integer> data) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Аномалии по сенсорам"));

        String[] columns = {"Сенсор", "Количество аномалий"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            model.addRow(new Object[]{entry.getKey(), entry.getValue()});
        }

        JTable table = new JTable(model);
        table.setRowHeight(30);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    public static JPanel createTimeSeriesChart(Map<String, Double> timeAverages) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Динамика измерений во времени"));

        String[] columns = {"Временной интервал", "Среднее значение"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (Map.Entry<String, Double> entry : timeAverages.entrySet()) {
            model.addRow(new Object[]{entry.getKey(), String.format("%.2f", entry.getValue())});
        }

        JTable table = new JTable(model);
        table.setRowHeight(30);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    public static JPanel createBarChart(Map<String, Integer> data,
                                        String title,
                                        String xLabel,
                                        String yLabel) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));

        String[] columns = {xLabel, yLabel};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            model.addRow(new Object[]{entry.getKey(), entry.getValue()});
        }

        JTable table = new JTable(model);
        table.setRowHeight(30);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }
}