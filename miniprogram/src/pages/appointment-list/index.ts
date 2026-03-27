import { getAppointmentList } from "../../services/appointment";
import type { MeasureAppointment, AppointmentStatus } from "../../types/appointment";
import { APPOINTMENT_STATUS_COLOR_MAP, APPOINTMENT_STATUS_MAP } from "../../types/appointment";
import { requireLogin } from "../../utils/auth";

interface StatusTab {
  key: string;
  label: string;
}

interface AppointmentListPageData {
  loading: boolean;
  error: string;
  appointments: MeasureAppointment[];
  statusColorMap: Record<string, string>;
  // Tab相关
  statusTabs: StatusTab[];
  activeStatus: string;
  // 分页相关
  page: number;
  pageSize: number;
  hasMore: boolean;
  loadingMore: boolean;
}

interface AppointmentListPageInstance {
  data: AppointmentListPageData;
  setData(data: Partial<AppointmentListPageData>): void;
  loadAppointments(reset?: boolean): Promise<void>;
}

Page({
  data: {
    loading: true,
    error: "",
    appointments: [],
    statusColorMap: APPOINTMENT_STATUS_COLOR_MAP,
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

  onLoad(this: AppointmentListPageInstance) {
    // 初始化
  },

  onShow(this: AppointmentListPageInstance) {
    if (!requireLogin()) {
      return;
    }
    void this.loadAppointments(true);
  },

  onPullDownRefresh(this: AppointmentListPageInstance) {
    void this.loadAppointments(true).finally(() => {
      wx.stopPullDownRefresh();
    });
  },

  onReachBottom(this: AppointmentListPageInstance) {
    if (!this.data.hasMore || this.data.loadingMore) {
      return;
    }
    void this.loadAppointments(false);
  },

  switchTab(this: AppointmentListPageInstance, event: WechatMiniprogram.BaseEvent<{ status: string }>) {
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

  async loadAppointments(this: AppointmentListPageInstance, reset = false) {
    if (reset) {
      this.setData({
        loading: true,
        error: "",
        page: 1,
        hasMore: true,
      });
    } else {
      this.setData({ loadingMore: true });
    }

    try {
      const response = await getAppointmentList({
        status: this.data.activeStatus as AppointmentStatus || undefined,
        page: reset ? 1 : this.data.page,
        pageSize: this.data.pageSize,
      });

      // 为每个预约添加状态中文文字
      const newAppointments = response.list.map((appointment) => ({
        ...appointment,
        statusText: APPOINTMENT_STATUS_MAP[appointment.status] || appointment.status,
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
    } catch (error) {
      this.setData({
        loading: false,
        loadingMore: false,
        error: error instanceof Error ? error.message : "预约列表加载失败",
      });
    }
  },

  goDetail(this: AppointmentListPageInstance, event: WechatMiniprogram.BaseEvent<{ id: number }>) {
    const { id } = event.currentTarget.dataset;
    wx.navigateTo({
      url: `/pages/appointment-detail/index?id=${id}`,
    });
  },
});
