package com.research.services;

import com.research.models.DataPoint;
import java.util.List;
import java.util.Map;

public interface DataFilter {
    List<DataPoint> filter(List<DataPoint> data, Map<String, Object> criteria);
}