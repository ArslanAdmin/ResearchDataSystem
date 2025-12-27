package com.research.main;

import com.research.models.ResearchProject;
import com.research.services.DataStorageService;
import com.research.ui.MainFrame;
import javax.swing.*;
import java.util.ArrayList;

public class EmergencyFix {
    public static void main(String[] args) {
        // Принудительно создаем пустой список проектов
        DataStorageService storage = new DataStorageService();
        storage.saveProjects(new ArrayList<>());

        System.out.println("✓ Создан пустой файл данных");

        // Запускаем программу
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}