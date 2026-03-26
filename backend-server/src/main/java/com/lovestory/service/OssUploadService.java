package com.lovestory.service;

import org.springframework.web.multipart.MultipartFile;

public interface OssUploadService {
    String uploadImage(MultipartFile file);

    String uploadFile(MultipartFile file);
}
