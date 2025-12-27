package com.research.services;

import com.research.models.ResearchProject;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DataStorageService {

    private static final String FILE_NAME = "research_data.dat";

    public void saveProjects(List<ResearchProject> projects) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(FILE_NAME))) {
            oos.writeObject(projects);
            System.out.println("Данные сохранены в " + FILE_NAME);
        } catch (IOException e) {
            System.err.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public List<ResearchProject> loadProjects() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            System.out.println("Файл не найден, создан новый список");
            return new ArrayList<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(FILE_NAME))) {
            return (List<ResearchProject>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Ошибка загрузки: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}