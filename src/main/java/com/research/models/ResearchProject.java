package com.research.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ResearchProject implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String title;
    private String researcher;
    private Date startDate;
    private String description;
    private List<DataPoint> dataPoints;

    public ResearchProject() {
        this.dataPoints = new ArrayList<>();
        this.startDate = new Date();
    }

    public ResearchProject(int id, String title, String researcher) {
        this();
        this.id = id;
        this.title = title;
        this.researcher = researcher;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getResearcher() { return researcher; }
    public void setResearcher(String researcher) { this.researcher = researcher; }

    public Date getStartDate() { return startDate; }
    public void setStartDate(Date startDate) { this.startDate = startDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<DataPoint> getDataPoints() { return dataPoints; }
    public void setDataPoints(List<DataPoint> dataPoints) { this.dataPoints = dataPoints; }

    public void addDataPoint(DataPoint point) {
        this.dataPoints.add(point);
    }

    @Override
    public String toString() {
        return title + " (" + researcher + ")";
    }
}