package com.power.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("market_overview")
public class MarketOverview {
    @TableId(type = IdType.AUTO)
    private Long id;
    private LocalDateTime statisticDate;
    private BigDecimal totalLoad;
    private BigDecimal avgPrice;
    private BigDecimal peakLoad;
    private BigDecimal valleyLoad;
    private BigDecimal totalTrade;       // 总交易量
    private BigDecimal renewableRatio;   // 新能源占比
    private String region;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getStatisticDate() {
        return statisticDate;
    }

    public void setStatisticDate(LocalDateTime statisticDate) {
        this.statisticDate = statisticDate;
    }

    public BigDecimal getTotalLoad() {
        return totalLoad;
    }

    public void setTotalLoad(BigDecimal totalLoad) {
        this.totalLoad = totalLoad;
    }

    public BigDecimal getAvgPrice() {
        return avgPrice;
    }

    public void setAvgPrice(BigDecimal avgPrice) {
        this.avgPrice = avgPrice;
    }

    public BigDecimal getPeakLoad() {
        return peakLoad;
    }

    public void setPeakLoad(BigDecimal peakLoad) {
        this.peakLoad = peakLoad;
    }

    public BigDecimal getValleyLoad() {
        return valleyLoad;
    }

    public void setValleyLoad(BigDecimal valleyLoad) {
        this.valleyLoad = valleyLoad;
    }

    public BigDecimal getTotalTrade() {
        return totalTrade;
    }

    public void setTotalTrade(BigDecimal totalTrade) {
        this.totalTrade = totalTrade;
    }

    public BigDecimal getRenewableRatio() {
        return renewableRatio;
    }

    public void setRenewableRatio(BigDecimal renewableRatio) {
        this.renewableRatio = renewableRatio;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
