import { useEffect, useState } from "react";
import {
  Button,
  Card,
  Input,
  Modal,
  Space,
  Spin,
  Table,
  Typography,
  message,
} from "antd";
import type { ColumnsType } from "antd/es/table";
import {
  getSystemConfigs,
  updateSystemConfig,
  SystemConfig,
} from "@/services/system";

const CONFIG_LABELS: Record<string, string> = {
  merchant_contact: "商家联系信息",
  service_regions: "服务区域列表",
  deposit_default_rule: "默认定金比例",
  measure_time_slots: "预约量尺时间段",
  merchant_store_info: "门店信息",
};

function SettingsPage() {
  const [loading, setLoading] = useState(true);
  const [configs, setConfigs] = useState<SystemConfig[]>([]);
  const [editingConfig, setEditingConfig] = useState<SystemConfig | null>(null);
  const [editValue, setEditValue] = useState("");
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    loadConfigs();
  }, []);

  async function loadConfigs() {
    try {
      setLoading(true);
      const data = await getSystemConfigs();
      setConfigs(data);
    } catch (error) {
      message.error(error instanceof Error ? error.message : "加载失败");
    } finally {
      setLoading(false);
    }
  }

  function handleEdit(record: SystemConfig) {
    setEditingConfig(record);
    setEditValue(record.configValue);
  }

  async function handleSave() {
    if (!editingConfig) return;

    // 验证 JSON 格式
    try {
      JSON.parse(editValue);
    } catch {
      message.error("配置值必须是有效的 JSON 格式");
      return;
    }

    try {
      setSaving(true);
      await updateSystemConfig(editingConfig.configKey, editValue);
      message.success("保存成功");
      setEditingConfig(null);
      setEditValue("");
      loadConfigs();
    } catch (error) {
      message.error(error instanceof Error ? error.message : "保存失败");
    } finally {
      setSaving(false);
    }
  }

  function handleCancel() {
    setEditingConfig(null);
    setEditValue("");
  }

  const columns: ColumnsType<SystemConfig> = [
    {
      title: "配置项",
      dataIndex: "configKey",
      key: "configKey",
      width: 200,
      render: (key: string) => (
        <Typography.Text strong>
          {CONFIG_LABELS[key] || key}
        </Typography.Text>
      ),
    },
    {
      title: "配置键",
      dataIndex: "configKey",
      key: "configKeyCode",
      width: 180,
      render: (key: string) => (
        <Typography.Text code copyable>
          {key}
        </Typography.Text>
      ),
    },
    {
      title: "描述",
      dataIndex: "description",
      key: "description",
      width: 200,
    },
    {
      title: "配置值",
      dataIndex: "configValue",
      key: "configValue",
      ellipsis: true,
      render: (value: string) => (
        <Typography.Paragraph
          ellipsis={{ rows: 2, expandable: true }}
          style={{ marginBottom: 0 }}
        >
          <Typography.Text code>{value}</Typography.Text>
        </Typography.Paragraph>
      ),
    },
    {
      title: "更新时间",
      dataIndex: "updatedAt",
      key: "updatedAt",
      width: 180,
      render: (value: string) => value?.replace("T", " ").slice(0, 19),
    },
    {
      title: "操作",
      key: "action",
      width: 100,
      render: (_, record) => (
        <Button type="link" onClick={() => handleEdit(record)}>
          编辑
        </Button>
      ),
    },
  ];

  if (loading) {
    return (
      <div style={{ textAlign: "center", padding: 100 }}>
        <Spin size="large" />
      </div>
    );
  }

  return (
    <div>
      <Typography.Title level={4} style={{ marginBottom: 24 }}>
        系统配置
      </Typography.Title>

      <Card>
        <Table
          rowKey="configKey"
          columns={columns}
          dataSource={configs}
          pagination={false}
        />
      </Card>

      <Modal
        title={`编辑配置 - ${CONFIG_LABELS[editingConfig?.configKey || ""] || editingConfig?.configKey}`}
        open={!!editingConfig}
        onOk={handleSave}
        onCancel={handleCancel}
        confirmLoading={saving}
        width={600}
      >
        <Space direction="vertical" style={{ width: "100%" }}>
          <Typography.Text type="secondary">
            {editingConfig?.description}
          </Typography.Text>
          <Input.TextArea
            value={editValue}
            onChange={(e) => setEditValue(e.target.value)}
            rows={10}
            placeholder="请输入 JSON 格式的配置值"
            style={{ fontFamily: "monospace" }}
          />
          <Typography.Text type="secondary">
            提示：配置值必须是有效的 JSON 格式
          </Typography.Text>
        </Space>
      </Modal>
    </div>
  );
}

export default SettingsPage;
