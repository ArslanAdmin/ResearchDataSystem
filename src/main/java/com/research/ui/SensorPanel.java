package com.research.ui;

import com.research.models.Sensor;
import com.research.models.Measurement;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class SensorPanel extends JPanel {
    private JTable sensorTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private List<Sensor> sensors;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton calibrateButton;

    public SensorPanel() {
        setLayout(new BorderLayout(5, 5));
        setBackground(Color.WHITE);

        // Загружаем тестовые данные сенсоров
        loadSensors();

        // Создаем верхнюю панель с кнопками
        JPanel topPanel = createTopPanel();

        // Создаем таблицу сенсоров
        createSensorTable();

        // Создаем нижнюю панель с кнопками действий
        JPanel bottomPanel = createBottomPanel();

        // Сборка интерфейса
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(sensorTable), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadSensors() {
        sensors = new ArrayList<>();

        // Тестовые данные сенсоров
        sensors.add(new Sensor(1L, "Температурный сенсор T-100", "TEMPERATURE", 0.95));
        sensors.add(new Sensor(2L, "Датчик давления P-200", "PRESSURE", 0.92));
        sensors.add(new Sensor(3L, "Гигрометр H-300", "HUMIDITY", 0.88));
        sensors.add(new Sensor(4L, "Оптический сенсор O-400", "OPTICAL", 0.97));
        sensors.add(new Sensor(5L, "Химический анализатор C-500", "CHEMICAL", 0.90));
        sensors.add(new Sensor(6L, "Биосенсор B-600", "BIOLOGICAL", 0.85));

        // Устанавливаем даты калибровки
        sensors.get(0).setCalibrationDate(LocalDate.now().minusMonths(14)); // Требует калибровки
        sensors.get(1).setCalibrationDate(LocalDate.now().minusMonths(8));
        sensors.get(2).setCalibrationDate(LocalDate.now().minusMonths(15)); // Требует калибровки
        sensors.get(3).setCalibrationDate(LocalDate.now().minusMonths(6));
        sensors.get(4).setCalibrationDate(LocalDate.now().minusMonths(10));
        sensors.get(5).setCalibrationDate(LocalDate.now().minusMonths(18)); // Требует калибровки
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Управление сенсорами"));
        panel.setBackground(Color.WHITE);

        JLabel infoLabel = new JLabel("Всего сенсоров: " + sensors.size() +
                " | Требуют калибровки: " + getSensorsNeedCalibrationCount());
        infoLabel.setForeground(Color.BLACK);
        infoLabel.setFont(new Font("Arial", Font.BOLD, 12));

        panel.add(infoLabel);

        return panel;
    }

    private void createSensorTable() {
        String[] columns = {"ID", "Название", "Тип", "Точность", "Дата калибровки", "Статус калибровки", "Измерений", "Аномалий"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return String.class; // Все колонки как String для избежания ошибок форматирования
            }
        };

        sensorTable = new JTable(tableModel);
        sensorTable.setRowHeight(30);
        sensorTable.setFont(new Font("Arial", Font.PLAIN, 12));

        // Черные буквы на светлом фоне
        sensorTable.setForeground(Color.BLACK);
        sensorTable.setBackground(Color.WHITE);
        sensorTable.setGridColor(new Color(220, 220, 220));

        sensorTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        sensorTable.getTableHeader().setBackground(new Color(240, 240, 240));
        sensorTable.getTableHeader().setForeground(Color.BLACK);
        sensorTable.getTableHeader().setBorder(BorderFactory.createLineBorder(Color.GRAY));

        sensorTable.setSelectionBackground(new Color(200, 220, 255));
        sensorTable.setSelectionForeground(Color.BLACK);

        // Настраиваем специальный рендерер для избежания ошибок форматирования
        sensorTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                c.setForeground(Color.BLACK);

                // Подсвечиваем строки, требующие калибровки (колонка 5 - статус)
                if (column == 5 && value != null && value.toString().contains("ТРЕБУЕТ")) {
                    c.setBackground(new Color(255, 220, 220)); // Светло-красный
                } else if (!isSelected) {
                    if (row % 2 == 0) {
                        c.setBackground(new Color(248, 248, 248));
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                } else {
                    c.setBackground(new Color(200, 220, 255));
                }

                return c;
            }
        });

        // Настройка ширины столбцов
        sensorTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        sensorTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        sensorTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        sensorTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        sensorTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        sensorTable.getColumnModel().getColumn(5).setPreferredWidth(150);
        sensorTable.getColumnModel().getColumn(6).setPreferredWidth(80);
        sensorTable.getColumnModel().getColumn(7).setPreferredWidth(80);

        // Обновляем таблицу
        updateTable();
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Действия"));
        panel.setBackground(Color.WHITE);

        addButton = createActionButton("➕ Добавить сенсор", new Color(220, 220, 220));
        editButton = createActionButton("✏️ Редактировать", new Color(220, 220, 220));
        deleteButton = createActionButton("❌ Удалить", new Color(220, 220, 220));
        calibrateButton = createActionButton("🔧 Откалибровать", new Color(220, 220, 220));

        addButton.addActionListener(e -> addSensor());
        editButton.addActionListener(e -> editSensor());
        deleteButton.addActionListener(e -> deleteSensor());
        calibrateButton.addActionListener(e -> calibrateSensor());

        panel.add(addButton);
        panel.add(editButton);
        panel.add(deleteButton);
        panel.add(calibrateButton);

        return panel;
    }

    private JButton createActionButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.setBorderPainted(true);

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(200, 200, 200));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });

        return button;
    }

    public void updateTable() {
        tableModel.setRowCount(0);

        for (Sensor sensor : sensors) {
            // Форматируем дату калибровки
            String calibrationDate = "Не калиброван";
            if (sensor.getCalibrationDate() != null) {
                try {
                    calibrationDate = sensor.getCalibrationDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
                } catch (Exception e) {
                    calibrationDate = sensor.getCalibrationDate().toString();
                }
            }

            // Определяем статус калибровки
            String calibrationStatus = getCalibrationStatus(sensor);

            Object[] row = {
                    String.valueOf(sensor.getSensorId()), // ID как String
                    sensor.getName(),
                    sensor.getType(),
                    String.format("%.3f", sensor.getPrecision()), // Точность форматируем как String
                    calibrationDate,
                    calibrationStatus,
                    String.valueOf(sensor.getMeasurements().size()), // Количество как String
                    String.valueOf(sensor.getAnomalyCount()) // Аномалии как String
            };
            tableModel.addRow(row);
        }
    }

    private String getCalibrationStatus(Sensor sensor) {
        if (sensor.getCalibrationDate() == null) {
            return "НЕ КАЛИБРОВАН";
        }

        try {
            LocalDate now = LocalDate.now();
            LocalDate calibrationDate = sensor.getCalibrationDate();

            long daysSinceCalibration = java.time.temporal.ChronoUnit.DAYS.between(calibrationDate, now);

            if (daysSinceCalibration > 365) {
                return "ТРЕБУЕТ КАЛИБРОВКИ (" + daysSinceCalibration + " дней)";
            } else if (daysSinceCalibration > 300) {
                return "СКОРО ПОТРЕБУЕТ (" + daysSinceCalibration + " дней)";
            } else {
                return "НОРМА (" + daysSinceCalibration + " дней)";
            }
        } catch (Exception e) {
            return "ОШИБКА РАСЧЕТА";
        }
    }

    private int getSensorsNeedCalibrationCount() {
        int count = 0;
        for (Sensor sensor : sensors) {
            if (sensor.needsCalibration()) {
                count++;
            }
        }
        return count;
    }

    private void addSensor() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
        panel.setBackground(Color.WHITE);

        JTextField nameField = new JTextField(20);
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{
                "TEMPERATURE", "PRESSURE", "HUMIDITY", "OPTICAL",
                "CHEMICAL", "BIOLOGICAL", "ELECTRICAL", "MECHANICAL"
        });
        JTextField precisionField = new JTextField("0.95");
        JTextField calibrationDateField = new JTextField(LocalDate.now().toString());

        JLabel nameLabel = new JLabel("Название сенсора:*");
        JLabel typeLabel = new JLabel("Тип:*");
        JLabel precisionLabel = new JLabel("Точность (0.0-1.0):*");
        JLabel calibrationLabel = new JLabel("Дата калибровки (ГГГГ-ММ-ДД):");

        nameLabel.setForeground(Color.BLACK);
        typeLabel.setForeground(Color.BLACK);
        precisionLabel.setForeground(Color.BLACK);
        calibrationLabel.setForeground(Color.BLACK);

        panel.add(nameLabel);
        panel.add(nameField);
        panel.add(typeLabel);
        panel.add(typeCombo);
        panel.add(precisionLabel);
        panel.add(precisionField);
        panel.add(calibrationLabel);
        panel.add(calibrationDateField);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Новый сенсор",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String precisionText = precisionField.getText().trim();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Название сенсора обязательно!",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                double precision = Double.parseDouble(precisionText);
                if (precision < 0.0 || precision > 1.0) {
                    throw new NumberFormatException();
                }

                Long newId = sensors.isEmpty() ? 1L :
                        sensors.stream()
                                .mapToLong(Sensor::getSensorId)
                                .max()
                                .orElse(0L) + 1;

                Sensor sensor = new Sensor(
                        newId,
                        name,
                        (String) typeCombo.getSelectedItem(),
                        precision
                );

                try {
                    LocalDate calibrationDate = LocalDate.parse(calibrationDateField.getText().trim());
                    sensor.setCalibrationDate(calibrationDate);
                } catch (DateTimeParseException e) {
                    sensor.setCalibrationDate(LocalDate.now());
                }

                sensors.add(sensor);
                updateTable();

                JOptionPane.showMessageDialog(this,
                        "Сенсор успешно добавлен!\nID: " + newId,
                        "Успех",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Точность должна быть числом от 0.0 до 1.0!",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editSensor() {
        int selectedRow = sensorTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Выберите сенсор для редактирования",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = sensorTable.convertRowIndexToModel(selectedRow);
        Sensor sensor = sensors.get(modelRow);

        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
        panel.setBackground(Color.WHITE);

        JTextField nameField = new JTextField(sensor.getName(), 20);
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{
                "TEMPERATURE", "PRESSURE", "HUMIDITY", "OPTICAL",
                "CHEMICAL", "BIOLOGICAL", "ELECTRICAL", "MECHANICAL"
        });
        typeCombo.setSelectedItem(sensor.getType());
        JTextField precisionField = new JTextField(String.valueOf(sensor.getPrecision()));
        JTextField calibrationDateField = new JTextField(
                sensor.getCalibrationDate() != null ?
                        sensor.getCalibrationDate().toString() : LocalDate.now().toString()
        );

        JLabel nameLabel = new JLabel("Название сенсора:*");
        JLabel typeLabel = new JLabel("Тип:*");
        JLabel precisionLabel = new JLabel("Точность (0.0-1.0):*");
        JLabel calibrationLabel = new JLabel("Дата калибровки (ГГГГ-ММ-ДД):");

        nameLabel.setForeground(Color.BLACK);
        typeLabel.setForeground(Color.BLACK);
        precisionLabel.setForeground(Color.BLACK);
        calibrationLabel.setForeground(Color.BLACK);

        panel.add(nameLabel);
        panel.add(nameField);
        panel.add(typeLabel);
        panel.add(typeCombo);
        panel.add(precisionLabel);
        panel.add(precisionField);
        panel.add(calibrationLabel);
        panel.add(calibrationDateField);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Редактирование сенсора",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String precisionText = precisionField.getText().trim();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Название сенсора обязательно!",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                double precision = Double.parseDouble(precisionText);
                if (precision < 0.0 || precision > 1.0) {
                    throw new NumberFormatException();
                }

                sensor.setName(name);
                sensor.setType((String) typeCombo.getSelectedItem());
                sensor.setPrecision(precision);

                try {
                    LocalDate calibrationDate = LocalDate.parse(calibrationDateField.getText().trim());
                    sensor.setCalibrationDate(calibrationDate);
                } catch (DateTimeParseException e) {
                    // Оставляем старую дату
                }

                updateTable();

                JOptionPane.showMessageDialog(this,
                        "Данные сенсора обновлены!",
                        "Успех",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Точность должна быть числом от 0.0 до 1.0!",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSensor() {
        int selectedRow = sensorTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Выберите сенсор для удаления",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = sensorTable.convertRowIndexToModel(selectedRow);
        Sensor sensor = sensors.get(modelRow);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Удалить сенсор?\n\n" +
                        "Название: " + sensor.getName() + "\n" +
                        "Тип: " + sensor.getType() + "\n" +
                        "Измерений: " + sensor.getMeasurements().size(),
                "Подтверждение удаления",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            sensors.remove(modelRow);
            updateTable();

            JOptionPane.showMessageDialog(this,
                    "Сенсор удален",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void calibrateSensor() {
        int selectedRow = sensorTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Выберите сенсор для калибровки",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = sensorTable.convertRowIndexToModel(selectedRow);
        Sensor sensor = sensors.get(modelRow);

        // Показываем диалог калибровки
        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.setBackground(Color.WHITE);

        JLabel sensorLabel = new JLabel("Сенсор: " + sensor.getName());
        JLabel typeLabel = new JLabel("Тип: " + sensor.getType());
        JTextField newPrecisionField = new JTextField(String.format("%.3f", sensor.getPrecision()));

        sensorLabel.setForeground(Color.BLACK);
        typeLabel.setForeground(Color.BLACK);
        JLabel precisionLabel = new JLabel("Новая точность:");
        precisionLabel.setForeground(Color.BLACK);

        panel.add(sensorLabel);
        panel.add(new JLabel()); // Пустая ячейка
        panel.add(typeLabel);
        panel.add(new JLabel()); // Пустая ячейка
        panel.add(precisionLabel);
        panel.add(newPrecisionField);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Калибровка сенсора",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                double newPrecision = Double.parseDouble(newPrecisionField.getText().trim());
                if (newPrecision < 0.0 || newPrecision > 1.0) {
                    throw new NumberFormatException();
                }

                sensor.setPrecision(newPrecision);
                sensor.setCalibrationDate(LocalDate.now());

                updateTable();

                JOptionPane.showMessageDialog(this,
                        "Сенсор успешно откалиброван!\n" +
                                "Новая точность: " + String.format("%.3f", newPrecision) + "\n" +
                                "Дата калибровки: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")),
                        "Калибровка завершена",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Точность должна быть числом от 0.0 до 1.0!",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public List<Sensor> getSensors() {
        return sensors;
    }

    public Sensor getSelectedSensor() {
        int row = sensorTable.getSelectedRow();
        if (row == -1 || sensors == null || row >= sensors.size()) {
            return null;
        }
        int modelRow = sensorTable.convertRowIndexToModel(row);
        return sensors.get(modelRow);
    }

    public int getSensorsCount() {
        return sensors.size();
    }

    public int getSensorsNeedCalibration() {
        return getSensorsNeedCalibrationCount();
    }

    // Публичный метод для обновления таблицы (для MainFrame)
    public void updateTablePublic() {
        updateTable();
    }
}