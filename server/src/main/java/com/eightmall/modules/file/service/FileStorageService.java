package com.eightmall.modules.file.service;

import com.eightmall.common.config.EightMallUploadProperties;
import com.eightmall.modules.file.dto.FileUploadResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
/**
 * 文件存储服务。
 *
 * 当前把上传文件保存到本地目录，后续可替换为对象存储实现。
 */
public class FileStorageService {

    private static final Logger log = LoggerFactory.getLogger(FileStorageService.class);

    private final EightMallUploadProperties uploadProperties;

    public FileStorageService(EightMallUploadProperties uploadProperties) {
        this.uploadProperties = uploadProperties;
    }

    /**
     * 保存上传文件并生成可访问地址。
     */
    public FileUploadResponse store(MultipartFile file) throws IOException {
        Path directory = Paths.get(uploadProperties.getDir()).toAbsolutePath().normalize();
        Files.createDirectories(directory);

        String originalFilename = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
        String extension = "";
        int dotIndex = originalFilename.lastIndexOf('.');
        if (dotIndex >= 0) {
            extension = originalFilename.substring(dotIndex);
        }

        String fileName = UUID.randomUUID() + extension;
        Path target = directory.resolve(fileName);
        file.transferTo(target);

        String url = uploadProperties.getPublicPath() + "/" + fileName;
        log.info("file stored successfully, originalName={}, savedPath={}, size={}",
                originalFilename, target, file.getSize());
        return new FileUploadResponse(fileName, url, file.getSize());
    }
}
