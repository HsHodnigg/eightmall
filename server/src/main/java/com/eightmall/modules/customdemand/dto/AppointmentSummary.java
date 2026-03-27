package com.eightmall.modules.customdemand.dto;

import java.time.LocalDate;

/**
 * 预约摘要信息，用于需求单详情中展示当前有效预约。
 */
public class AppointmentSummary {

    private Long id;

    private String appointmentNo;

    private String status;

    private LocalDate scheduledDate;

    private String timeSlot;

    private String measureStaffName;

    private String measureResult;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAppointmentNo() {
        return appointmentNo;
    }

    public void setAppointmentNo(String appointmentNo) {
        this.appointmentNo = appointmentNo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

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
}
