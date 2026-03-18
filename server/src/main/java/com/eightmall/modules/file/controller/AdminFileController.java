package com.eightmall.modules.file.controller;

import com.eightmall.common.annotation.AdminAuthRequired;
import com.eightmall.common.exception.BusinessException;
import com.eightmall.modules.file.dto.FileUploadResponse;
import com.eightmall.modules.file.service.FileStorageService;
import java.io.IOException;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/upload")
/**
 * 管理端上传控制器。
 *
 * 当前只提供商品图片上传的基础接口。
 */
public class AdminFileController {

    private final FileStorageService fileStorageService;

    public AdminFileController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    /**
     * 上传单张图片并返回访问地址。
     */
    @AdminAuthRequired
    @PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public FileUploadResponse uploadImage(@RequestPart("file") MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "图片文件不能为空");
        }
        return fileStorageService.store(file);
    }
}
