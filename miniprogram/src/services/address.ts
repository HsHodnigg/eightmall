import type { AddressFormData, AddressItem } from "../types/address";
import { request } from "../utils/request";

export function fetchAddresses() {
  return request<AddressItem[]>({
    url: "/api/app/addresses",
    method: "GET",
  });
}

export function fetchDefaultAddress() {
  return request<AddressItem | null>({
    url: "/api/app/addresses/default",
    method: "GET",
  });
}

export function fetchAddressDetail(id: number) {
  return request<AddressItem>({
    url: `/api/app/addresses/${id}`,
    method: "GET",
  });
}

export function createAddress(payload: AddressFormData) {
  return request<AddressItem>({
    url: "/api/app/addresses",
    method: "POST",
    data: payload,
  });
}

export function updateAddress(id: number, payload: AddressFormData) {
  return request<AddressItem>({
    url: `/api/app/addresses/${id}`,
    method: "PUT",
    data: payload,
  });
}

export function deleteAddress(id: number) {
  return request<boolean>({
    url: `/api/app/addresses/${id}`,
    method: "DELETE",
  });
}
