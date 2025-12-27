package com.research.ui;

import com.research.models.Researcher;
import com.research.models.Experiment;
import com.research.models.Dataset;
import com.research.services.ResearchStorageService;
import com.research.services.DataGenerator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class ResearcherPanel extends JPanel {
    private JTable researcherTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private List<Researcher> researchers;
    private ResearchStorageService storageService;
    private JButton saveButton;
    private JButton loadButton;
    private JButton generateButton;
    private JButton clearButton;
    private JButton infoButton;

    public ResearcherPanel() {
        storageService = new ResearchStorageService();

        setLayout(new BorderLayout(5, 5));
        setBackground(Color.WHITE);

        // Создаем верхнюю панель с кнопками управления
        JPanel topPanel = createTopPanel();

        // Создаем таблицу исследователей
        createResearcherTable();

        // Создаем нижнюю панель с кнопками действий
        JPanel bottomPanel = createBottomPanel();

        // Сборка интерфейса
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(researcherTable), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Загружаем данные
        loadResearchers();
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Управление данными"));
        panel.setBackground(Color.WHITE);

        // ИСПРАВЛЕНО: черный текст на кнопках
        saveButton = createStyledButton("💾 Сохранить", new Color(220, 220, 220)); // Светло-серый
        loadButton = createStyledButton("📂 Загрузить", new Color(220, 220, 220));
        generateButton = createStyledButton("✨ Создать тестовые данные", new Color(220, 220, 220));
        clearButton = createStyledButton("🗑 Очистить данные", new Color(220, 220, 220));
        infoButton = createStyledButton("ℹ Информация", new Color(220, 220, 220));

        saveButton.addActionListener(e -> saveResearchers());
        loadButton.addActionListener(e -> loadResearchers());
        generateButton.addActionListener(e -> generateTestData());
        clearButton.addActionListener(e -> clearData());
        infoButton.addActionListener(e -> showFileInfo());

        panel.add(saveButton);
        panel.add(loadButton);
        panel.add(generateButton);
        panel.add(clearButton);
        panel.add(infoButton);

        return panel;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.BLACK); // ИСПРАВЛЕНО: черный текст!
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.setBorderPainted(true);

        // Эффект при наведении
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(200, 200, 200)); // Темнее при наведении
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color); // Возвращаем исходный цвет
            }
        });

        return button;
    }

    private void createResearcherTable() {
        String[] columns = {"ID", "ФИО", "Отдел", "Специализация", "Экспериментов", "Датасетов", "Измерений"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Long.class;
                if (columnIndex >= 4) return Integer.class;
                return String.class;
            }
        };

        researcherTable = new JTable(tableModel);
        researcherTable.setRowHeight(30);
        researcherTable.setFont(new Font("Arial", Font.PLAIN, 12));

        // ИСПРАВЛЕНО: черные буквы на светлом фоне
        researcherTable.setForeground(Color.BLACK);
        researcherTable.setBackground(Color.WHITE);
        researcherTable.setGridColor(new Color(220, 220, 220));

        researcherTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        researcherTable.getTableHeader().setBackground(new Color(240, 240, 240)); // Светло-серый заголовок
        researcherTable.getTableHeader().setForeground(Color.BLACK); // ИСПРАВЛЕНО: черный текст в заголовке!
        researcherTable.getTableHeader().setBorder(BorderFactory.createLineBorder(Color.GRAY));

        researcherTable.setSelectionBackground(new Color(200, 220, 255)); // Голубой при выделении
        researcherTable.setSelectionForeground(Color.BLACK); // Черный текст при выделении

        // Альтернативные цвета строк
        researcherTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                c.setForeground(Color.BLACK); // Черный текст всегда!

                if (!isSelected) {
                    if (row % 2 == 0) {
                        c.setBackground(new Color(248, 248, 248)); // Чуть серый фон для четных строк
                    } else {
                        c.setBackground(Color.WHITE); // Белый фон для нечетных строк
                    }
                } else {
                    c.setBackground(new Color(200, 220, 255)); // Голубой при выделении
                }

                return c;
            }
        });

        // Настройка сортировки
        sorter = new TableRowSorter<>(tableModel);
        researcherTable.setRowSorter(sorter);

        // Настройка ширины столбцов
        researcherTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        researcherTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        researcherTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        researcherTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        researcherTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        researcherTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        researcherTable.getColumnModel().getColumn(6).setPreferredWidth(100);

        // Добавляем всплывающее меню
        JPopupMenu popupMenu = createPopupMenu();
        researcherTable.setComponentPopupMenu(popupMenu);
    }

    private JPopupMenu createPopupMenu() {
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(Color.WHITE);

        JMenuItem addItem = new JMenuItem("➕ Добавить исследователя");
        JMenuItem editItem = new JMenuItem("✏️ Редактировать");
        JMenuItem deleteItem = new JMenuItem("❌ Удалить");
        JMenuItem viewDetailsItem = new JMenuItem("🔍 Просмотреть детали");

        // ИСПРАВЛЕНО: черный текст в меню
        addItem.setForeground(Color.BLACK);
        editItem.setForeground(Color.BLACK);
        deleteItem.setForeground(Color.BLACK);
        viewDetailsItem.setForeground(Color.BLACK);

        addItem.setBackground(Color.WHITE);
        editItem.setBackground(Color.WHITE);
        deleteItem.setBackground(Color.WHITE);
        viewDetailsItem.setBackground(Color.WHITE);

        addItem.addActionListener(e -> addResearcher());
        editItem.addActionListener(e -> editResearcher());
        deleteItem.addActionListener(e -> deleteResearcher());
        viewDetailsItem.addActionListener(e -> viewResearcherDetails());

        menu.add(addItem);
        menu.addSeparator();
        menu.add(editItem);
        menu.add(deleteItem);
        menu.addSeparator();
        menu.add(viewDetailsItem);

        return menu;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Действия"));
        panel.setBackground(Color.WHITE);

        // ИСПРАВЛЕНО: кнопки со светлым фоном и черным текстом
        JButton addBtn = createActionButton("➕ Добавить исследователя", new Color(220, 220, 220));
        JButton editBtn = createActionButton("✏️ Редактировать", new Color(220, 220, 220));
        JButton deleteBtn = createActionButton("❌ Удалить", new Color(220, 220, 220));
        JButton detailsBtn = createActionButton("🔍 Просмотреть детали", new Color(220, 220, 220));
        JButton refreshBtn = createActionButton("🔄 Обновить", new Color(220, 220, 220));

        addBtn.addActionListener(e -> addResearcher());
        editBtn.addActionListener(e -> editResearcher());
        deleteBtn.addActionListener(e -> deleteResearcher());
        detailsBtn.addActionListener(e -> viewResearcherDetails());
        refreshBtn.addActionListener(e -> updateTable());

        panel.add(addBtn);
        panel.add(editBtn);
        panel.add(deleteBtn);
        panel.add(detailsBtn);
        panel.add(refreshBtn);

        return panel;
    }

    private JButton createActionButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.BLACK); // ИСПРАВЛЕНО: черный текст!
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.setBorderPainted(true);

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(200, 200, 200)); // Темнее при наведении
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color); // Возвращаем исходный цвет
            }
        });

        return button;
    }

    private void updateTable() {
        tableModel.setRowCount(0);
        if (researchers == null || researchers.isEmpty()) {
            return;
        }

        for (Researcher researcher : researchers) {
            int datasetCount = researcher.getExperiments().stream()
                    .mapToInt(e -> e.getDatasets().size())
                    .sum();
            int measurementCount = researcher.getExperiments().stream()
                    .flatMap(e -> e.getDatasets().stream())
                    .mapToInt(d -> d.getMeasurements().size())
                    .sum();

            Object[] row = {
                    researcher.getResearcherId(),
                    researcher.getName(),
                    researcher.getDepartment(),
                    researcher.getSpecialization(),
                    researcher.getExperimentCount(),
                    datasetCount,
                    measurementCount
            };
            tableModel.addRow(row);
        }
    }

    private void addResearcher() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.setBackground(Color.WHITE);

        JTextField nameField = new JTextField(20);
        JTextField deptField = new JTextField(20);
        JComboBox<String> specCombo = new JComboBox<>(new String[]{
                "PHYSICS", "CHEMISTRY", "BIOLOGY",
                "MATHEMATICS", "ENGINEERING", "COMPUTER_SCIENCE",
                "MEDICINE", "PSYCHOLOGY", "ECONOMICS"
        });

        JLabel nameLabel = new JLabel("ФИО исследователя:*");
        JLabel deptLabel = new JLabel("Отдел/лаборатория:*");
        JLabel specLabel = new JLabel("Специализация:*");

        nameLabel.setForeground(Color.BLACK);
        deptLabel.setForeground(Color.BLACK);
        specLabel.setForeground(Color.BLACK);

        panel.add(nameLabel);
        panel.add(nameField);
        panel.add(deptLabel);
        panel.add(deptField);
        panel.add(specLabel);
        panel.add(specCombo);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Новый исследователь",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String department = deptField.getText().trim();

            if (name.isEmpty() || department.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Поля 'ФИО' и 'Отдел' обязательны для заполнения!",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            Long newId = researchers.isEmpty() ? 1L :
                    researchers.stream()
                            .mapToLong(Researcher::getResearcherId)
                            .max()
                            .orElse(0L) + 1;

            Researcher researcher = new Researcher(
                    newId,
                    name,
                    department,
                    (String) specCombo.getSelectedItem()
            );

            researchers.add(researcher);
            updateTable();

            JOptionPane.showMessageDialog(this,
                    "Исследователь успешно добавлен!\nID: " + newId,
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void editResearcher() {
        int selectedRow = researcherTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Выберите исследователя для редактирования",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = researcherTable.convertRowIndexToModel(selectedRow);
        Researcher researcher = researchers.get(modelRow);

        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.setBackground(Color.WHITE);

        JTextField nameField = new JTextField(researcher.getName(), 20);
        JTextField deptField = new JTextField(researcher.getDepartment(), 20);
        JComboBox<String> specCombo = new JComboBox<>(new String[]{
                "PHYSICS", "CHEMISTRY", "BIOLOGY",
                "MATHEMATICS", "ENGINEERING", "COMPUTER_SCIENCE"
        });
        specCombo.setSelectedItem(researcher.getSpecialization());

        JLabel nameLabel = new JLabel("ФИО исследователя:*");
        JLabel deptLabel = new JLabel("Отдел/лаборатория:*");
        JLabel specLabel = new JLabel("Специализация:*");

        nameLabel.setForeground(Color.BLACK);
        deptLabel.setForeground(Color.BLACK);
        specLabel.setForeground(Color.BLACK);

        panel.add(nameLabel);
        panel.add(nameField);
        panel.add(deptLabel);
        panel.add(deptField);
        panel.add(specLabel);
        panel.add(specCombo);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Редактирование исследователя",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String department = deptField.getText().trim();

            if (name.isEmpty() || department.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Поля 'ФИО' и 'Отдел' обязательны для заполнения!",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            researcher.setName(name);
            researcher.setDepartment(department);
            researcher.setSpecialization((String) specCombo.getSelectedItem());

            updateTable();

            JOptionPane.showMessageDialog(this,
                    "Данные исследователя обновлены!",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void deleteResearcher() {
        int selectedRow = researcherTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Выберите исследователя для удаления",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = researcherTable.convertRowIndexToModel(selectedRow);
        Researcher researcher = researchers.get(modelRow);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Удалить исследователя?\n\n" +
                        "ФИО: " + researcher.getName() + "\n" +
                        "Отдел: " + researcher.getDepartment() + "\n" +
                        "Экспериментов: " + researcher.getExperimentCount(),
                "Подтверждение удаления",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            researchers.remove(modelRow);
            updateTable();

            JOptionPane.showMessageDialog(this,
                    "Исследователь удален",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void viewResearcherDetails() {
        int selectedRow = researcherTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Выберите исследователя для просмотра деталей",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = researcherTable.convertRowIndexToModel(selectedRow);
        Researcher researcher = researchers.get(modelRow);

        StringBuilder details = new StringBuilder();
        details.append("=== ДЕТАЛЬНАЯ ИНФОРМАЦИЯ ОБ ИССЛЕДОВАТЕЛЕ ===\n\n");
        details.append("ID: ").append(researcher.getResearcherId()).append("\n");
        details.append("ФИО: ").append(researcher.getName()).append("\n");
        details.append("Отдел: ").append(researcher.getDepartment()).append("\n");
        details.append("Специализация: ").append(researcher.getSpecialization()).append("\n");
        details.append("\n=== ЭКСПЕРИМЕНТЫ ===\n\n");

        if (researcher.getExperiments().isEmpty()) {
            details.append("Нет экспериментов\n");
        } else {
            for (Experiment experiment : researcher.getExperiments()) {
                details.append("• ").append(experiment.getTitle()).append("\n");
                details.append("  Статус: ").append(experiment.getStatus()).append("\n");
                details.append("  Гипотеза: ").append(experiment.getHypothesis()).append("\n");
                details.append("  Датасетов: ").append(experiment.getDatasets().size()).append("\n");

                int totalMeasurements = experiment.getDatasets().stream()
                        .mapToInt(d -> d.getMeasurements().size())
                        .sum();
                details.append("  Измерений: ").append(totalMeasurements).append("\n");
                details.append("\n");
            }
        }

        JTextArea textArea = new JTextArea(25, 70);
        textArea.setText(details.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setForeground(Color.BLACK); // Черный текст!
        textArea.setBackground(Color.WHITE); // Белый фон
        textArea.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.getViewport().setBackground(Color.WHITE);

        JOptionPane.showMessageDialog(this,
                scrollPane,
                "Детали исследователя: " + researcher.getName(),
                JOptionPane.INFORMATION_MESSAGE);
    }

    public void saveResearchers() {
        if (researchers == null || researchers.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Нет данных для сохранения",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            storageService.saveResearchers(researchers);

            // Визуальная обратная связь
            saveButton.setText("✓ Сохранено!");
            saveButton.setBackground(new Color(180, 220, 180)); // Зеленоватый

            Timer timer = new Timer(2000, e -> {
                saveButton.setText("💾 Сохранить");
                saveButton.setBackground(new Color(220, 220, 220));
            });
            timer.setRepeats(false);
            timer.start();

            JOptionPane.showMessageDialog(this,
                    "Данные успешно сохранены!\n\n" +
                            "Сохранено исследователей: " + researchers.size() + "\n" +
                            "Экспериментов: " + researchers.stream()
                            .mapToInt(Researcher::getExperimentCount).sum(),
                    "Сохранение завершено",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при сохранении: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void loadResearchers() {
        try {
            researchers = storageService.loadResearchers();
            updateTable();

            if (researchers.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "База данных пуста.\nИспользуйте кнопку 'Создать тестовые данные'",
                        "Информация",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                // Визуальная обратная связь
                loadButton.setText("✓ Загружено!");
                loadButton.setBackground(new Color(180, 220, 180)); // Зеленоватый

                Timer timer = new Timer(2000, e -> {
                    loadButton.setText("📂 Загрузить");
                    loadButton.setBackground(new Color(220, 220, 220));
                });
                timer.setRepeats(false);
                timer.start();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при загрузке: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generateTestData() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Создать тестовые данные?\n\n" +
                        "Текущие данные будут заменены.\n" +
                        "Будет создано 5 исследователей с полными данными.",
                "Создание тестовых данных",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            researchers = DataGenerator.generateSampleData(5);
            updateTable();

            // Визуальная обратная связь
            generateButton.setText("✓ Данные созданы!");
            generateButton.setBackground(new Color(180, 220, 180)); // Зеленоватый

            Timer timer = new Timer(2000, e -> {
                generateButton.setText("✨ Создать тестовые данные");
                generateButton.setBackground(new Color(220, 220, 220));
            });
            timer.setRepeats(false);
            timer.start();

            JOptionPane.showMessageDialog(this,
                    "Тестовые данные успешно созданы!\n\n" +
                            "Исследователей: " + researchers.size() + "\n" +
                            "Экспериментов: " + researchers.stream()
                            .mapToInt(Researcher::getExperimentCount).sum() + "\n" +
                            "Для сохранения нажмите кнопку 'Сохранить'",
                    "Генерация завершена",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void clearData() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Очистить все данные?\n\n" +
                        "Это действие нельзя отменить.\n" +
                        "Все исследователи, эксперименты и измерения будут удалены.",
                "Очистка данных",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            researchers.clear();
            updateTable();
            storageService.clearData();

            JOptionPane.showMessageDialog(this,
                    "Все данные очищены",
                    "Очистка завершена",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showFileInfo() {
        String info = storageService.getFileInfo();

        JTextArea textArea = new JTextArea(15, 60);
        textArea.setText(info);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setForeground(Color.BLACK); // Черный текст!
        textArea.setBackground(Color.WHITE); // Белый фон
        textArea.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.getViewport().setBackground(Color.WHITE);

        JOptionPane.showMessageDialog(this,
                scrollPane,
                "Информация о файлах данных",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public List<Researcher> getResearchers() {
        return researchers;
    }

    public Researcher getSelectedResearcher() {
        int row = researcherTable.getSelectedRow();
        if (row == -1 || researchers == null || row >= researchers.size()) {
            return null;
        }
        int modelRow = researcherTable.convertRowIndexToModel(row);
        return researchers.get(modelRow);
    }

    public void setResearchers(List<Researcher> researchers) {
        this.researchers = researchers;
        updateTable();
    }
}