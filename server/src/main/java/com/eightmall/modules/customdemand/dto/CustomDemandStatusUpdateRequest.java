package com.eightmall.modules.customdemand.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 定制需求状态更新请求。
 */
public class CustomDemandStatusUpdateRequest {

    @NotBlank(message = "状态不能为空")
    private String status;

    @Size(max = 255, message = "备注最多255个字符")
    private String remark;

    @Size(max = 500, message = "关闭原因最多500个字符")
    private String closedReason;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getClosedReason() {
        return closedReason;
    }

    public void setClosedReason(String closedReason) {
        this.closedReason = closedReason;
    }
}
