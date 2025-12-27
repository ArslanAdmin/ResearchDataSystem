package com.research.main;

import com.research.ui.MainFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("""
            ==========================================
            Система управления научными исследованиями
            Версия 1.0
            ==========================================
            """);

        try {
            // Используем системный стиль
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Используется стандартный стиль Java");
        }

        SwingUtilities.invokeLater(() -> {
            try {
                MainFrame frame = new MainFrame();
                frame.setVisible(true);

                System.out.println("""
                    ✓ Программа запущена
                    ✓ Загружены данные
                    ✓ Графический интерфейс создан
                    
                    Возможности:
                    1. Управление исследователями и экспериментами
                    2. Анализ данных (16 аналитических задач)
                    3. Сохранение/загрузка данных
                    """);

            } catch (Exception e) {
                System.err.println("✗ Ошибка при запуске:");
                e.printStackTrace();

                JOptionPane.showMessageDialog(null,
                        "Ошибка при запуске программы:\n" + e.getMessage(),
                        "Ошибка запуска",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}