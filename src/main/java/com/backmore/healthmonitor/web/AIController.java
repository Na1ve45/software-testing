/**
 * 图片识别占位接口：接收饮食图片并返回估算结果（可对接外部API）
 */
package com.backmore.healthmonitor.web;

import com.backmore.healthmonitor.ai.ImageRecognitionService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AIController {
    private final ImageRecognitionService imageRecognitionService;

    public AIController(ImageRecognitionService imageRecognitionService) {
        this.imageRecognitionService = imageRecognitionService;
    }

    @PostMapping("/estimate-calories")
    public Map<String, Object> estimate(@RequestParam("file") MultipartFile file) {
        return imageRecognitionService.estimateCalories(file);
    }
}
