package com.research.ui;

import com.research.models.ResearchProject;
import com.research.services.DataStorageService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ProjectPanel extends JPanel {
    private JTable projectTable;
    private DefaultTableModel tableModel;
    private List<ResearchProject> projects;
    private DataStorageService storageService;
    private JButton saveButton;
    private JButton loadButton;

    public ProjectPanel() {
        // ИНИЦИАЛИЗИРУЕМ СПИСОК СРАЗУ
        projects = new ArrayList<>();
        storageService = new DataStorageService();

        setLayout(new BorderLayout());

        // Таблица
        String[] columns = {"ID", "Название", "Исследователь", "Дата", "Точек"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        projectTable = new JTable(tableModel);

        // Кнопки с нормальными цветами
        JPanel buttonPanel = new JPanel(new FlowLayout());

        JButton addBtn = new JButton("Добавить проект");
        addBtn.setBackground(new Color(220, 220, 220));
        addBtn.setForeground(Color.BLACK);

        JButton deleteBtn = new JButton("Удалить");
        deleteBtn.setBackground(new Color(220, 220, 220));
        deleteBtn.setForeground(Color.BLACK);

        saveButton = new JButton("Сохранить");
        saveButton.setBackground(new Color(180, 220, 180)); // Светло-зеленый
        saveButton.setForeground(Color.BLACK);

        loadButton = new JButton("Загрузить");
        loadButton.setBackground(new Color(180, 200, 220)); // Светло-синий
        loadButton.setForeground(Color.BLACK);

        addBtn.addActionListener(e -> addProject());
        deleteBtn.addActionListener(e -> deleteProject());
        saveButton.addActionListener(e -> saveProjects());
        loadButton.addActionListener(e -> loadProjects());

        buttonPanel.add(addBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(saveButton);
        buttonPanel.add(loadButton);

        add(new JScrollPane(projectTable), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Загружаем данные с задержкой
        SwingUtilities.invokeLater(() -> {
            loadProjects();
        });
    }

    private void updateTable() {
        tableModel.setRowCount(0);
        for (ResearchProject project : projects) {
            Object[] row = {
                    project.getId(),
                    project.getTitle(),
                    project.getResearcher(),
                    project.getStartDate(),
                    project.getDataPoints().size()
            };
            tableModel.addRow(row);
        }
    }

    private void addProject() {
        JTextField titleField = new JTextField();
        JTextField researcherField = new JTextField();

        Object[] fields = {
                "Название проекта:", titleField,
                "Исследователь:", researcherField
        };

        int result = JOptionPane.showConfirmDialog(
                this, fields, "Новый проект",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {
            int newId = projects.isEmpty() ? 1 :
                    projects.get(projects.size() - 1).getId() + 1;

            ResearchProject project = new ResearchProject(
                    newId,
                    titleField.getText(),
                    researcherField.getText()
            );

            projects.add(project);
            updateTable();
            JOptionPane.showMessageDialog(this, "Проект добавлен!");
        }
    }

    private void deleteProject() {
        int row = projectTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Выберите проект");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this, "Удалить проект?", "Подтверждение",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            projects.remove(row);
            updateTable();
        }
    }

    // Публичный метод для сохранения (вызывается из меню и автосохранения)
    public void saveProjects() {
        if (projects.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Нет данных для сохранения");
            return;
        }

        storageService.saveProjects(projects);
        JOptionPane.showMessageDialog(this, "Данные сохранены!");

        // Визуальная обратная связь
        saveButton.setText("✓ Сохранено");
        Timer timer = new Timer(2000, e -> saveButton.setText("Сохранить"));
        timer.setRepeats(false);
        timer.start();
    }

    private void loadProjects() {
        List<ResearchProject> loaded = storageService.loadProjects();
        if (loaded != null) {
            projects = loaded;
        } else {
            projects = new ArrayList<>();
        }
        updateTable();

        if (projects.isEmpty()) {
            System.out.println("База данных пуста. Создайте новый проект.");
        } else {
            JOptionPane.showMessageDialog(this,
                    "Загружено проектов: " + projects.size(),
                    "Загрузка завершена",
                    JOptionPane.INFORMATION_MESSAGE);
        }

        // Визуальная обратная связь
        loadButton.setText("✓ Загружено");
        Timer timer = new Timer(2000, e -> loadButton.setText("Загрузить"));
        timer.setRepeats(false);
        timer.start();
    }

    public List<ResearchProject> getProjects() {
        return projects;
    }

    public ResearchProject getSelectedProject() {
        int row = projectTable.getSelectedRow();
        if (row == -1 || row >= projects.size()) {
            return null;
        }
        return projects.get(row);
    }

    // Метод для автосохранения
    public void autoSave() {
        if (!projects.isEmpty()) {
            storageService.saveProjects(projects);
            System.out.println("Автосохранение выполнено");
        }
    }
}