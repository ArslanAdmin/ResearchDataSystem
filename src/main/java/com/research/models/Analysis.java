package com.research.models;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Analysis implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long analysisId;
    private Long datasetId;
    private String method;
    private String result;
    private double confidence;
    private LocalDateTime analysisDate;

    public Analysis() {
        this.analysisDate = LocalDateTime.now();
        this.confidence = 0.95;
    }

    public Analysis(Long analysisId, Long datasetId, String method, String result) {
        this();
        this.analysisId = analysisId;
        this.datasetId = datasetId;
        this.method = method;
        this.result = result;
    }

    // Геттеры и сеттеры
    public Long getAnalysisId() { return analysisId; }
    public void setAnalysisId(Long analysisId) { this.analysisId = analysisId; }

    public Long getDatasetId() { return datasetId; }
    public void setDatasetId(Long datasetId) { this.datasetId = datasetId; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }

    public double getConfidence() { return confidence; }
    public void setConfidence(double confidence) { this.confidence = confidence; }

    public LocalDateTime getAnalysisDate() { return analysisDate; }
    public void setAnalysisDate(LocalDateTime analysisDate) { this.analysisDate = analysisDate; }

    @Override
    public String toString() {
        return method + ": " + result + " (доверие: " + String.format("%.2f", confidence * 100) + "%)";
    }
}