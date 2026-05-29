package org.example.campustrade.controller;

import org.example.campustrade.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * ClassName: UploadController
 *
 * @Author 高宇
 * @Create 2026/5/27 21:46
 * @Version 1.0
 */
@RestController
@RequestMapping("/upload")
public class UploadController {

    @Value("${upload.path}")
    private String uploadPath;

    @Value("${upload.url-prefix}")
    private String urlPrefix;

    @PostMapping("/image")
    public Result upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("文件为空");
        }

        // 创建目录
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 生成文件名
        String originalName = file.getOriginalFilename();
        String suffix = originalName.substring(originalName.lastIndexOf("."));
        String newName = UUID.randomUUID().toString().replace("-", "") + suffix;

        // 保存文件
        try {
            file.transferTo(new File(uploadPath + newName));
            return Result.success(urlPrefix + newName);
        } catch (IOException e) {
            return Result.error("上传失败：" + e.getMessage());
        }
    }
}