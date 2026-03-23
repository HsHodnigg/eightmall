import type { CustomDemandStatus } from "@/types/api";

export const CUSTOM_DEMAND_STATUS_FILTER_OPTIONS = [
  { label: "全部状态", value: "" },
  { label: "新需求", value: "new" },
  { label: "已联系", value: "contacted" },
  { label: "已安排量尺", value: "measuring_scheduled" },
  { label: "量尺完成", value: "measuring_done" },
  { label: "已报价", value: "quoted" },
  { label: "已转化", value: "converted" },
  { label: "已关闭", value: "closed" },
] as const satisfies ReadonlyArray<{ label: string; value: CustomDemandStatus | "" }>;

export const CUSTOM_DEMAND_STATUS_META: Record<CustomDemandStatus, { color: string; text: string }> = {
  new: { color: "gold", text: "新需求" },
  contacted: { color: "blue", text: "已联系" },
  measuring_scheduled: { color: "cyan", text: "已安排量尺" },
  measuring_done: { color: "purple", text: "量尺完成" },
  quoted: { color: "green", text: "已报价" },
  converted: { color: "orange", text: "已转化" },
  closed: { color: "default", text: "已关闭" },
};

export const CUSTOM_DEMAND_ALLOWED_TRANSITIONS: Record<CustomDemandStatus, CustomDemandStatus[]> = {
  new: ["contacted", "closed"],
  contacted: ["measuring_scheduled", "closed"],
  measuring_scheduled: ["measuring_done", "closed"],
  measuring_done: ["quoted", "closed"],
  quoted: ["converted", "closed"],
  converted: ["closed"],
  closed: [],
};
