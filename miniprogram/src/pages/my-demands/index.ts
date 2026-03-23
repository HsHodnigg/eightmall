import { getMyDemands } from "../../services/demand";
import type { CustomDemand } from "../../types/demand";
import { DEMAND_STATUS_COLOR_MAP, DEMAND_STATUS_MAP } from "../../types/demand";
import { requireLogin } from "../../utils/auth";

interface MyDemandsPageData {
  loading: boolean;
  error: string;
  demands: CustomDemand[];
  statusColorMap: Record<string, string>;
}

interface MyDemandsPageInstance {
  data: MyDemandsPageData;
  setData(data: Partial<MyDemandsPageData>): void;
  loadDemands(): Promise<void>;
}

Page({
  data: {
    loading: true,
    error: "",
    demands: [],
    statusColorMap: DEMAND_STATUS_COLOR_MAP,
  },

  onLoad(this: MyDemandsPageInstance) {
    // 初始化
  },

  onShow(this: MyDemandsPageInstance) {
    if (!requireLogin()) {
      return;
    }
    void this.loadDemands();
  },

  onPullDownRefresh(this: MyDemandsPageInstance) {
    void this.loadDemands().finally(() => {
      wx.stopPullDownRefresh();
    });
  },

  async loadDemands(this: MyDemandsPageInstance) {
    this.setData({
      loading: true,
      error: "",
    });
    try {
      const response = await getMyDemands({
        pageSize: 50,
      });
      // 为每个需求单添加状态中文文字
      const demands = response.list.map((demand) => ({
        ...demand,
        statusText: DEMAND_STATUS_MAP[demand.status] || demand.status,
      }));
      this.setData({
        loading: false,
        demands,
      });
    } catch (error) {
      this.setData({
        loading: false,
        error: error instanceof Error ? error.message : "需求单加载失败",
      });
    }
  },

  goDetail(event: WechatMiniprogram.BaseEvent<{ id: number }>) {
    const { id } = event.currentTarget.dataset;
    wx.navigateTo({
      url: `/pages/demand-detail/index?id=${id}`,
    });
  },
});
