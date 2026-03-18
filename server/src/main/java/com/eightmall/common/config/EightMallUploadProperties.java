package com.eightmall.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "eightmall.upload")
/**
 * 上传相关配置。
 *
 * 当前用于图片上传目录和静态访问路径映射。
 */
public class EightMallUploadProperties {

    private String dir = "uploads";
    private String publicPath = "/uploads";

    public String getDir() {
        return dir;
    }

    public void setDir(String dir) {
        this.dir = dir;
    }

    public String getPublicPath() {
        return publicPath;
    }

    public void setPublicPath(String publicPath) {
        this.publicPath = publicPath;
    }
}
