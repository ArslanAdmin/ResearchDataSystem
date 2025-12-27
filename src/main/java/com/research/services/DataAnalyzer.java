package com.research.services;

import com.research.models.AnalysisResult;
import com.research.models.DataPoint;
import java.util.List;

public interface DataAnalyzer {
    AnalysisResult analyze(List<DataPoint> data);
    String getName();
}