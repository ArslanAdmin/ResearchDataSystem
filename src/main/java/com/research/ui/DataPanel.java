package com.research.ui;

import com.research.models.DataPoint;
import com.research.models.ResearchProject;
import com.research.services.DataFilterService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class DataPanel extends JPanel {
    private ProjectPanel projectPanel;
    private JComboBox<ResearchProject> projectCombo;
    private JTable dataTable;
    private DefaultTableModel tableModel;
    private JTextField valueField;
    private JTextField categoryField;

    public DataPanel(ProjectPanel projectPanel) {
        this.projectPanel = projectPanel;

        setLayout(new BorderLayout(10, 10));

        // Верхняя панель
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Проект:"));

        projectCombo = new JComboBox<>();
        // Обновляем комбобокс с задержкой
        SwingUtilities.invokeLater(() -> {
            updateProjectCombo();
        });
        topPanel.add(projectCombo);

        JButton refreshBtn = new JButton("Обновить");
        refreshBtn.addActionListener(e -> updateProjectCombo());
        topPanel.add(refreshBtn);

        // Таблица данных
        String[] columns = {"ID", "Значение", "Категория", "Дата", "Примечания"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        dataTable = new JTable(tableModel);

        // Панель добавления
        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Добавить точку данных"));

        inputPanel.add(new JLabel("Значение:"));
        valueField = new JTextField();
        inputPanel.add(valueField);

        inputPanel.add(new JLabel("Категория:"));
        categoryField = new JTextField();
        inputPanel.add(categoryField);

        // Кнопка с нормальным цветом
        JButton addBtn = new JButton("Добавить");
        addBtn.setBackground(new Color(220, 220, 220)); // Светло-серый
        addBtn.setForeground(Color.BLACK); // Черный текст
        addBtn.addActionListener(e -> addDataPoint());
        inputPanel.add(addBtn);

        // Панель фильтрации
        JPanel filterPanel = new JPanel(new FlowLayout());
        filterPanel.setBorder(BorderFactory.createTitledBorder("Фильтр"));

        JTextField filterCatField = new JTextField(10);
        JTextField minField = new JTextField(5);
        JTextField maxField = new JTextField(5);

        filterPanel.add(new JLabel("Категория:"));
        filterPanel.add(filterCatField);
        filterPanel.add(new JLabel("Мин:"));
        filterPanel.add(minField);
        filterPanel.add(new JLabel("Макс:"));
        filterPanel.add(maxField);

        // Кнопки фильтрации с нормальными цветами
        JButton filterBtn = new JButton("Применить");
        filterBtn.setBackground(new Color(220, 220, 220));
        filterBtn.setForeground(Color.BLACK);

        JButton clearBtn = new JButton("Сбросить");
        clearBtn.setBackground(new Color(220, 220, 220));
        clearBtn.setForeground(Color.BLACK);

        filterBtn.addActionListener(e -> applyFilter(filterCatField.getText(),
                minField.getText(), maxField.getText()));
        clearBtn.addActionListener(e -> {
            filterCatField.setText("");
            minField.setText("");
            maxField.setText("");
            updateDataTable();
        });

        filterPanel.add(filterBtn);
        filterPanel.add(clearBtn);

        // Сборка
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(dataTable), BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(inputPanel, BorderLayout.NORTH);
        southPanel.add(filterPanel, BorderLayout.SOUTH);
        add(southPanel, BorderLayout.SOUTH);

        // Слушатель выбора проекта
        projectCombo.addActionListener(e -> updateDataTable());
    }

    private void updateProjectCombo() {
        projectCombo.removeAllItems();

        if (projectPanel == null || projectPanel.getProjects() == null) {
            return;
        }

        for (ResearchProject project : projectPanel.getProjects()) {
            projectCombo.addItem(project);
        }

        if (projectCombo.getItemCount() > 0) {
            projectCombo.setSelectedIndex(0);
        }
    }

    private void updateDataTable() {
        tableModel.setRowCount(0);
        ResearchProject project = (ResearchProject) projectCombo.getSelectedItem();
        if (project == null) return;

        for (DataPoint point : project.getDataPoints()) {
            Object[] row = {
                    point.getId(),
                    String.format("%.2f", point.getValue()),
                    point.getCategory(),
                    point.getTimestamp(),
                    point.getNotes() != null ? point.getNotes() : ""
            };
            tableModel.addRow(row);
        }
    }

    private void addDataPoint() {
        ResearchProject project = (ResearchProject) projectCombo.getSelectedItem();
        if (project == null) {
            JOptionPane.showMessageDialog(this, "Сначала выберите проект!");
            return;
        }

        try {
            double value = Double.parseDouble(valueField.getText());
            String category = categoryField.getText();

            if (category.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Введите категорию!");
                return;
            }

            int newId = project.getDataPoints().isEmpty() ? 1 :
                    project.getDataPoints().get(project.getDataPoints().size() - 1).getId() + 1;

            DataPoint point = new DataPoint(newId, project.getId(), value, category);

            String notes = JOptionPane.showInputDialog(this, "Примечания (необязательно):");
            if (notes != null && !notes.isEmpty()) {
                point.setNotes(notes);
            }

            project.addDataPoint(point);
            updateDataTable();

            valueField.setText("");
            categoryField.setText("");

            JOptionPane.showMessageDialog(this, "Точка данных добавлена!");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Некорректное значение!");
        }
    }

    private void applyFilter(String category, String minStr, String maxStr) {
        ResearchProject project = (ResearchProject) projectCombo.getSelectedItem();
        if (project == null) return;

        DataFilterService filterService = new DataFilterService();
        Map<String, Object> criteria = new HashMap<>();

        if (!category.isEmpty()) {
            criteria.put("category", category);
        }

        try {
            if (!minStr.isEmpty()) {
                criteria.put("minValue", Double.parseDouble(minStr));
            }
            if (!maxStr.isEmpty()) {
                criteria.put("maxValue", Double.parseDouble(maxStr));
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Некорректные значения фильтра!");
            return;
        }

        if (criteria.isEmpty()) {
            updateDataTable();
        } else {
            var filtered = filterService.filter(project.getDataPoints(), criteria);
            tableModel.setRowCount(0);
            for (DataPoint point : filtered) {
                Object[] row = {
                        point.getId(),
                        String.format("%.2f", point.getValue()),
                        point.getCategory(),
                        point.getTimestamp(),
                        point.getNotes() != null ? point.getNotes() : ""
                };
                tableModel.addRow(row);
            }
        }
    }
}