package com.research.models;

import java.io.Serializable;
import java.util.Date;

public class DataPoint implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int projectId;
    private double value;
    private String category;
    private Date timestamp;
    private String notes;

    public DataPoint() {
        this.timestamp = new Date();
    }

    public DataPoint(int id, int projectId, double value, String category) {
        this();
        this.id = id;
        this.projectId = projectId;
        this.value = value;
        this.category = category;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }

    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public String toString() {
        return String.format("%.2f (%s)", value, category);
    }
}