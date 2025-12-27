package com.research.services;

import com.research.models.Dataset;
import com.research.models.Measurement;
import java.util.*;

public class LinearRegressionAnalyzer implements ResearchAnalyzer {

    @Override
    public String getName() {
        return "Линейная регрессия";
    }

    @Override
    public Map<String, Object> analyze(List<?> data) {
        Map<String, Object> results = new HashMap<>();

        if (data.isEmpty() || !(data.get(0) instanceof Dataset)) {
            results.put("error", "Некорректные данные для анализа");
            return results;
        }

        List<Dataset> datasets = (List<Dataset>) data;

        for (Dataset dataset : datasets) {
            if (dataset.getMeasurements().size() >= 3) {
                Map<String, Object> regressionResult = performLinearRegression(dataset);
                results.put("Линейная регрессия для: " + dataset.getName(), regressionResult);
            }
        }

        if (results.isEmpty()) {
            results.put("Информация", "Недостаточно данных для линейной регрессии (требуется минимум 3 измерения)");
        }

        return results;
    }

    private Map<String, Object> performLinearRegression(Dataset dataset) {
        Map<String, Object> result = new HashMap<>();
        List<Measurement> measurements = dataset.getMeasurements();

        if (measurements.size() < 3) {
            result.put("Ошибка", "Недостаточно данных для регрессии");
            return result;
        }

        // Сортируем измерения по времени
        measurements.sort(Comparator.comparing(Measurement::getTimestamp));

        // Подготавливаем данные: x = индекс измерения, y = значение
        int n = measurements.size();
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;

        for (int i = 0; i < n; i++) {
            double x = i; // Время как порядковый номер измерения
            double y = measurements.get(i).getValue();

            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumX2 += x * x;
        }

        // Вычисляем коэффициенты линейной регрессии: y = a + b*x
        double b = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX);
        double a = (sumY - b * sumX) / n;

        // Вычисляем коэффициент детерминации R²
        double meanY = sumY / n;
        double ssTotal = 0, ssResidual = 0;

        for (int i = 0; i < n; i++) {
            double x = i;
            double y = measurements.get(i).getValue();
            double yPredicted = a + b * x;

            ssTotal += Math.pow(y - meanY, 2);
            ssResidual += Math.pow(y - yPredicted, 2);
        }

        double rSquared = 1 - (ssResidual / ssTotal);

        // Форматируем результаты
        result.put("Уравнение регрессии", String.format("y = %.4f + %.4f*x", a, b));
        result.put("Коэффициент b (наклон)", String.format("%.4f", b));
        result.put("Коэффициент a (свободный член)", String.format("%.4f", a));
        result.put("Коэффициент детерминации R²", String.format("%.4f", rSquared));

        // Интерпретация наклона
        if (b > 0.1) {
            result.put("Тренд", "ВОСХОДЯЩИЙ (значения растут со временем)");
        } else if (b < -0.1) {
            result.put("Тренд", "НИСХОДЯЩИЙ (значения уменьшаются со временем)");
        } else {
            result.put("Тренд", "СТАБИЛЬНЫЙ (незначительные изменения)");
        }

        // Прогноз на следующее измерение
        double nextPrediction = a + b * n;
        result.put("Прогноз следующего значения", String.format("%.2f", nextPrediction));

        // Качество модели
        if (rSquared > 0.7) {
            result.put("Качество модели", "ВЫСОКОЕ (хорошо описывает данные)");
        } else if (rSquared > 0.4) {
            result.put("Качество модели", "УДОВЛЕТВОРИТЕЛЬНОЕ");
        } else {
            result.put("Качество модели", "НИЗКОЕ (слабая корреляция)");
        }

        // Статистика измерений
        double[] values = measurements.stream()
                .mapToDouble(Measurement::getValue)
                .toArray();

        double min = Arrays.stream(values).min().orElse(0);
        double max = Arrays.stream(values).max().orElse(0);
        double range = max - min;

        result.put("Минимальное значение", String.format("%.2f", min));
        result.put("Максимальное значение", String.format("%.2f", max));
        result.put("Диапазон значений", String.format("%.2f", range));
        result.put("Количество измерений", n);

        // Определяем наличие аномалий
        long anomalyCount = measurements.stream()
                .filter(Measurement::isAnomaly)
                .count();

        result.put("Аномальных измерений", anomalyCount);
        if (anomalyCount > 0) {
            result.put("Рекомендация", "Исключите аномалии для улучшения точности регрессии");
        }

        return result;
    }
}