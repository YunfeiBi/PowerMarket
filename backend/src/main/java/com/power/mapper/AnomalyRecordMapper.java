package com.power.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.power.entity.AnomalyRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface AnomalyRecordMapper extends BaseMapper<AnomalyRecord> {

    @Select("SELECT severity, COUNT(*) as cnt FROM anomaly_record GROUP BY severity")
    List<Map<String, Object>> getSeverityDistribution();

    @Select("SELECT anomaly_type, COUNT(*) as cnt FROM anomaly_record GROUP BY anomaly_type")
    List<Map<String, Object>> getTypeDistribution();
}
