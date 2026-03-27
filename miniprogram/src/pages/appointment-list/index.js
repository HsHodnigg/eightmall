"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const appointment_1 = require("../../services/appointment");
const appointment_2 = require("../../types/appointment");
const auth_1 = require("../../utils/auth");
Page({
    data: {
        loading: true,
        error: "",
        appointments: [],
        statusColorMap: appointment_2.APPOINTMENT_STATUS_COLOR_MAP,
        // Tab相关
        statusTabs: [
            { key: "", label: "全部" },
            { key: "pending", label: "待确认" },
            { key: "confirmed", label: "已确认" },
            { key: "visited", label: "已上门" },
            { key: "completed", label: "已完成" },
            { key: "cancelled", label: "已取消" },
        ],
        activeStatus: "",
        // 分页相关
        page: 1,
        pageSize: 10,
        hasMore: true,
        loadingMore: false,
    },
    onLoad() {
        // 初始化
    },
    onShow() {
        if (!(0, auth_1.requireLogin)()) {
            return;
        }
        void this.loadAppointments(true);
    },
    onPullDownRefresh() {
        void this.loadAppointments(true).finally(() => {
            wx.stopPullDownRefresh();
        });
    },
    onReachBottom() {
        if (!this.data.hasMore || this.data.loadingMore) {
            return;
        }
        void this.loadAppointments(false);
    },
    switchTab(event) {
        const { status } = event.currentTarget.dataset;
        if (status === this.data.activeStatus) {
            return;
        }
        this.setData({
            activeStatus: status,
            page: 1,
            hasMore: true,
            appointments: [],
        });
        void this.loadAppointments(true);
    },
    async loadAppointments(reset = false) {
        if (reset) {
            this.setData({
                loading: true,
                error: "",
                page: 1,
                hasMore: true,
            });
        }
        else {
            this.setData({ loadingMore: true });
        }
        try {
            const response = await (0, appointment_1.getAppointmentList)({
                status: this.data.activeStatus || undefined,
                page: reset ? 1 : this.data.page,
                pageSize: this.data.pageSize,
            });
            // 为每个预约添加状态中文文字
            const newAppointments = response.list.map((appointment) => ({
                ...appointment,
                statusText: appointment_2.APPOINTMENT_STATUS_MAP[appointment.status] || appointment.status,
            }));
            const appointments = reset
                ? newAppointments
                : [...this.data.appointments, ...newAppointments];
            const hasMore = newAppointments.length >= this.data.pageSize;
            this.setData({
                loading: false,
                loadingMore: false,
                appointments,
                page: reset ? 2 : this.data.page + 1,
                hasMore,
            });
        }
        catch (error) {
            this.setData({
                loading: false,
                loadingMore: false,
                error: error instanceof Error ? error.message : "预约列表加载失败",
            });
        }
    },
    goDetail(event) {
        const { id } = event.currentTarget.dataset;
        wx.navigateTo({
            url: `/pages/appointment-detail/index?id=${id}`,
        });
    },
});
