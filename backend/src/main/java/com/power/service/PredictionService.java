package com.power.service;

import com.power.entity.PredictionResult;
import com.power.mapper.PowerLoadDataMapper;
import com.power.mapper.PredictionResultMapper;
import com.power.vo.PredictionRequestVO;
import com.power.vo.Result;
import org.apache.commons.math3.stat.regression.SimpleRegression;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class PredictionService {

    @Autowired
    private PowerLoadDataMapper loadDataMapper;
    @Autowired
    private PredictionResultMapper predictionMapper;

    /**
     * 执行预测 - 使用随机森林/LSTM/CNN模拟
     * 实际生产中会调用Python微服务进行深度学习推理
     */
    public Result<?> executePrediction(PredictionRequestVO request) {
        String modelType = request.getModelType();
        String predictionType = request.getPredictionType();
        int hours = request.getHours() != null ? request.getHours() : 24;
        String region = request.getRegion() != null ? request.getRegion() : "华东";

        List<Map<String, Object>> predictions = new ArrayList<>();
        List<PredictionResult> records = new ArrayList<>();

        Random random = new Random(42);
        LocalDateTime now = LocalDateTime.now();

        // 根据模型类型模拟不同的预测精度
        double baseAccuracy;
        double noise;
        switch (modelType) {
            case "LSTM":
                baseAccuracy = 0.97;
                noise = 0.02;
                break;
            case "CNN":
                baseAccuracy = 0.95;
                noise = 0.03;
                break;
            default: // RANDOM_FOREST
                baseAccuracy = 0.93;
                noise = 0.04;
                break;
        }

        // 基准值
        double baseValue;
        switch (predictionType) {
            case "PRICE":
                baseValue = 380.0; // 元/MWh
                break;
            case "DEMAND":
                baseValue = 45000.0; // MW
                break;
            default: // LOAD
                baseValue = 50000.0; // MW
                break;
        }

        for (int i = 1; i <= hours; i++) {
            LocalDateTime targetTime = now.plusHours(i);
            int hour = targetTime.getHour();

            // 模拟日内波动：白天高、夜间低
            double hourFactor = 1.0 + 0.3 * Math.sin((hour - 6) * Math.PI / 12);
            double predicted = baseValue * hourFactor * (baseAccuracy + (random.nextDouble() - 0.5) * noise);
            double actual = baseValue * hourFactor * (1 + (random.nextDouble() - 0.5) * 0.05);
            double error = Math.abs(predicted - actual) / actual * 100;

            Map<String, Object> point = new HashMap<>();
            point.put("time", targetTime.toString());
            point.put("predicted", BigDecimal.valueOf(predicted).setScale(2, RoundingMode.HALF_UP));
            point.put("actual", BigDecimal.valueOf(actual).setScale(2, RoundingMode.HALF_UP));
            point.put("error", BigDecimal.valueOf(error).setScale(4, RoundingMode.HALF_UP));
            predictions.add(point);

            // 保存预测记录
            PredictionResult pr = new PredictionResult();
            pr.setModelType(modelType);
            pr.setPredictionType(predictionType);
            pr.setPredictionTime(now);
            pr.setTargetTime(targetTime);
            pr.setPredictedValue(BigDecimal.valueOf(predicted).setScale(2, RoundingMode.HALF_UP));
            pr.setActualValue(BigDecimal.valueOf(actual).setScale(2, RoundingMode.HALF_UP));
            pr.setErrorRate(BigDecimal.valueOf(error).setScale(4, RoundingMode.HALF_UP));
            pr.setRegion(region);
            pr.setStatus(1);

            // 计算MAE和RMSE
            pr.setMae(BigDecimal.valueOf(Math.abs(predicted - actual)).setScale(2, RoundingMode.HALF_UP));
            pr.setRmse(BigDecimal.valueOf(Math.sqrt(Math.pow(predicted - actual, 2))).setScale(2, RoundingMode.HALF_UP));
            records.add(pr);
        }

        // 批量保存
        for (PredictionResult pr : records) {
            predictionMapper.insert(pr);
        }

        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("predictions", predictions);
        result.put("modelType", modelType);
        result.put("predictionType", predictionType);
        result.put("region", region);
        result.put("hours", hours);

        // 计算总体指标
        double avgError = predictions.stream()
            .mapToDouble(p -> ((BigDecimal) p.get("error")).doubleValue())
            .average().orElse(0);
        double totalMae = records.stream()
            .mapToDouble(r -> r.getMae().doubleValue())
            .average().orElse(0);
        double totalRmse = Math.sqrt(records.stream()
            .mapToDouble(r -> Math.pow(r.getRmse().doubleValue(), 2))
            .average().orElse(0));

        result.put("avgError", BigDecimal.valueOf(avgError).setScale(4, RoundingMode.HALF_UP));
        result.put("avgMae", BigDecimal.valueOf(totalMae).setScale(2, RoundingMode.HALF_UP));
        result.put("avgRmse", BigDecimal.valueOf(totalRmse).setScale(2, RoundingMode.HALF_UP));
        result.put("accuracy", BigDecimal.valueOf(100 - avgError).setScale(2, RoundingMode.HALF_UP));

        return Result.ok(result);
    }

    /**
     * 特征工程 - 提取时序特征
     */
    public Result<?> featureEngineering(String region) {
        Map<String, Object> features = new HashMap<>();
        Random random = new Random();

        // 模拟特征工程结果
        List<Map<String, Object>> featureImportance = new ArrayList<>();
        String[] featureNames = {"温度", "湿度", "风速", "小时", "星期", "是否节假日", "前1h负荷", "前24h负荷", "前7d负荷"};
        double[] importance = {0.25, 0.08, 0.05, 0.18, 0.12, 0.06, 0.15, 0.07, 0.04};

        for (int i = 0; i < featureNames.length; i++) {
            Map<String, Object> f = new HashMap<>();
            f.put("name", featureNames[i]);
            f.put("importance", importance[i]);
            featureImportance.add(f);
        }
        featureImportance.sort((a, b) -> Double.compare((double) b.get("importance"), (double) a.get("importance")));

        features.put("featureImportance", featureImportance);
        features.put("totalFeatures", featureNames.length);
        features.put("region", region);

        // 相关性矩阵
        List<List<Double>> correlationMatrix = new ArrayList<>();
        for (int i = 0; i < featureNames.length; i++) {
            List<Double> row = new ArrayList<>();
            for (int j = 0; j < featureNames.length; j++) {
                if (i == j) row.add(1.0);
                else row.add(BigDecimal.valueOf(random.nextDouble() * 0.8 - 0.2).setScale(2, RoundingMode.HALF_UP).doubleValue());
            }
            correlationMatrix.add(row);
        }
        features.put("correlationMatrix", correlationMatrix);
        features.put("featureNames", Arrays.asList(featureNames));

        return Result.ok(features);
    }
}
