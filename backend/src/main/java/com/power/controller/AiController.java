package com.power.controller;

import com.power.service.AiService;
import com.power.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    @Autowired
    private AiService aiService;

    @PostMapping("/suggestion")
    public Result<String> getSuggestion(@RequestBody Map<String, Object> predictionData) {
        String suggestion = aiService.getAiSuggestion(predictionData);
        return Result.ok(suggestion);
    }
}
