package com.research.models;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Dataset implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long datasetId;
    private Long experimentId;
    private String name;
    private String dataType;
    private LocalDateTime creationDate;
    private List<Measurement> measurements;
    private List<Analysis> analyses;

    public Dataset() {
        this.measurements = new ArrayList<>();
        this.analyses = new ArrayList<>();
        this.creationDate = LocalDateTime.now();
    }

    public Dataset(Long datasetId, Long experimentId, String name, String dataType) {
        this();
        this.datasetId = datasetId;
        this.experimentId = experimentId;
        this.name = name;
        this.dataType = dataType;
    }

    // Геттеры и сеттеры
    public Long getDatasetId() { return datasetId; }
    public void setDatasetId(Long datasetId) { this.datasetId = datasetId; }

    public Long getExperimentId() { return experimentId; }
    public void setExperimentId(Long experimentId) { this.experimentId = experimentId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDataType() { return dataType; }
    public void setDataType(String dataType) { this.dataType = dataType; }

    public LocalDateTime getCreationDate() { return creationDate; }
    public void setCreationDate(LocalDateTime creationDate) { this.creationDate = creationDate; }

    public List<Measurement> getMeasurements() { return measurements; }
    public void setMeasurements(List<Measurement> measurements) { this.measurements = measurements; }

    public List<Analysis> getAnalyses() { return analyses; }
    public void setAnalyses(List<Analysis> analyses) { this.analyses = analyses; }

    public void addMeasurement(Measurement measurement) {
        this.measurements.add(measurement);
    }

    public void addAnalysis(Analysis analysis) {
        this.analyses.add(analysis);
    }

    public long getAnomalyCount() {
        return measurements.stream()
                .filter(Measurement::isAnomaly)
                .count();
    }

    @Override
    public String toString() {
        return name + " (" + dataType + ")";
    }
}