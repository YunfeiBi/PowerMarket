package com.power.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.power.entity.*;
import com.power.mapper.*;
import com.power.vo.DashboardVO;
import com.power.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class DataService {

    @Autowired
    private PowerLoadDataMapper loadDataMapper;
    @Autowired
    private ElectricityPriceMapper priceMapper;
    @Autowired
    private PredictionResultMapper predictionMapper;
    @Autowired
    private AnomalyRecordMapper anomalyMapper;
    @Autowired
    private MarketOverviewMapper overviewMapper;

    public Result<?> getDashboard() {
        DashboardVO vo = new DashboardVO();

        // 最新市场概览
        MarketOverview latest = overviewMapper.selectOne(
            new QueryWrapper<MarketOverview>().orderByDesc("statistic_date").last("LIMIT 1"));
        if (latest != null) {
            vo.setCurrentLoad(latest.getTotalLoad());
            vo.setAvgPrice(latest.getAvgPrice());
            vo.setPeakLoad(latest.getPeakLoad());
            vo.setTotalTrade(latest.getTotalTrade());
            vo.setRenewableRatio(latest.getRenewableRatio());
        }

        // 异常数量
        Long anomalyCount = anomalyMapper.selectCount(
            new QueryWrapper<AnomalyRecord>().eq("is_handled", 0));
        vo.setAnomalyCount(anomalyCount.intValue());

        // 预测准确率
        List<PredictionResult> verified = predictionMapper.selectList(
            new QueryWrapper<PredictionResult>().eq("status", 1).last("LIMIT 100"));
        if (!verified.isEmpty()) {
            double avgAccuracy = verified.stream()
                .filter(p -> p.getErrorRate() != null)
                .mapToDouble(p -> 100 - p.getErrorRate().doubleValue())
                .average().orElse(95.0);
            vo.setPredictionAccuracy(BigDecimal.valueOf(avgAccuracy).setScale(2, RoundingMode.HALF_UP));
        } else {
            vo.setPredictionAccuracy(BigDecimal.valueOf(96.5));
        }

        // 负荷趋势 - 基于数据库中最新数据的时间范围
        PowerLoadData latestLoad = loadDataMapper.selectOne(
            new QueryWrapper<PowerLoadData>().orderByDesc("record_time").last("LIMIT 1"));
        if (latestLoad != null) {
            String endTime = latestLoad.getRecordTime().toString();
            String startTime = latestLoad.getRecordTime().minusDays(7).toString();
            vo.setLoadTrend(loadDataMapper.getHourlyLoad("华东", startTime, endTime));
        }

        // 电价趋势 - 基于数据库中最新数据的时间范围
        ElectricityPrice latestPrice = priceMapper.selectOne(
            new QueryWrapper<ElectricityPrice>().orderByDesc("price_time").last("LIMIT 1"));
        if (latestPrice != null) {
            String endTime = latestPrice.getPriceTime().toString();
            String startTime = latestPrice.getPriceTime().minusDays(7).toString();
            vo.setPriceTrend(priceMapper.getHourlyPrice("华东", startTime, endTime));
        }

        // 区域分布
        vo.setRegionDistribution(loadDataMapper.getRegionDistribution());

        // 异常分布
        vo.setAnomalyDistribution(anomalyMapper.getTypeDistribution());

        // 模型对比
        vo.setModelComparison(predictionMapper.getModelComparison());

        return Result.ok(vo);
    }

    // 负荷数据CRUD
    public Result<?> getLoadData(int page, int size, String region, String startTime, String endTime) {
        Page<PowerLoadData> pageParam = new Page<>(page, size);
        QueryWrapper<PowerLoadData> wrapper = new QueryWrapper<>();
        if (region != null && !region.isEmpty()) wrapper.eq("region", region);
        if (startTime != null) wrapper.ge("record_time", startTime);
        if (endTime != null) wrapper.le("record_time", endTime);
        wrapper.orderByDesc("record_time");
        Page<PowerLoadData> result = loadDataMapper.selectPage(pageParam, wrapper);
        return Result.ok(result.getRecords(), result.getTotal());
    }

    public Result<?> addLoadData(PowerLoadData data) {
        loadDataMapper.insert(data);
        return Result.ok("添加成功");
    }

    public Result<?> deleteLoadData(Long id) {
        loadDataMapper.deleteById(id);
        return Result.ok("删除成功");
    }

    // 电价数据
    public Result<?> getPriceData(int page, int size, String region, String marketType) {
        Page<ElectricityPrice> pageParam = new Page<>(page, size);
        QueryWrapper<ElectricityPrice> wrapper = new QueryWrapper<>();
        if (region != null && !region.isEmpty()) wrapper.eq("region", region);
        if (marketType != null && !marketType.isEmpty()) wrapper.eq("market_type", marketType);
        wrapper.orderByDesc("price_time");
        Page<ElectricityPrice> result = priceMapper.selectPage(pageParam, wrapper);
        return Result.ok(result.getRecords(), result.getTotal());
    }

    // 预测结果
    public Result<?> getPredictionResults(int page, int size, String modelType, String predictionType) {
        Page<PredictionResult> pageParam = new Page<>(page, size);
        QueryWrapper<PredictionResult> wrapper = new QueryWrapper<>();
        if (modelType != null && !modelType.isEmpty()) wrapper.eq("model_type", modelType);
        if (predictionType != null && !predictionType.isEmpty()) wrapper.eq("prediction_type", predictionType);
        wrapper.orderByDesc("prediction_time");
        Page<PredictionResult> result = predictionMapper.selectPage(pageParam, wrapper);
        return Result.ok(result.getRecords(), result.getTotal());
    }

    // 异常记录
    public Result<?> getAnomalyRecords(int page, int size, String severity, Integer isHandled) {
        Page<AnomalyRecord> pageParam = new Page<>(page, size);
        QueryWrapper<AnomalyRecord> wrapper = new QueryWrapper<>();
        if (severity != null && !severity.isEmpty()) wrapper.eq("severity", severity);
        if (isHandled != null) wrapper.eq("is_handled", isHandled);
        wrapper.orderByDesc("anomaly_time");
        Page<AnomalyRecord> result = anomalyMapper.selectPage(pageParam, wrapper);
        return Result.ok(result.getRecords(), result.getTotal());
    }

    public Result<?> handleAnomaly(Long id, String handledBy) {
        AnomalyRecord record = anomalyMapper.selectById(id);
        if (record == null) return Result.fail("记录不存在");
        record.setIsHandled(1);
        record.setHandledBy(handledBy);
        record.setHandledTime(LocalDateTime.now());
        anomalyMapper.updateById(record);
        return Result.ok("处理成功");
    }

    // 市场概览
    public Result<?> getMarketOverview(int page, int size, String region) {
        Page<MarketOverview> pageParam = new Page<>(page, size);
        QueryWrapper<MarketOverview> wrapper = new QueryWrapper<>();
        if (region != null && !region.isEmpty()) wrapper.eq("region", region);
        wrapper.orderByDesc("statistic_date");
        Page<MarketOverview> result = overviewMapper.selectPage(pageParam, wrapper);
        return Result.ok(result.getRecords(), result.getTotal());
    }

    // 负荷曲线数据
    public Result<?> getLoadCurve(String region, String startTime, String endTime) {
        // 如果时间范围内无数据，自动回退到数据库中最新7天
        List<Map<String, Object>> data = loadDataMapper.getHourlyLoad(region, startTime, endTime);
        if ((data == null || data.isEmpty())) {
            PowerLoadData latest = loadDataMapper.selectOne(
                new QueryWrapper<PowerLoadData>().eq("region", region)
                    .orderByDesc("record_time").last("LIMIT 1"));
            if (latest != null) {
                endTime = latest.getRecordTime().toString();
                startTime = latest.getRecordTime().minusDays(7).toString();
                data = loadDataMapper.getHourlyLoad(region, startTime, endTime);
            }
        }
        return Result.ok(data);
    }

    // 电价曲线数据
    public Result<?> getPriceCurve(String region, String startTime, String endTime) {
        List<Map<String, Object>> data = priceMapper.getHourlyPrice(region, startTime, endTime);
        if ((data == null || data.isEmpty())) {
            ElectricityPrice latest = priceMapper.selectOne(
                new QueryWrapper<ElectricityPrice>().eq("region", region)
                    .orderByDesc("price_time").last("LIMIT 1"));
            if (latest != null) {
                endTime = latest.getPriceTime().toString();
                startTime = latest.getPriceTime().minusDays(7).toString();
                data = priceMapper.getHourlyPrice(region, startTime, endTime);
            }
        }
        return Result.ok(data);
    }

    // 模型对比
    public Result<?> getModelComparison() {
        List<Map<String, Object>> data = predictionMapper.getModelComparison();
        return Result.ok(data);
    }

    // 异常统计
    public Result<?> getAnomalyStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("severityDistribution", anomalyMapper.getSeverityDistribution());
        stats.put("typeDistribution", anomalyMapper.getTypeDistribution());
        Long total = anomalyMapper.selectCount(null);
        Long unhandled = anomalyMapper.selectCount(new QueryWrapper<AnomalyRecord>().eq("is_handled", 0));
        stats.put("total", total);
        stats.put("unhandled", unhandled);
        return Result.ok(stats);
    }
}
