import { useEffect, useMemo, useState } from "react";
import {
  Button,
  Card,
  DatePicker,
  Descriptions,
  Drawer,
  Form,
  Input,
  InputNumber,
  Modal,
  Select,
  Space,
  Table,
  Tag,
  Typography,
  message,
} from "antd";
import type { ColumnsType, TablePaginationConfig } from "antd/es/table";
import { CalendarOutlined, PlusOutlined } from "@ant-design/icons";
import dayjs from "dayjs";
import {
  MEASURE_APPOINTMENT_STATUS_FILTER_OPTIONS,
  MEASURE_APPOINTMENT_STATUS_META,
  TIME_SLOT_META,
  TIME_SLOT_OPTIONS,
} from "@/constants/measureAppointmentStatus";
import {
  createAppointment,
  getAppointmentDetail,
  getAppointmentList,
  updateAppointmentStatus,
} from "@/services/appointment";
import type { MeasureAppointment, MeasureAppointmentStatus } from "@/types/api";

function formatStatus(status: MeasureAppointmentStatus) {
  return MEASURE_APPOINTMENT_STATUS_META[status] ?? { label: status, color: "default" };
}

function formatDateTime(value?: string | null) {
  return value ? value.replace("T", " ").slice(0, 19) : "-";
}

function formatTimeSlot(slot?: string | null) {
  if (!slot) return "-";
  return TIME_SLOT_META[slot]?.label ?? slot;
}

function formatAddress(record: MeasureAppointment) {
  const parts = [record.province, record.city, record.district, record.communityName, record.detailAddress].filter(
    Boolean,
  );
  return parts.length > 0 ? parts.join(" ") : "-";
}

function AppointmentsPage() {
  const [messageApi, contextHolder] = message.useMessage();
  const [loading, setLoading] = useState(false);
  const [status, setStatus] = useState<MeasureAppointmentStatus | "">("");
  const [keyword, setKeyword] = useState("");
  const [appointments, setAppointments] = useState<MeasureAppointment[]>([]);
  const [pagination, setPagination] = useState({ current: 1, pageSize: 10, total: 0 });

  // 详情抽屉相关
  const [detailOpen, setDetailOpen] = useState(false);
  const [detailLoading, setDetailLoading] = useState(false);
  const [currentAppointment, setCurrentAppointment] = useState<MeasureAppointment | null>(null);
  const [updating, setUpdating] = useState(false);

  // 新建预约弹窗相关
  const [createModalOpen, setCreateModalOpen] = useState(false);
  const [createLoading, setCreateLoading] = useState(false);
  const [createForm] = Form.useForm();

  // 完成量尺弹窗相关
  const [completeModalOpen, setCompleteModalOpen] = useState(false);
  const [completeForm] = Form.useForm();

  async function loadAppointments(page = pagination.current, pageSize = pagination.pageSize) {
    try {
      setLoading(true);
      const result = await getAppointmentList({
        status: status || undefined,
        keyword: keyword || undefined,
        page,
        pageSize,
      });
      setAppointments(result.list);
      setPagination({ current: result.page, pageSize: result.pageSize, total: result.total });
    } catch (error) {
      messageApi.error(error instanceof Error ? error.message : "加载预约列表失败");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    void loadAppointments(1);
  }, [status]);

  async function openDetail(id: number) {
    try {
      setDetailOpen(true);
      setDetailLoading(true);
      const detail = await getAppointmentDetail(id);
      setCurrentAppointment(detail);
    } catch (error) {
      messageApi.error(error instanceof Error ? error.message : "加载预约详情失败");
    } finally {
      setDetailLoading(false);
    }
  }

  async function handleUpdateStatus(newStatus: MeasureAppointmentStatus, extraData?: Record<string, string>) {
    if (!currentAppointment) return;
    try {
      setUpdating(true);
      const updated = await updateAppointmentStatus(currentAppointment.id, {
        status: newStatus,
        ...extraData,
      });
      messageApi.success("状态更新成功");
      setCurrentAppointment(updated);
      // 更新列表中的数据
      setAppointments((prev) => prev.map((item) => (item.id === updated.id ? updated : item)));
    } catch (error) {
      messageApi.error(error instanceof Error ? error.message : "更新状态失败");
    } finally {
      setUpdating(false);
    }
  }

  async function handleConfirm() {
    await handleUpdateStatus("confirmed");
  }

  async function handleVisited() {
    await handleUpdateStatus("visited");
  }

  async function handleCancel() {
    await handleUpdateStatus("cancelled");
  }

  function openCompleteModal() {
    completeForm.resetFields();
    setCompleteModalOpen(true);
  }

  async function handleCompleteSubmit() {
    try {
      const values = await completeForm.validateFields();
      await handleUpdateStatus("completed", {
        measureStaffName: values.measureStaffName,
        measureResult: values.measureResult,
        merchantRemark: values.merchantRemark,
      });
      setCompleteModalOpen(false);
    } catch {
      // 表单校验失败
    }
  }

  function openCreateModal() {
    createForm.resetFields();
    setCreateModalOpen(true);
  }

  async function handleCreateSubmit() {
    try {
      const values = await createForm.validateFields();
      setCreateLoading(true);
      const data = {
        demandId: values.demandId,
        contactName: values.contactName,
        contactPhone: values.contactPhone,
        province: values.province,
        city: values.city,
        district: values.district,
        communityName: values.communityName,
        detailAddress: values.detailAddress,
        scheduledDate: values.scheduledDate.format("YYYY-MM-DD"),
        timeSlot: values.timeSlot,
        customerRemark: values.customerRemark,
      };
      await createAppointment(data);
      messageApi.success("预约创建成功");
      setCreateModalOpen(false);
      void loadAppointments(1);
    } catch (error) {
      if (error instanceof Error) {
        messageApi.error(error.message);
      }
    } finally {
      setCreateLoading(false);
    }
  }

  function handleTableChange(paginationConfig: TablePaginationConfig) {
    void loadAppointments(paginationConfig.current ?? 1, paginationConfig.pageSize ?? 10);
  }

  function handleSearch() {
    void loadAppointments(1);
  }

  const columns: ColumnsType<MeasureAppointment> = useMemo(
    () => [
      {
        title: "预约单号",
        dataIndex: "appointmentNo",
        width: 160,
        render: (value: string) => <Typography.Text strong>{value}</Typography.Text>,
      },
      {
        title: "关联需求单",
        dataIndex: "demandId",
        width: 100,
        render: (value: number | undefined) => (value ? `#${value}` : "-"),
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
        title: "预约日期",
        dataIndex: "scheduledDate",
        width: 120,
      },
      {
        title: "时间段",
        dataIndex: "timeSlot",
        width: 150,
        render: (value: string) => formatTimeSlot(value),
      },
      {
        title: "状态",
        dataIndex: "status",
        width: 100,
        render: (value: MeasureAppointmentStatus) => {
          const meta = formatStatus(value);
          return <Tag color={meta.color}>{meta.label}</Tag>;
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
        render: (_: unknown, record: MeasureAppointment) => (
          <Button size="small" icon={<CalendarOutlined />} onClick={() => void openDetail(record.id)}>
            查看详情
          </Button>
        ),
      },
    ],
    [],
  );

  // 根据当前状态渲染操作按钮
  function renderStatusActions() {
    if (!currentAppointment) return null;
    const { status: currentStatus } = currentAppointment;

    if (currentStatus === "pending") {
      return (
        <Space>
          <Button type="primary" loading={updating} onClick={() => void handleConfirm()}>
            确认预约
          </Button>
          <Button danger loading={updating} onClick={() => void handleCancel()}>
            取消预约
          </Button>
        </Space>
      );
    }

    if (currentStatus === "confirmed") {
      return (
        <Space>
          <Button type="primary" loading={updating} onClick={() => void handleVisited()}>
            标记已上门
          </Button>
          <Button danger loading={updating} onClick={() => void handleCancel()}>
            取消预约
          </Button>
        </Space>
      );
    }

    if (currentStatus === "visited") {
      return (
        <Space>
          <Button type="primary" loading={updating} onClick={openCompleteModal}>
            完成量尺
          </Button>
          <Button danger loading={updating} onClick={() => void handleCancel()}>
            取消预约
          </Button>
        </Space>
      );
    }

    return null;
  }

  return (
    <>
      {contextHolder}
      <Card
        title="预约管理"
        extra={
          <Space>
            <Select
              value={status}
              style={{ width: 140 }}
              options={MEASURE_APPOINTMENT_STATUS_FILTER_OPTIONS as unknown as { label: string; value: string }[]}
              onChange={(value) => setStatus(value as MeasureAppointmentStatus | "")}
            />
            <Input.Search
              placeholder="预约单号/联系人/手机号"
              value={keyword}
              style={{ width: 200 }}
              onChange={(e) => setKeyword(e.target.value)}
              onSearch={handleSearch}
              allowClear
            />
            <Button onClick={() => void loadAppointments()}>刷新</Button>
            <Button type="primary" icon={<PlusOutlined />} onClick={openCreateModal}>
              新建预约
            </Button>
          </Space>
        }
      >
        <Table<MeasureAppointment>
          rowKey="id"
          loading={loading}
          columns={columns}
          dataSource={appointments}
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

      {/* 详情抽屉 */}
      <Drawer
        width={640}
        title="预约详情"
        open={detailOpen}
        onClose={() => {
          setDetailOpen(false);
          setCurrentAppointment(null);
        }}
        loading={detailLoading}
      >
        {currentAppointment ? (
          <Space direction="vertical" size={20} style={{ width: "100%" }}>
            {/* 基本信息 */}
            <Descriptions column={2} bordered size="small" title="基本信息">
              <Descriptions.Item label="预约单号">{currentAppointment.appointmentNo}</Descriptions.Item>
              <Descriptions.Item label="状态">
                <Tag color={formatStatus(currentAppointment.status).color}>
                  {formatStatus(currentAppointment.status).label}
                </Tag>
              </Descriptions.Item>
              <Descriptions.Item label="关联需求单">
                {currentAppointment.demandId ? `#${currentAppointment.demandId}` : "-"}
              </Descriptions.Item>
              <Descriptions.Item label="创建时间">{formatDateTime(currentAppointment.createdAt)}</Descriptions.Item>
            </Descriptions>

            {/* 联系信息 */}
            <Descriptions column={2} bordered size="small" title="联系信息">
              <Descriptions.Item label="联系人">{currentAppointment.contactName}</Descriptions.Item>
              <Descriptions.Item label="联系电话">{currentAppointment.contactPhone}</Descriptions.Item>
            </Descriptions>

            {/* 地址信息 */}
            <Descriptions column={1} bordered size="small" title="地址信息">
              <Descriptions.Item label="完整地址">{formatAddress(currentAppointment)}</Descriptions.Item>
            </Descriptions>

            {/* 预约时间 */}
            <Descriptions column={2} bordered size="small" title="预约时间">
              <Descriptions.Item label="预约日期">{currentAppointment.scheduledDate}</Descriptions.Item>
              <Descriptions.Item label="时间段">{formatTimeSlot(currentAppointment.timeSlot)}</Descriptions.Item>
            </Descriptions>

            {/* 客户备注 */}
            {currentAppointment.customerRemark && (
              <Descriptions column={1} bordered size="small" title="客户备注">
                <Descriptions.Item>{currentAppointment.customerRemark}</Descriptions.Item>
              </Descriptions>
            )}

            {/* 量尺结果 - 仅 visited/completed 状态显示 */}
            {(currentAppointment.status === "visited" || currentAppointment.status === "completed") && (
              <Descriptions column={1} bordered size="small" title="量尺结果">
                <Descriptions.Item label="量尺人员">
                  {currentAppointment.measureStaffName || "-"}
                </Descriptions.Item>
                <Descriptions.Item label="量尺结果">
                  {currentAppointment.measureResult || "-"}
                </Descriptions.Item>
                {currentAppointment.merchantRemark && (
                  <Descriptions.Item label="商家备注">{currentAppointment.merchantRemark}</Descriptions.Item>
                )}
              </Descriptions>
            )}

            {/* 时间记录 */}
            <Descriptions column={2} bordered size="small" title="时间记录">
              {currentAppointment.confirmedAt && (
                <Descriptions.Item label="确认时间">{formatDateTime(currentAppointment.confirmedAt)}</Descriptions.Item>
              )}
              {currentAppointment.completedAt && (
                <Descriptions.Item label="完成时间">{formatDateTime(currentAppointment.completedAt)}</Descriptions.Item>
              )}
              {currentAppointment.cancelledAt && (
                <Descriptions.Item label="取消时间">{formatDateTime(currentAppointment.cancelledAt)}</Descriptions.Item>
              )}
              <Descriptions.Item label="更新时间">{formatDateTime(currentAppointment.updatedAt)}</Descriptions.Item>
            </Descriptions>

            {/* 操作按钮 */}
            {renderStatusActions() && (
              <Card size="small" title="操作">
                {renderStatusActions()}
              </Card>
            )}
          </Space>
        ) : null}
      </Drawer>

      {/* 新建预约弹窗 */}
      <Modal
        title="新建预约"
        open={createModalOpen}
        onCancel={() => setCreateModalOpen(false)}
        onOk={() => void handleCreateSubmit()}
        confirmLoading={createLoading}
        width={600}
      >
        <Form form={createForm} layout="vertical">
          <Form.Item name="demandId" label="需求单ID" rules={[{ required: true, message: "请输入需求单ID" }]}>
            <InputNumber style={{ width: "100%" }} placeholder="请输入需求单ID" min={1} />
          </Form.Item>
          <Form.Item name="contactName" label="联系人" rules={[{ required: true, message: "请输入联系人" }]}>
            <Input placeholder="请输入联系人" maxLength={50} />
          </Form.Item>
          <Form.Item
            name="contactPhone"
            label="联系电话"
            rules={[
              { required: true, message: "请输入联系电话" },
              { pattern: /^1[3-9]\d{9}$/, message: "手机号格式不正确" },
            ]}
          >
            <Input placeholder="请输入联系电话" maxLength={11} />
          </Form.Item>
          <Space size={16} style={{ display: "flex" }}>
            <Form.Item name="province" label="省份">
              <Input placeholder="省份" style={{ width: 120 }} />
            </Form.Item>
            <Form.Item name="city" label="城市">
              <Input placeholder="城市" style={{ width: 120 }} />
            </Form.Item>
            <Form.Item name="district" label="区县">
              <Input placeholder="区县" style={{ width: 120 }} />
            </Form.Item>
          </Space>
          <Form.Item name="communityName" label="小区名称">
            <Input placeholder="请输入小区名称" maxLength={100} />
          </Form.Item>
          <Form.Item name="detailAddress" label="详细地址">
            <Input placeholder="请输入详细地址" maxLength={255} />
          </Form.Item>
          <Form.Item
            name="scheduledDate"
            label="预约日期"
            rules={[{ required: true, message: "请选择预约日期" }]}
          >
            <DatePicker
              style={{ width: "100%" }}
              placeholder="请选择预约日期"
              disabledDate={(current) => current && current < dayjs().startOf("day")}
            />
          </Form.Item>
          <Form.Item name="timeSlot" label="时间段" rules={[{ required: true, message: "请选择时间段" }]}>
            <Select placeholder="请选择时间段" options={TIME_SLOT_OPTIONS as unknown as { label: string; value: string }[]} />
          </Form.Item>
          <Form.Item name="customerRemark" label="客户备注">
            <Input.TextArea placeholder="请输入客户备注" maxLength={500} showCount rows={3} />
          </Form.Item>
        </Form>
      </Modal>

      {/* 完成量尺弹窗 */}
      <Modal
        title="完成量尺"
        open={completeModalOpen}
        onCancel={() => setCompleteModalOpen(false)}
        onOk={() => void handleCompleteSubmit()}
        confirmLoading={updating}
      >
        <Form form={completeForm} layout="vertical">
          <Form.Item name="measureStaffName" label="量尺人员" rules={[{ required: true, message: "请输入量尺人员" }]}>
            <Input placeholder="请输入量尺人员姓名" maxLength={50} />
          </Form.Item>
          <Form.Item name="measureResult" label="量尺结果" rules={[{ required: true, message: "请输入量尺结果" }]}>
            <Input.TextArea placeholder="请输入量尺结果" maxLength={5000} showCount rows={5} />
          </Form.Item>
          <Form.Item name="merchantRemark" label="商家备注">
            <Input.TextArea placeholder="请输入商家备注（可选）" maxLength={500} showCount rows={3} />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
}

export default AppointmentsPage;
