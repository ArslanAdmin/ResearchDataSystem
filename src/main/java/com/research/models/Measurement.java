package com.research.models;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Measurement implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long measurementId;
    private Long datasetId;
    private Long sensorId;
    private LocalDateTime timestamp;
    private double value;
    private String unit;
    private boolean isAnomaly;

    public Measurement() {
        this.timestamp = LocalDateTime.now();
        this.isAnomaly = false;
    }

    public Measurement(Long measurementId, Long datasetId, Long sensorId, double value, String unit) {
        this();
        this.measurementId = measurementId;
        this.datasetId = datasetId;
        this.sensorId = sensorId;
        this.value = value;
        this.unit = unit;
    }

    // Геттеры и сеттеры
    public Long getMeasurementId() { return measurementId; }
    public void setMeasurementId(Long measurementId) { this.measurementId = measurementId; }

    public Long getDatasetId() { return datasetId; }
    public void setDatasetId(Long datasetId) { this.datasetId = datasetId; }

    public Long getSensorId() { return sensorId; }
    public void setSensorId(Long sensorId) { this.sensorId = sensorId; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public boolean isAnomaly() { return isAnomaly; }
    public void setAnomaly(boolean anomaly) { isAnomaly = anomaly; }

    @Override
    public String toString() {
        return String.format("%.2f %s @ %s", value, unit, timestamp);
    }
}