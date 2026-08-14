package com.power.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("anomaly_record")
public class AnomalyRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String anomalyType;         // LOAD_SPIKE, PRICE_SURGE, DEMAND_DROP
    private LocalDateTime anomalyTime;
    private BigDecimal anomalyValue;
    private BigDecimal normalRange;
    private BigDecimal deviation;
    private String severity;            // LOW, MEDIUM, HIGH, CRITICAL
    private String region;
    private String description;
    private Integer isHandled;          // 0-未处理 1-已处理
    private String handledBy;
    private LocalDateTime handledTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAnomalyType() {
        return anomalyType;
    }

    public void setAnomalyType(String anomalyType) {
        this.anomalyType = anomalyType;
    }

    public LocalDateTime getAnomalyTime() {
        return anomalyTime;
    }

    public void setAnomalyTime(LocalDateTime anomalyTime) {
        this.anomalyTime = anomalyTime;
    }

    public BigDecimal getAnomalyValue() {
        return anomalyValue;
    }

    public void setAnomalyValue(BigDecimal anomalyValue) {
        this.anomalyValue = anomalyValue;
    }

    public BigDecimal getNormalRange() {
        return normalRange;
    }

    public void setNormalRange(BigDecimal normalRange) {
        this.normalRange = normalRange;
    }

    public BigDecimal getDeviation() {
        return deviation;
    }

    public void setDeviation(BigDecimal deviation) {
        this.deviation = deviation;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getIsHandled() {
        return isHandled;
    }

    public void setIsHandled(Integer isHandled) {
        this.isHandled = isHandled;
    }

    public String getHandledBy() {
        return handledBy;
    }

    public void setHandledBy(String handledBy) {
        this.handledBy = handledBy;
    }

    public LocalDateTime getHandledTime() {
        return handledTime;
    }

    public void setHandledTime(LocalDateTime handledTime) {
        this.handledTime = handledTime;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
