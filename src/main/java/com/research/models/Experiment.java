package com.research.models;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Experiment implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long experimentId;
    private Long researcherId;
    private String title;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String status;
    private String hypothesis;
    private List<Dataset> datasets;

    public Experiment() {
        this.datasets = new ArrayList<>();
        this.startDate = LocalDateTime.now();
        this.status = "PLANNED";
    }

    public Experiment(Long experimentId, Long researcherId, String title, String hypothesis) {
        this();
        this.experimentId = experimentId;
        this.researcherId = researcherId;
        this.title = title;
        this.hypothesis = hypothesis;
    }

    // Геттеры и сеттеры
    public Long getExperimentId() { return experimentId; }
    public void setExperimentId(Long experimentId) { this.experimentId = experimentId; }

    public Long getResearcherId() { return researcherId; }
    public void setResearcherId(Long researcherId) { this.researcherId = researcherId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public LocalDateTime getStartDate() { return startDate; }
    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }

    public LocalDateTime getEndDate() { return endDate; }
    public void setEndDate(LocalDateTime endDate) { this.endDate = endDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getHypothesis() { return hypothesis; }
    public void setHypothesis(String hypothesis) { this.hypothesis = hypothesis; }

    public List<Dataset> getDatasets() { return datasets; }
    public void setDatasets(List<Dataset> datasets) { this.datasets = datasets; }

    public void addDataset(Dataset dataset) {
        this.datasets.add(dataset);
    }

    @Override
    public String toString() {
        return title + " [" + status + "]";
    }
}