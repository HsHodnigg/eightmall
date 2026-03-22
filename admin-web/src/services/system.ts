import { request } from "./request";

export interface SystemConfig {
  configKey: string;
  configValue: string;
  description: string;
  updatedAt: string;
}

export async function getSystemConfigs(): Promise<SystemConfig[]> {
  return request.get("/admin/system/configs");
}

export async function updateSystemConfig(
  key: string,
  configValue: string
): Promise<void> {
  await request.patch(`/admin/system/configs/${key}`, { configValue });
}
