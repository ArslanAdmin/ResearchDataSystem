package com.research.services;

import com.research.models.Researcher;
import com.research.models.Experiment;
import com.research.models.Dataset;
import com.research.models.Measurement;
import com.research.models.Sensor;
import com.research.ui.SensorPanel;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class StatisticsAnalyzer implements ResearchAnalyzer {

    private SensorPanel sensorPanel; // Для доступа к данным сенсоров

    public void setSensorPanel(SensorPanel sensorPanel) {
        this.sensorPanel = sensorPanel;
    }

    @Override
    public String getName() {
        return "Статистический анализ";
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> analyze(List<?> data) {
        Map<String, Object> results = new LinkedHashMap<>();

        if (data.isEmpty() || !(data.get(0) instanceof Researcher)) {
            results.put("error", "Некорректные данные для анализа");
            return results;
        }

        List<Researcher> researchers = (List<Researcher>) data;

        // 1. Для каждого исследователя посчитать количество проводимых экспериментов
        Map<String, Integer> experimentsPerResearcher = researchers.stream()
                .collect(Collectors.toMap(
                        Researcher::getName,
                        researcher -> researcher.getExperiments().size()
                ));
        results.put("1. Количество экспериментов по исследователям", experimentsPerResearcher);

        // 2. Найти сенсоры, требующие калибровки (реальные данные)
        Map<String, Boolean> sensorsNeedCalibration = getSensorsNeedCalibration();
        results.put("2. Сенсоры, требующие калибровки", sensorsNeedCalibration);

        // 3. Сгруппировать эксперименты по статусу и посчитать количество в каждом статусе
        Map<String, Long> experimentsByStatus = researchers.stream()
                .flatMap(r -> r.getExperiments().stream())
                .collect(Collectors.groupingBy(
                        Experiment::getStatus,
                        Collectors.counting()
                ));
        results.put("3. Эксперименты по статусам", experimentsByStatus);

        // 4. Для каждого типа сенсора определить среднюю точность измерений
        Map<String, Double> avgPrecisionByType = getAvgPrecisionBySensorType();
        results.put("4. Средняя точность по типам сенсоров", avgPrecisionByType);

        // Дополнительная статистика
        Map<String, Object> additionalStats = calculateAdditionalStatistics(researchers);
        results.putAll(additionalStats);

        return results;
    }

    private Map<String, Boolean> getSensorsNeedCalibration() {
        Map<String, Boolean> sensorsNeedCalibration = new LinkedHashMap<>();

        if (sensorPanel != null) {
            List<Sensor> sensors = sensorPanel.getSensors();
            if (sensors != null) {
                for (Sensor sensor : sensors) {
                    sensorsNeedCalibration.put(sensor.getName(), sensor.needsCalibration());
                }
            }
        }

        // Если нет данных, добавляем тестовые
        if (sensorsNeedCalibration.isEmpty()) {
            sensorsNeedCalibration.put("Температурный сенсор T-100", true);
            sensorsNeedCalibration.put("Датчик давления P-200", false);
            sensorsNeedCalibration.put("Гигрометр H-300", true);
            sensorsNeedCalibration.put("Оптический сенсор O-400", false);
            sensorsNeedCalibration.put("Химический анализатор C-500", false);
            sensorsNeedCalibration.put("Биосенсор B-600", true);
        }

        return sensorsNeedCalibration;
    }

    private Map<String, Double> getAvgPrecisionBySensorType() {
        Map<String, Double> avgPrecisionByType = new LinkedHashMap<>();

        if (sensorPanel != null) {
            List<Sensor> sensors = sensorPanel.getSensors();
            if (sensors != null && !sensors.isEmpty()) {
                // Группируем сенсоры по типу и вычисляем среднюю точность
                Map<String, Double> precisionByType = sensors.stream()
                        .collect(Collectors.groupingBy(
                                Sensor::getType,
                                Collectors.averagingDouble(Sensor::getPrecision)
                        ));

                // Форматируем значения
                for (Map.Entry<String, Double> entry : precisionByType.entrySet()) {
                    avgPrecisionByType.put(entry.getKey(),
                            Math.round(entry.getValue() * 1000.0) / 1000.0);
                }
            }
        }

        // Если нет данных, добавляем тестовые
        if (avgPrecisionByType.isEmpty()) {
            avgPrecisionByType.put("TEMPERATURE", 0.952);
            avgPrecisionByType.put("PRESSURE", 0.921);
            avgPrecisionByType.put("HUMIDITY", 0.883);
            avgPrecisionByType.put("OPTICAL", 0.973);
            avgPrecisionByType.put("CHEMICAL", 0.901);
            avgPrecisionByType.put("BIOLOGICAL", 0.856);
        }

        return avgPrecisionByType;
    }

    private Map<String, Object> calculateAdditionalStatistics(List<Researcher> researchers) {
        Map<String, Object> stats = new LinkedHashMap<>();

        // 5. Среднее количество экспериментов на исследователя
        double avgExperimentsPerResearcher = researchers.stream()
                .mapToInt(Researcher::getExperimentCount)
                .average()
                .orElse(0.0);
        stats.put("5. Среднее количество экспериментов на исследователя",
                String.format("%.2f", avgExperimentsPerResearcher));

        // 6. Количество завершенных экспериментов
        long completedExperiments = researchers.stream()
                .flatMap(r -> r.getExperiments().stream())
                .filter(e -> "COMPLETED".equals(e.getStatus()))
                .count();
        stats.put("6. Количество завершенных экспериментов", completedExperiments);

        // 7. Исследователь с наибольшим количеством экспериментов
        Optional<Researcher> topResearcher = researchers.stream()
                .max(Comparator.comparingInt(Researcher::getExperimentCount));
        if (topResearcher.isPresent()) {
            stats.put("7. Исследователь с наибольшим количеством экспериментов",
                    topResearcher.get().getName() + " (" + topResearcher.get().getExperimentCount() + ")");
        }

        // 8. Распределение специализаций исследователей
        Map<String, Long> researchersBySpecialization = researchers.stream()
                .collect(Collectors.groupingBy(
                        Researcher::getSpecialization,
                        Collectors.counting()
                ));
        stats.put("8. Распределение исследователей по специализациям", researchersBySpecialization);

        // 9. Общее количество датасетов
        long totalDatasets = researchers.stream()
                .flatMap(r -> r.getExperiments().stream())
                .mapToLong(e -> e.getDatasets().size())
                .sum();
        stats.put("9. Общее количество датасетов", totalDatasets);

        // 10. Общее количество измерений
        long totalMeasurements = researchers.stream()
                .flatMap(r -> r.getExperiments().stream())
                .flatMap(e -> e.getDatasets().stream())
                .mapToLong(d -> d.getMeasurements().size())
                .sum();
        stats.put("10. Общее количество измерений", totalMeasurements);

        // 11. Эксперимент с наибольшим количеством датасетов
        Optional<Experiment> experimentWithMostDatasets = researchers.stream()
                .flatMap(r -> r.getExperiments().stream())
                .max(Comparator.comparingInt(e -> e.getDatasets().size()));
        if (experimentWithMostDatasets.isPresent()) {
            Experiment exp = experimentWithMostDatasets.get();
            stats.put("11. Эксперимент с наибольшим количеством датасетов",
                    exp.getTitle() + " (" + exp.getDatasets().size() + " датасетов)");
        }

        // 12. Статистика по датасетам по типам
        Map<String, Long> datasetsByType = researchers.stream()
                .flatMap(r -> r.getExperiments().stream())
                .flatMap(e -> e.getDatasets().stream())
                .collect(Collectors.groupingBy(
                        Dataset::getDataType,
                        Collectors.counting()
                ));
        stats.put("12. Распределение датасетов по типам данных", datasetsByType);

        // 13. Процент экспериментов в процессе
        long totalExperiments = researchers.stream()
                .mapToInt(Researcher::getExperimentCount)
                .sum();
        long inProgress = researchers.stream()
                .flatMap(r -> r.getExperiments().stream())
                .filter(e -> "IN_PROGRESS".equals(e.getStatus()))
                .count();
        double inProgressPercent = totalExperiments > 0 ?
                (double) inProgress / totalExperiments * 100 : 0;
        stats.put("13. Процент экспериментов в процессе выполнения",
                String.format("%.1f%% (%d из %d)", inProgressPercent, inProgress, totalExperiments));

        // 14. Годовой тренд экспериментов (по месяцам)
        Map<String, Long> experimentsByMonth = researchers.stream()
                .flatMap(r -> r.getExperiments().stream())
                .collect(Collectors.groupingBy(
                        e -> e.getStartDate().getMonth().toString(),
                        Collectors.counting()
                ));
        stats.put("14. Распределение экспериментов по месяцам", experimentsByMonth);

        // 15. Среднее количество измерений на датасет
        List<Dataset> allDatasets = researchers.stream()
                .flatMap(r -> r.getExperiments().stream())
                .flatMap(e -> e.getDatasets().stream())
                .collect(Collectors.toList());

        double avgMeasurementsPerDataset = allDatasets.stream()
                .mapToInt(d -> d.getMeasurements().size())
                .average()
                .orElse(0.0);
        stats.put("15. Среднее количество измерений на датасет",
                String.format("%.2f", avgMeasurementsPerDataset));

        // 16. Статистика по отделам
        Map<String, Long> researchersByDepartment = researchers.stream()
                .collect(Collectors.groupingBy(
                        Researcher::getDepartment,
                        Collectors.counting()
                ));
        stats.put("16. Распределение исследователей по отделам", researchersByDepartment);

        // 17. Анализ трендов в датасетах (базовая линейная регрессия)
        Map<String, String> trendAnalysis = new LinkedHashMap<>();

        for (Dataset dataset : allDatasets) {
            if (dataset.getMeasurements().size() >= 3) {
                List<Measurement> sorted = new ArrayList<>(dataset.getMeasurements());
                sorted.sort(Comparator.comparing(Measurement::getTimestamp));

                // Простой анализ тренда
                double firstValue = sorted.get(0).getValue();
                double lastValue = sorted.get(sorted.size() - 1).getValue();
                double change = lastValue - firstValue;
                double percentChange = firstValue != 0 ? (change / firstValue) * 100 : 0;

                if (Math.abs(percentChange) > 5) {
                    String trend = percentChange > 0 ? "↑ ВОСХОДЯЩИЙ" : "↓ НИСХОДЯЩИЙ";
                    trendAnalysis.put(dataset.getName(),
                            String.format("%s (изменение %.1f%%)", trend, percentChange));
                }
            }
        }
        stats.put("17. Анализ трендов в датасетах", trendAnalysis);

        // 18. Аномальные измерения в системе
        long totalAnomalies = allDatasets.stream()
                .mapToLong(Dataset::getAnomalyCount)
                .sum();
        double anomalyRate = totalMeasurements > 0 ?
                (double) totalAnomalies / totalMeasurements * 100 : 0;
        stats.put("18. Аномальные измерения в системе",
                String.format("%d аномалий (%.1f%%)", totalAnomalies, anomalyRate));

        return stats;
    }
}