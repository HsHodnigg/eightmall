import { useEffect, useMemo, useState } from "react";
import {
  Button,
  Card,
  Descriptions,
  Drawer,
  Image,
  Input,
  Select,
  Space,
  Table,
  Tag,
  Typography,
  message,
} from "antd";
import type { ColumnsType, TablePaginationConfig } from "antd/es/table";
import { FileTextOutlined } from "@ant-design/icons";
import { addFollowRecord, getDemandDetail, getDemandList, updateDemandStatus } from "@/services/demand";
import type { CustomDemand, CustomDemandStatus } from "@/types/api";

const STATUS_OPTIONS = [
  { label: "全部状态", value: "" },
  { label: "新需求", value: "new" },
  { label: "已联系", value: "contacted" },
  { label: "已安排量尺", value: "measuring_scheduled" },
  { label: "量尺完成", value: "measuring_done" },
  { label: "已报价", value: "quoted" },
  { label: "已转化", value: "converted" },
  { label: "已关闭", value: "closed" },
] as const;

const STATUS_MAP: Record<CustomDemandStatus, { color: string; text: string }> = {
  new: { color: "gold", text: "新需求" },
  contacted: { color: "blue", text: "已联系" },
  measuring_scheduled: { color: "cyan", text: "已安排量尺" },
  measuring_done: { color: "purple", text: "量尺完成" },
  quoted: { color: "green", text: "已报价" },
  converted: { color: "orange", text: "已转化" },
  closed: { color: "default", text: "已关闭" },
};

function formatStatus(status: CustomDemandStatus) {
  return STATUS_MAP[status] ?? { color: "default", text: status };
}

function formatDateTime(value?: string | null) {
  return value ? value.replace("T", " ").slice(0, 19) : "-";
}

function formatAmount(amount?: number | null) {
  if (amount == null) return "-";
  return `￥${(amount / 100).toFixed(2)}`;
}

function formatBudget(min?: number | null, max?: number | null) {
  if (min == null && max == null) return "-";
  if (min != null && max != null) {
    return `${formatAmount(min)} - ${formatAmount(max)}`;
  }
  if (min != null) return `${formatAmount(min)} 起`;
  return `最高 ${formatAmount(max)}`;
}

function formatTimeSlot(slot?: string | null) {
  if (!slot) return "-";
  const map: Record<string, string> = {
    morning: "上午",
    afternoon: "下午",
    evening: "晚间",
  };
  return map[slot] ?? slot;
}

function DemandsPage() {
  const [messageApi, contextHolder] = message.useMessage();
  const [loading, setLoading] = useState(false);
  const [status, setStatus] = useState<CustomDemandStatus | "">("");
  const [keyword, setKeyword] = useState("");
  const [demands, setDemands] = useState<CustomDemand[]>([]);
  const [pagination, setPagination] = useState({ current: 1, pageSize: 10, total: 0 });

  // 详情抽屉相关
  const [detailOpen, setDetailOpen] = useState(false);
  const [detailLoading, setDetailLoading] = useState(false);
  const [currentDemand, setCurrentDemand] = useState<CustomDemand | null>(null);
  const [updating, setUpdating] = useState(false);
  const [newStatus, setNewStatus] = useState<CustomDemandStatus | "">("");
  const [closedReason, setClosedReason] = useState("");
  const [followContent, setFollowContent] = useState("");

  async function loadDemands(page = pagination.current, pageSize = pagination.pageSize) {
    try {
      setLoading(true);
      const result = await getDemandList({
        status: status || undefined,
        keyword: keyword || undefined,
        page,
        pageSize,
      });
      setDemands(result.list);
      setPagination({ current: result.page, pageSize: result.pageSize, total: result.total });
    } catch (error) {
      messageApi.error(error instanceof Error ? error.message : "加载需求单失败");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    void loadDemands(1);
  }, [status]);

  async function openDetail(id: number) {
    try {
      setDetailOpen(true);
      setDetailLoading(true);
      setNewStatus("");
      setClosedReason("");
      setFollowContent("");
      const detail = await getDemandDetail(id);
      setCurrentDemand(detail);
    } catch (error) {
      messageApi.error(error instanceof Error ? error.message : "加载需求单详情失败");
    } finally {
      setDetailLoading(false);
    }
  }

  async function handleUpdateStatus() {
    if (!currentDemand || !newStatus) return;
    // 关闭状态必须填写关闭原因
    if (newStatus === "closed" && !closedReason.trim()) {
      messageApi.error("关闭需求单时必须填写关闭原因");
      return;
    }
    try {
      setUpdating(true);
      const updated = await updateDemandStatus(currentDemand.id, {
        status: newStatus,
        closedReason: newStatus === "closed" ? closedReason.trim() : undefined,
      });
      messageApi.success("状态更新成功");
      setCurrentDemand(updated);
      setNewStatus("");
      setClosedReason("");
      // 更新列表中的数据
      setDemands((prev) => prev.map((item) => (item.id === updated.id ? updated : item)));
    } catch (error) {
      messageApi.error(error instanceof Error ? error.message : "更新状态失败");
    } finally {
      setUpdating(false);
    }
  }

  async function handleAddFollowRecord() {
    if (!currentDemand || !followContent.trim()) return;
    try {
      setUpdating(true);
      const updated = await addFollowRecord(currentDemand.id, { content: followContent.trim() });
      messageApi.success("跟进记录添加成功");
      setCurrentDemand(updated);
      setFollowContent("");
      // 更新列表中的数据
      setDemands((prev) => prev.map((item) => (item.id === updated.id ? updated : item)));
    } catch (error) {
      messageApi.error(error instanceof Error ? error.message : "添加跟进记录失败");
    } finally {
      setUpdating(false);
    }
  }

  function handleTableChange(paginationConfig: TablePaginationConfig) {
    void loadDemands(paginationConfig.current ?? 1, paginationConfig.pageSize ?? 10);
  }

  function handleSearch() {
    void loadDemands(1);
  }

  const columns: ColumnsType<CustomDemand> = useMemo(
    () => [
      {
        title: "需求单号",
        dataIndex: "demandNo",
        width: 160,
        render: (value: string) => <Typography.Text strong>{value}</Typography.Text>,
      },
      {
        title: "关联商品",
        dataIndex: ["product", "name"],
        width: 200,
        render: (_: unknown, record: CustomDemand) => record.product?.name ?? "-",
      },
      {
        title: "联系人",
        dataIndex: "contactName",
        width: 100,
      },
      {
        title: "联系电话",
        dataIndex: "contactPhone",
        width: 130,
      },
      {
        title: "状态",
        dataIndex: "status",
        width: 120,
        render: (value: CustomDemandStatus) => {
          const meta = formatStatus(value);
          return <Tag color={meta.color}>{meta.text}</Tag>;
        },
      },
      {
        title: "创建时间",
        dataIndex: "createdAt",
        width: 180,
        render: (value: string) => formatDateTime(value),
      },
      {
        title: "操作",
        key: "actions",
        width: 100,
        render: (_: unknown, record: CustomDemand) => (
          <Button size="small" icon={<FileTextOutlined />} onClick={() => void openDetail(record.id)}>
            查看详情
          </Button>
        ),
      },
    ],
    [],
  );

  return (
    <>
      {contextHolder}
      <Card
        title="需求单管理"
        extra={
          <Space>
            <Select
              value={status}
              style={{ width: 140 }}
              options={STATUS_OPTIONS as unknown as { label: string; value: string }[]}
              onChange={(value) => setStatus(value as CustomDemandStatus | "")}
            />
            <Input.Search
              placeholder="需求单号/联系人/手机号"
              value={keyword}
              style={{ width: 200 }}
              onChange={(e) => setKeyword(e.target.value)}
              onSearch={handleSearch}
              allowClear
            />
            <Button onClick={() => void loadDemands()}>刷新</Button>
          </Space>
        }
      >
        <Table<CustomDemand>
          rowKey="id"
          loading={loading}
          columns={columns}
          dataSource={demands}
          pagination={{
            current: pagination.current,
            pageSize: pagination.pageSize,
            total: pagination.total,
            showSizeChanger: true,
            showTotal: (total) => `共 ${total} 条`,
          }}
          onChange={handleTableChange}
        />
      </Card>

      <Drawer
        width={640}
        title="需求单详情"
        open={detailOpen}
        onClose={() => {
          setDetailOpen(false);
          setCurrentDemand(null);
        }}
        loading={detailLoading}
      >
        {currentDemand ? (
          <Space direction="vertical" size={20} style={{ width: "100%" }}>
            {/* 基本信息 */}
            <Descriptions column={2} bordered size="small" title="基本信息">
              <Descriptions.Item label="需求单号">{currentDemand.demandNo}</Descriptions.Item>
              <Descriptions.Item label="状态">
                <Tag color={formatStatus(currentDemand.status).color}>
                  {formatStatus(currentDemand.status).text}
                </Tag>
              </Descriptions.Item>
              <Descriptions.Item label="创建时间">{formatDateTime(currentDemand.createdAt)}</Descriptions.Item>
              <Descriptions.Item label="更新时间">{formatDateTime(currentDemand.updatedAt)}</Descriptions.Item>
            </Descriptions>

            {/* 客户信息 */}
            <Descriptions column={2} bordered size="small" title="客户信息">
              <Descriptions.Item label="联系人">{currentDemand.contactName}</Descriptions.Item>
              <Descriptions.Item label="联系电话">{currentDemand.contactPhone}</Descriptions.Item>
              <Descriptions.Item label="地区" span={2}>
                {[currentDemand.province, currentDemand.city, currentDemand.district].filter(Boolean).join(" ")}
              </Descriptions.Item>
              {currentDemand.communityName && (
                <Descriptions.Item label="小区" span={2}>
                  {currentDemand.communityName}
                </Descriptions.Item>
              )}
              {currentDemand.detailAddress && (
                <Descriptions.Item label="详细地址" span={2}>
                  {currentDemand.detailAddress}
                </Descriptions.Item>
              )}
            </Descriptions>

            {/* 需求信息 */}
            <Descriptions column={2} bordered size="small" title="需求信息">
              {currentDemand.sizeText && (
                <Descriptions.Item label="尺寸说明" span={2}>
                  {currentDemand.sizeText}
                </Descriptions.Item>
              )}
              <Descriptions.Item label="预算范围" span={2}>
                {formatBudget(currentDemand.budgetMin, currentDemand.budgetMax)}
              </Descriptions.Item>
              {currentDemand.stylePreference && (
                <Descriptions.Item label="风格偏好">{currentDemand.stylePreference}</Descriptions.Item>
              )}
              {currentDemand.materialPreference && (
                <Descriptions.Item label="材质偏好">{currentDemand.materialPreference}</Descriptions.Item>
              )}
              {currentDemand.colorPreference && (
                <Descriptions.Item label="颜色偏好">{currentDemand.colorPreference}</Descriptions.Item>
              )}
              {currentDemand.installRequired != null && (
                <Descriptions.Item label="需要安装">
                  {currentDemand.installRequired ? "是" : "否"}
                </Descriptions.Item>
              )}
              {currentDemand.preferredMeasureDate && (
                <Descriptions.Item label="期望量尺日期">{currentDemand.preferredMeasureDate}</Descriptions.Item>
              )}
              {currentDemand.measureTimeSlot && (
                <Descriptions.Item label="期望量尺时段">
                  {formatTimeSlot(currentDemand.measureTimeSlot)}
                </Descriptions.Item>
              )}
              {currentDemand.remark && (
                <Descriptions.Item label="备注" span={2}>
                  {currentDemand.remark}
                </Descriptions.Item>
              )}
            </Descriptions>

            {/* 关联商品 */}
            {currentDemand.product && (
              <Card size="small" title="关联商品">
                <Space align="start">
                  <Image
                    width={64}
                    height={64}
                    src={currentDemand.product.coverImage}
                    style={{ objectFit: "cover", borderRadius: 8 }}
                  />
                  <Space direction="vertical" size={0}>
                    <Typography.Text strong>{currentDemand.product.name}</Typography.Text>
                    <Typography.Text type="secondary">
                      {currentDemand.product.priceDisplayMode === "starting_from" ? "起售价：" : ""}
                      {formatAmount(currentDemand.product.displayPrice)}
                    </Typography.Text>
                  </Space>
                </Space>
              </Card>
            )}

            {/* 附件列表 */}
            {currentDemand.files && currentDemand.files.length > 0 && (
              <Card size="small" title="附件图片">
                <Image.PreviewGroup>
                  <Space wrap>
                    {currentDemand.files.map((file) => (
                      <Image
                        key={file.id}
                        width={100}
                        height={100}
                        src={file.fileUrl}
                        style={{ objectFit: "cover", borderRadius: 8 }}
                      />
                    ))}
                  </Space>
                </Image.PreviewGroup>
              </Card>
            )}

            {/* 跟进记录 */}
            {currentDemand.latestFollowRecord && (
              <Card size="small" title="最近跟进记录">
                <Typography.Paragraph>{currentDemand.latestFollowRecord}</Typography.Paragraph>
              </Card>
            )}

            {/* 操作区域 */}
            <Card size="small" title="操作">
              <Space direction="vertical" size={16} style={{ width: "100%" }}>
                {/* 更新状态 */}
                <Space direction="vertical" style={{ width: "100%" }}>
                  <Space>
                    <Typography.Text>更新状态：</Typography.Text>
                    <Select
                      value={newStatus}
                      style={{ width: 160 }}
                      placeholder="选择目标状态"
                      options={STATUS_OPTIONS.filter((opt) => opt.value !== "" && opt.value !== currentDemand.status)}
                      onChange={(value) => {
                        setNewStatus(value as CustomDemandStatus);
                        setClosedReason("");
                      }}
                    />
                    <Button
                      type="primary"
                      loading={updating}
                      disabled={!newStatus || (newStatus === "closed" && !closedReason.trim())}
                      onClick={() => void handleUpdateStatus()}
                    >
                      确认更新
                    </Button>
                  </Space>
                  {newStatus === "closed" && (
                    <div style={{ marginTop: 8 }}>
                      <Typography.Text type="danger">* </Typography.Text>
                      <Typography.Text>关闭原因：</Typography.Text>
                      <Input.TextArea
                        value={closedReason}
                        onChange={(e) => setClosedReason(e.target.value)}
                        placeholder="请输入关闭原因（必填）"
                        maxLength={500}
                        showCount
                        rows={3}
                        style={{ marginTop: 8 }}
                      />
                    </div>
                  )}
                </Space>

                {/* 添加跟进记录 */}
                <Space direction="vertical" style={{ width: "100%" }}>
                  <Typography.Text>添加跟进备注：</Typography.Text>
                  <Input.TextArea
                    value={followContent}
                    onChange={(e) => setFollowContent(e.target.value)}
                    placeholder="请输入跟进内容..."
                    maxLength={500}
                    showCount
                    rows={3}
                  />
                  <Button
                    type="primary"
                    loading={updating}
                    disabled={!followContent.trim()}
                    onClick={() => void handleAddFollowRecord()}
                  >
                    添加记录
                  </Button>
                </Space>
              </Space>
            </Card>
          </Space>
        ) : null}
      </Drawer>
    </>
  );
}

export default DemandsPage;
