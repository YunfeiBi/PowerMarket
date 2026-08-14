package com.power.controller;

import com.power.entity.PowerLoadData;
import com.power.service.DataService;
import com.power.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/data")
public class DataController {

    @Autowired
    private DataService dataService;

    // ======== 仪表盘 ========
    @GetMapping("/dashboard")
    public Result<?> getDashboard() {
        return dataService.getDashboard();
    }

    // ======== 负荷数据 ========
    @GetMapping("/load/list")
    public Result<?> getLoadData(@RequestParam(defaultValue = "1") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  @RequestParam(required = false) String region,
                                  @RequestParam(required = false) String startTime,
                                  @RequestParam(required = false) String endTime) {
        return dataService.getLoadData(page, size, region, startTime, endTime);
    }

    @PostMapping("/load/add")
    public Result<?> addLoadData(@RequestBody PowerLoadData data) {
        return dataService.addLoadData(data);
    }

    @DeleteMapping("/load/delete/{id}")
    public Result<?> deleteLoadData(@PathVariable Long id) {
        return dataService.deleteLoadData(id);
    }

    @GetMapping("/load/curve")
    public Result<?> getLoadCurve(@RequestParam String region,
                                   @RequestParam String startTime,
                                   @RequestParam String endTime) {
        return dataService.getLoadCurve(region, startTime, endTime);
    }

    // ======== 电价数据 ========
    @GetMapping("/price/list")
    public Result<?> getPriceData(@RequestParam(defaultValue = "1") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   @RequestParam(required = false) String region,
                                   @RequestParam(required = false) String marketType) {
        return dataService.getPriceData(page, size, region, marketType);
    }

    @GetMapping("/price/curve")
    public Result<?> getPriceCurve(@RequestParam String region,
                                    @RequestParam String startTime,
                                    @RequestParam String endTime) {
        return dataService.getPriceCurve(region, startTime, endTime);
    }

    // ======== 预测结果 ========
    @GetMapping("/prediction/list")
    public Result<?> getPredictions(@RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     @RequestParam(required = false) String modelType,
                                     @RequestParam(required = false) String predictionType) {
        return dataService.getPredictionResults(page, size, modelType, predictionType);
    }

    // ======== 异常记录 ========
    @GetMapping("/anomaly/list")
    public Result<?> getAnomalies(@RequestParam(defaultValue = "1") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   @RequestParam(required = false) String severity,
                                   @RequestParam(required = false) Integer isHandled) {
        return dataService.getAnomalyRecords(page, size, severity, isHandled);
    }

    @PutMapping("/anomaly/handle/{id}")
    public Result<?> handleAnomaly(@PathVariable Long id, @RequestParam String handledBy) {
        return dataService.handleAnomaly(id, handledBy);
    }

    @GetMapping("/anomaly/stats")
    public Result<?> getAnomalyStats() {
        return dataService.getAnomalyStats();
    }

    // ======== 市场概览 ========
    @GetMapping("/market/list")
    public Result<?> getMarketOverview(@RequestParam(defaultValue = "1") int page,
                                        @RequestParam(defaultValue = "10") int size,
                                        @RequestParam(required = false) String region) {
        return dataService.getMarketOverview(page, size, region);
    }

    // ======== 模型对比 ========
    @GetMapping("/model/comparison")
    public Result<?> getModelComparison() {
        return dataService.getModelComparison();
    }
}
