"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const appointment_1 = require("../../services/appointment");
const demand_1 = require("../../services/demand");
const auth_1 = require("../../utils/auth");
const PHONE_PATTERN = /^1[3-9]\d{9}$/;
/**
 * 获取今日日期字符串。
 */
function getTodayDateString() {
    const today = new Date();
    const year = today.getFullYear();
    const month = String(today.getMonth() + 1).padStart(2, "0");
    const day = String(today.getDate()).padStart(2, "0");
    return `${year}-${month}-${day}`;
}
Page({
    data: {
        demandId: 0,
        appointmentId: 0,
        isEditMode: false,
        pageTitle: "预约量尺",
        contactName: "",
        contactPhone: "",
        // 地址信息
        region: [],
        regionText: "",
        communityName: "",
        detailAddress: "",
        // 预约安排
        scheduledDate: "",
        timeSlot: "",
        timeSlotIndex: -1,
        customerRemark: "",
        submitting: false,
        // 选项数据
        timeSlotOptions: [
            "09:00-10:00",
            "10:00-11:00",
            "11:00-12:00",
            "13:00-14:00",
            "14:00-15:00",
            "15:00-16:00",
            "16:00-17:00",
            "18:00-19:00",
            "19:00-20:00",
            "20:00-21:00",
        ],
        today: getTodayDateString(),
    },
    onLoad(options) {
        const demandId = options.demandId ? Number(options.demandId) : 0;
        const appointmentId = options.appointmentId ? Number(options.appointmentId) : 0;
        const isEditMode = !!appointmentId;
        const pageTitle = isEditMode ? "修改预约" : "预约量尺";
        this.setData({ demandId, appointmentId, isEditMode, pageTitle });
        wx.setNavigationBarTitle({ title: pageTitle });
        if (!(0, auth_1.requireLogin)()) {
            return;
        }
        if (isEditMode) {
            // 编辑模式：加载现有预约数据
            void this.loadAppointmentInfo(appointmentId);
        }
        else if (demandId) {
            // 创建模式：加载需求单信息，自动填充表单
            void this.loadDemandInfo(demandId);
        }
    },
    onShow() {
        if (!(0, auth_1.requireLogin)()) {
            return;
        }
    },
    async loadDemandInfo(demandId) {
        try {
            wx.showLoading({ title: "加载中..." });
            const demand = await (0, demand_1.getDemandDetail)(demandId);
            wx.hideLoading();
            // 自动填充联系人、联系电话、地址信息
            const updates = {
                contactName: demand.contactName || "",
                contactPhone: demand.contactPhone || "",
            };
            if (demand.province && demand.city && demand.district) {
                updates.region = [demand.province, demand.city, demand.district];
                updates.regionText = `${demand.province} ${demand.city} ${demand.district}`;
            }
            if (demand.communityName) {
                updates.communityName = demand.communityName;
            }
            if (demand.detailAddress) {
                updates.detailAddress = demand.detailAddress;
            }
            this.setData(updates);
        }
        catch (error) {
            wx.hideLoading();
            wx.showToast({
                title: "加载需求单失败",
                icon: "none",
            });
        }
    },
    async loadAppointmentInfo(appointmentId) {
        try {
            wx.showLoading({ title: "加载中..." });
            const appointment = await (0, appointment_1.getAppointmentDetail)(appointmentId);
            wx.hideLoading();
            // 填充所有字段（编辑模式下联系信息和地址仅展示，不可编辑）
            const updates = {
                contactName: appointment.contactName || "",
                contactPhone: appointment.contactPhone || "",
                scheduledDate: appointment.scheduledDate || "",
                timeSlot: appointment.timeSlot || "",
                customerRemark: appointment.customerRemark || "",
            };
            // 设置时间段索引（兼容新旧格式）
            // 旧格式：morning/afternoon/evening，新格式："09:00-10:00" 等
            const oldTimeSlotValues = ["morning", "afternoon", "evening"];
            const timeSlotIndex = oldTimeSlotValues.indexOf(appointment.timeSlot);
            if (timeSlotIndex >= 0) {
                // 旧格式：无法直接映射到新选项，默认不选中，用户需重新选择
                updates.timeSlotIndex = -1;
            }
            else {
                // 新格式：直接在选项中查找
                const newIndex = this.data.timeSlotOptions.indexOf(appointment.timeSlot);
                updates.timeSlotIndex = newIndex >= 0 ? newIndex : -1;
            }
            // 地址信息
            if (appointment.province && appointment.city && appointment.district) {
                updates.region = [appointment.province, appointment.city, appointment.district];
                updates.regionText = `${appointment.province} ${appointment.city} ${appointment.district}`;
            }
            if (appointment.communityName) {
                updates.communityName = appointment.communityName;
            }
            if (appointment.detailAddress) {
                updates.detailAddress = appointment.detailAddress;
            }
            this.setData(updates);
        }
        catch (error) {
            wx.hideLoading();
            wx.showToast({
                title: "加载预约信息失败",
                icon: "none",
            });
        }
    },
    handleInputChange(event) {
        const { field } = event.currentTarget.dataset;
        const value = event.detail.value;
        this.setData({
            [field]: value,
        });
    },
    handleRegionChange(event) {
        const region = event.detail.value;
        this.setData({
            region,
            regionText: region.join(" "),
        });
    },
    handleDateChange(event) {
        const scheduledDate = event.detail.value;
        this.setData({ scheduledDate });
    },
    handleTimeSlotChange(event) {
        const index = Number(event.detail.value);
        // 直接使用选项文字作为值（如 "09:00-10:00"），后端 VARCHAR(30) 可存储
        this.setData({
            timeSlotIndex: index,
            timeSlot: this.data.timeSlotOptions[index],
        });
    },
    validateForm() {
        const { demandId, isEditMode, contactName, contactPhone, scheduledDate, timeSlot } = this.data;
        // 编辑模式不需要 demandId
        if (!isEditMode && !demandId) {
            wx.showToast({
                title: "缺少需求单信息",
                icon: "none",
            });
            return false;
        }
        // 编辑模式下不验证联系人和电话（因为不可修改）
        if (!isEditMode) {
            if (!contactName.trim()) {
                wx.showToast({
                    title: "请输入联系人",
                    icon: "none",
                });
                return false;
            }
            if (!contactPhone.trim()) {
                wx.showToast({
                    title: "请输入联系电话",
                    icon: "none",
                });
                return false;
            }
            if (!PHONE_PATTERN.test(contactPhone.trim())) {
                wx.showToast({
                    title: "请输入正确的手机号",
                    icon: "none",
                });
                return false;
            }
        }
        if (!scheduledDate) {
            wx.showToast({
                title: "请选择预约日期",
                icon: "none",
            });
            return false;
        }
        if (!timeSlot) {
            wx.showToast({
                title: "请选择时间段",
                icon: "none",
            });
            return false;
        }
        return true;
    },
    async submitAppointment() {
        if (!this.validateForm()) {
            return;
        }
        if (this.data.submitting) {
            return;
        }
        this.setData({ submitting: true });
        try {
            if (this.data.isEditMode) {
                // 编辑模式：调用 PATCH 接口，仅修改允许的三个字段
                const updateData = {
                    scheduledDate: this.data.scheduledDate,
                    timeSlot: this.data.timeSlot,
                };
                if (this.data.customerRemark.trim()) {
                    updateData.customerRemark = this.data.customerRemark.trim();
                }
                wx.showLoading({ title: "正在保存..." });
                await (0, appointment_1.updateAppointment)(this.data.appointmentId, updateData);
                wx.hideLoading();
                wx.showToast({
                    title: "修改成功",
                    icon: "success",
                    duration: 1500,
                });
                setTimeout(() => {
                    wx.navigateBack();
                }, 1500);
            }
            else {
                // 创建模式：调用 POST 接口
                const requestData = {
                    demandId: this.data.demandId,
                    contactName: this.data.contactName.trim(),
                    contactPhone: this.data.contactPhone.trim(),
                    scheduledDate: this.data.scheduledDate,
                    timeSlot: this.data.timeSlot,
                };
                // 地址信息
                if (this.data.region.length === 3) {
                    requestData.province = this.data.region[0];
                    requestData.city = this.data.region[1];
                    requestData.district = this.data.region[2];
                }
                if (this.data.communityName.trim()) {
                    requestData.communityName = this.data.communityName.trim();
                }
                if (this.data.detailAddress.trim()) {
                    requestData.detailAddress = this.data.detailAddress.trim();
                }
                if (this.data.customerRemark.trim()) {
                    requestData.customerRemark = this.data.customerRemark.trim();
                }
                wx.showLoading({ title: "正在提交..." });
                const appointment = await (0, appointment_1.createAppointment)(requestData);
                wx.hideLoading();
                wx.showToast({
                    title: "预约提交成功",
                    icon: "success",
                    duration: 1500,
                });
                setTimeout(() => {
                    wx.redirectTo({
                        url: `/pages/appointment-detail/index?id=${appointment.id}`,
                    });
                }, 1500);
            }
        }
        catch (error) {
            wx.hideLoading();
            this.setData({ submitting: false });
            wx.showToast({
                title: error instanceof Error ? error.message : "提交失败",
                icon: "none",
            });
        }
    },
});
