package com.eightmall.modules.customdemand.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 跟进记录请求。
 */
public class FollowRecordRequest {

    @NotBlank(message = "跟进内容不能为空")
    @Size(max = 500, message = "跟进内容最多500个字符")
    private String content;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
