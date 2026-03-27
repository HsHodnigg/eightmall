package com.eightmall.modules.appointment.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * 量尺预约更新请求（PATCH语义，所有字段可选）。
 */
public class MeasureAppointmentUpdateRequest {

    @Size(max = 50, message = "联系人最多50个字符")
    private String contactName;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String contactPhone;

    @Size(max = 50, message = "省份最多50个字符")
    private String province;

    @Size(max = 50, message = "城市最多50个字符")
    private String city;

    @Size(max = 50, message = "区县最多50个字符")
    private String district;

    @Size(max = 100, message = "小区名最多100个字符")
    private String communityName;

    @Size(max = 255, message = "详细地址最多255个字符")
    private String detailAddress;

    private LocalDate scheduledDate;

    private String timeSlot;

    @Size(max = 500, message = "客户备注最多500个字符")
    private String customerRemark;

    @Size(max = 50, message = "量尺人员最多50个字符")
    private String measureStaffName;

    @Size(max = 500, message = "商家备注最多500个字符")
    private String merchantRemark;

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getCommunityName() {
        return communityName;
    }

    public void setCommunityName(String communityName) {
        this.communityName = communityName;
    }

    public String getDetailAddress() {
        return detailAddress;
    }

    public void setDetailAddress(String detailAddress) {
        this.detailAddress = detailAddress;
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

    public String getCustomerRemark() {
        return customerRemark;
    }

    public void setCustomerRemark(String customerRemark) {
        this.customerRemark = customerRemark;
    }

    public String getMeasureStaffName() {
        return measureStaffName;
    }

    public void setMeasureStaffName(String measureStaffName) {
        this.measureStaffName = measureStaffName;
    }

    public String getMerchantRemark() {
        return merchantRemark;
    }

    public void setMerchantRemark(String merchantRemark) {
        this.merchantRemark = merchantRemark;
    }
}
