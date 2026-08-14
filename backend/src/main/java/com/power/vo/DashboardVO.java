package com.power.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class DashboardVO {
    private BigDecimal currentLoad;
    private BigDecimal avgPrice;
    private BigDecimal peakLoad;
    private BigDecimal totalTrade;
    private BigDecimal renewableRatio;
    private Integer anomalyCount;
    private BigDecimal predictionAccuracy;

    private List<Map<String, Object>> loadTrend;
    private List<Map<String, Object>> priceTrend;
    private List<Map<String, Object>> regionDistribution;
    private List<Map<String, Object>> anomalyDistribution;
    private List<Map<String, Object>> modelComparison;
}
