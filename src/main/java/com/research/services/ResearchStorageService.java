package com.research.services;

import com.research.models.*;
import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ResearchStorageService {

    private static final String FILE_NAME = "research_system.dat";
    private static final String BACKUP_FILE_NAME = "research_system_backup.dat";

    public void saveResearchers(List<Researcher> researchers) {
        saveToFile(researchers, FILE_NAME);
    }

    public void saveBackup(List<Researcher> researchers) {
        saveToFile(researchers, BACKUP_FILE_NAME);
    }

    private void saveToFile(List<Researcher> researchers, String fileName) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(fileName))) {
            oos.writeObject(researchers);
            System.out.println("✓ Данные сохранены в " + fileName);
            System.out.println("✓ Сохранено исследователей: " + (researchers != null ? researchers.size() : 0));

            // Создаем резервную копию для важных операций
            if (FILE_NAME.equals(fileName)) {
                saveToFile(researchers, BACKUP_FILE_NAME);
            }

        } catch (IOException e) {
            System.err.println("✗ Ошибка сохранения в " + fileName + ": " + e.getMessage());
            throw new RuntimeException("Не удалось сохранить данные", e);
        }
    }

    @SuppressWarnings("unchecked")
    public List<Researcher> loadResearchers() {
        return loadFromFile(FILE_NAME);
    }

    @SuppressWarnings("unchecked")
    public List<Researcher> loadBackup() {
        return loadFromFile(BACKUP_FILE_NAME);
    }

    private List<Researcher> loadFromFile(String fileName) {
        File file = new File(fileName);

        if (!file.exists()) {
            System.out.println("⚠ Файл " + fileName + " не найден");

            if (FILE_NAME.equals(fileName)) {
                System.out.println("📊 Создание тестовых данных...");
                List<Researcher> sampleData = createSampleData();
                saveToFile(sampleData, fileName);
                return sampleData;
            }

            return new ArrayList<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(fileName))) {
            @SuppressWarnings("unchecked")
            List<Researcher> researchers = (List<Researcher>) ois.readObject();
            System.out.println("✓ Данные загружены из " + fileName);
            System.out.println("✓ Загружено исследователей: " + researchers.size());

            // Восстанавливаем связи между объектами
            restoreRelationships(researchers);

            return researchers;

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("✗ Ошибка загрузки из " + fileName + ": " + e.getMessage());

            if (FILE_NAME.equals(fileName) && new File(BACKUP_FILE_NAME).exists()) {
                System.out.println("🔄 Попытка загрузки из резервной копии...");
                return loadFromFile(BACKUP_FILE_NAME);
            }

            System.out.println("📊 Создание новых тестовых данных...");
            List<Researcher> sampleData = createSampleData();
            saveToFile(sampleData, fileName);
            return sampleData;
        }
    }

    private void restoreRelationships(List<Researcher> researchers) {
        if (researchers == null) return;

        for (Researcher researcher : researchers) {
            for (Experiment experiment : researcher.getExperiments()) {
                experiment.setResearcherId(researcher.getResearcherId());

                for (Dataset dataset : experiment.getDatasets()) {
                    dataset.setExperimentId(experiment.getExperimentId());

                    for (Measurement measurement : dataset.getMeasurements()) {
                        measurement.setDatasetId(dataset.getDatasetId());
                    }

                    for (Analysis analysis : dataset.getAnalyses()) {
                        analysis.setDatasetId(dataset.getDatasetId());
                    }
                }
            }
        }
    }

    public boolean hasSavedData() {
        return new File(FILE_NAME).exists() || new File(BACKUP_FILE_NAME).exists();
    }

    public void clearData() {
        deleteFile(FILE_NAME);
        deleteFile(BACKUP_FILE_NAME);
        System.out.println("🗑 Все данные очищены");
    }

    private void deleteFile(String fileName) {
        File file = new File(fileName);
        if (file.exists()) {
            if (file.delete()) {
                System.out.println("✓ Файл удален: " + fileName);
            } else {
                System.err.println("✗ Не удалось удалить файл: " + fileName);
            }
        }
    }

    public String getFileInfo() {
        File file = new File(FILE_NAME);
        File backup = new File(BACKUP_FILE_NAME);

        StringBuilder info = new StringBuilder();
        info.append("Информация о файлах данных:\n");
        info.append("──────────────────────────\n");

        if (file.exists()) {
            info.append(String.format("Основной файл: %s\n", FILE_NAME));
            info.append(String.format("  Размер: %.2f KB\n", file.length() / 1024.0));
            info.append(String.format("  Изменен: %s\n",
                    new java.util.Date(file.lastModified())));
        } else {
            info.append("Основной файл: не найден\n");
        }

        if (backup.exists()) {
            info.append(String.format("\nРезервная копия: %s\n", BACKUP_FILE_NAME));
            info.append(String.format("  Размер: %.2f KB\n", backup.length() / 1024.0));
            info.append(String.format("  Изменен: %s\n",
                    new java.util.Date(backup.lastModified())));
        } else {
            info.append("\nРезервная копия: не найдена\n");
        }

        return info.toString();
    }

    private List<Researcher> createSampleData() {
        List<Researcher> researchers = new ArrayList<>();

        // Исследователь 1 - Физик
        Researcher researcher1 = new Researcher(1L, "Иванов Иван Иванович",
                "Лаборатория физики плазмы", "PHYSICS");

        Experiment exp1 = new Experiment(101L, 1L,
                "Изучение температурных эффектов на сверхпроводимость",
                "Температура критически влияет на сверхпроводящие свойства материалов");
        exp1.setStatus("COMPLETED");
        exp1.setStartDate(LocalDateTime.now().minusMonths(3));
        exp1.setEndDate(LocalDateTime.now().minusMonths(1));

        Dataset dataset1 = new Dataset(1001L, 101L,
                "Температурные измерения серия 1", "TIME_SERIES");

        // Добавляем 15 температурных измерений
        for (int i = 0; i < 15; i++) {
            Measurement m = new Measurement(10000L + i, 1001L, 1L,
                    4.2 + i * 0.5, "K");
            m.setTimestamp(LocalDateTime.now().minusDays(90 - i));

            // Случайные аномалии (20% шанс)
            if (Math.random() < 0.2) {
                m.setValue(m.getValue() * (1 + (Math.random() - 0.5) * 0.3));
                m.setAnomaly(true);
            }
            dataset1.addMeasurement(m);
        }

        Analysis analysis1 = new Analysis(5001L, 1001L,
                "POLYNOMIAL_REGRESSION",
                "Обнаружена квадратичная зависимость");
        analysis1.setConfidence(0.94);
        analysis1.setAnalysisDate(LocalDateTime.now().minusMonths(1));
        dataset1.addAnalysis(analysis1);

        exp1.addDataset(dataset1);
        researcher1.addExperiment(exp1);

        // Эксперимент 2
        Experiment exp2 = new Experiment(102L, 1L,
                "Анализ магнитного поля",
                "Напряженность магнитного поля коррелирует с температурой");
        exp2.setStatus("IN_PROGRESS");
        exp2.setStartDate(LocalDateTime.now().minusMonths(1));

        Dataset dataset2 = new Dataset(1002L, 102L,
                "Измерения магнитного поля", "TIME_SERIES");

        for (int i = 0; i < 8; i++) {
            Measurement m = new Measurement(20000L + i, 1002L, 2L,
                    0.5 + i * 0.2, "T");
            m.setTimestamp(LocalDateTime.now().minusDays(30 - i * 2));
            dataset2.addMeasurement(m);
        }

        Analysis analysis2 = new Analysis(5002L, 1002L,
                "STATISTICAL_TEST",
                "Распределение соответствует нормальному");
        analysis2.setConfidence(0.87);
        dataset2.addAnalysis(analysis2);

        exp2.addDataset(dataset2);
        researcher1.addExperiment(exp2);

        // Исследователь 2 - Химик
        Researcher researcher2 = new Researcher(2L, "Петрова Анна Сергеевна",
                "Лаборатория аналитической химии", "CHEMISTRY");

        Experiment exp3 = new Experiment(201L, 2L,
                "Каталитическая активность металлов",
                "Концентрация катализатора влияет на скорость реакции");
        exp3.setStatus("COMPLETED");
        exp3.setStartDate(LocalDateTime.now().minusMonths(4));
        exp3.setEndDate(LocalDateTime.now().minusMonths(2));

        Dataset dataset3 = new Dataset(2001L, 201L,
                "Концентрации реагентов", "NUMERICAL");

        for (int i = 0; i < 12; i++) {
            Measurement m = new Measurement(30000L + i, 2001L, 3L,
                    0.1 + i * 0.05, "mol/L");
            m.setTimestamp(LocalDateTime.now().minusDays(120 - i * 3));

            // Больше аномалий для химических данных
            if (Math.random() < 0.3) {
                m.setValue(m.getValue() * (0.7 + Math.random() * 0.6));
                m.setAnomaly(true);
            }
            dataset3.addMeasurement(m);
        }

        Analysis analysis3 = new Analysis(5003L, 2001L,
                "CLUSTER_ANALYSIS",
                "Выявлено 2 основных кластера данных");
        analysis3.setConfidence(0.82);
        analysis3.setAnalysisDate(LocalDateTime.now().minusMonths(2));
        dataset3.addAnalysis(analysis3);

        exp3.addDataset(dataset3);
        researcher2.addExperiment(exp3);

        // Исследователь 3 - Биолог
        Researcher researcher3 = new Researcher(3L, "Сидоров Михаил Петрович",
                "Лаборатория молекулярной биологии", "BIOLOGY");

        Experiment exp4 = new Experiment(301L, 3L,
                "Рост бактериальных культур",
                "Температура инкубации влияет на скорость роста");
        exp4.setStatus("IN_PROGRESS");
        exp4.setStartDate(LocalDateTime.now().minusWeeks(2));

        Dataset dataset4 = new Dataset(3001L, 301L,
                "Измерения оптической плотности", "TIME_SERIES");

        for (int i = 0; i < 10; i++) {
            Measurement m = new Measurement(40000L + i, 3001L, 4L,
                    0.1 + i * 0.15, "OD");
            m.setTimestamp(LocalDateTime.now().minusDays(14 - i));
            dataset4.addMeasurement(m);
        }

        Analysis analysis4 = new Analysis(5004L, 3001L,
                "LINEAR_REGRESSION",
                "Наблюдается экспоненциальный рост");
        analysis4.setConfidence(0.91);
        dataset4.addAnalysis(analysis4);

        exp4.addDataset(dataset4);
        researcher3.addExperiment(exp4);

        // Исследователь 4 - Математик
        Researcher researcher4 = new Researcher(4L, "Козлова Елена Викторовна",
                "Отдел прикладной математики", "MATHEMATICS");

        Experiment exp5 = new Experiment(401L, 4L,
                "Статистический анализ климатических данных",
                "Температурные аномалии коррелируют с солнечной активностью");
        exp5.setStatus("PLANNED");
        exp5.setStartDate(LocalDateTime.now().plusDays(7));

        Dataset dataset5 = new Dataset(4001L, 401L,
                "Климатические данные 2023", "TIME_SERIES");

        for (int i = 0; i < 6; i++) {
            Measurement m = new Measurement(50000L + i, 4001L, 1L,
                    15.0 + Math.sin(i) * 10, "°C");
            m.setTimestamp(LocalDateTime.now().minusMonths(6 - i));
            dataset5.addMeasurement(m);
        }

        Analysis analysis5 = new Analysis(5005L, 4001L,
                "TIME_SERIES_ANALYSIS",
                "Обнаружена сезонная компонента");
        analysis5.setConfidence(0.88);
        analysis5.setAnalysisDate(LocalDateTime.now());
        dataset5.addAnalysis(analysis5);

        exp5.addDataset(dataset5);
        researcher4.addExperiment(exp5);

        researchers.add(researcher1);
        researchers.add(researcher2);
        researchers.add(researcher3);
        researchers.add(researcher4);

        System.out.println("✓ Создано тестовых данных:");
        System.out.println("  • Исследователей: " + researchers.size());
        System.out.println("  • Экспериментов: " + researchers.stream()
                .mapToInt(r -> r.getExperiments().size()).sum());
        System.out.println("  • Датасетов: " + researchers.stream()
                .flatMap(r -> r.getExperiments().stream())
                .mapToInt(e -> e.getDatasets().size()).sum());
        System.out.println("  • Измерений: " + researchers.stream()
                .flatMap(r -> r.getExperiments().stream())
                .flatMap(e -> e.getDatasets().stream())
                .mapToInt(d -> d.getMeasurements().size()).sum());

        return researchers;
    }

    public void exportToTextFile(String filePath) {
        List<Researcher> researchers = loadResearchers();
        if (researchers.isEmpty()) {
            System.out.println("Нет данных для экспорта");
            return;
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("=== ЭКСПОРТ ДАННЫХ ИССЛЕДОВАТЕЛЬСКОЙ СИСТЕМЫ ===");
            writer.println("Дата экспорта: " + LocalDateTime.now());
            writer.println();

            for (Researcher researcher : researchers) {
                writer.println("ИССЛЕДОВАТЕЛЬ #" + researcher.getResearcherId());
                writer.println("ФИО: " + researcher.getName());
                writer.println("Отдел: " + researcher.getDepartment());
                writer.println("Специализация: " + researcher.getSpecialization());
                writer.println("Экспериментов: " + researcher.getExperiments().size());
                writer.println();

                for (Experiment experiment : researcher.getExperiments()) {
                    writer.println("  ЭКСПЕРИМЕНТ #" + experiment.getExperimentId());
                    writer.println("  Название: " + experiment.getTitle());
                    writer.println("  Статус: " + experiment.getStatus());
                    writer.println("  Гипотеза: " + experiment.getHypothesis());
                    writer.println("  Дата начала: " + experiment.getStartDate());
                    if (experiment.getEndDate() != null) {
                        writer.println("  Дата окончания: " + experiment.getEndDate());
                    }
                    writer.println();

                    for (Dataset dataset : experiment.getDatasets()) {
                        writer.println("    ДАТАСЕТ #" + dataset.getDatasetId());
                        writer.println("    Название: " + dataset.getName());
                        writer.println("    Тип данных: " + dataset.getDataType());
                        writer.println("    Измерений: " + dataset.getMeasurements().size());
                        writer.println("    Аномалий: " + dataset.getAnomalyCount());
                        writer.println();
                    }
                }
                writer.println("=".repeat(60));
            }

            System.out.println("✓ Данные экспортированы в: " + filePath);

        } catch (IOException e) {
            System.err.println("✗ Ошибка при экспорте: " + e.getMessage());
        }
    }
}