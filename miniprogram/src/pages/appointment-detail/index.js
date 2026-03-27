"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const appointment_1 = require("../../services/appointment");
const appointment_2 = require("../../types/appointment");
const auth_1 = require("../../utils/auth");
/**
 * 获取状态说明文案。
 */
function getStatusDescription(status) {
    const descriptions = {
        pending: "预约已提交，等待商家确认",
        confirmed: "商家已确认预约，请保持电话畅通",
        visited: "量尺人员已上门服务",
        completed: "量尺服务已完成",
        cancelled: "预约已取消",
    };
    return descriptions[status] || "";
}
Page({
    data: {
        loading: true,
        error: "",
        appointment: null,
        statusColorMap: appointment_2.APPOINTMENT_STATUS_COLOR_MAP,
        statusSteps: [],
    },
    onLoad(options) {
        const id = options.id ? Number(options.id) : 0;
        if (!id) {
            this.setData({
                loading: false,
                error: "预约单参数缺失",
            });
            return;
        }
        if (!(0, auth_1.requireLogin)()) {
            return;
        }
        void this.loadAppointment(id);
    },
    onShow() {
        var _a;
        const appointmentId = (_a = this.data.appointment) === null || _a === void 0 ? void 0 : _a.id;
        if (!appointmentId) {
            return;
        }
        if (!(0, auth_1.requireLogin)()) {
            return;
        }
        void this.loadAppointment(appointmentId);
    },
    buildStatusSteps(currentStatus) {
        // 如果是取消状态，单独显示
        if (currentStatus === "cancelled") {
            return [
                {
                    status: "cancelled",
                    label: appointment_2.APPOINTMENT_STATUS_MAP.cancelled,
                    active: true,
                    done: false,
                },
            ];
        }
        const currentIndex = appointment_2.APPOINTMENT_STATUS_FLOW.indexOf(currentStatus);
        return appointment_2.APPOINTMENT_STATUS_FLOW.map((status, index) => ({
            status,
            label: appointment_2.APPOINTMENT_STATUS_MAP[status] || status,
            active: status === currentStatus,
            done: index < currentIndex,
        }));
    },
    async loadAppointment(id) {
        this.setData({
            loading: true,
            error: "",
        });
        try {
            const appointmentData = await (0, appointment_1.getAppointmentDetail)(id);
            // 添加额外格式化字段
            const appointment = {
                ...appointmentData,
                statusText: appointment_2.APPOINTMENT_STATUS_MAP[appointmentData.status] || appointmentData.status,
                statusDescription: getStatusDescription(appointmentData.status),
                timeSlotFullText: (0, appointment_2.formatTimeSlot)(appointmentData.timeSlot),
            };
            const statusSteps = this.buildStatusSteps(appointment.status);
            this.setData({
                loading: false,
                appointment,
                statusSteps,
            });
            wx.setNavigationBarTitle({
                title: `预约单 ${appointment.appointmentNo}`,
            });
        }
        catch (error) {
            this.setData({
                loading: false,
                error: error instanceof Error ? error.message : "预约单加载失败",
            });
        }
    },
    makePhoneCall() {
        var _a;
        const phone = (_a = this.data.appointment) === null || _a === void 0 ? void 0 : _a.contactPhone;
        if (!phone) {
            return;
        }
        wx.makePhoneCall({
            phoneNumber: phone,
        });
    },
    goDemandDetail() {
        var _a;
        const demandId = (_a = this.data.appointment) === null || _a === void 0 ? void 0 : _a.demandId;
        if (!demandId) {
            return;
        }
        wx.navigateTo({
            url: `/pages/demand-detail/index?id=${demandId}`,
        });
    },
});
