package com.research.services;

import com.research.models.AnalysisResult;
import com.research.models.DataPoint;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WeightedAnalyzer implements DataAnalyzer {

    private Map<String, Double> weights;

    public WeightedAnalyzer() {
        weights = new HashMap<>();
        // Значения по умолчанию
        weights.put("Температура", 1.0);
        weights.put("Давление", 0.8);
        weights.put("Влажность", 0.7);
    }

    @Override
    public AnalysisResult analyze(List<DataPoint> data) {
        if (data == null || data.isEmpty()) {
            AnalysisResult result = new AnalysisResult();
            result.setAnalysisType(getName());
            result.setResult(0);
            result.setInterpretation("Нет данных для анализа");
            return result;
        }

        double weightedSum = 0;
        double totalWeight = 0;

        for (DataPoint point : data) {
            double weight = weights.getOrDefault(point.getCategory(), 1.0);
            weightedSum += point.getValue() * weight;
            totalWeight += weight;
        }

        double resultValue = weightedSum / totalWeight;

        AnalysisResult result = new AnalysisResult();
        result.setAnalysisType(getName());
        result.setResult(resultValue);
        result.setInterpretation(String.format(
                "Взвешенный показатель: %.4f\nИспользовано %d точек данных\n" +
                        "Категории с весами: %s",
                resultValue, data.size(), weights.toString()
        ));

        return result;
    }

    @Override
    public String getName() {
        return "Взвешенные показатели";
    }

    public void setWeights(Map<String, Double> weights) {
        this.weights = weights;
    }
}