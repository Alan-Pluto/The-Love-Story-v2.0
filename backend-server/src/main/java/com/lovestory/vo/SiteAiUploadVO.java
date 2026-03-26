package com.lovestory.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
/**
 * 文件总结：
 * 站点AI附件上传结果视图对象，向前端返回文件标识、访问地址和元信息。
 */
public class SiteAiUploadVO {
    private String fileId;
    private String name;
    private String url;
    private Long size;
    private String contentType;
    private String fileType;
    private Long expireAt;

    /**
     * 构建兼容历史接口的上传结果对象（不含文件ID和过期时间）。
     */
    public SiteAiUploadVO(String name, String url, Long size, String contentType, String fileType) {
        this.fileId = null;
        this.name = name;
        this.url = url;
        this.size = size;
        this.contentType = contentType;
        this.fileType = fileType;
        this.expireAt = null;
    }
}
