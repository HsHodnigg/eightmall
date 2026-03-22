import { useEffect, useMemo, useState } from "react";
import {
  Button,
  Card,
  Col,
  Form,
  Image,
  Input,
  InputNumber,
  Modal,
  Popconfirm,
  Row,
  Select,
  Space,
  Switch,
  Table,
  Tag,
  Typography,
  Upload,
  message,
} from "antd";
import type { ColumnsType } from "antd/es/table";
import type { UploadFile, UploadProps } from "antd/es/upload/interface";
import { fetchAdminCategories, type CategoryItem } from "@/services/category";
import {
  createProduct,
  deleteProduct,
  fetchAdminProductDetail,
  fetchAdminProducts,
  publishProduct,
  unpublishProduct,
  updateProduct,
  uploadProductImage,
  type CustomMode,
  type PriceMode,
  type PriceDisplayMode,
  type ProductItem,
  type ProductPayload,
  type ProductStatus,
  type ProductType,
} from "@/services/product";
import { fenToYuan, joinMultilineText, splitMultilineText, yuanToFen } from "@/utils/product";

interface ProductFilterValues {
  keyword?: string;
  categoryId?: number;
  status?: ProductStatus;
  productType?: ProductType;
}

interface ProductFormValues {
  categoryId: number;
  name: string;
  subtitle?: string;
  displayPrice: number;
  originalPrice?: number;
  priceMode: PriceMode;
  status: ProductStatus;
  sort: number;
  supportsCustom: boolean;
  customMode: CustomMode;
  needManualConfirm: boolean;
  productType: ProductType;
  priceDisplayMode: PriceDisplayMode;
  measureRequired: boolean;
  installRequired: boolean;
  consultationEnabled: boolean;
  customFormConfig?: string;
  summary?: string;
  description?: string;
  detailHtml?: string;
  baseSpecsText?: string;
  coverImage: string;
  images: string[];
}

function ProductsPage() {
  const [messageApi, contextHolder] = message.useMessage();
  const [filterForm] = Form.useForm<ProductFilterValues>();
  const [productForm] = Form.useForm<ProductFormValues>();
  const [categories, setCategories] = useState<CategoryItem[]>([]);
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [products, setProducts] = useState<ProductItem[]>([]);
  const [total, setTotal] = useState(0);
  const [page, setPage] = useState(1);
  const [pageSize, setPageSize] = useState(10);
  const [editorOpen, setEditorOpen] = useState(false);
  const [editingProduct, setEditingProduct] = useState<ProductItem | null>(null);
  const [coverFileList, setCoverFileList] = useState<UploadFile[]>([]);
  const [galleryFileList, setGalleryFileList] = useState<UploadFile[]>([]);

  const categoryOptions = useMemo(
    () =>
      categories
        .filter((item) => item.status === "enabled")
        .map((item) => ({ label: item.name, value: item.id })),
    [categories],
  );

  async function loadCategories() {
    const result = await fetchAdminCategories();
    setCategories(result);
  }

  async function loadProducts(nextPage = page, nextPageSize = pageSize) {
    try {
      setLoading(true);
      const values = filterForm.getFieldsValue();
      const result = await fetchAdminProducts({
        ...values,
        page: nextPage,
        pageSize: nextPageSize,
      });
      setProducts(result.list);
      setTotal(result.total);
      setPage(result.page);
      setPageSize(result.pageSize);
    } catch (error) {
      messageApi.error(error instanceof Error ? error.message : "加载商品失败");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    void (async () => {
      try {
        await loadCategories();
        await loadProducts(1, pageSize);
      } catch (error) {
        messageApi.error(error instanceof Error ? error.message : "初始化失败");
      }
    })();
  }, []);

  function buildUploadList(urls: string[]) {
    return urls.map((url, index) => ({
      uid: `${url}-${index}`,
      name: url.split("/").pop() || `image-${index + 1}`,
      status: "done" as const,
      url,
    }));
  }

  function openCreateModal() {
    setEditingProduct(null);
    setEditorOpen(true);
    setCoverFileList([]);
    setGalleryFileList([]);
    productForm.setFieldsValue({
      status: "draft",
      priceMode: "fixed",
      customMode: "none",
      supportsCustom: false,
      needManualConfirm: false,
      productType: "standard",
      priceDisplayMode: "fixed",
      measureRequired: false,
      installRequired: false,
      consultationEnabled: false,
      sort: 0,
      images: [],
      coverImage: "",
    });
  }

  async function openEditModal(id: number) {
    try {
      setSubmitting(true);
      const detail = await fetchAdminProductDetail(id);
      setEditingProduct(detail);
      setEditorOpen(true);
      setCoverFileList(buildUploadList(detail.coverImage ? [detail.coverImage] : []));
      setGalleryFileList(buildUploadList(detail.images));
      productForm.setFieldsValue({
        categoryId: detail.categoryId,
        name: detail.name,
        subtitle: detail.subtitle ?? undefined,
        displayPrice: detail.displayPrice / 100,
        originalPrice: detail.originalPrice ? detail.originalPrice / 100 : undefined,
        priceMode: detail.priceMode,
        status: detail.status,
        sort: detail.sort,
        supportsCustom: detail.supportsCustom,
        customMode: detail.customMode,
        needManualConfirm: detail.needManualConfirm,
        productType: detail.productType ?? "standard",
        priceDisplayMode: detail.priceDisplayMode ?? "fixed",
        measureRequired: detail.measureRequired ?? false,
        installRequired: detail.installRequired ?? false,
        consultationEnabled: detail.consultationEnabled ?? false,
        customFormConfig: detail.customFormConfig ?? undefined,
        summary: detail.summary ?? undefined,
        description: detail.description ?? undefined,
        detailHtml: detail.detailHtml ?? undefined,
        baseSpecsText: joinMultilineText(detail.baseSpecs),
        coverImage: detail.coverImage,
        images: detail.images,
      });
    } catch (error) {
      messageApi.error(error instanceof Error ? error.message : "加载商品详情失败");
    } finally {
      setSubmitting(false);
    }
  }

  function resetEditor() {
    setEditorOpen(false);
    setEditingProduct(null);
    setCoverFileList([]);
    setGalleryFileList([]);
    productForm.resetFields();
  }

  async function handleSubmitProduct() {
    try {
      const values = await productForm.validateFields();
      const payload: ProductPayload = {
        categoryId: values.categoryId,
        name: values.name.trim(),
        subtitle: values.subtitle?.trim() || undefined,
        coverImage: values.coverImage,
        images: values.images,
        summary: values.summary?.trim() || undefined,
        description: values.description?.trim() || undefined,
        detailHtml: values.detailHtml?.trim() || undefined,
        baseSpecs: splitMultilineText(values.baseSpecsText),
        displayPrice: yuanToFen(values.displayPrice) ?? 0,
        originalPrice: yuanToFen(values.originalPrice),
        priceMode: values.priceMode,
        status: values.status,
        sort: values.sort,
        supportsCustom: values.supportsCustom,
        customMode: values.customMode,
        needManualConfirm: values.needManualConfirm,
        productType: values.productType,
        priceDisplayMode: values.priceDisplayMode,
        measureRequired: values.measureRequired,
        installRequired: values.installRequired,
        consultationEnabled: values.consultationEnabled,
        customFormConfig: values.customFormConfig,
      };

      setSubmitting(true);
      if (editingProduct) {
        await updateProduct(editingProduct.id, payload);
        messageApi.success("商品已更新");
      } else {
        await createProduct(payload);
        messageApi.success("商品已创建");
      }
      resetEditor();
      await loadProducts(editingProduct ? page : 1, pageSize);
    } catch (error) {
      if (error instanceof Error) {
        messageApi.error(error.message);
      }
    } finally {
      setSubmitting(false);
    }
  }

  async function handleTogglePublish(record: ProductItem) {
    try {
      if (record.status === "published") {
        await unpublishProduct(record.id);
        messageApi.success("商品已下架");
      } else {
        await publishProduct(record.id);
        messageApi.success("商品已上架");
      }
      await loadProducts(page, pageSize);
    } catch (error) {
      messageApi.error(error instanceof Error ? error.message : "更新商品状态失败");
    }
  }

  async function handleDelete(id: number) {
    try {
      await deleteProduct(id);
      messageApi.success("商品已删除");
      await loadProducts(page, pageSize);
    } catch (error) {
      messageApi.error(error instanceof Error ? error.message : "删除商品失败");
    }
  }

  const uploadImageRequest: UploadProps["customRequest"] = async (options) => {
    try {
      const result = await uploadProductImage(options.file as File);
      options.onSuccess?.(result);
    } catch (error) {
      options.onError?.(error as Error);
    }
  };

  const columns: ColumnsType<ProductItem> = [
    {
      title: "商品",
      dataIndex: "name",
      render: (_, record) => (
        <Space align="start">
          <Image width={56} height={56} src={record.coverImage} style={{ objectFit: "cover", borderRadius: 8 }} />
          <Space direction="vertical" size={2}>
            <Typography.Text strong>{record.name}</Typography.Text>
            {record.subtitle ? <Typography.Text type="secondary">{record.subtitle}</Typography.Text> : null}
          </Space>
        </Space>
      ),
    },
    {
      title: "分类",
      dataIndex: ["category", "name"],
      width: 140,
      render: (_, record) => record.category?.name ?? "-",
    },
    {
      title: "价格",
      width: 160,
      render: (_, record) => (
        <Space direction="vertical" size={0}>
          <Typography.Text strong>￥{fenToYuan(record.displayPrice)}</Typography.Text>
          <Typography.Text type="secondary">
            划线价：{record.originalPrice ? `￥${fenToYuan(record.originalPrice)}` : "-"}
          </Typography.Text>
        </Space>
      ),
    },
    {
      title: "状态",
      dataIndex: "status",
      width: 120,
      render: (value: ProductStatus) => {
        if (value === "published") {
          return <Tag color="green">上架中</Tag>;
        }
        if (value === "unpublished") {
          return <Tag color="orange">已下架</Tag>;
        }
        return <Tag>草稿</Tag>;
      },
    },
    {
      title: "商品类型",
      dataIndex: "productType",
      width: 120,
      render: (value: ProductType, record: ProductItem) => (
        <Space size={4} wrap>
          {value === "custom" ? (
            <Tag color="orange">定制商品</Tag>
          ) : (
            <Tag color="blue">标准商品</Tag>
          )}
          {record.measureRequired && <Tag color="green">需量尺</Tag>}
          {record.installRequired && <Tag color="green">包安装</Tag>}
        </Space>
      ),
    },
    {
      title: "排序",
      dataIndex: "sort",
      width: 100,
    },
    {
      title: "操作",
      key: "action",
      width: 240,
      render: (_, record) => (
        <Space wrap>
          <Button type="link" onClick={() => void openEditModal(record.id)}>
            编辑
          </Button>
          <Button type="link" onClick={() => void handleTogglePublish(record)}>
            {record.status === "published" ? "下架" : "上架"}
          </Button>
          <Popconfirm
            title="确认删除该商品吗？"
            okText="删除"
            cancelText="取消"
            onConfirm={() => void handleDelete(record.id)}
          >
            <Button type="link" danger>
              删除
            </Button>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <>
      {contextHolder}
      <Space direction="vertical" size={16} style={{ width: "100%" }}>
        <Card title="商品筛选">
          <Form form={filterForm} layout="vertical">
            <Row gutter={16}>
              <Col xs={24} md={6}>
                <Form.Item label="关键词" name="keyword">
                  <Input placeholder="商品名称 / 副标题 / 摘要" allowClear />
                </Form.Item>
              </Col>
              <Col xs={24} md={6}>
                <Form.Item label="分类" name="categoryId">
                  <Select placeholder="全部分类" allowClear options={categoryOptions} />
                </Form.Item>
              </Col>
              <Col xs={24} md={6}>
                <Form.Item label="状态" name="status">
                  <Select
                    placeholder="全部状态"
                    allowClear
                    options={[
                      { label: "草稿", value: "draft" },
                      { label: "上架中", value: "published" },
                      { label: "已下架", value: "unpublished" },
                    ]}
                  />
                </Form.Item>
              </Col>
              <Col xs={24} md={6}>
                <Form.Item label="商品类型" name="productType">
                  <Select
                    placeholder="全部类型"
                    allowClear
                    options={[
                      { label: "标准商品", value: "standard" },
                      { label: "定制商品", value: "custom" },
                    ]}
                  />
                </Form.Item>
              </Col>
            </Row>
            <Space>
              <Button type="primary" onClick={() => void loadProducts(1, pageSize)}>
                查询
              </Button>
              <Button
                onClick={() => {
                  filterForm.resetFields();
                  void loadProducts(1, pageSize);
                }}
              >
                重置
              </Button>
            </Space>
          </Form>
        </Card>

        <Card title="商品管理" extra={<Button type="primary" onClick={openCreateModal}>新增商品</Button>}>
          <Table<ProductItem>
            rowKey="id"
            loading={loading}
            columns={columns}
            dataSource={products}
            pagination={{
              current: page,
              pageSize,
              total,
              onChange: (nextPage, nextPageSize) => {
                void loadProducts(nextPage, nextPageSize);
              },
            }}
          />
        </Card>
      </Space>

      <Modal
        title={editingProduct ? `编辑商品：${editingProduct.name}` : "新增商品"}
        open={editorOpen}
        width={920}
        onCancel={resetEditor}
        onOk={() => void handleSubmitProduct()}
        confirmLoading={submitting}
        destroyOnClose
      >
        <Form form={productForm} layout="vertical">
          <Row gutter={16}>
            <Col xs={24} md={12}>
              <Form.Item
                label="商品名称"
                name="name"
                rules={[
                  { required: true, message: "请输入商品名称" },
                  { max: 120, message: "商品名称不能超过 120 个字符" },
                ]}
              >
                <Input placeholder="请输入商品名称" maxLength={120} />
              </Form.Item>
            </Col>
            <Col xs={24} md={12}>
              <Form.Item label="分类" name="categoryId" rules={[{ required: true, message: "请选择分类" }]}>
                <Select placeholder="请选择分类" options={categoryOptions} />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col xs={24} md={12}>
              <Form.Item label="副标题" name="subtitle" rules={[{ max: 255, message: "副标题不能超过 255 个字符" }]}>
                <Input placeholder="请输入副标题" maxLength={255} />
              </Form.Item>
            </Col>
            <Col xs={24} md={12}>
              <Form.Item label="排序" name="sort" rules={[{ required: true, message: "请输入排序值" }]}>
                <InputNumber min={0} max={9999} precision={0} style={{ width: "100%" }} />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col xs={24} md={8}>
              <Form.Item
                label="售价（元）"
                name="displayPrice"
                rules={[
                  { required: true, message: "请输入售价" },
                  { type: "number", min: 0.01, message: "售价必须大于 0" },
                ]}
              >
                <InputNumber min={0.01} precision={2} style={{ width: "100%" }} />
              </Form.Item>
            </Col>
            <Col xs={24} md={8}>
              <Form.Item
                label="划线价（元）"
                name="originalPrice"
                rules={[
                  ({ getFieldValue }) => ({
                    validator(_, value?: number) {
                      const price = getFieldValue("displayPrice") as number | undefined;
                      if (value === undefined || value === null || value === 0) {
                        return Promise.resolve();
                      }
                      if (value < 0) {
                        return Promise.reject(new Error("划线价不能小于 0"));
                      }
                      if (price && value < price) {
                        return Promise.reject(new Error("划线价不能小于售价"));
                      }
                      return Promise.resolve();
                    },
                  }),
                ]}
              >
                <InputNumber min={0} precision={2} style={{ width: "100%" }} />
              </Form.Item>
            </Col>
            <Col xs={24} md={8}>
              <Form.Item label="价格模式" name="priceMode" rules={[{ required: true, message: "请选择价格模式" }]}>
                <Select
                  options={[
                    { label: "固定价", value: "fixed" },
                    { label: "报价", value: "quote" },
                  ]}
                />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col xs={24} md={8}>
              <Form.Item label="商品状态" name="status" rules={[{ required: true, message: "请选择商品状态" }]}>
                <Select
                  options={[
                    { label: "草稿", value: "draft" },
                    { label: "上架中", value: "published" },
                    { label: "已下架", value: "unpublished" },
                  ]}
                />
              </Form.Item>
            </Col>
            <Col xs={24} md={8}>
              <Form.Item label="商品类型" name="productType" rules={[{ required: true, message: "请选择商品类型" }]}>
                <Select
                  options={[
                    { label: "标准商品", value: "standard" },
                    { label: "定制商品", value: "custom" },
                  ]}
                  onChange={(value: ProductType) => {
                    if (value === "standard") {
                      productForm.setFieldsValue({
                        priceDisplayMode: "fixed",
                        measureRequired: false,
                        installRequired: false,
                        consultationEnabled: false,
                      });
                    } else {
                      productForm.setFieldsValue({
                        priceDisplayMode: "starting_from",
                      });
                    }
                  }}
                />
              </Form.Item>
            </Col>
            <Col xs={24} md={8}>
              <Form.Item
                label="价格展示模式"
                name="priceDisplayMode"
                rules={[
                  { required: true, message: "请选择价格展示模式" },
                  ({ getFieldValue }) => ({
                    validator(_, value?: PriceDisplayMode) {
                      const productType = getFieldValue("productType") as ProductType;
                      if (productType === "standard" && value !== "fixed") {
                        return Promise.reject(new Error("标准商品的价格展示模式必须为固定价"));
                      }
                      if (productType === "custom" && value === "fixed") {
                        return Promise.reject(new Error("定制商品的价格展示模式不能为固定价"));
                      }
                      return Promise.resolve();
                    },
                  }),
                ]}
              >
                <Select
                  options={[
                    { label: "固定价", value: "fixed" },
                    { label: "起步价", value: "starting_from" },
                    { label: "面议报价", value: "quote" },
                  ]}
                />
              </Form.Item>
            </Col>
          </Row>

          <Form.Item noStyle shouldUpdate={(prev, curr) => prev.productType !== curr.productType}>
            {({ getFieldValue }) => {
              const productType = getFieldValue("productType") as ProductType;
              if (productType !== "custom") return null;
              return (
                <>
                  <Row gutter={16}>
                  <Col xs={24} md={8}>
                    <Form.Item label="需要量尺" name="measureRequired" valuePropName="checked">
                      <Switch checkedChildren="是" unCheckedChildren="否" />
                    </Form.Item>
                  </Col>
                  <Col xs={24} md={8}>
                    <Form.Item label="需要安装" name="installRequired" valuePropName="checked">
                      <Switch checkedChildren="是" unCheckedChildren="否" />
                    </Form.Item>
                  </Col>
                  <Col xs={24} md={8}>
                    <Form.Item label="展示咨询入口" name="consultationEnabled" valuePropName="checked">
                      <Switch checkedChildren="是" unCheckedChildren="否" />
                    </Form.Item>
                  </Col>
                </Row>
                <Row gutter={16}>
                  <Col xs={24}>
                    <Form.Item
                      label="定制表单配置"
                      name="customFormConfig"
                      extra="用于配置定制商品的表单字段，JSON 格式，可留空"
                      rules={[
                        {
                          validator(_, value?: string) {
                            if (!value || !value.trim()) {
                              return Promise.resolve();
                            }
                            try {
                              JSON.parse(value);
                              return Promise.resolve();
                            } catch {
                              return Promise.reject(new Error("定制表单配置必须是合法 JSON"));
                            }
                          },
                        },
                      ]}
                    >
                      <Input.TextArea rows={4} placeholder="JSON 格式的定制表单配置（选填）" />
                    </Form.Item>
                  </Col>
                  </Row>
                </>
              );
            }}
          </Form.Item>

          <Row gutter={16}>
            <Col xs={24} md={8}>
              <Form.Item label="支持定制" name="supportsCustom" valuePropName="checked">
                <Switch checkedChildren="是" unCheckedChildren="否" />
              </Form.Item>
            </Col>
            <Col xs={24} md={8}>
              <Form.Item
                label="人工确认"
                name="needManualConfirm"
                valuePropName="checked"
                rules={[
                  ({ getFieldValue }) => ({
                    validator(_, value?: boolean) {
                      const priceMode = getFieldValue("priceMode") as PriceMode | undefined;
                      if (priceMode === "quote" && !value) {
                        return Promise.reject(new Error("报价模式必须开启人工确认"));
                      }
                      return Promise.resolve();
                    },
                  }),
                ]}
              >
                <Switch checkedChildren="需要" unCheckedChildren="不需要" />
              </Form.Item>
            </Col>
          </Row>

          <Form.Item
            label="定制模式"
            name="customMode"
            rules={[
              { required: true, message: "请选择定制模式" },
              ({ getFieldValue }) => ({
                validator(_, value: CustomMode) {
                  const supportsCustom = getFieldValue("supportsCustom") as boolean;
                  if (!supportsCustom && value !== "none") {
                    return Promise.reject(new Error("未开启定制时，定制模式必须为 none"));
                  }
                  if (supportsCustom && value === "none") {
                    return Promise.reject(new Error("开启定制后，定制模式不能为 none"));
                  }
                  return Promise.resolve();
                },
              }),
            ]}
          >
            <Select
              options={[
                { label: "不支持定制", value: "none" },
                { label: "可选定制", value: "optional" },
                { label: "必须定制", value: "required" },
              ]}
            />
          </Form.Item>

          <Form.Item label="商品主图" required extra="上传后会自动写入主图地址。">
            <Upload
              listType="picture-card"
              accept="image/*"
              maxCount={1}
              fileList={coverFileList}
              customRequest={uploadImageRequest}
              onChange={({ file, fileList }) => {
                setCoverFileList(fileList);
                const response = file.response as { url?: string } | undefined;
                if (response?.url) {
                  productForm.setFieldValue("coverImage", response.url);
                } else if (!fileList.length) {
                  productForm.setFieldValue("coverImage", "");
                }
              }}
            >
              {coverFileList.length >= 1 ? null : <span>上传</span>}
            </Upload>
            <Form.Item name="coverImage" noStyle rules={[{ required: true, message: "请上传商品主图" }]}>
              <Input hidden />
            </Form.Item>
          </Form.Item>

          <Form.Item label="商品轮播图" required extra="至少上传一张，可多图展示。">
            <Upload
              listType="picture-card"
              accept="image/*"
              multiple
              fileList={galleryFileList}
              customRequest={uploadImageRequest}
              onChange={({ fileList }) => {
                setGalleryFileList(fileList);
                const images = fileList
                  .map((item) => {
                    const response = item.response as { url?: string } | undefined;
                    return response?.url ?? item.url;
                  })
                  .filter((value): value is string => Boolean(value));
                productForm.setFieldValue("images", images);
              }}
            >
              <span>上传</span>
            </Upload>
            <Form.Item
              name="images"
              noStyle
              rules={[
                {
                  validator(_, value?: string[]) {
                    if (value?.length) {
                      return Promise.resolve();
                    }
                    return Promise.reject(new Error("请至少上传一张轮播图"));
                  },
                },
              ]}
            >
              <Input hidden />
            </Form.Item>
          </Form.Item>

          <Form.Item label="商品摘要" name="summary" rules={[{ max: 500, message: "摘要不能超过 500 个字符" }]}>
            <Input.TextArea rows={3} maxLength={500} placeholder="用于列表页展示的简短文案" />
          </Form.Item>
          <Form.Item label="商品简介" name="description" rules={[{ max: 2000, message: "简介不能超过 2000 个字符" }]}>
            <Input.TextArea rows={4} maxLength={2000} placeholder="用于商品基础说明" />
          </Form.Item>
          <Form.Item label="详情描述" name="detailHtml" rules={[{ max: 20000, message: "详情描述不能超过 20000 个字符" }]}>
            <Input.TextArea rows={6} maxLength={20000} placeholder="可输入 HTML 或普通文本" />
          </Form.Item>
          <Form.Item label="基础规格" name="baseSpecsText" extra="每行一条，例如：材质：实木">
            <Input.TextArea rows={4} placeholder={"材质：实木\n颜色：奶油白"} />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
}

export default ProductsPage;
