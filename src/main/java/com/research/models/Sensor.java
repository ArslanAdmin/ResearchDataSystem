package com.research.models;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class Sensor implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long sensorId;
    private String name;
    private String type;
    private double precision;
    private LocalDate calibrationDate;
    private List<Measurement> measurements;

    public Sensor() {
        this.measurements = new ArrayList<>();
        this.calibrationDate = LocalDate.now();
    }

    public Sensor(Long sensorId, String name, String type, double precision) {
        this();
        this.sensorId = sensorId;
        this.name = name;
        this.type = type;
        this.precision = precision;
    }

    // Геттеры и сеттеры
    public Long getSensorId() { return sensorId; }
    public void setSensorId(Long sensorId) { this.sensorId = sensorId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getPrecision() { return precision; }
    public void setPrecision(double precision) { this.precision = precision; }

    public LocalDate getCalibrationDate() { return calibrationDate; }
    public void setCalibrationDate(LocalDate calibrationDate) { this.calibrationDate = calibrationDate; }

    public List<Measurement> getMeasurements() { return measurements; }
    public void setMeasurements(List<Measurement> measurements) { this.measurements = measurements; }

    public void addMeasurement(Measurement measurement) {
        this.measurements.add(measurement);
    }

    public boolean needsCalibration() {
        if (calibrationDate == null) return true;
        long daysSinceCalibration = ChronoUnit.DAYS.between(calibrationDate, LocalDate.now());
        return daysSinceCalibration > 365;
    }

    public long getAnomalyCount() {
        return measurements.stream()
                .filter(Measurement::isAnomaly)
                .count();
    }

    @Override
    public String toString() {
        return name + " (" + type + ")";
    }
}