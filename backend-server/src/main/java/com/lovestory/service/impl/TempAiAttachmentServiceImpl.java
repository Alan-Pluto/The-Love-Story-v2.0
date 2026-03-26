package com.lovestory.service.impl;

import com.lovestory.common.exception.BusinessException;
import com.lovestory.config.AiProperties;
import com.lovestory.service.TempAiAttachmentService;
import com.lovestory.vo.SiteAiUploadVO;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
/**
 * 临时 AI 附件服务实现。
 *
 * 该实现负责：
 * 1) 初始化临时文件目录；
 * 2) 接收并落盘用户上传的临时附件；
 * 3) 通过 fileId 回查可读资源；
 * 4) 在过期或显式删除时清理磁盘与内存索引。
 */
public class TempAiAttachmentServiceImpl implements TempAiAttachmentService {

    private static final long MAX_FILE_SIZE = 20L * 1024 * 1024;

    private final AiProperties aiProperties;
    private final Map<String, TempFileMeta> cache = new ConcurrentHashMap<>();
    private Path rootDir;

    /**
     * 构造临时附件服务并注入 AI 配置。
     *
     * @param aiProperties AI 相关配置（含临时目录、TTL、清理周期）
     */
    public TempAiAttachmentServiceImpl(AiProperties aiProperties) {
        this.aiProperties = aiProperties;
    }

    /**
     * 启动时初始化临时文件根目录。
     *
     * 当配置未指定目录时，默认使用系统临时目录下的 love-story-ai-temp。
     */
    @PostConstruct
    public void init() {
        String uploadDir = aiProperties.getTempUploadDir();
        if (!StringUtils.hasText(uploadDir)) {
            uploadDir = System.getProperty("java.io.tmpdir") + "/love-story-ai-temp";
        }
        rootDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(rootDir);
        } catch (IOException ex) {
            throw new BusinessException("创建临时附件目录失败: " + ex.getMessage());
        }
    }

    /**
        * 保存上传的临时附件并返回前端可用元数据。
        *
        * @param file 上传文件
        * @return 上传结果（fileId、访问 URL、类型与过期时间）
     */
        @Override
    public SiteAiUploadVO save(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的文件");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException("文件大小不能超过20MB");
        }

        String originalFilename = StringUtils.hasText(file.getOriginalFilename())
                ? file.getOriginalFilename().trim()
                : "unknown";

        String contentType = StringUtils.hasText(file.getContentType())
                ? file.getContentType().trim()
                : "application/octet-stream";

        String fileType = contentType.startsWith("image/") ? "image" : "file";
        String fileId = UUID.randomUUID().toString().replace("-", "");
        String extension = extractExtension(originalFilename);
        long expireAt = Instant.now().toEpochMilli() + Math.max(60, aiProperties.getTempFileTtlSeconds()) * 1000L;

        Path targetPath = rootDir.resolve(fileId + extension);
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new BusinessException("临时文件保存失败: " + ex.getMessage());
        }

        cache.put(fileId, new TempFileMeta(originalFilename, contentType, targetPath, expireAt));

        return new SiteAiUploadVO(
                fileId,
                originalFilename,
                "/api/site/ai/files/" + fileId,
                file.getSize(),
                contentType,
                fileType,
                expireAt
        );
    }

    /**
        * 按 fileId 加载可访问附件资源。
        *
        * @param fileId 附件唯一标识
        * @return 可读资源与响应头所需元信息
     */
        @Override
    public LoadedAttachment load(String fileId) {
        TempFileMeta meta = getAvailableMeta(fileId);
        try {
            Resource resource = new UrlResource(meta.path.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                cache.remove(fileId);
                throw new BusinessException("附件不存在或已过期");
            }
            return new LoadedAttachment(resource, meta.contentType, meta.fileName);
        } catch (Exception ex) {
            throw new BusinessException("附件读取失败: " + ex.getMessage());
        }
    }

    /**
        * 批量删除临时附件。
        *
        * @param fileIds 要删除的附件 ID 列表
     */
        @Override
    public void deleteByIds(List<String> fileIds) {
        if (fileIds == null || fileIds.isEmpty()) {
            return;
        }
        for (String fileId : fileIds) {
            if (!StringUtils.hasText(fileId)) {
                continue;
            }
            TempFileMeta meta = cache.remove(fileId.trim());
            if (meta == null) {
                continue;
            }
            try {
                Files.deleteIfExists(meta.path);
            } catch (IOException ignored) {
            }
        }
    }

    /**
        * 定时清理已过期临时附件。
        *
        * 清理动作同时移除内存索引并尝试删除磁盘文件。
     */
        @Scheduled(fixedDelayString = "#{@aiProperties.cleanupIntervalSeconds * 1000}")
    public void cleanupExpiredFiles() {
        long now = Instant.now().toEpochMilli();
        cache.forEach((fileId, meta) -> {
            if (meta.expireAt > now) {
                return;
            }
            if (cache.remove(fileId, meta)) {
                try {
                    Files.deleteIfExists(meta.path);
                } catch (IOException ignored) {
                }
            }
        });
    }

    /**
     * 校验并获取可用附件元数据。
     *
     * @param fileId 附件 ID
     * @return 可用附件元数据
     */
    private TempFileMeta getAvailableMeta(String fileId) {
        if (!StringUtils.hasText(fileId)) {
            throw new BusinessException("附件不存在或已过期");
        }
        String normalizedId = fileId.trim();
        TempFileMeta meta = cache.get(normalizedId);
        if (meta == null) {
            throw new BusinessException("附件不存在或已过期");
        }
        if (meta.expireAt <= Instant.now().toEpochMilli()) {
            if (cache.remove(normalizedId, meta)) {
                try {
                    Files.deleteIfExists(meta.path);
                } catch (IOException ignored) {
                }
            }
            throw new BusinessException("附件不存在或已过期");
        }
        return meta;
    }

    /**
     * 提取并规范化文件扩展名。
     *
     * @param fileName 原始文件名
     * @return 安全扩展名（包含点号），无法识别时返回空串
     */
    private String extractExtension(String fileName) {
        int index = fileName.lastIndexOf('.');
        if (index < 0 || index == fileName.length() - 1) {
            return "";
        }
        String ext = fileName.substring(index).toLowerCase(Locale.ROOT);
        if (ext.length() > 10) {
            return "";
        }
        return ext;
    }

    private static class TempFileMeta {
        private final String fileName;
        private final String contentType;
        private final Path path;
        private final long expireAt;

        private TempFileMeta(String fileName,
                             String contentType,
                             Path path,
                             long expireAt) {
            this.fileName = fileName;
            this.contentType = contentType;
            this.path = path;
            this.expireAt = expireAt;
        }
    }
}
