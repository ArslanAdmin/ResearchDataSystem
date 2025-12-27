package com.research.services;

import com.research.models.*;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DataGenerator {

    private static final Random random = new Random();
    private static final String[] RESEARCHER_NAMES = {
            "Иванов Иван Иванович",
            "Петрова Анна Сергеевна",
            "Сидоров Михаил Петрович",
            "Козлова Елена Викторовна",
            "Смирнов Алексей Дмитриевич",
            "Федорова Ольга Николаевна",
            "Морозов Денис Викторович",
            "Никитина Татьяна Игоревна"
    };

    private static final String[] DEPARTMENTS = {
            "Лаборатория физики плазмы",
            "Лаборатория аналитической химии",
            "Лаборатория молекулярной биологии",
            "Отдел прикладной математики",
            "Лаборатория ядерных исследований",
            "Отдел биоинформатики",
            "Лаборатория нанотехнологий",
            "Отдел вычислительных систем"
    };

    private static final String[] SPECIALIZATIONS = {
            "PHYSICS", "CHEMISTRY", "BIOLOGY",
            "MATHEMATICS", "ENGINEERING", "COMPUTER_SCIENCE"
    };

    private static final String[] EXPERIMENT_TITLES = {
            "Изучение температурных эффектов на сверхпроводимость",
            "Анализ каталитической активности металлов",
            "Исследование роста бактериальных культур",
            "Статистический анализ климатических данных",
            "Моделирование квантовых систем",
            "Изучение ферментативных реакций",
            "Анализ генетических последовательностей",
            "Оптимизация вычислительных алгоритмов"
    };

    private static final String[] HYPOTHESES = {
            "Температура критически влияет на сверхпроводящие свойства материалов",
            "Концентрация катализатора влияет на скорость реакции",
            "Температура инкубации влияет на скорость роста культур",
            "Температурные аномалии коррелируют с солнечной активностью",
            "Квантовые состояния можно моделировать с высокой точностью",
            "Ферменты сохраняют активность в широком диапазоне pH",
            "Генетические мутации следуют определенным паттернам",
            "Алгоритмическая сложность можно уменьшить на 30%"
    };

    private static final String[] DATASET_NAMES = {
            "Температурные измерения серия 1",
            "Химические концентрации реагентов",
            "Оптические измерения плотности",
            "Климатические данные 2023",
            "Квантовые состояния системы",
            "Измерения активности ферментов",
            "Генетические последовательности",
            "Время выполнения алгоритмов"
    };

    private static final String[] SENSOR_TYPES = {"TEMPERATURE", "PRESSURE", "HUMIDITY", "OPTICAL", "CHEMICAL", "BIOLOGICAL"};
    private static final String[] UNITS = {"K", "Pa", "%", "lux", "mol/L", "OD"};

    public static List<Researcher> generateSampleData(int researcherCount) {
        List<Researcher> researchers = new ArrayList<>();

        for (int i = 0; i < Math.min(researcherCount, RESEARCHER_NAMES.length); i++) {
            Researcher researcher = createResearcher(i + 1);
            researchers.add(researcher);
        }

        System.out.println("✓ Сгенерировано тестовых данных:");
        printStatistics(researchers);

        return researchers;
    }

    private static Researcher createResearcher(long id) {
        int index = (int) (id - 1) % RESEARCHER_NAMES.length;

        Researcher researcher = new Researcher(
                id,
                RESEARCHER_NAMES[index],
                DEPARTMENTS[index],
                SPECIALIZATIONS[index % SPECIALIZATIONS.length]
        );

        // Генерируем 2-4 эксперимента для каждого исследователя
        int experimentCount = 2 + random.nextInt(3);
        for (int j = 1; j <= experimentCount; j++) {
            Experiment experiment = createExperiment(id * 100 + j, id);
            researcher.addExperiment(experiment);
        }

        return researcher;
    }

    private static Experiment createExperiment(long experimentId, long researcherId) {
        int index = (int) (experimentId % EXPERIMENT_TITLES.length);

        Experiment experiment = new Experiment(
                experimentId,
                researcherId,
                EXPERIMENT_TITLES[index],
                HYPOTHESES[index]
        );

        // Устанавливаем случайный статус
        String[] statuses = {"PLANNED", "IN_PROGRESS", "COMPLETED", "CANCELLED"};
        experiment.setStatus(statuses[random.nextInt(statuses.length)]);

        // Устанавливаем даты
        experiment.setStartDate(LocalDateTime.now().minusMonths(3 + random.nextInt(6)));
        if ("COMPLETED".equals(experiment.getStatus()) || random.nextBoolean()) {
            experiment.setEndDate(LocalDateTime.now().minusDays(random.nextInt(30)));
        }

        // Генерируем 1-3 датасета для каждого эксперимента
        int datasetCount = 1 + random.nextInt(3);
        for (int k = 1; k <= datasetCount; k++) {
            Dataset dataset = createDataset(experimentId * 10 + k, experimentId);
            experiment.addDataset(dataset);
        }

        return experiment;
    }

    private static Dataset createDataset(long datasetId, long experimentId) {
        int index = (int) (datasetId % DATASET_NAMES.length);

        String[] dataTypes = {"TIME_SERIES", "NUMERICAL", "CATEGORICAL"};
        Dataset dataset = new Dataset(
                datasetId,
                experimentId,
                DATASET_NAMES[index],
                dataTypes[random.nextInt(dataTypes.length)]
        );

        // Генерируем 5-20 измерений
        int measurementCount = 5 + random.nextInt(16);
        for (int m = 0; m < measurementCount; m++) {
            Measurement measurement = createMeasurement(datasetId * 100 + m, datasetId);
            dataset.addMeasurement(measurement);
        }

        // Добавляем 1-2 анализа
        int analysisCount = 1 + random.nextInt(2);
        for (int a = 0; a < analysisCount; a++) {
            Analysis analysis = createAnalysis(datasetId * 10 + a, datasetId);
            dataset.addAnalysis(analysis);
        }

        return dataset;
    }

    private static Measurement createMeasurement(long measurementId, long datasetId) {
        int sensorTypeIndex = random.nextInt(SENSOR_TYPES.length);

        double baseValue = 20 + random.nextDouble() * 30;
        double value = baseValue * (0.9 + random.nextDouble() * 0.2); // ±10% вариация

        Measurement measurement = new Measurement(
                measurementId,
                datasetId,
                (long) (sensorTypeIndex + 1),
                value,
                UNITS[sensorTypeIndex]
        );

        measurement.setTimestamp(LocalDateTime.now().minusHours(random.nextInt(240)));

        // 10% измерений - аномальные
        if (random.nextInt(100) < 10) {
            measurement.setAnomaly(true);
            // Делаем значение сильно отличающимся
            measurement.setValue(value * (0.5 + random.nextDouble()));
        }

        return measurement;
    }

    private static Analysis createAnalysis(long analysisId, long datasetId) {
        String[] methods = {"REGRESSION", "CLUSTERING", "STATISTICAL_TEST", "TIME_SERIES_ANALYSIS", "CORRELATION"};
        String[] results = {
                "Обнаружена линейная зависимость",
                "Выявлено 3 кластера данных",
                "Распределение соответствует нормальному",
                "Обнаружена сезонная компонента",
                "Корреляция составляет 0.85"
        };

        int index = random.nextInt(methods.length);
        Analysis analysis = new Analysis(
                analysisId,
                datasetId,
                methods[index],
                results[index]
        );

        analysis.setConfidence(0.8 + random.nextDouble() * 0.15);
        analysis.setAnalysisDate(LocalDateTime.now().minusDays(random.nextInt(30)));

        return analysis;
    }

    private static void printStatistics(List<Researcher> researchers) {
        int totalExperiments = 0;
        int totalDatasets = 0;
        int totalMeasurements = 0;
        int totalAnomalies = 0;
        int totalAnalyses = 0;

        for (Researcher researcher : researchers) {
            for (Experiment experiment : researcher.getExperiments()) {
                totalExperiments++;

                for (Dataset dataset : experiment.getDatasets()) {
                    totalDatasets++;
                    totalMeasurements += dataset.getMeasurements().size();
                    totalAnomalies += dataset.getAnomalyCount();
                    totalAnalyses += dataset.getAnalyses().size();
                }
            }
        }

        System.out.println("  • Исследователей: " + researchers.size());
        System.out.println("  • Экспериментов: " + totalExperiments);
        System.out.println("  • Датасетов: " + totalDatasets);
        System.out.println("  • Измерений: " + totalMeasurements);
        System.out.println("  • Аномалий: " + totalAnomalies);
        System.out.println("  • Анализов: " + totalAnalyses);
        System.out.println("  • Процент аномалий: " +
                (totalMeasurements > 0 ? String.format("%.1f%%", (totalAnomalies * 100.0 / totalMeasurements)) : "0%"));
    }

    // Новые методы для работы с сенсорами
    public static void addMeasurementsToSensors(java.util.List<Sensor> sensors, java.util.List<Dataset> allDatasets) {
        if (sensors == null || allDatasets == null || allDatasets.isEmpty()) {
            return;
        }

        Random random = new Random();

        for (Sensor sensor : sensors) {
            // Очищаем старые измерения
            sensor.getMeasurements().clear();

            // Добавляем случайные измерения (15-45 на сенсор)
            int measurementCount = 15 + random.nextInt(31);

            for (int i = 0; i < measurementCount; i++) {
                // Выбираем случайный датасет
                Dataset dataset = allDatasets.get(random.nextInt(allDatasets.size()));

                Measurement measurement = new Measurement(
                        sensor.getSensorId() * 1000L + i,
                        dataset.getDatasetId(),
                        sensor.getSensorId(),
                        generateValueForSensorType(sensor.getType(), random),
                        getUnitForSensorType(sensor.getType())
                );

                measurement.setTimestamp(LocalDateTime.now()
                        .minusDays(random.nextInt(365))
                        .minusHours(random.nextInt(24))
                        .minusMinutes(random.nextInt(60)));

                // 8-12% шанс аномалии в зависимости от типа сенсора
                int anomalyChance = getAnomalyChanceForSensorType(sensor.getType());
                if (random.nextInt(100) < anomalyChance) {
                    measurement.setAnomaly(true);
                    // Делаем аномальное значение (сильно отличается)
                    measurement.setValue(measurement.getValue() * (0.3 + random.nextDouble() * 1.4));
                }

                sensor.addMeasurement(measurement);
            }
        }
    }

    private static double generateValueForSensorType(String type, Random random) {
        switch (type) {
            case "TEMPERATURE":
                return -20 + random.nextDouble() * 60; // -20°C до +40°C
            case "PRESSURE":
                return 950 + random.nextDouble() * 100; // 950-1050 гПа
            case "HUMIDITY":
                return 30 + random.nextDouble() * 70; // 30-100%
            case "OPTICAL":
                return 100 + random.nextDouble() * 1000; // 100-1100 люкс
            case "CHEMICAL":
                return 0.01 + random.nextDouble() * 5; // 0.01-5.01 mol/L
            case "BIOLOGICAL":
                return 0.05 + random.nextDouble() * 1.5; // 0.05-1.55 OD
            case "ELECTRICAL":
                return 0.1 + random.nextDouble() * 250; // 0.1-250.1 В
            case "MECHANICAL":
                return 0.5 + random.nextDouble() * 100; // 0.5-100.5 Н
            case "RADIATION":
                return 0.01 + random.nextDouble() * 10; // 0.01-10.01 мкЗв/ч
            default:
                return 0 + random.nextDouble() * 100;
        }
    }

    private static String getUnitForSensorType(String type) {
        switch (type) {
            case "TEMPERATURE": return "°C";
            case "PRESSURE": return "hPa";
            case "HUMIDITY": return "%";
            case "OPTICAL": return "lux";
            case "CHEMICAL": return "mol/L";
            case "BIOLOGICAL": return "OD";
            case "ELECTRICAL": return "V";
            case "MECHANICAL": return "N";
            case "RADIATION": return "μSv/h";
            default: return "unit";
        }
    }

    private static int getAnomalyChanceForSensorType(String type) {
        // Разные сенсоры имеют разную вероятность аномалий
        switch (type) {
            case "MECHANICAL": return 15; // Механические чаще ломаются
            case "BIOLOGICAL": return 12; // Биологические нестабильны
            case "CHEMICAL": return 10;
            case "TEMPERATURE": return 8;
            case "PRESSURE": return 8;
            case "HUMIDITY": return 8;
            case "OPTICAL": return 5;
            case "ELECTRICAL": return 5;
            case "RADIATION": return 3;
            default: return 10;
        }
    }

    public static java.util.List<Sensor> generateSensorsWithMeasurements(java.util.List<Dataset> allDatasets, int sensorCount) {
        java.util.List<Sensor> sensors = new java.util.ArrayList<>();

        String[] sensorNames = {
                "Температурный сенсор T-100", "Датчик давления P-200",
                "Гигрометр H-300", "Оптический сенсор O-400",
                "Химический анализатор C-500", "Биосенсор B-600",
                "Вольтметр V-700", "Динамометр D-800",
                "Дозиметр R-900", "Акселерометр A-1000"
        };

        String[] sensorTypes = {
                "TEMPERATURE", "PRESSURE", "HUMIDITY", "OPTICAL",
                "CHEMICAL", "BIOLOGICAL", "ELECTRICAL", "MECHANICAL",
                "RADIATION", "ACCELERATION"
        };

        Random random = new Random();

        for (int i = 0; i < Math.min(sensorCount, sensorNames.length); i++) {
            Sensor sensor = new Sensor(
                    (long) (i + 1),
                    sensorNames[i],
                    sensorTypes[i],
                    0.85 + random.nextDouble() * 0.14 // Точность 0.85-0.99
            );

            // Случайная дата калибровки (0-18 месяцев назад)
            int monthsAgo = random.nextInt(19);
            sensor.setCalibrationDate(LocalDate.now().minusMonths(monthsAgo));

            sensors.add(sensor);
        }

        // Добавляем измерения к сенсорам
        addMeasurementsToSensors(sensors, allDatasets);

        return sensors;
    }
}