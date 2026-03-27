package com.eightmall.modules.appointment.dto;

import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * 用户端修改量尺预约请求。
 * 仅允许修改 scheduledDate、timeSlot、customerRemark 三个字段。
 */
public class AppMeasureAppointmentUpdateRequest {

    private LocalDate scheduledDate;

    private String timeSlot;

    @Size(max = 500, message = "客户备注最多500个字符")
    private String customerRemark;

    public LocalDate getScheduledDate() {
        return scheduledDate;
    }

    public void setScheduledDate(LocalDate scheduledDate) {
        this.scheduledDate = scheduledDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public String getCustomerRemark() {
        return customerRemark;
    }

    public void setCustomerRemark(String customerRemark) {
        this.customerRemark = customerRemark;
    }
}
