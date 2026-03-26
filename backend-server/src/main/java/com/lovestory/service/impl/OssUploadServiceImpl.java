package com.lovestory.service.impl;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.lovestory.common.exception.BusinessException;
import com.lovestory.config.OssProperties;
import com.lovestory.service.OssUploadService;
import net.coobird.thumbnailator.Thumbnails;
import net.coobird.thumbnailator.Thumbnails.Builder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
/**
 * 文件总结：
 * OSS 上传服务实现，负责图片/文件上传、图片压缩处理和公网访问地址生成。
 */
public class OssUploadServiceImpl implements OssUploadService {

    private static final long MAX_IMAGE_SIZE = 10L * 1024 * 1024;
    private static final long MAX_FILE_SIZE = 20L * 1024 * 1024;
    private static final int MAX_IMAGE_WIDTH = 1920;
    private static final int MAX_IMAGE_HEIGHT = 1920;
    private static final double JPEG_QUALITY = 0.82;
    private static final double KEEP_COMPRESSED_RATIO = 0.98;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
        "jpg", "jpeg", "png", "gif", "webp", "bmp");
    private static final Set<String> COMPRESSIBLE_EXTENSIONS = Set.of(
        "jpg", "jpeg", "png", "bmp");

    private final OssProperties ossProperties;

    /**
     * 构造上传服务并注入对象存储配置。
     */
    public OssUploadServiceImpl(OssProperties ossProperties) {
        this.ossProperties = ossProperties;
    }

    /**
     * 上传图片到OSS，包含格式校验、必要压缩和地址返回。
     */
    @Override
    public String uploadImage(MultipartFile file) {
        validateConfig();
        FileMeta fileMeta = validateFile(file);

        String objectKey = buildObjectKey(fileMeta.extensionWithDot);
        byte[] uploadBytes = prepareUploadBytes(file, fileMeta.extensionWithoutDot);

        OSS client = new OSSClientBuilder().build(
                ossProperties.getEndpoint(),
                ossProperties.getAccessKeyId(),
                ossProperties.getAccessKeySecret());

        try (InputStream inputStream = new ByteArrayInputStream(uploadBytes)) {
            client.putObject(ossProperties.getBucketName(), objectKey, inputStream);
        } catch (IOException ex) {
            throw new BusinessException("图片上传失败: " + ex.getMessage());
        } finally {
            client.shutdown();
        }

        return buildPublicUrl(objectKey);
    }

    /**
     * 上传通用文件到OSS并返回公网访问地址。
     */
    @Override
    public String uploadFile(MultipartFile file) {
        validateConfig();
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的文件");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException("文件大小不能超过20MB");
        }

        String extensionWithoutDot = getExtensionWithoutDot(file.getOriginalFilename());
        String extensionWithDot = "." + extensionWithoutDot;
        String objectKey = buildObjectKey(extensionWithDot);

        OSS client = new OSSClientBuilder().build(
                ossProperties.getEndpoint(),
                ossProperties.getAccessKeyId(),
                ossProperties.getAccessKeySecret());

        try (InputStream inputStream = file.getInputStream()) {
            client.putObject(ossProperties.getBucketName(), objectKey, inputStream);
        } catch (IOException ex) {
            throw new BusinessException("文件上传失败: " + ex.getMessage());
        } finally {
            client.shutdown();
        }

        return buildPublicUrl(objectKey);
    }

    /**
     * 校验OSS核心配置是否完整。
     */
    private void validateConfig() {
        if (!StringUtils.hasText(ossProperties.getEndpoint())
                || !StringUtils.hasText(ossProperties.getBucketName())
                || !StringUtils.hasText(ossProperties.getAccessKeyId())
                || !StringUtils.hasText(ossProperties.getAccessKeySecret())) {
            throw new BusinessException("请先在 application.yml 中配置 app.oss 参数");
        }
    }

    /**
     * 校验图片文件基础约束并返回扩展名元数据。
     */
    private FileMeta validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的图片");
        }
        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new BusinessException("图片大小不能超过10MB");
        }

        String extensionWithoutDot = getExtensionWithoutDot(file.getOriginalFilename());
        if (!ALLOWED_EXTENSIONS.contains(extensionWithoutDot)) {
            throw new BusinessException("当前仅支持 jpg/jpeg/png/gif/webp/bmp 格式");
        }

        String contentType = file.getContentType();
        if (!StringUtils.hasText(contentType) || !contentType.startsWith("image/")) {
            throw new BusinessException("仅支持图片文件上传");
        }

        return new FileMeta("." + extensionWithoutDot, extensionWithoutDot);
    }

    /**
     * 根据格式与尺寸规则生成最终上传字节，必要时进行压缩。
     */
    private byte[] prepareUploadBytes(MultipartFile file, String extensionWithoutDot) {
        try {
            byte[] originalBytes = file.getBytes();
            if (!COMPRESSIBLE_EXTENSIONS.contains(extensionWithoutDot)) {
                return originalBytes;
            }

            boolean isJpeg = "jpg".equals(extensionWithoutDot) || "jpeg".equals(extensionWithoutDot);
            if (!isJpeg && !shouldResize(originalBytes)) {
                return originalBytes;
            }

            try (ByteArrayInputStream inputStream = new ByteArrayInputStream(originalBytes);
                 ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
                String outputFormat = extensionWithoutDot.equals("jpg") ? "jpeg" : extensionWithoutDot;
                Builder<? extends InputStream> builder = Thumbnails.of(inputStream)
                        .size(MAX_IMAGE_WIDTH, MAX_IMAGE_HEIGHT)
                        .outputFormat(outputFormat);

                if ("jpg".equals(extensionWithoutDot) || "jpeg".equals(extensionWithoutDot)) {
                    builder.outputQuality(JPEG_QUALITY);
                }

                builder.toOutputStream(outputStream);
                byte[] compressedBytes = outputStream.toByteArray();
                return shouldUseCompressed(originalBytes, compressedBytes) ? compressedBytes : originalBytes;
            }
        } catch (Exception ex) {
            throw new BusinessException("图片压缩失败: " + ex.getMessage());
        }
    }

    /**
     * 判断非JPEG图片是否需要按最大尺寸进行缩放。
     */
    private boolean shouldResize(byte[] originalBytes) {
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(originalBytes)) {
            BufferedImage bufferedImage = ImageIO.read(inputStream);
            if (bufferedImage == null) {
                return false;
            }
            return bufferedImage.getWidth() > MAX_IMAGE_WIDTH || bufferedImage.getHeight() > MAX_IMAGE_HEIGHT;
        } catch (IOException ex) {
            return false;
        }
    }

    /**
     * 比较原图与压缩图大小，决定是否采用压缩结果。
     */
    private boolean shouldUseCompressed(byte[] originalBytes, byte[] compressedBytes) {
        if (compressedBytes == null || compressedBytes.length == 0) {
            return false;
        }
        return compressedBytes.length < (long) (originalBytes.length * KEEP_COMPRESSED_RATIO);
    }

    /**
     * 按日期分层与随机文件名生成OSS对象键。
     */
    private String buildObjectKey(String extensionWithDot) {
        LocalDate now = LocalDate.now();
        String datePath = now.getYear() + "/" + now.getMonthValue() + "/" + now.getDayOfMonth();
        String prefix = StringUtils.hasText(ossProperties.getDirPrefix())
                ? ossProperties.getDirPrefix().trim()
                : "";
        if (StringUtils.hasText(prefix) && !prefix.endsWith("/")) {
            prefix = prefix + "/";
        }
        return prefix + datePath + "/" + UUID.randomUUID().toString().replace("-", "") + extensionWithDot;
    }

    /**
     * 从原文件名提取扩展名，无法识别时默认jpg。
     */
    private String getExtensionWithoutDot(String originalFilename) {
        if (!StringUtils.hasText(originalFilename)) {
            return "jpg";
        }
        int index = originalFilename.lastIndexOf('.');
        if (index < 0) {
            return "jpg";
        }
        String extension = originalFilename.substring(index + 1).toLowerCase(Locale.ROOT);
        if ("jpeg".equals(extension)) {
            return "jpeg";
        }
        if ("jpg".equals(extension)) {
            return "jpg";
        }
        return extension;
    }

    /**
     * 组合上传后文件的公网访问地址。
     */
    private String buildPublicUrl(String objectKey) {
        if (StringUtils.hasText(ossProperties.getPublicUrlPrefix())) {
            String prefix = ossProperties.getPublicUrlPrefix().trim();
            if (prefix.endsWith("/")) {
                prefix = prefix.substring(0, prefix.length() - 1);
            }
            return prefix + "/" + objectKey;
        }

        String endpoint = ossProperties.getEndpoint().trim();
        endpoint = endpoint.replaceFirst("^https?://", "");
        return "https://" + ossProperties.getBucketName() + "." + endpoint + "/" + objectKey;
    }

    private static class FileMeta {
        private final String extensionWithDot;
        private final String extensionWithoutDot;

        /**
         * 记录上传文件扩展名信息。
         */
        private FileMeta(String extensionWithDot, String extensionWithoutDot) {
            this.extensionWithDot = extensionWithDot;
            this.extensionWithoutDot = extensionWithoutDot;
        }
    }
}
