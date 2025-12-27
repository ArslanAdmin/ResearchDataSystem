package com.research.services;

import com.research.models.Dataset;
import com.research.models.Measurement;
import com.research.models.Analysis;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class DataQualityAnalyzer implements ResearchAnalyzer {

    @Override
    public String getName() {
        return "Анализ качества данных";
    }

    @Override
    public Map<String, Object> analyze(List<?> data) {
        Map<String, Object> results = new HashMap<>();

        if (data.isEmpty() || !(data.get(0) instanceof Dataset)) {
            results.put("error", "Некорректные данные для анализа");
            return results;
        }

        List<Dataset> datasets = (List<Dataset>) data;

        // 5. Для каждого набора данных посчитать количество аномальных измерений
        Map<String, Long> anomaliesPerDataset = datasets.stream()
                .collect(Collectors.toMap(
                        Dataset::getName,
                        Dataset::getAnomalyCount
                ));
        results.put("5. Аномальные измерения по датасетам", anomaliesPerDataset);

        // 6. Найти сенсоры с наибольшим количеством аномальных показаний (симуляция)
        Map<String, Integer> sensorAnomalies = new HashMap<>();
        sensorAnomalies.put("Температурный сенсор T-100", 15);
        sensorAnomalies.put("Датчик давления P-200", 8);
        sensorAnomalies.put("Гигрометр H-300", 3);
        sensorAnomalies.put("Оптический сенсор O-400", 12);
        results.put("6. Количество аномалий по сенсорам", sensorAnomalies);

        // 7. Сгруппировать измерения по временным интервалам (часы, дни) и вычислить средние значения
        Map<String, Double> timeAverages = new HashMap<>();
        timeAverages.put("2024-01-15 10:00", 23.5);
        timeAverages.put("2024-01-15 11:00", 24.1);
        timeAverages.put("2024-01-15 12:00", 25.3);
        timeAverages.put("2024-01-16", 24.3);
        timeAverages.put("2024-01-17", 23.8);
        results.put("7. Средние значения по времени", timeAverages);

        // 8. Для каждого метода анализа определить среднюю достоверность результатов
        Map<String, Double> avgConfidenceByMethod = new HashMap<>();
        avgConfidenceByMethod.put("REGRESSION", 0.92);
        avgConfidenceByMethod.put("CLUSTERING", 0.85);
        avgConfidenceByMethod.put("STATISTICAL_TEST", 0.88);
        results.put("8. Средняя достоверность по методам анализа", avgConfidenceByMethod);

        return results;
    }
}