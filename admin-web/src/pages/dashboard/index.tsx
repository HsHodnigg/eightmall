import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { Card, Col, Row, Spin, Statistic, Typography, message, Badge } from "antd";
import {
  ShoppingOutlined,
  CheckCircleOutlined,
  FileTextOutlined,
  ClockCircleOutlined,
  SendOutlined,
  DollarOutlined,
  FormOutlined,
  PhoneOutlined,
  UnorderedListOutlined,
} from "@ant-design/icons";
import { getDashboardSummary, DashboardSummary } from "@/services/dashboard";

function DashboardPage() {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);
  const [summary, setSummary] = useState<DashboardSummary | null>(null);

  useEffect(() => {
    loadSummary();
  }, []);

  async function loadSummary() {
    try {
      setLoading(true);
      const data = await getDashboardSummary();
      setSummary(data);
    } catch (error) {
      message.error(error instanceof Error ? error.message : "加载失败");
    } finally {
      setLoading(false);
    }
  }

  if (loading) {
    return (
      <div style={{ textAlign: "center", padding: 100 }}>
        <Spin size="large" />
      </div>
    );
  }

  const formatAmount = (amount: number) => {
    return (amount / 100).toFixed(2);
  };

  return (
    <div>
      <Typography.Title level={4} style={{ marginBottom: 24 }}>
        工作台
      </Typography.Title>

      {/* 第一行：4列统计卡片 */}
      <Row gutter={[16, 16]}>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic
              title="商品总数"
              value={summary?.totalProducts ?? 0}
              prefix={<ShoppingOutlined />}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic
              title="上架商品数"
              value={summary?.publishedProducts ?? 0}
              prefix={<CheckCircleOutlined />}
              valueStyle={{ color: "#52c41a" }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic
              title="订单总数"
              value={summary?.totalOrders ?? 0}
              prefix={<FileTextOutlined />}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic
              title="近7日成交"
              value={formatAmount(summary?.recentSevenDaysAmount ?? 0)}
              prefix={<DollarOutlined />}
              suffix="元"
              valueStyle={{ color: "#1677ff" }}
            />
          </Card>
        </Col>
      </Row>

      {/* 第二行：2列统计卡片 */}
      <Row gutter={[16, 16]} style={{ marginTop: 16 }}>
        <Col xs={24} sm={12}>
          <Card>
            <Statistic
              title="待支付订单"
              value={summary?.pendingPaymentOrders ?? 0}
              prefix={<ClockCircleOutlined />}
              valueStyle={{ color: "#faad14" }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12}>
          <Card>
            <Statistic
              title="待发货订单"
              value={summary?.paidOrders ?? 0}
              prefix={<SendOutlined />}
              valueStyle={{ color: "#eb2f96" }}
            />
          </Card>
        </Col>
      </Row>

      {/* 需求单统计卡片 */}
      <Typography.Title level={5} style={{ marginTop: 32, marginBottom: 16 }}>
        定制需求
      </Typography.Title>
      <Row gutter={[16, 16]}>
        <Col xs={24} sm={8}>
          <Badge.Ribbon text="待处理" color="orange">
            <Card
              hoverable
              onClick={() => navigate("/demands?status=new")}
              style={{ cursor: "pointer" }}
            >
              <Statistic
                title="新需求"
                value={summary?.newDemandCount ?? 0}
                prefix={<FormOutlined />}
                valueStyle={{ color: "#fa8c16" }}
              />
            </Card>
          </Badge.Ribbon>
        </Col>
        <Col xs={24} sm={8}>
          <Card
            hoverable
            onClick={() => navigate("/demands?status=new")}
            style={{ cursor: "pointer" }}
          >
            <Statistic
              title="待联系"
              value={summary?.pendingContactCount ?? 0}
              prefix={<PhoneOutlined />}
              valueStyle={{ color: "#1677ff" }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={8}>
          <Card
            hoverable
            onClick={() => navigate("/demands")}
            style={{ cursor: "pointer" }}
          >
            <Statistic
              title="总需求"
              value={summary?.totalDemandCount ?? 0}
              prefix={<UnorderedListOutlined />}
            />
          </Card>
        </Col>
      </Row>

      {/* 第三行：待开发功能占位 */}
      <Typography.Title level={5} style={{ marginTop: 32, marginBottom: 16 }}>
        更多功能
      </Typography.Title>
      <Row gutter={[16, 16]}>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Typography.Text strong>线索管理</Typography.Text>
            <br />
            <Typography.Text type="secondary">待下一阶段开发</Typography.Text>
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Typography.Text strong>预约管理</Typography.Text>
            <br />
            <Typography.Text type="secondary">待下一阶段开发</Typography.Text>
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Typography.Text strong>报价管理</Typography.Text>
            <br />
            <Typography.Text type="secondary">待下一阶段开发</Typography.Text>
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Typography.Text strong>履约管理</Typography.Text>
            <br />
            <Typography.Text type="secondary">待下一阶段开发</Typography.Text>
          </Card>
        </Col>
      </Row>
    </div>
  );
}

export default DashboardPage;
