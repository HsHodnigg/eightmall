import type { ReactNode } from "react";
import { Navigate, useLocation } from "react-router-dom";
import { getAdminToken } from "@/utils/storage";

interface AuthGuardProps {
  children: ReactNode;
}

export function AuthGuard({ children }: AuthGuardProps) {
  const location = useLocation();
  const token = getAdminToken();

  if (!token) {
    return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  }

  return <>{children}</>;
}
