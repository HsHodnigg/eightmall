export interface AddressItem {
  id: number;
  receiverName: string;
  phone: string;
  province: string;
  city: string;
  district: string;
  detailAddress: string;
  fullAddress: string;
  isDefault: boolean;
}

export interface AddressFormData {
  receiverName: string;
  phone: string;
  province: string;
  city: string;
  district: string;
  detailAddress: string;
  isDefault: boolean;
}
