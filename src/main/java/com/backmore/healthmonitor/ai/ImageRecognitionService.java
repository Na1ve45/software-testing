package com.backmore.healthmonitor.ai;

import com.backmore.healthmonitor.repository.FoodItemRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

@Service
public class ImageRecognitionService {
    private final String provider;
    private final String baiduApiKey;
    private final String baiduSecret;
    private final String aliyunApiKey;
    private final FoodItemRepository foodItemRepository;
    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient http = HttpClient.newHttpClient();
    private String baiduToken;
    private Instant baiduTokenExpireAt;

    public ImageRecognitionService(
            @Value("${ai.provider:}") String provider,
            @Value("${baidu.api.key:}") String baiduApiKey,
            @Value("${baidu.api.secret:}") String baiduSecret,
            @Value("${aliyun.api.key:}") String aliyunApiKey,
            FoodItemRepository foodItemRepository) {
        this.provider = provider == null ? "" : provider.trim().toLowerCase();
        this.baiduApiKey = baiduApiKey;
        this.baiduSecret = baiduSecret;
        this.aliyunApiKey = aliyunApiKey;
        this.foodItemRepository = foodItemRepository;
    }

    public Map<String, Object> estimateCalories(MultipartFile file) {
        if ("baidu".equals(provider) && configured(baiduApiKey) && configured(baiduSecret)) {
            try {
                return baiduDish(file);
            } catch (Exception e) {
                return sample(file.getOriginalFilename(), "调用失败");
            }
        }
        if ("aliyun".equals(provider) && configured(aliyunApiKey)) {
            try {
                return aliyunDish(file);
            } catch (Exception e) {
                return sample(file.getOriginalFilename(), "调用失败");
            }
        }
        return sample(file.getOriginalFilename(), "未配置外部服务");
    }

    private boolean configured(String v) {
        return v != null && !v.isBlank();
    }

    private Map<String, Object> sample(String filename, String note) {
        List<Map<String, Object>> items = new ArrayList<>();
        items.add(Map.of("name", "沙拉", "calories", 180));
        items.add(Map.of("name", "鸡胸肉", "calories", 220));
        int total = items.stream().mapToInt(i -> ((Number) i.get("calories")).intValue()).sum();
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("filename", filename);
        res.put("items", items);
        res.put("totalCalories", total);
        res.put("note", note);
        return res;
    }

    private Map<String, Object> aliyunDish(MultipartFile file) throws Exception {
        String mime = file.getContentType();
        if (mime == null || mime.isBlank()) mime = "image/jpeg";
        String base64 = Base64.getEncoder().encodeToString(file.getBytes());
        String dataUrl = "data:" + mime + ";base64," + base64;
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", "qwen-vl-plus");
        List<Object> messages = new ArrayList<>();
        Map<String, Object> sys = new LinkedHashMap<>();
        sys.put("role", "system");
        sys.put("content", "你是一名营养分析助手，只输出纯JSON数组，如 [{\"name\":\"菜名\",\"calories\":整数}]，不要其他文字。");
        messages.add(sys);
        Map<String, Object> user = new LinkedHashMap<>();
        user.put("role", "user");
        List<Object> content = new ArrayList<>();
        Map<String, Object> img = new LinkedHashMap<>();
        img.put("type", "image_url");
        img.put("image_url", Map.of("url", dataUrl));
        content.add(img);
        Map<String, Object> text = new LinkedHashMap<>();
        text.put("type", "text");
        text.put("text", "识别图片中的食物，估算每种菜的总卡路里，返回JSON数组元素包含name和calories（整数，单位kcal），只输出JSON。");
        content.add(text);
        user.put("content", content);
        messages.add(user);
        body.put("messages", messages);
        String json = mapper.writeValueAsString(body);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + aliyunApiKey)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        JsonNode root = mapper.readTree(resp.body());
        String contentStr = root.path("choices").path(0).path("message").path("content").asText("");
        List<Map<String, Object>> items = new ArrayList<>();
        double total = 0;
        String jsonArr = extractJsonArray(contentStr);
        if (jsonArr != null) {
            JsonNode arr = mapper.readTree(jsonArr);
            if (arr.isArray()) {
                for (JsonNode n : arr) {
                    String name = n.path("name").asText("");
                    int cal = n.path("calories").asInt(0);
                    if (cal <= 0) {
                        double est = estimateFromFoodItem(name);
                        cal = (int) Math.round(est > 0 ? est : 200);
                    }
                    items.add(Map.of("name", name, "calories", cal));
                    total += cal;
                }
            }
        }
        if (items.isEmpty()) {
            return sample(file.getOriginalFilename(), "识别结果为空或非JSON，返回示例");
        }
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("filename", file.getOriginalFilename());
        res.put("items", items);
        res.put("totalCalories", (int) Math.round(total));
        res.put("note", "由阿里云通义千问估算");
        return res;
    }

    private String extractJsonArray(String s) {
        if (s == null) return null;
        int start = s.indexOf('[');
        int end = s.lastIndexOf(']');
        if (start >= 0 && end > start) {
            return s.substring(start, end + 1);
        }
        return null;
    }

    private Map<String, Object> baiduDish(MultipartFile file) throws Exception {
        ensureBaiduToken();
        String base64 = Base64.getEncoder().encodeToString(file.getBytes());
        String payload = "image=" + URLEncoder.encode(base64, StandardCharsets.UTF_8) + "&top_num=5";
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("https://aip.baidubce.com/rest/2.0/image-classify/v2/dish?access_token=" + baiduToken))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();
        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        JsonNode root = mapper.readTree(resp.body());
        List<Map<String, Object>> items = new ArrayList<>();
        double total = 0;
        if (root.has("result") && root.get("result").isArray()) {
            for (JsonNode n : root.get("result")) {
                String name = n.path("name").asText("");
                String calStr = n.path("calorie").asText(""); // 可能为“xxx 千卡/100g”
                double c = parseCalories(calStr);
                if (c <= 0) {
                    c = estimateFromFoodItem(name);
                }
                if (c <= 0) {
                    c = 200;
                }
                items.add(Map.of("name", name, "calories", (int) Math.round(c)));
                total += c;
            }
        }
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("filename", file.getOriginalFilename());
        res.put("items", items);
        res.put("totalCalories", (int) Math.round(total));
        res.put("note", "由百度菜品识别估算");
        return res;
    }

    private double parseCalories(String s) {
        if (s == null) return 0;
        String digits = s.replaceAll("[^0-9.]", " ");
        String[] parts = digits.trim().split("\\s+");
        if (parts.length == 0) return 0;
        try {
            double v = Double.parseDouble(parts[0]);
            if (s.contains("100")) {
                return v * 2;
            }
            return v;
        } catch (Exception e) {
            return 0;
        }
    }

    private double estimateFromFoodItem(String name) {
        return foodItemRepository.findByNameIgnoreCase(name)
                .map(fi -> {
                    if (fi.getUnitName() != null && fi.getUnitName().contains("克")) {
                        return fi.getCaloriesPerUnit() * 200.0;
                    } else {
                        return fi.getCaloriesPerUnit();
                    }
                })
                .orElse(0.0);
    }

    private void ensureBaiduToken() throws Exception {
        if (baiduToken != null && baiduTokenExpireAt != null && Instant.now().isBefore(baiduTokenExpireAt)) {
            return;
        }
        String url = "https://aip.baidubce.com/oauth/2.0/token?grant_type=client_credentials&client_id="
                + URLEncoder.encode(baiduApiKey, StandardCharsets.UTF_8)
                + "&client_secret="
                + URLEncoder.encode(baiduSecret, StandardCharsets.UTF_8);
        HttpRequest req = HttpRequest.newBuilder().uri(URI.create(url)).POST(HttpRequest.BodyPublishers.ofString("")).build();
        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        JsonNode root = mapper.readTree(resp.body());
        String token = root.path("access_token").asText(null);
        int ttl = root.path("expires_in").asInt(0);
        if (token == null) throw new IllegalStateException("获取百度token失败");
        baiduToken = token;
        baiduTokenExpireAt = Instant.now().plusSeconds(Math.max(ttl - 60, 60));
    }
}
