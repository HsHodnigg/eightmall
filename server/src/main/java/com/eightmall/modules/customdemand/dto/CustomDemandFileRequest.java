package com.eightmall.modules.customdemand.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 定制需求附件请求。
 */
public class CustomDemandFileRequest {

    @NotBlank(message = "文件地址不能为空")
    private String fileUrl;

    private String fileType;

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }
}
