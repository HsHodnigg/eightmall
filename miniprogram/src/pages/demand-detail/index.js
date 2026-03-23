"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const demand_1 = require("../../services/demand");
const demand_2 = require("../../types/demand");
const auth_1 = require("../../utils/auth");
const STATUS_FLOW = ["new", "contacted", "measuring_scheduled", "measuring_done", "quoted", "converted", "closed"];
Page({
    data: {
        loading: true,
        error: "",
        demand: null,
        statusColorMap: demand_2.DEMAND_STATUS_COLOR_MAP,
        statusSteps: [],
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
        const currentIndex = STATUS_FLOW.indexOf(currentStatus);
        return STATUS_FLOW.map((status, index) => ({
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
            const statusSteps = this.buildStatusSteps(demand.status);
            this.setData({
                loading: false,
                demand,
                statusSteps,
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
});
