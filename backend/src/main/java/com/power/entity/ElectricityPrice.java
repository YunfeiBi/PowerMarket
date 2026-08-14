package com.power.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("electricity_price")
public class ElectricityPrice {
    @TableId(type = IdType.AUTO)
    private Long id;
    private LocalDateTime priceTime;
    private BigDecimal price;           // 电价(元/MWh)
    private BigDecimal demandValue;     // 需求量
    private BigDecimal supplyValue;     // 供应量
    private String marketType;          // 市场类型: DAY_AHEAD, REAL_TIME
    private String region;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getPriceTime() {
        return priceTime;
    }

    public void setPriceTime(LocalDateTime priceTime) {
        this.priceTime = priceTime;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getDemandValue() {
        return demandValue;
    }

    public void setDemandValue(BigDecimal demandValue) {
        this.demandValue = demandValue;
    }

    public BigDecimal getSupplyValue() {
        return supplyValue;
    }

    public void setSupplyValue(BigDecimal supplyValue) {
        this.supplyValue = supplyValue;
    }

    public String getMarketType() {
        return marketType;
    }

    public void setMarketType(String marketType) {
        this.marketType = marketType;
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
