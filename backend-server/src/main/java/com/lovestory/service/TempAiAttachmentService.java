package com.lovestory.service;

import com.lovestory.vo.SiteAiUploadVO;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * AI 临时附件服务接口。
 *
 * 约定附件为“短期可访问资源”，用于聊天上下文补充，
 * 在对话完成或过期后由服务侧清理。
 */
public interface TempAiAttachmentService {

    SiteAiUploadVO save(MultipartFile file);

    LoadedAttachment load(String fileId);

    void deleteByIds(List<String> fileIds);

    class LoadedAttachment {
        private final Resource resource;
        private final String contentType;
        private final String fileName;

        /**
         * 构造附件加载结果对象。
         *
         * @param resource 资源句柄
         * @param contentType 媒体类型
         * @param fileName 原始文件名
         */
        public LoadedAttachment(Resource resource, String contentType, String fileName) {
            this.resource = resource;
            this.contentType = contentType;
            this.fileName = fileName;
        }

        /**
         * 获取资源对象。
         *
         * @return Spring 资源
         */
        public Resource getResource() {
            return resource;
        }

        /**
         * 获取资源内容类型。
         *
         * @return 内容类型
         */
        public String getContentType() {
            return contentType;
        }

        /**
         * 获取原始文件名。
         *
         * @return 文件名
         */
        public String getFileName() {
            return fileName;
        }
    }
}
