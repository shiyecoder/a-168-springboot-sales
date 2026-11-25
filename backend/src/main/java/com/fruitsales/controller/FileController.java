package com.fruitsales.controller;

import com.fruitsales.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传下载控制器
 * 提供文件上传和下载接口，文件存储在服务器指定目录
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    /** 文件上传存储路径（从配置文件读取） */
    @Value("${file.upload.path}")
    private String uploadPath;

    /**
     * 文件上传接口
     * 接收前端上传的文件，使用UUID重命名后保存到指定目录
     *
     * @param file 上传的文件
     * @return 上传结果，包含文件访问URL
     */
    @PostMapping("/upload")
    public Result<?> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }
        try {
            // 获取原始文件名和后缀
            String originalFilename = file.getOriginalFilename();
            String suffix = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            // 使用UUID生成新文件名，避免重名冲突
            String newFilename = UUID.randomUUID().toString().replace("-", "") + suffix;

            // 确保上传目录存在
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // 保存文件到指定路径
            File destFile = new File(uploadPath + newFilename);
            file.transferTo(destFile);

            // 返回文件访问路径
            Map<String, String> data = new HashMap<>();
            data.put("url", "/uploads/" + newFilename);
            data.put("filename", newFilename);
            data.put("originalFilename", originalFilename);
            return Result.success(data);
        } catch (IOException e) {
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 文件预览接口
     * 根据文件路径在浏览器中预览文件（用于头像、商品图片等展示）
     *
     * @param path 文件访问路径（如 /uploads/xxx.jpg）
     * @param response HTTP响应对象
     */
    @GetMapping("/preview")
    public void preview(@RequestParam String path, HttpServletResponse response) {
        // 从路径中提取文件名
        String filename = path;
        if (path.contains("/")) {
            filename = path.substring(path.lastIndexOf("/") + 1);
        }
        File file = new File(uploadPath + filename);
        if (!file.exists()) {
            response.setStatus(404);
            return;
        }
        // 根据文件后缀设置Content-Type
        String suffix = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        switch (suffix) {
            case "jpg": case "jpeg": response.setContentType("image/jpeg"); break;
            case "png": response.setContentType("image/png"); break;
            case "gif": response.setContentType("image/gif"); break;
            case "webp": response.setContentType("image/webp"); break;
            default: response.setContentType("application/octet-stream");
        }
        try (InputStream in = new FileInputStream(file);
             OutputStream out = response.getOutputStream()) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
            out.flush();
        } catch (IOException e) {
            response.setStatus(500);
        }
    }

    /**
     * 文件下载接口
     * 根据文件名从服务器目录下载文件
     *
     * @param filename 文件名
     * @param response HTTP响应对象
     */
    @GetMapping("/download/{filename}")
    public void download(@PathVariable String filename, HttpServletResponse response) {
        File file = new File(uploadPath + filename);
        if (!file.exists()) {
            response.setStatus(404);
            return;
        }
        // 设置响应头，指定为文件下载
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=" + filename);
        response.setContentLength((int) file.length());

        // 读取文件并写入响应输出流
        try (InputStream in = new FileInputStream(file);
             OutputStream out = response.getOutputStream()) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
            out.flush();
        } catch (IOException e) {
            response.setStatus(500);
        }
    }
}
