package com.research.services;

import com.research.models.DataPoint;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DataFilterService implements DataFilter {

    @Override
    public List<DataPoint> filter(List<DataPoint> data, Map<String, Object> criteria) {
        List<DataPoint> result = new ArrayList<>();

        for (DataPoint point : data) {
            boolean matches = true;

            if (criteria.containsKey("category")) {
                if (!point.getCategory().equals(criteria.get("category"))) {
                    matches = false;
                }
            }

            if (criteria.containsKey("minValue")) {
                double minValue = (Double) criteria.get("minValue");
                if (point.getValue() < minValue) {
                    matches = false;
                }
            }

            if (criteria.containsKey("maxValue")) {
                double maxValue = (Double) criteria.get("maxValue");
                if (point.getValue() > maxValue) {
                    matches = false;
                }
            }

            if (matches) {
                result.add(point);
            }
        }

        return result;
    }
}