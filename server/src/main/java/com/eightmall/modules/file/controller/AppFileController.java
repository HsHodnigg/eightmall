package com.eightmall.modules.file.controller;

import com.eightmall.common.annotation.AppAuthRequired;
import com.eightmall.common.exception.BusinessException;
import com.eightmall.modules.file.dto.FileUploadResponse;
import com.eightmall.modules.file.service.FileStorageService;
import java.io.IOException;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 小程序端文件上传控制器。
 */
@RestController
@RequestMapping("/api/app/upload")
@AppAuthRequired
public class AppFileController {

    private final FileStorageService fileStorageService;

    public AppFileController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    /**
     * 上传单张图片并返回访问地址。
     */
    @PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public FileUploadResponse uploadImage(@RequestPart("file") MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "图片文件不能为空");
        }
        return fileStorageService.store(file);
    }
}
