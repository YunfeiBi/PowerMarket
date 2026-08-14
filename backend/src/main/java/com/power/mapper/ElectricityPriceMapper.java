package com.power.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.power.entity.ElectricityPrice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface ElectricityPriceMapper extends BaseMapper<ElectricityPrice> {

    @Select("SELECT DATE_FORMAT(price_time, '%Y-%m-%d %H:00:00') as time, " +
            "AVG(price) as avgPrice, AVG(demand_value) as avgDemand, AVG(supply_value) as avgSupply " +
            "FROM electricity_price WHERE region = #{region} " +
            "AND price_time BETWEEN #{startTime} AND #{endTime} " +
            "GROUP BY DATE_FORMAT(price_time, '%Y-%m-%d %H:00:00') ORDER BY time")
    List<Map<String, Object>> getHourlyPrice(@Param("region") String region,
                                              @Param("startTime") String startTime,
                                              @Param("endTime") String endTime);
}
