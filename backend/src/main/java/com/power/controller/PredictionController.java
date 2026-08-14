package com.power.controller;

import com.power.service.PredictionService;
import com.power.vo.PredictionRequestVO;
import com.power.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prediction")
public class PredictionController {

    @Autowired
    private PredictionService predictionService;

    @PostMapping("/execute")
    public Result<?> executePrediction(@RequestBody PredictionRequestVO request) {
        return predictionService.executePrediction(request);
    }

    @GetMapping("/features")
    public Result<?> featureEngineering(@RequestParam(defaultValue = "华东") String region) {
        return predictionService.featureEngineering(region);
    }
}
