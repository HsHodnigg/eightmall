import { getAppointmentDetail } from "../../services/appointment";
import type { MeasureAppointment, AppointmentStatus } from "../../types/appointment";
import {
  APPOINTMENT_STATUS_COLOR_MAP,
  APPOINTMENT_STATUS_MAP,
  APPOINTMENT_STATUS_FLOW,
  formatTimeSlot,
} from "../../types/appointment";
import { requireLogin } from "../../utils/auth";

interface StatusStep {
  status: AppointmentStatus;
  label: string;
  active: boolean;
  done: boolean;
}

interface AppointmentDetailPageData {
  loading: boolean;
  error: string;
  appointment: MeasureAppointment | null;
  statusColorMap: Record<AppointmentStatus, string>;
  statusSteps: StatusStep[];
}

interface AppointmentDetailPageInstance {
  data: AppointmentDetailPageData;
  setData(data: Partial<AppointmentDetailPageData>): void;
  loadAppointment(id: number): Promise<void>;
  buildStatusSteps(status: AppointmentStatus): StatusStep[];
}

/**
 * 获取状态说明文案。
 */
function getStatusDescription(status: AppointmentStatus) {
  const descriptions: Record<AppointmentStatus, string> = {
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
    statusColorMap: APPOINTMENT_STATUS_COLOR_MAP,
    statusSteps: [],
  },

  onLoad(this: AppointmentDetailPageInstance, options: Record<string, string>) {
    const id = options.id ? Number(options.id) : 0;
    if (!id) {
      this.setData({
        loading: false,
        error: "预约单参数缺失",
      });
      return;
    }
    if (!requireLogin()) {
      return;
    }
    void this.loadAppointment(id);
  },

  onShow(this: AppointmentDetailPageInstance) {
    const appointmentId = this.data.appointment?.id;
    if (!appointmentId) {
      return;
    }
    if (!requireLogin()) {
      return;
    }
    void this.loadAppointment(appointmentId);
  },

  buildStatusSteps(this: AppointmentDetailPageInstance, currentStatus: AppointmentStatus): StatusStep[] {
    // 如果是取消状态，单独显示
    if (currentStatus === "cancelled") {
      return [
        {
          status: "cancelled",
          label: APPOINTMENT_STATUS_MAP.cancelled,
          active: true,
          done: false,
        },
      ];
    }

    const currentIndex = APPOINTMENT_STATUS_FLOW.indexOf(currentStatus);
    return APPOINTMENT_STATUS_FLOW.map((status, index) => ({
      status,
      label: APPOINTMENT_STATUS_MAP[status] || status,
      active: status === currentStatus,
      done: index < currentIndex,
    }));
  },

  async loadAppointment(this: AppointmentDetailPageInstance, id: number) {
    this.setData({
      loading: true,
      error: "",
    });
    try {
      const appointmentData = await getAppointmentDetail(id);
      // 添加额外格式化字段
      const appointment = {
        ...appointmentData,
        statusText: APPOINTMENT_STATUS_MAP[appointmentData.status] || appointmentData.status,
        statusDescription: getStatusDescription(appointmentData.status),
        timeSlotFullText: formatTimeSlot(appointmentData.timeSlot),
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
    } catch (error) {
      this.setData({
        loading: false,
        error: error instanceof Error ? error.message : "预约单加载失败",
      });
    }
  },

  makePhoneCall(this: AppointmentDetailPageInstance) {
    const phone = this.data.appointment?.contactPhone;
    if (!phone) {
      return;
    }
    wx.makePhoneCall({
      phoneNumber: phone,
    });
  },

  goDemandDetail(this: AppointmentDetailPageInstance) {
    const demandId = this.data.appointment?.demandId;
    if (!demandId) {
      return;
    }
    wx.navigateTo({
      url: `/pages/demand-detail/index?id=${demandId}`,
    });
  },
});
