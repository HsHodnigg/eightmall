package com.eightmall.modules.appointment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 量尺预约状态更新请求。
 */
public class MeasureAppointmentStatusUpdateRequest {

    @NotBlank(message = "状态不能为空")
    private String status;

    @Size(max = 50, message = "量尺人员最多50个字符")
    private String measureStaffName;

    @Size(max = 5000, message = "量尺结果最多5000个字符")
    private String measureResult;

    @Size(max = 500, message = "商家备注最多500个字符")
    private String merchantRemark;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMeasureStaffName() {
        return measureStaffName;
    }

    public void setMeasureStaffName(String measureStaffName) {
        this.measureStaffName = measureStaffName;
    }

    public String getMeasureResult() {
        return measureResult;
    }

    public void setMeasureResult(String measureResult) {
        this.measureResult = measureResult;
    }

    public String getMerchantRemark() {
        return merchantRemark;
    }

    public void setMerchantRemark(String merchantRemark) {
        this.merchantRemark = merchantRemark;
    }
}
