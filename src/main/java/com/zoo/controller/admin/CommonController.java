package com.zoo.controller.admin;


import com.alibaba.dashscope.exception.NoApiKeyException;
import com.alibaba.dashscope.exception.UploadFileException;
import com.zoo.result.Result;
import com.zoo.utils.AliOssUtil;
import com.zoo.utils.ImageRecognizeUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

@RestController
@Slf4j
@Tag(name = "通用接口")
@RequestMapping("/admin/common")
public class CommonController {

    private static final String TENCENT_SUGGESTION_URL = "https://apis.map.qq.com/ws/place/v1/suggestion";

    @Autowired
    private AliOssUtil aliOssUtil;

    @Resource
    private ImageRecognizeUtil imageRecognizeUtil;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${zoo.tencent-map.key:}")
    private String tencentMapKey;

    /**
     * 文件上传
     * @param file
     * @return
     */
    @PostMapping("/upload")
    @Operation(summary = "文件上传")
    public Result<String> upload(MultipartFile file){
        log.info("文件上传：{}",file);
        try {
            //原始文件名
            String originalFilename = file.getOriginalFilename();
            //截取原始文件的后缀
            String extension=originalFilename.substring(originalFilename.lastIndexOf("."));
            //构造新文件名称
            String objectName= UUID.randomUUID().toString()+extension;
            //文件的请求路径
            String filePath=aliOssUtil.upload(file.getBytes(),objectName);
            return Result.success(filePath);
        } catch (IOException e) {
            log.error("文件上传失败：{}",e);
        }
        return Result.error("文件上传失败");
    }

    /**
     * 腾讯地图地点关键词搜索（后端代理，避免前端 CORS）
     */
    @GetMapping("/map/suggestion")
    @Operation(summary = "地图地点关键词搜索")
    public Result<Map> mapSuggestion(
            @RequestParam String keyword,
            @RequestParam(required = false, defaultValue = "全国") String region) {
        if (tencentMapKey == null || tencentMapKey.isEmpty()) {
            log.warn("腾讯地图 key 未配置");
            return Result.error("地图服务未配置");
        }
        try {
            String url = TENCENT_SUGGESTION_URL + "?keyword=" + URLEncoder.encode(keyword, StandardCharsets.UTF_8)
                    + "&region=" + URLEncoder.encode(region, StandardCharsets.UTF_8)
                    + "&key=" + URLEncoder.encode(tencentMapKey, StandardCharsets.UTF_8);
            var client = java.net.http.HttpClient.newHttpClient();
            var request = java.net.http.HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();
            var response = client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            String body = response.body();
            Map<String, Object> parsed = objectMapper.readValue(body, new TypeReference<Map<String, Object>>() {});
            return Result.success(parsed);
        } catch (Exception e) {
            log.error("地图地点搜索失败: {}", e.getMessage());
            return Result.error("搜索失败: " + e.getMessage());
        }
    }

    @PostMapping("/recognize")
    @Operation(summary = "图片识别")
    public Result<String> recognize(MultipartFile file){
        log.info("图片识别：{}",file);
        try {
            //原始文件名
            String originalFilename = file.getOriginalFilename();
            //截取原始文件的后缀
            String extension=originalFilename.substring(originalFilename.lastIndexOf("."));
            //构造新文件名称
            String objectName= UUID.randomUUID().toString()+extension;
            //文件的请求路径
            String filePath=aliOssUtil.upload(file.getBytes(),objectName);
            String animal = imageRecognizeUtil.recognize(filePath, "图中是什么动物");
            return Result.success(animal);
        } catch (Exception e) {
            log.error("图片识别失败：{}",e);
        }
        return Result.error("图片识别失败");
    }
}
