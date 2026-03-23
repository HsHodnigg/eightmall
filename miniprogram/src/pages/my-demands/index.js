"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const demand_1 = require("../../services/demand");
const demand_2 = require("../../types/demand");
const auth_1 = require("../../utils/auth");
Page({
    data: {
        loading: true,
        error: "",
        demands: [],
        statusColorMap: demand_2.DEMAND_STATUS_COLOR_MAP,
    },
    onLoad() {
        // 初始化
    },
    onShow() {
        if (!(0, auth_1.requireLogin)()) {
            return;
        }
        void this.loadDemands();
    },
    onPullDownRefresh() {
        void this.loadDemands().finally(() => {
            wx.stopPullDownRefresh();
        });
    },
    async loadDemands() {
        this.setData({
            loading: true,
            error: "",
        });
        try {
            const response = await (0, demand_1.getMyDemands)({
                pageSize: 50,
            });
            // 为每个需求单添加状态中文文字
            const demands = response.list.map((demand) => ({
                ...demand,
                statusText: demand_2.DEMAND_STATUS_MAP[demand.status] || demand.status,
            }));
            this.setData({
                loading: false,
                demands,
            });
        }
        catch (error) {
            this.setData({
                loading: false,
                error: error instanceof Error ? error.message : "需求单加载失败",
            });
        }
    },
    goDetail(event) {
        const { id } = event.currentTarget.dataset;
        wx.navigateTo({
            url: `/pages/demand-detail/index?id=${id}`,
        });
    },
});
