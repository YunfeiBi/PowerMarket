package com.power.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.power.entity.PowerLoadData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface PowerLoadDataMapper extends BaseMapper<PowerLoadData> {

    @Select("SELECT DATE_FORMAT(record_time, '%Y-%m-%d %H:00:00') as time, " +
            "AVG(load_value) as avgLoad, MAX(load_value) as maxLoad, MIN(load_value) as minLoad " +
            "FROM power_load_data WHERE region = #{region} " +
            "AND record_time BETWEEN #{startTime} AND #{endTime} " +
            "GROUP BY DATE_FORMAT(record_time, '%Y-%m-%d %H:00:00') ORDER BY time")
    List<Map<String, Object>> getHourlyLoad(@Param("region") String region,
                                             @Param("startTime") String startTime,
                                             @Param("endTime") String endTime);

    @Select("SELECT region, AVG(load_value) as avgLoad, SUM(load_value) as totalLoad " +
            "FROM power_load_data GROUP BY region")
    List<Map<String, Object>> getRegionDistribution();
}
