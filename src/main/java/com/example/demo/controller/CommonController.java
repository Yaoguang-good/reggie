package com.example.demo.controller;

import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** 用户端展示图片统一从这里读取。 */
@Slf4j
@RestController
@RequestMapping("/common")
public class CommonController {

    @Value("${reggie.path}")
    private String basePath;

    @GetMapping("/download")
    public void download(@RequestParam String name, HttpServletResponse response) throws IOException {
        if (name == null || name.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        // 只取文件名，避免路径穿越
        Path file = Paths.get(basePath).resolve(Paths.get(name).getFileName().toString());
        if (!Files.exists(file) || !Files.isRegularFile(file)) {
            log.warn("图片不存在: {}", file);
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String lowerName = file.getFileName().toString().toLowerCase();
        String contentType = lowerName.endsWith(".png") ? "image/png"
                : lowerName.endsWith(".jpeg") || lowerName.endsWith(".jpg") ? "image/jpeg"
                : lowerName.endsWith(".gif") ? "image/gif" : "application/octet-stream";
        response.setContentType(contentType);
        response.setContentLengthLong(Files.size(file));
        try (OutputStream outputStream = response.getOutputStream()) {
            Files.copy(file, outputStream);
        }
    }
}
