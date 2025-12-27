package com.research.models;

import java.io.Serializable;
import java.util.Date;

public class AnalysisResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int projectId;
    private String analysisType;
    private double result;
    private String interpretation;
    private Date date;

    public AnalysisResult() {
        this.date = new Date();
    }

    public AnalysisResult(int id, int projectId, String analysisType, double result) {
        this();
        this.id = id;
        this.projectId = projectId;
        this.analysisType = analysisType;
        this.result = result;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }

    public String getAnalysisType() { return analysisType; }
    public void setAnalysisType(String analysisType) { this.analysisType = analysisType; }

    public double getResult() { return result; }
    public void setResult(double result) { this.result = result; }

    public String getInterpretation() { return interpretation; }
    public void setInterpretation(String interpretation) { this.interpretation = interpretation; }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }

    @Override
    public String toString() {
        return analysisType + ": " + String.format("%.4f", result);
    }
}