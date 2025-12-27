package com.research.services;

import com.research.models.Sensor;
import com.research.models.Measurement;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class SensorUtils {

    public static List<Sensor> getSensorsNeedCalibration(List<Sensor> sensors) {
        return sensors.stream()
                .filter(Sensor::needsCalibration)
                .collect(Collectors.toList());
    }

    public static Map<String, Double> getAvgPrecisionByType(List<Sensor> sensors) {
        return sensors.stream()
                .collect(Collectors.groupingBy(
                        Sensor::getType,
                        Collectors.averagingDouble(Sensor::getPrecision)
                ));
    }

    public static int getDaysSinceCalibration(Sensor sensor) {
        if (sensor.getCalibrationDate() == null) {
            return Integer.MAX_VALUE;
        }
        return (int) ChronoUnit.DAYS.between(sensor.getCalibrationDate(), LocalDate.now());
    }

    public static String getCalibrationStatus(Sensor sensor) {
        if (sensor.getCalibrationDate() == null) {
            return "НИКОГДА НЕ КАЛИБРОВАН";
        }

        int days = getDaysSinceCalibration(sensor);
        if (days > 365) {
            return "ТРЕБУЕТ КАЛИБРОВКИ (" + days + " дней)";
        } else if (days > 300) {
            return "СКОРО ПОТРЕБУЕТ КАЛИБРОВКИ (" + days + " дней)";
        } else {
            return "НОРМА (" + days + " дней)";
        }
    }

    public static double getAnomalyRate(Sensor sensor) {
        if (sensor.getMeasurements().isEmpty()) {
            return 0.0;
        }
        return (double) sensor.getAnomalyCount() / sensor.getMeasurements().size();
    }

    public static Map<String, Long> countSensorsByType(List<Sensor> sensors) {
        return sensors.stream()
                .collect(Collectors.groupingBy(
                        Sensor::getType,
                        Collectors.counting()
                ));
    }

    public static double getOverallAnomalyRate(List<Sensor> sensors) {
        if (sensors.isEmpty()) {
            return 0.0;
        }

        long totalMeasurements = sensors.stream()
                .mapToInt(s -> s.getMeasurements().size())
                .sum();

        long totalAnomalies = sensors.stream()
                .mapToLong(Sensor::getAnomalyCount)
                .sum();

        return totalMeasurements > 0 ? (double) totalAnomalies / totalMeasurements : 0.0;
    }

    public static Sensor findMostReliableSensor(List<Sensor> sensors) {
        return sensors.stream()
                .filter(s -> !s.getMeasurements().isEmpty())
                .max((s1, s2) -> {
                    double rate1 = getAnomalyRate(s1);
                    double rate2 = getAnomalyRate(s2);
                    return Double.compare(1 - rate1, 1 - rate2); // Меньше аномалий = надежнее
                })
                .orElse(null);
    }

    public static Sensor findSensorWithMostAnomalies(List<Sensor> sensors) {
        return sensors.stream()
                .max((s1, s2) -> Long.compare(s1.getAnomalyCount(), s2.getAnomalyCount()))
                .orElse(null);
    }

    // Новые методы для линейной регрессии
    public static Map<String, Double> performSensorLinearRegression(Sensor sensor) {
        Map<String, Double> results = new HashMap<>();

        if (sensor.getMeasurements().size() < 3) {
            return results;
        }

        List<Measurement> measurements = new ArrayList<>(sensor.getMeasurements());
        measurements.sort(Comparator.comparing(Measurement::getTimestamp));

        int n = measurements.size();
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;

        for (int i = 0; i < n; i++) {
            double x = i;
            double y = measurements.get(i).getValue();

            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumX2 += x * x;
        }

        double b = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX);
        double a = (sumY - b * sumX) / n;

        // Вычисляем R²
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

        results.put("slope", b);        // наклон
        results.put("intercept", a);    // свободный член
        results.put("r_squared", rSquared); // коэффициент детерминации

        return results;
    }

    public static String getTrendInterpretation(double slope) {
        if (slope > 0.05) {
            return "ВОСХОДЯЩИЙ ТРЕНД (+" + String.format("%.3f", slope) + ")";
        } else if (slope < -0.05) {
            return "НИСХОДЯЩИЙ ТРЕНД (" + String.format("%.3f", slope) + ")";
        } else {
            return "СТАБИЛЬНЫЙ (" + String.format("%.3f", slope) + ")";
        }
    }

    public static String getModelQuality(double rSquared) {
        if (rSquared > 0.7) {
            return "ВЫСОКОЕ (R² = " + String.format("%.3f", rSquared) + ")";
        } else if (rSquared > 0.4) {
            return "УДОВЛЕТВОРИТЕЛЬНОЕ (R² = " + String.format("%.3f", rSquared) + ")";
        } else {
            return "НИЗКОЕ (R² = " + String.format("%.3f", rSquared) + ")";
        }
    }
}