import { useMemo } from "react";
import { getAdminProfile, getAdminToken } from "@/utils/storage";

export function useAdminAuth() {
  return useMemo(
    () => ({
      token: getAdminToken(),
      profile: getAdminProfile(),
      isAuthenticated: Boolean(getAdminToken()),
    }),
    [],
  );
}
