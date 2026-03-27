import { getDemandDetail } from "../../services/demand";
import type { CustomDemand, CustomDemandStatus } from "../../types/demand";
import { CUSTOM_DEMAND_STATUS_FLOW, DEMAND_STATUS_COLOR_MAP, DEMAND_STATUS_MAP } from "../../types/demand";
import { APPOINTMENT_STATUS_MAP, APPOINTMENT_STATUS_COLOR_MAP, formatTimeSlotShort } from "../../types/appointment";
import type { AppointmentSummary, AppointmentStatus } from "../../types/appointment";
import { requireLogin } from "../../utils/auth";

interface StatusStep {
  status: CustomDemandStatus;
  label: string;
  active: boolean;
  done: boolean;
}

interface DemandDetailPageData {
  loading: boolean;
  error: string;
  demand: CustomDemand | null;
  statusColorMap: Record<CustomDemandStatus, string>;
  statusSteps: StatusStep[];
  // 预约相关
  appointmentStatusColorMap: Record<string, string>;
  hasAppointment: boolean;
  canModifyAppointment: boolean;
  appointmentButtonText: string;
}

interface DemandDetailPageInstance {
  data: DemandDetailPageData;
  setData(data: Partial<DemandDetailPageData>): void;
  loadDemand(id: number): Promise<void>;
  buildStatusSteps(status: CustomDemandStatus): StatusStep[];
}

Page({
  data: {
    loading: true,
    error: "",
    demand: null,
    statusColorMap: DEMAND_STATUS_COLOR_MAP,
    statusSteps: [],
    // 预约相关
    appointmentStatusColorMap: APPOINTMENT_STATUS_COLOR_MAP,
    hasAppointment: false,
    canModifyAppointment: false,
    appointmentButtonText: "补充预约",
  },

  onLoad(this: DemandDetailPageInstance, options: Record<string, string>) {
    const id = options.id ? Number(options.id) : 0;
    if (!id) {
      this.setData({
        loading: false,
        error: "需求单参数缺失",
      });
      return;
    }
    if (!requireLogin()) {
      return;
    }
    void this.loadDemand(id);
  },

  onShow(this: DemandDetailPageInstance) {
    const demandId = this.data.demand?.id;
    if (!demandId) {
      return;
    }
    if (!requireLogin()) {
      return;
    }
    void this.loadDemand(demandId);
  },

  buildStatusSteps(this: DemandDetailPageInstance, currentStatus: CustomDemandStatus): StatusStep[] {
    const currentIndex = CUSTOM_DEMAND_STATUS_FLOW.indexOf(currentStatus);
    return CUSTOM_DEMAND_STATUS_FLOW.map((status, index) => ({
      status,
      label: DEMAND_STATUS_MAP[status] || status,
      active: status === currentStatus,
      done: index < currentIndex,
    }));
  },

  async loadDemand(this: DemandDetailPageInstance, id: number) {
    this.setData({
      loading: true,
      error: "",
    });
    try {
      const demandData = await getDemandDetail(id);
      // 添加状态中文文字映射
      const demand = {
        ...demandData,
        statusText: DEMAND_STATUS_MAP[demandData.status] || demandData.status,
      };
      
      // 处理预约摘要的格式化
      if (demand.currentAppointment) {
        const apt = demand.currentAppointment;
        demand.currentAppointment = {
          ...apt,
          statusText: APPOINTMENT_STATUS_MAP[apt.status as AppointmentStatus] || apt.status,
          scheduledDateText: apt.scheduledDate || "",
          timeSlotText: formatTimeSlotShort(apt.timeSlot),
        };
      }
      
      const statusSteps = this.buildStatusSteps(demand.status);
      
      // 计算预约按钮状态
      const hasAppointment = !!demand.currentAppointment;
      const canModifyAppointment = hasAppointment && 
        (demand.currentAppointment!.status === "pending" || demand.currentAppointment!.status === "confirmed");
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
    } catch (error) {
      this.setData({
        loading: false,
        error: error instanceof Error ? error.message : "需求单加载失败",
      });
    }
  },

  previewImage(this: DemandDetailPageInstance, event: WechatMiniprogram.BaseEvent<{ url: string }>) {
    const { url } = event.currentTarget.dataset;
    const urls = this.data.demand?.files.map((f) => f.fileUrl) || [];
    wx.previewImage({
      current: url,
      urls,
    });
  },

  contactMerchant(this: DemandDetailPageInstance) {
    const demand = this.data.demand;
    if (!demand) {
      return;
    }
    const productName = demand.product?.name || "定制需求";
    wx.showModal({
      title: "联系商家",
      content: `可先围绕"${productName}"咨询进度、报价和安装方式。`,
      showCancel: false,
    });
  },

  goAppointment(this: DemandDetailPageInstance) {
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
    } else if (canModifyAppointment) {
      // 有预约且可修改：跳转到编辑模式
      wx.navigateTo({
        url: `/pages/appointment-form/index?demandId=${demand.id}&appointmentId=${demand.currentAppointment!.id}`,
      });
    } else {
      // 有预约且不可修改：跳转到预约详情
      wx.navigateTo({
        url: `/pages/appointment-detail/index?id=${demand.currentAppointment!.id}`,
      });
    }
  },
});
