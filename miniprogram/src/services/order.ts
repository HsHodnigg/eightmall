import type {
  OrderCreatePayload,
  OrderDetail,
  OrderListParams,
  OrderPreviewPayload,
  OrderSettlement,
} from "../types/order";
import { request } from "../utils/request";
import { formatAmount, formatPrice } from "../utils/product";

function formatOrderStatus(status: string) {
  switch (status) {
    case "pending_payment":
      return "待支付";
    case "paid":
      return "已支付";
    case "shipped":
      return "已发货";
    case "completed":
      return "已完成";
    case "cancelled":
      return "已取消";
    default:
      return status;
  }
}

function formatOrderSource(source: string) {
  return source === "cart" ? "购物车下单" : "立即购买";
}

function formatOrderTime(value?: string | null) {
  if (!value) {
    return "";
  }
  return value.replace("T", " ").slice(0, 19);
}

function normalizeSettlement(settlement: OrderSettlement): OrderSettlement {
  return {
    ...settlement,
    items: settlement.items.map((item) => ({
      ...item,
      displayPriceText: formatPrice(item.displayPrice, item.priceMode),
      subtotalAmountText: formatAmount(item.subtotalAmount),
    })),
    totalAmountText: formatAmount(settlement.totalAmount),
    freightAmountText: formatAmount(settlement.freightAmount),
    payAmountText: formatAmount(settlement.payAmount),
    finalAmountText: formatAmount(settlement.finalAmount),
  };
}

function normalizeOrder(order: OrderDetail): OrderDetail {
  const settlement = normalizeSettlement(order);
  return {
    ...order,
    ...settlement,
    statusText: formatOrderStatus(order.status),
    sourceText: formatOrderSource(order.source),
    createdAtText: formatOrderTime(order.createdAt),
    paidAtText: formatOrderTime(order.paidAt),
  };
}

export async function previewOrder(payload: OrderPreviewPayload) {
  const settlement = await request<OrderSettlement>({
    url: "/api/app/orders/preview",
    method: "POST",
    data: payload,
  });
  return normalizeSettlement(settlement);
}

export async function createOrder(payload: OrderCreatePayload) {
  const order = await request<OrderDetail>({
    url: "/api/app/orders",
    method: "POST",
    data: payload,
  });
  return normalizeOrder(order);
}

export async function mockPayOrder(orderId: number) {
  const order = await request<OrderDetail>({
    url: `/api/app/orders/${orderId}/pay`,
    method: "POST",
  });
  return normalizeOrder(order);
}

export async function fetchOrders(params: OrderListParams = {}) {
  const query = params.status ? `?status=${encodeURIComponent(params.status)}` : "";
  const orders = await request<OrderDetail[]>({
    url: `/api/app/orders${query}`,
    method: "GET",
  });
  return orders.map(normalizeOrder);
}

export async function fetchOrderDetail(orderId: number) {
  const order = await request<OrderDetail>({
    url: `/api/app/orders/${orderId}`,
    method: "GET",
  });
  return normalizeOrder(order);
}
