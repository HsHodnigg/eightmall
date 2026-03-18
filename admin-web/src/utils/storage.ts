import type { AdminProfile } from "@/services/auth";

const ADMIN_TOKEN_KEY = "eightmall_admin_token";
const ADMIN_PROFILE_KEY = "eightmall_admin_profile";

export function getAdminToken() {
  return localStorage.getItem(ADMIN_TOKEN_KEY);
}

export function setAdminToken(token: string) {
  localStorage.setItem(ADMIN_TOKEN_KEY, token);
}

export function clearAdminToken() {
  localStorage.removeItem(ADMIN_TOKEN_KEY);
}

export function getAdminProfile() {
  const value = localStorage.getItem(ADMIN_PROFILE_KEY);
  if (!value) {
    return null;
  }
  try {
    return JSON.parse(value) as AdminProfile;
  } catch {
    return null;
  }
}

export function setAdminProfile(profile: AdminProfile) {
  localStorage.setItem(ADMIN_PROFILE_KEY, JSON.stringify(profile));
}

export function clearAdminProfile() {
  localStorage.removeItem(ADMIN_PROFILE_KEY);
}

export function clearAdminSession() {
  clearAdminToken();
  clearAdminProfile();
}
