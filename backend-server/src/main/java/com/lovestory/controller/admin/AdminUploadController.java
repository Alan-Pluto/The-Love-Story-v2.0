package com.lovestory.controller.admin;

import com.lovestory.common.response.ApiResponse;
import com.lovestory.service.OssUploadService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/upload")
/**
 * 文件总结：
 * 后台上传控制器，提供图片与通用文件上传入口。
 */
public class AdminUploadController {

    private final OssUploadService ossUploadService;

    /**
     * 构造上传控制器并注入对象存储上传服务。
     */
    public AdminUploadController(OssUploadService ossUploadService) {
        this.ossUploadService = ossUploadService;
    }

    /**
     * 上传图片文件并返回可访问地址。
     */
    @PostMapping("/image")
    public ApiResponse<String> uploadImage(@RequestParam("file") MultipartFile file) {
        return ApiResponse.success(ossUploadService.uploadImage(file));
    }

    /**
     * 上传普通文件并返回可访问地址。
     */
    @PostMapping("/file")
    public ApiResponse<String> uploadFile(@RequestParam("file") MultipartFile file) {
        return ApiResponse.success(ossUploadService.uploadFile(file));
    }
}
