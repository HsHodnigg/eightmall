package com.eightmall.modules.customdemand.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 定制需求单响应。
 */
public class CustomDemandResponse {

    private Long id;

    private String demandNo;

    private Long userId;

    private Long productId;

    private String status;

    private String demandType;

    private String contactName;

    private String contactPhone;

    private String province;

    private String city;

    private String district;

    private String communityName;

    private String detailAddress;

    private LocalDate preferredMeasureDate;

    private String measureTimeSlot;

    private String sizeText;

    private String stylePreference;

    private String materialPreference;

    private String colorPreference;

    private Integer budgetMin;

    private Integer budgetMax;

    private Boolean installRequired;

    private String remark;

    private String latestFollowRecord;

    private Long convertedQuotationId;

    private Long convertedOrderId;

    private String closedReason;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private CustomDemandProductResponse product;

    private List<CustomDemandFileResponse> files;

    private AppointmentSummary currentAppointment;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDemandNo() {
        return demandNo;
    }

    public void setDemandNo(String demandNo) {
        this.demandNo = demandNo;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDemandType() {
        return demandType;
    }

    public void setDemandType(String demandType) {
        this.demandType = demandType;
    }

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

    public LocalDate getPreferredMeasureDate() {
        return preferredMeasureDate;
    }

    public void setPreferredMeasureDate(LocalDate preferredMeasureDate) {
        this.preferredMeasureDate = preferredMeasureDate;
    }

    public String getMeasureTimeSlot() {
        return measureTimeSlot;
    }

    public void setMeasureTimeSlot(String measureTimeSlot) {
        this.measureTimeSlot = measureTimeSlot;
    }

    public String getSizeText() {
        return sizeText;
    }

    public void setSizeText(String sizeText) {
        this.sizeText = sizeText;
    }

    public String getStylePreference() {
        return stylePreference;
    }

    public void setStylePreference(String stylePreference) {
        this.stylePreference = stylePreference;
    }

    public String getMaterialPreference() {
        return materialPreference;
    }

    public void setMaterialPreference(String materialPreference) {
        this.materialPreference = materialPreference;
    }

    public String getColorPreference() {
        return colorPreference;
    }

    public void setColorPreference(String colorPreference) {
        this.colorPreference = colorPreference;
    }

    public Integer getBudgetMin() {
        return budgetMin;
    }

    public void setBudgetMin(Integer budgetMin) {
        this.budgetMin = budgetMin;
    }

    public Integer getBudgetMax() {
        return budgetMax;
    }

    public void setBudgetMax(Integer budgetMax) {
        this.budgetMax = budgetMax;
    }

    public Boolean getInstallRequired() {
        return installRequired;
    }

    public void setInstallRequired(Boolean installRequired) {
        this.installRequired = installRequired;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getLatestFollowRecord() {
        return latestFollowRecord;
    }

    public void setLatestFollowRecord(String latestFollowRecord) {
        this.latestFollowRecord = latestFollowRecord;
    }

    public Long getConvertedQuotationId() {
        return convertedQuotationId;
    }

    public void setConvertedQuotationId(Long convertedQuotationId) {
        this.convertedQuotationId = convertedQuotationId;
    }

    public Long getConvertedOrderId() {
        return convertedOrderId;
    }

    public void setConvertedOrderId(Long convertedOrderId) {
        this.convertedOrderId = convertedOrderId;
    }

    public String getClosedReason() {
        return closedReason;
    }

    public void setClosedReason(String closedReason) {
        this.closedReason = closedReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public CustomDemandProductResponse getProduct() {
        return product;
    }

    public void setProduct(CustomDemandProductResponse product) {
        this.product = product;
    }

    public List<CustomDemandFileResponse> getFiles() {
        return files;
    }

    public void setFiles(List<CustomDemandFileResponse> files) {
        this.files = files;
    }

    public AppointmentSummary getCurrentAppointment() {
        return currentAppointment;
    }

    public void setCurrentAppointment(AppointmentSummary currentAppointment) {
        this.currentAppointment = currentAppointment;
    }
}
