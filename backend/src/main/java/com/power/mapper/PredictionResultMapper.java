package com.power.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.power.entity.PredictionResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface PredictionResultMapper extends BaseMapper<PredictionResult> {

    @Select("SELECT model_type, AVG(error_rate) as avgError, AVG(mae) as avgMae, AVG(rmse) as avgRmse, COUNT(*) as cnt " +
            "FROM prediction_result WHERE status = 1 GROUP BY model_type")
    List<Map<String, Object>> getModelComparison();
}
