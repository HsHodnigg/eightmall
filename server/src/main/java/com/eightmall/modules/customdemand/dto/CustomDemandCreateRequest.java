package com.eightmall.modules.customdemand.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

/**
 * 定制需求创建请求。
 */
public class CustomDemandCreateRequest {

    private Long productId;

    private String demandType;

    @NotBlank(message = "联系人不能为空")
    @Size(max = 50, message = "联系人最多50个字符")
    private String contactName;

    @NotBlank(message = "联系电话不能为空")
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

    private LocalDate preferredMeasureDate;

    private String measureTimeSlot;

    private String sizeText;

    @Size(max = 100, message = "风格偏好最多100个字符")
    private String stylePreference;

    @Size(max = 100, message = "材质偏好最多100个字符")
    private String materialPreference;

    @Size(max = 100, message = "颜色偏好最多100个字符")
    private String colorPreference;

    private Integer budgetMin;

    private Integer budgetMax;

    private Boolean installRequired;

    @Size(max = 1000, message = "备注最多1000个字符")
    private String remark;

    @Size(max = 2, message = "最多上传2个附件")
    private List<CustomDemandFileRequest> files;

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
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

    public List<CustomDemandFileRequest> getFiles() {
        return files;
    }

    public void setFiles(List<CustomDemandFileRequest> files) {
        this.files = files;
    }
}
