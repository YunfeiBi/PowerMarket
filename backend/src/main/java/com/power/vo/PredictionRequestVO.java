package com.power.vo;

import lombok.Data;

@Data
public class PredictionRequestVO {
    private String modelType;       // RANDOM_FOREST, LSTM, CNN
    private String predictionType;  // LOAD, PRICE, DEMAND
    private String region;
    private Integer hours;          // 预测未来多少小时
    private String startTime;
    private String endTime;
}
