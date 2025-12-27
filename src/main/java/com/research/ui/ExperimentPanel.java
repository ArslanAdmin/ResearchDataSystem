package com.research.ui;

import com.research.models.Researcher;
import com.research.models.Experiment;
import com.research.models.Dataset;
import com.research.models.Measurement;
import com.research.models.Analysis;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import com.research.models.Researcher;
import com.research.models.Experiment;
import com.research.models.Dataset;
import com.research.models.Measurement;
import com.research.models.Analysis;

public class ExperimentPanel extends JPanel {
    private ResearcherPanel researcherPanel;
    private JComboBox<Researcher> researcherCombo;
    private JTable experimentTable;
    private DefaultTableModel tableModel;

    public ExperimentPanel(ResearcherPanel researcherPanel) {
        this.researcherPanel = researcherPanel;

        setLayout(new BorderLayout(10, 10));

        // Верхняя панель
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Исследователь:"));

        researcherCombo = new JComboBox<>();
        updateResearcherCombo();
        topPanel.add(researcherCombo);

        JButton refreshBtn = new JButton("Обновить");
        refreshBtn.addActionListener(e -> updateResearcherCombo());
        topPanel.add(refreshBtn);

        JButton addExperimentBtn = new JButton("Добавить эксперимент");
        addExperimentBtn.addActionListener(e -> addExperiment());
        topPanel.add(addExperimentBtn);

        // Таблица экспериментов
        String[] columns = {"ID", "Название", "Статус", "Гипотеза", "Начало", "Датасетов", "Измерений"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        experimentTable = new JTable(tableModel);

        // Панель деталей
        JPanel detailPanel = new JPanel(new BorderLayout());
        detailPanel.setBorder(BorderFactory.createTitledBorder("Детали эксперимента"));

        JButton viewDetailsBtn = new JButton("Просмотреть детали");
        viewDetailsBtn.addActionListener(e -> viewExperimentDetails());

        JButton addDatasetBtn = new JButton("Добавить датасет");
        addDatasetBtn.addActionListener(e -> addDataset());

        JPanel detailBtnPanel = new JPanel(new FlowLayout());
        detailBtnPanel.add(viewDetailsBtn);
        detailBtnPanel.add(addDatasetBtn);

        detailPanel.add(detailBtnPanel, BorderLayout.NORTH);

        // Сборка
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(experimentTable), BorderLayout.CENTER);
        add(detailPanel, BorderLayout.SOUTH);

        // Слушатель выбора исследователя
        researcherCombo.addActionListener(e -> updateExperimentTable());
    }

    private void updateResearcherCombo() {
        researcherCombo.removeAllItems();

        if (researcherPanel == null || researcherPanel.getResearchers() == null) {
            return;
        }

        for (Researcher researcher : researcherPanel.getResearchers()) {
            researcherCombo.addItem(researcher);
        }

        if (researcherCombo.getItemCount() > 0) {
            researcherCombo.setSelectedIndex(0);
        }
    }

    private void updateExperimentTable() {
        tableModel.setRowCount(0);
        Researcher researcher = (Researcher) researcherCombo.getSelectedItem();
        if (researcher == null) return;

        for (Experiment experiment : researcher.getExperiments()) {
            int totalMeasurements = experiment.getDatasets().stream()
                    .mapToInt(d -> d.getMeasurements().size())
                    .sum();

            Object[] row = {
                    experiment.getExperimentId(),
                    experiment.getTitle(),
                    experiment.getStatus(),
                    experiment.getHypothesis().length() > 30 ?
                            experiment.getHypothesis().substring(0, 27) + "..." : experiment.getHypothesis(),
                    experiment.getStartDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")),
                    experiment.getDatasets().size(),
                    totalMeasurements
            };
            tableModel.addRow(row);
        }
    }

    private void addExperiment() {
        Researcher researcher = (Researcher) researcherCombo.getSelectedItem();
        if (researcher == null) {
            JOptionPane.showMessageDialog(this, "Выберите исследователя!");
            return;
        }

        JTextField titleField = new JTextField();
        JTextField hypothesisField = new JTextField();
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{
                "PLANNED", "IN_PROGRESS", "COMPLETED", "CANCELLED"
        });

        Object[] fields = {
                "Название эксперимента:", titleField,
                "Научная гипотеза:", hypothesisField,
                "Статус:", statusCombo
        };

        int result = JOptionPane.showConfirmDialog(
                this, fields, "Новый эксперимент",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {
            String title = titleField.getText().trim();
            String hypothesis = hypothesisField.getText().trim();

            if (title.isEmpty() || hypothesis.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Заполните все поля!");
                return;
            }

            Long newId = 101L;
            if (!researcher.getExperiments().isEmpty()) {
                long maxId = researcher.getExperiments().stream()
                        .mapToLong(Experiment::getExperimentId)
                        .max()
                        .orElse(100L);
                newId = maxId + 1;
            }

            Experiment experiment = new Experiment(newId, researcher.getResearcherId(), title, hypothesis);
            experiment.setStatus((String) statusCombo.getSelectedItem());

            researcher.addExperiment(experiment);
            updateExperimentTable();

            JOptionPane.showMessageDialog(this, "Эксперимент добавлен!");
        }
    }

    private void viewExperimentDetails() {
        int row = experimentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Выберите эксперимент в таблице!");
            return;
        }

        Researcher researcher = (Researcher) researcherCombo.getSelectedItem();
        if (researcher == null) return;

        Long expId = (Long) tableModel.getValueAt(row, 0);
        Experiment experiment = researcher.getExperiments().stream()
                .filter(e -> e.getExperimentId().equals(expId))
                .findFirst()
                .orElse(null);

        if (experiment == null) return;

        StringBuilder details = new StringBuilder();
        details.append("=== Детали эксперимента ===\n\n");
        details.append("ID: ").append(experiment.getExperimentId()).append("\n");
        details.append("Название: ").append(experiment.getTitle()).append("\n");
        details.append("Статус: ").append(experiment.getStatus()).append("\n");
        details.append("Гипотеза: ").append(experiment.getHypothesis()).append("\n");
        details.append("Дата начала: ").append(experiment.getStartDate()).append("\n");
        details.append("\n=== Датасеты ===\n");

        for (Dataset dataset : experiment.getDatasets()) {
            details.append("\n").append(dataset.getName()).append(" (").append(dataset.getDataType()).append(")\n");
            details.append("  Измерений: ").append(dataset.getMeasurements().size()).append("\n");
            details.append("  Аномалий: ").append(dataset.getAnomalyCount()).append("\n");
            details.append("  Анализов: ").append(dataset.getAnalyses().size()).append("\n");
        }

        JTextArea textArea = new JTextArea(20, 60);
        textArea.setText(details.toString());
        textArea.setEditable(false);
        textArea.setCaretPosition(0);

        JOptionPane.showMessageDialog(this,
                new JScrollPane(textArea),
                "Детали эксперимента: " + experiment.getTitle(),
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void addDataset() {
        int row = experimentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Выберите эксперимент в таблице!");
            return;
        }

        Researcher researcher = (Researcher) researcherCombo.getSelectedItem();
        if (researcher == null) return;

        Long expId = (Long) tableModel.getValueAt(row, 0);
        Experiment experiment = researcher.getExperiments().stream()
                .filter(e -> e.getExperimentId().equals(expId))
                .findFirst()
                .orElse(null);

        if (experiment == null) return;

        JTextField nameField = new JTextField();
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{
                "NUMERICAL", "CATEGORICAL", "TIME_SERIES"
        });

        Object[] fields = {
                "Название датасета:", nameField,
                "Тип данных:", typeCombo
        };

        int result = JOptionPane.showConfirmDialog(
                this, fields, "Новый датасет",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Введите название датасета!");
                return;
            }

            Long newId = 1001L;
            if (!experiment.getDatasets().isEmpty()) {
                long maxId = experiment.getDatasets().stream()
                        .mapToLong(Dataset::getDatasetId)
                        .max()
                        .orElse(1000L);
                newId = maxId + 1;
            }

            Dataset dataset = new Dataset(newId, expId, name, (String) typeCombo.getSelectedItem());
            experiment.addDataset(dataset);
            updateExperimentTable();

            JOptionPane.showMessageDialog(this, "Датасет добавлен!");
        }
    }
}