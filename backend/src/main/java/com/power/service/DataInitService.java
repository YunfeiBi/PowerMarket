package com.power.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.power.entity.*;
import com.power.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Random;

@Component
public class DataInitService implements CommandLineRunner {

    @Autowired
    private PowerLoadDataMapper loadDataMapper;
    @Autowired
    private ElectricityPriceMapper priceMapper;
    @Autowired
    private AnomalyRecordMapper anomalyMapper;
    @Autowired
    private MarketOverviewMapper overviewMapper;
    @Autowired
    private SysUserMapper userMapper;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // 初始化管理员账号
        initAdminUser();

        // 检查是否已有数据
        if (loadDataMapper.selectCount(null) > 0) {
            System.out.println("[INFO] 数据已存在，跳过初始化");
            return;
        }
        System.out.println("[INFO] 开始初始化模拟数据...");

        Random random = new Random(2026);
        String[] regions = {"华东", "华北", "华南", "华中", "西北", "东北"};
        LocalDateTime start = LocalDateTime.of(2025, 1, 1, 0, 0);

        // 生成30天的负荷数据（每小时一条，6个区域）
        for (int day = 0; day < 30; day++) {
            for (int hour = 0; hour < 24; hour++) {
                LocalDateTime time = start.plusDays(day).plusHours(hour);
                for (String region : regions) {
                    PowerLoadData load = new PowerLoadData();
                    load.setRecordTime(time);

                    double baseLoad = getBaseLoad(region);
                    double hourFactor = 1.0 + 0.35 * Math.sin((hour - 6) * Math.PI / 12);
                    double weekFactor = (time.getDayOfWeek().getValue() <= 5) ? 1.0 : 0.85;
                    double loadValue = baseLoad * hourFactor * weekFactor * (0.95 + random.nextDouble() * 0.1);

                    load.setLoadValue(BigDecimal.valueOf(loadValue).setScale(2, RoundingMode.HALF_UP));
                    load.setTemperature(BigDecimal.valueOf(5 + 20 * Math.sin(hour * Math.PI / 24) + random.nextDouble() * 5));
                    load.setHumidity(BigDecimal.valueOf(40 + random.nextDouble() * 40));
                    load.setWindSpeed(BigDecimal.valueOf(random.nextDouble() * 15));
                    load.setDayOfWeek(time.getDayOfWeek().getValue());
                    load.setIsHoliday(0);
                    load.setRegion(region);
                    load.setDataSource("模拟数据");
                    loadDataMapper.insert(load);
                }
            }

            // 每天生成电价数据
            for (int hour = 0; hour < 24; hour++) {
                LocalDateTime time = start.plusDays(day).plusHours(hour);
                for (String mt : new String[]{"DAY_AHEAD", "REAL_TIME"}) {
                    ElectricityPrice price = new ElectricityPrice();
                    price.setPriceTime(time);
                    double basePrice = mt.equals("DAY_AHEAD") ? 350 : 380;
                    double hourFactor = 1.0 + 0.4 * Math.sin((hour - 6) * Math.PI / 12);
                    price.setPrice(BigDecimal.valueOf(basePrice * hourFactor * (0.9 + random.nextDouble() * 0.2)).setScale(2, RoundingMode.HALF_UP));
                    price.setDemandValue(BigDecimal.valueOf(40000 + random.nextDouble() * 20000).setScale(2, RoundingMode.HALF_UP));
                    price.setSupplyValue(BigDecimal.valueOf(42000 + random.nextDouble() * 20000).setScale(2, RoundingMode.HALF_UP));
                    price.setMarketType(mt);
                    price.setRegion("华东");
                    priceMapper.insert(price);
                }
            }

            // 每天生成市场概览
            for (String region : regions) {
                MarketOverview overview = new MarketOverview();
                overview.setStatisticDate(start.plusDays(day));
                double baseLoad = getBaseLoad(region);
                overview.setTotalLoad(BigDecimal.valueOf(baseLoad * 24 * (0.9 + random.nextDouble() * 0.2)).setScale(2, RoundingMode.HALF_UP));
                overview.setAvgPrice(BigDecimal.valueOf(350 + random.nextDouble() * 100).setScale(2, RoundingMode.HALF_UP));
                overview.setPeakLoad(BigDecimal.valueOf(baseLoad * 1.4 * (0.95 + random.nextDouble() * 0.1)).setScale(2, RoundingMode.HALF_UP));
                overview.setValleyLoad(BigDecimal.valueOf(baseLoad * 0.6 * (0.9 + random.nextDouble() * 0.2)).setScale(2, RoundingMode.HALF_UP));
                overview.setTotalTrade(BigDecimal.valueOf(baseLoad * 20 * (0.8 + random.nextDouble() * 0.4)).setScale(2, RoundingMode.HALF_UP));
                overview.setRenewableRatio(BigDecimal.valueOf(15 + random.nextDouble() * 25).setScale(2, RoundingMode.HALF_UP));
                overview.setRegion(region);
                overviewMapper.insert(overview);
            }
        }

        // 生成异常记录
        String[] anomalyTypes = {"LOAD_SPIKE", "PRICE_SURGE", "DEMAND_DROP"};
        String[] severities = {"LOW", "MEDIUM", "HIGH", "CRITICAL"};
        String[] descriptions = {
            "负荷突增超过正常范围30%", "电价异常飙升", "需求量骤降",
            "区域用电量异常波动", "新能源出力不足导致缺口", "极端天气引起负荷异常"
        };

        for (int i = 0; i < 50; i++) {
            AnomalyRecord anomaly = new AnomalyRecord();
            anomaly.setAnomalyType(anomalyTypes[random.nextInt(anomalyTypes.length)]);
            anomaly.setAnomalyTime(start.plusDays(random.nextInt(30)).plusHours(random.nextInt(24)));
            anomaly.setAnomalyValue(BigDecimal.valueOf(50000 + random.nextDouble() * 30000).setScale(2, RoundingMode.HALF_UP));
            anomaly.setNormalRange(BigDecimal.valueOf(45000).setScale(2, RoundingMode.HALF_UP));
            anomaly.setDeviation(BigDecimal.valueOf(random.nextDouble() * 15000).setScale(2, RoundingMode.HALF_UP));
            anomaly.setSeverity(severities[random.nextInt(severities.length)]);
            anomaly.setRegion(regions[random.nextInt(regions.length)]);
            anomaly.setDescription(descriptions[random.nextInt(descriptions.length)]);
            anomaly.setIsHandled(random.nextDouble() > 0.4 ? 1 : 0);
            if (anomaly.getIsHandled() == 1) {
                anomaly.setHandledBy("admin");
                anomaly.setHandledTime(anomaly.getAnomalyTime().plusHours(random.nextInt(24)));
            }
            anomalyMapper.insert(anomaly);
        }

        System.out.println("[INFO] 模拟数据初始化完成！");
    }

    private void initAdminUser() {
        SysUser existAdmin = userMapper.selectOne(new QueryWrapper<SysUser>().eq("username", "admin"));
        if (existAdmin == null) {
            SysUser admin = new SysUser();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRealName("系统管理员");
            admin.setEmail("admin@power.com");
            admin.setRole("ADMIN");
            admin.setStatus(1);
            userMapper.insert(admin);
            System.out.println("[INFO] 管理员账号初始化完成 (admin/admin123)");
        }

        SysUser existUser = userMapper.selectOne(new QueryWrapper<SysUser>().eq("username", "user1"));
        if (existUser == null) {
            SysUser user = new SysUser();
            user.setUsername("user1");
            user.setPassword(passwordEncoder.encode("admin123"));
            user.setRealName("张三");
            user.setEmail("user1@power.com");
            user.setRole("USER");
            user.setStatus(1);
            userMapper.insert(user);
            System.out.println("[INFO] 普通用户账号初始化完成 (user1/admin123)");
        }
    }

    private double getBaseLoad(String region) {
        switch (region) {
            case "华东": return 55000;
            case "华北": return 48000;
            case "华南": return 52000;
            case "华中": return 38000;
            case "西北": return 25000;
            case "东北": return 30000;
            default: return 40000;
        }
    }
}
