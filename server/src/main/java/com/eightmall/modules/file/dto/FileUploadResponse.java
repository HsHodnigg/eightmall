package com.eightmall.modules.file.dto;

/**
 * 图片上传返回体。
 */
public class FileUploadResponse {

    private String fileName;
    private String url;
    private long size;

    public FileUploadResponse() {
    }

    public FileUploadResponse(String fileName, String url, long size) {
        this.fileName = fileName;
        this.url = url;
        this.size = size;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }
}
