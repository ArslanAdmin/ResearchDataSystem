package com.research.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Researcher implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long researcherId;
    private String name;
    private String department;
    private String specialization;
    private List<Experiment> experiments;

    public Researcher() {
        this.experiments = new ArrayList<>();
    }

    public Researcher(Long researcherId, String name, String department, String specialization) {
        this();
        this.researcherId = researcherId;
        this.name = name;
        this.department = department;
        this.specialization = specialization;
    }

    // Геттеры и сеттеры
    public Long getResearcherId() { return researcherId; }
    public void setResearcherId(Long researcherId) { this.researcherId = researcherId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public List<Experiment> getExperiments() { return experiments; }
    public void setExperiments(List<Experiment> experiments) { this.experiments = experiments; }

    public void addExperiment(Experiment experiment) {
        this.experiments.add(experiment);
    }

    public int getExperimentCount() {
        return experiments.size();
    }

    @Override
    public String toString() {
        return name + " (" + department + ")";
    }
}