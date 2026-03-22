import { useEffect, useMemo, useState } from "react";
import { Button, Card, Descriptions, Drawer, Image, Select, Space, Table, Tag, Typography, message } from "antd";
import type { ColumnsType } from "antd/es/table";
import {
  completeAdminOrder,
  fetchAdminOrderDetail,
  fetchAdminOrders,
  shipAdminOrder,
  type OrderItem,
  type OrderStatus,
} from "@/services/order";

const STATUS_OPTIONS = [
  { label: "全部状态", value: "" },
  { label: "待支付", value: "pending_payment" },
  { label: "已支付", value: "paid" },
  { label: "已发货", value: "shipped" },
  { label: "已完成", value: "completed" },
  { label: "已取消", value: "cancelled" },
] as const;

function formatAmount(amount: number) {
  return `￥${(amount / 100).toFixed(2)}`;
}

function formatStatus(status: OrderStatus) {
  switch (status) {
    case "pending_payment":
      return { color: "gold", text: "待支付" };
    case "paid":
      return { color: "blue", text: "已支付" };
    case "shipped":
      return { color: "cyan", text: "已发货" };
    case "completed":
      return { color: "green", text: "已完成" };
    case "cancelled":
      return { color: "default", text: "已取消" };
    default:
      return { color: "default", text: status };
  }
}

function formatSource(source: OrderItem["source"]) {
  return source === "cart" ? "购物车下单" : "立即购买";
}

function formatDateTime(value?: string | null) {
  return value ? value.replace("T", " ").slice(0, 19) : "-";
}

function OrdersPage() {
  const [messageApi, contextHolder] = message.useMessage();
  const [loading, setLoading] = useState(false);
  const [updatingId, setUpdatingId] = useState<number | null>(null);
  const [status, setStatus] = useState<OrderStatus | "">("");
  const [orders, setOrders] = useState<OrderItem[]>([]);
  const [detailOpen, setDetailOpen] = useState(false);
  const [detailLoading, setDetailLoading] = useState(false);
  const [currentOrder, setCurrentOrder] = useState<OrderItem | null>(null);

  async function loadOrders(nextStatus = status) {
    try {
      setLoading(true);
      const result = await fetchAdminOrders({
        status: nextStatus || undefined,
      });
      setOrders(result);
    } catch (error) {
      messageApi.error(error instanceof Error ? error.message : "加载订单失败");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    void loadOrders("");
  }, []);

  async function openDetail(id: number) {
    try {
      setDetailOpen(true);
      setDetailLoading(true);
      const detail = await fetchAdminOrderDetail(id);
      setCurrentOrder(detail);
    } catch (error) {
      messageApi.error(error instanceof Error ? error.message : "加载订单详情失败");
    } finally {
      setDetailLoading(false);
    }
  }

  async function handleShip(id: number) {
    try {
      setUpdatingId(id);
      const updated = await shipAdminOrder(id);
      messageApi.success("订单已发货");
      setOrders((prev) => prev.map((item) => (item.id === id ? updated : item)));
      if (currentOrder?.id === id) {
        setCurrentOrder(updated);
      }
    } catch (error) {
      messageApi.error(error instanceof Error ? error.message : "更新订单状态失败");
    } finally {
      setUpdatingId(null);
    }
  }

  async function handleComplete(id: number) {
    try {
      setUpdatingId(id);
      const updated = await completeAdminOrder(id);
      messageApi.success("订单已完成");
      setOrders((prev) => prev.map((item) => (item.id === id ? updated : item)));
      if (currentOrder?.id === id) {
        setCurrentOrder(updated);
      }
    } catch (error) {
      messageApi.error(error instanceof Error ? error.message : "更新订单状态失败");
    } finally {
      setUpdatingId(null);
    }
  }

  const columns: ColumnsType<OrderItem> = useMemo(
    () => [
      {
        title: "订单",
        dataIndex: "orderNo",
        render: (_, record) => (
          <Space direction="vertical" size={2}>
            <Typography.Text strong>{record.orderNo}</Typography.Text>
            <Typography.Text type="secondary">用户 ID：{record.userId}</Typography.Text>
          </Space>
        ),
      },
      {
        title: "收货信息",
        render: (_, record) => (
          <Space direction="vertical" size={2}>
            <Typography.Text>{record.address?.receiverName ?? "-"}</Typography.Text>
            <Typography.Text type="secondary">{record.address?.phone ?? "-"}</Typography.Text>
          </Space>
        ),
        width: 180,
      },
      {
        title: "订单摘要",
        render: (_, record) => (
          <Space direction="vertical" size={2}>
            <Typography.Text>{formatSource(record.source)}</Typography.Text>
            <Typography.Text type="secondary">
              {record.itemCount} 件商品，共 {record.totalQuantity} 件
            </Typography.Text>
          </Space>
        ),
        width: 180,
      },
      {
        title: "金额",
        width: 120,
        render: (_, record) => <Typography.Text strong>{formatAmount(record.finalAmount)}</Typography.Text>,
      },
      {
        title: "状态",
        dataIndex: "status",
        width: 120,
        render: (value: OrderStatus) => {
          const meta = formatStatus(value);
          return <Tag color={meta.color}>{meta.text}</Tag>;
        },
      },
      {
        title: "下单时间",
        dataIndex: "createdAt",
        width: 180,
        render: (value: string) => formatDateTime(value),
      },
      {
        title: "操作",
        key: "actions",
        width: 220,
        render: (_, record) => (
          <Space wrap>
            <Button size="small" onClick={() => void openDetail(record.id)}>
              查看详情
            </Button>
            {record.status === "paid" ? (
              <Button size="small" type="primary" loading={updatingId === record.id} onClick={() => void handleShip(record.id)}>
                标记发货
              </Button>
            ) : null}
            {record.status === "shipped" ? (
              <Button size="small" type="primary" loading={updatingId === record.id} onClick={() => void handleComplete(record.id)}>
                标记完成
              </Button>
            ) : null}
          </Space>
        ),
      },
    ],
    [currentOrder?.id, updatingId],
  );

  return (
    <>
      {contextHolder}
      <Card
        title="订单管理"
        extra={
          <Space>
            <Select
              value={status}
              style={{ width: 160 }}
              options={STATUS_OPTIONS as unknown as { label: string; value: string }[]}
              onChange={(value) => {
                setStatus(value as OrderStatus | "");
                void loadOrders(value as OrderStatus | "");
              }}
            />
            <Button onClick={() => void loadOrders()}>刷新</Button>
          </Space>
        }
      >
        <Table<OrderItem>
          rowKey="id"
          loading={loading}
          columns={columns}
          dataSource={orders}
          pagination={{ pageSize: 10, showSizeChanger: false }}
        />
      </Card>

      <Drawer
        width={560}
        title="订单详情"
        open={detailOpen}
        onClose={() => {
          setDetailOpen(false);
          setCurrentOrder(null);
        }}
        loading={detailLoading}
      >
        {currentOrder ? (
          <Space direction="vertical" size={20} style={{ width: "100%" }}>
            <Descriptions column={1} bordered size="small">
              <Descriptions.Item label="订单号">{currentOrder.orderNo}</Descriptions.Item>
              <Descriptions.Item label="用户 ID">{currentOrder.userId}</Descriptions.Item>
              <Descriptions.Item label="订单来源">{formatSource(currentOrder.source)}</Descriptions.Item>
              <Descriptions.Item label="订单状态">
                <Tag color={formatStatus(currentOrder.status).color}>{formatStatus(currentOrder.status).text}</Tag>
              </Descriptions.Item>
              <Descriptions.Item label="下单时间">{formatDateTime(currentOrder.createdAt)}</Descriptions.Item>
              <Descriptions.Item label="支付时间">{formatDateTime(currentOrder.paidAt)}</Descriptions.Item>
              <Descriptions.Item label="应付金额">{formatAmount(currentOrder.finalAmount)}</Descriptions.Item>
              <Descriptions.Item label="收货地址">
                {currentOrder.address
                  ? `${currentOrder.address.receiverName} ${currentOrder.address.phone} ${currentOrder.address.fullAddress}`
                  : "-"}
              </Descriptions.Item>
            </Descriptions>

            <Card size="small" title="商品快照">
              <Space direction="vertical" size={16} style={{ width: "100%" }}>
                {currentOrder.items.map((item) => (
                  <Space key={`${currentOrder.id}-${item.productId}`} align="start">
                    <Image width={64} height={64} src={item.coverImage} style={{ objectFit: "cover", borderRadius: 8 }} />
                    <Space direction="vertical" size={0}>
                      <Typography.Text strong>{item.name}</Typography.Text>
                      {item.subtitle ? <Typography.Text type="secondary">{item.subtitle}</Typography.Text> : null}
                      <Typography.Text type="secondary">
                        数量：{item.quantity}，小计：{formatAmount(item.subtotalAmount)}
                      </Typography.Text>
                    </Space>
                  </Space>
                ))}
              </Space>
            </Card>

            <Space>
              {currentOrder.status === "paid" ? (
                <Button type="primary" loading={updatingId === currentOrder.id} onClick={() => void handleShip(currentOrder.id)}>
                  标记发货
                </Button>
              ) : null}
              {currentOrder.status === "shipped" ? (
                <Button type="primary" loading={updatingId === currentOrder.id} onClick={() => void handleComplete(currentOrder.id)}>
                  标记完成
                </Button>
              ) : null}
            </Space>
          </Space>
        ) : null}
      </Drawer>
    </>
  );
}

export default OrdersPage;
