"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const demand_1 = require("../../services/demand");
const demand_2 = require("../../types/demand");
const appointment_1 = require("../../types/appointment");
const auth_1 = require("../../utils/auth");
Page({
    data: {
        loading: true,
        error: "",
        demand: null,
        statusColorMap: demand_2.DEMAND_STATUS_COLOR_MAP,
        statusSteps: [],
        // 预约相关
        appointmentStatusColorMap: appointment_1.APPOINTMENT_STATUS_COLOR_MAP,
        hasAppointment: false,
        canModifyAppointment: false,
        appointmentButtonText: "补充预约",
    },
    onLoad(options) {
        const id = options.id ? Number(options.id) : 0;
        if (!id) {
            this.setData({
                loading: false,
                error: "需求单参数缺失",
            });
            return;
        }
        if (!(0, auth_1.requireLogin)()) {
            return;
        }
        void this.loadDemand(id);
    },
    onShow() {
        var _a;
        const demandId = (_a = this.data.demand) === null || _a === void 0 ? void 0 : _a.id;
        if (!demandId) {
            return;
        }
        if (!(0, auth_1.requireLogin)()) {
            return;
        }
        void this.loadDemand(demandId);
    },
    buildStatusSteps(currentStatus) {
        const currentIndex = demand_2.CUSTOM_DEMAND_STATUS_FLOW.indexOf(currentStatus);
        return demand_2.CUSTOM_DEMAND_STATUS_FLOW.map((status, index) => ({
            status,
            label: demand_2.DEMAND_STATUS_MAP[status] || status,
            active: status === currentStatus,
            done: index < currentIndex,
        }));
    },
    async loadDemand(id) {
        this.setData({
            loading: true,
            error: "",
        });
        try {
            const demandData = await (0, demand_1.getDemandDetail)(id);
            // 添加状态中文文字映射
            const demand = {
                ...demandData,
                statusText: demand_2.DEMAND_STATUS_MAP[demandData.status] || demandData.status,
            };
            // 处理预约摘要的格式化
            if (demand.currentAppointment) {
                const apt = demand.currentAppointment;
                demand.currentAppointment = {
                    ...apt,
                    statusText: appointment_1.APPOINTMENT_STATUS_MAP[apt.status] || apt.status,
                    scheduledDateText: apt.scheduledDate || "",
                    timeSlotText: (0, appointment_1.formatTimeSlotShort)(apt.timeSlot),
                };
            }
            const statusSteps = this.buildStatusSteps(demand.status);
            // 计算预约按钮状态
            const hasAppointment = !!demand.currentAppointment;
            const canModifyAppointment = hasAppointment &&
                (demand.currentAppointment.status === "pending" || demand.currentAppointment.status === "confirmed");
            let appointmentButtonText = "补充预约";
            if (hasAppointment) {
                appointmentButtonText = canModifyAppointment ? "修改预约" : "查看预约";
            }
            this.setData({
                loading: false,
                demand,
                statusSteps,
                hasAppointment,
                canModifyAppointment,
                appointmentButtonText,
            });
            wx.setNavigationBarTitle({
                title: `需求单 ${demand.demandNo}`,
            });
        }
        catch (error) {
            this.setData({
                loading: false,
                error: error instanceof Error ? error.message : "需求单加载失败",
            });
        }
    },
    previewImage(event) {
        var _a;
        const { url } = event.currentTarget.dataset;
        const urls = ((_a = this.data.demand) === null || _a === void 0 ? void 0 : _a.files.map((f) => f.fileUrl)) || [];
        wx.previewImage({
            current: url,
            urls,
        });
    },
    contactMerchant() {
        var _a;
        const demand = this.data.demand;
        if (!demand) {
            return;
        }
        const productName = ((_a = demand.product) === null || _a === void 0 ? void 0 : _a.name) || "定制需求";
        wx.showModal({
            title: "联系商家",
            content: `可先围绕"${productName}"咨询进度、报价和安装方式。`,
            showCancel: false,
        });
    },
    goAppointment() {
        const demand = this.data.demand;
        if (!demand) {
            return;
        }
        const hasAppointment = this.data.hasAppointment;
        const canModifyAppointment = this.data.canModifyAppointment;
        if (!hasAppointment) {
            // 无预约：跳转到创建模式
            wx.navigateTo({
                url: `/pages/appointment-form/index?demandId=${demand.id}`,
            });
        }
        else if (canModifyAppointment) {
            // 有预约且可修改：跳转到编辑模式
            wx.navigateTo({
                url: `/pages/appointment-form/index?demandId=${demand.id}&appointmentId=${demand.currentAppointment.id}`,
            });
        }
        else {
            // 有预约且不可修改：跳转到预约详情
            wx.navigateTo({
                url: `/pages/appointment-detail/index?id=${demand.currentAppointment.id}`,
            });
        }
    },
});
