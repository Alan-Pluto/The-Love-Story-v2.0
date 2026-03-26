package com.lovestory.controller.site;

import com.lovestory.common.response.ApiResponse;
import com.lovestory.dto.SiteAiChatRequest;
import com.lovestory.service.AiChatService;
import com.lovestory.service.TempAiAttachmentService;
import com.lovestory.vo.SiteAiChatVO;
import com.lovestory.vo.SiteAiUploadVO;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/site/ai")
/**
 * 站点侧 AI 对话与附件接口。
 *
 * 提供三个能力：
 * 1) 对话请求转发；
 * 2) 临时附件上传；
 * 3) 通过 fileId 读取临时附件。
 */
public class SiteAiController {

    private final AiChatService aiChatService;
    private final TempAiAttachmentService tempAiAttachmentService;

    /**
     * 构造站点 AI 控制器。
     *
     * @param aiChatService AI 对话服务
     * @param tempAiAttachmentService 临时附件服务
     */
    public SiteAiController(AiChatService aiChatService, TempAiAttachmentService tempAiAttachmentService) {
        this.aiChatService = aiChatService;
        this.tempAiAttachmentService = tempAiAttachmentService;
    }

    /**
     * 处理 AI 聊天请求。
     *
     * 对话结束后会尝试清理本次请求绑定的临时附件。
     *
     * @param request 聊天请求体
     * @return AI 回复内容
     */
    @PostMapping("/chat")
    public ApiResponse<SiteAiChatVO> chat(@Valid @RequestBody SiteAiChatRequest request) {
        try {
            String reply = aiChatService.chat(request);
            return ApiResponse.success(new SiteAiChatVO(reply));
        } finally {
            tempAiAttachmentService.deleteByIds(request.getAttachmentIds());
        }
    }

    /**
     * 上传 AI 临时附件。
     *
     * @param file 上传文件
     * @return 上传结果（包含可访问 fileId 与 URL）
     */
    @PostMapping("/upload")
    public ApiResponse<SiteAiUploadVO> upload(@RequestParam("file") MultipartFile file) {
        SiteAiUploadVO result = tempAiAttachmentService.save(file);
        return ApiResponse.success(result);
    }

    /**
     * 按 fileId 获取临时附件内容。
     *
     * @param fileId 临时附件 ID
     * @return 可直接内联展示的资源响应
     */
    @GetMapping("/files/{fileId}")
    public ResponseEntity<Resource> getFile(@PathVariable String fileId) {
        TempAiAttachmentService.LoadedAttachment attachment = tempAiAttachmentService.load(fileId);
        ContentDisposition disposition = ContentDisposition.inline()
            .filename(attachment.getFileName(), StandardCharsets.UTF_8)
            .build();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(attachment.getContentType()))
            .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(attachment.getResource());
    }
}
