package com.research.services;

import java.util.Map;
import java.util.List;

public interface ResearchAnalyzer {
    String getName();
    Map<String, Object> analyze(List<?> data);
}