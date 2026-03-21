import { useEffect, useState } from "react";
import { Button, Card, Form, Input, InputNumber, Modal, Select, Table, Tag, Typography, message } from "antd";
import type { ColumnsType } from "antd/es/table";
import { fetchAdminCategories, updateCategory, type CategoryItem } from "@/services/category";

interface CategoryFormValues {
  name: string;
  sort: number;
  status: CategoryItem["status"];
}

function CategoriesPage() {
  const [messageApi, contextHolder] = message.useMessage();
  const [form] = Form.useForm<CategoryFormValues>();
  const [categories, setCategories] = useState<CategoryItem[]>([]);
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [editing, setEditing] = useState<CategoryItem | null>(null);

  async function loadCategories() {
    try {
      setLoading(true);
      const result = await fetchAdminCategories();
      setCategories(result);
    } catch (error) {
      messageApi.error(error instanceof Error ? error.message : "加载分类失败");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    void loadCategories();
  }, []);

  function openEditModal(record: CategoryItem) {
    setEditing(record);
    form.setFieldsValue({
      name: record.name,
      sort: record.sort,
      status: record.status,
    });
  }

  async function handleSubmit() {
    if (!editing) {
      return;
    }
    try {
      const values = await form.validateFields();
      setSaving(true);
      await updateCategory(editing.id, values);
      messageApi.success("分类已更新");
      setEditing(null);
      form.resetFields();
      await loadCategories();
    } catch (error) {
      if (error instanceof Error) {
        messageApi.error(error.message);
      }
    } finally {
      setSaving(false);
    }
  }

  const columns: ColumnsType<CategoryItem> = [
    {
      title: "分类名称",
      dataIndex: "name",
    },
    {
      title: "编码",
      dataIndex: "code",
      render: (value: string) => <Typography.Text code>{value}</Typography.Text>,
    },
    {
      title: "排序",
      dataIndex: "sort",
      width: 100,
    },
    {
      title: "状态",
      dataIndex: "status",
      width: 120,
      render: (value: CategoryItem["status"]) =>
        value === "enabled" ? <Tag color="green">启用</Tag> : <Tag>停用</Tag>,
    },
    {
      title: "固定分类",
      dataIndex: "fixed",
      width: 120,
      render: (value: boolean) => (value ? <Tag color="blue">固定</Tag> : <Tag>可变</Tag>),
    },
    {
      title: "操作",
      key: "action",
      width: 120,
      render: (_, record) => (
        <Button type="link" onClick={() => openEditModal(record)}>
          编辑
        </Button>
      ),
    },
  ];

  return (
    <>
      {contextHolder}
      <Card
        title="分类管理"
        extra={<Typography.Text type="secondary">固定三类，可维护名称、状态和排序</Typography.Text>}
      >
        <Table<CategoryItem>
          rowKey="id"
          loading={loading}
          columns={columns}
          dataSource={categories}
          pagination={false}
        />
      </Card>

      <Modal
        title={editing ? `编辑分类：${editing.name}` : "编辑分类"}
        open={Boolean(editing)}
        onCancel={() => {
          setEditing(null);
          form.resetFields();
        }}
        onOk={() => void handleSubmit()}
        confirmLoading={saving}
        destroyOnClose
      >
        <Form form={form} layout="vertical">
          <Form.Item
            label="分类名称"
            name="name"
            rules={[
              { required: true, message: "请输入分类名称" },
              { max: 64, message: "分类名称不能超过 64 个字符" },
            ]}
          >
            <Input placeholder="请输入分类名称" maxLength={64} />
          </Form.Item>
          <Form.Item
            label="排序"
            name="sort"
            rules={[{ required: true, message: "请输入排序值" }]}
          >
            <InputNumber min={0} max={9999} precision={0} style={{ width: "100%" }} />
          </Form.Item>
          <Form.Item
            label="状态"
            name="status"
            rules={[{ required: true, message: "请选择分类状态" }]}
          >
            <Select
              options={[
                { label: "启用", value: "enabled" },
                { label: "停用", value: "disabled" },
              ]}
            />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
}

export default CategoriesPage;
