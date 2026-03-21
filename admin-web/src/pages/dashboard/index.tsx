import { Card, Space, Typography } from "antd";
import { Link } from "react-router-dom";

// 后台首页占位页，用于验证登录后的受保护路由和基础布局是否生效。
function DashboardPage() {
  return (
    <Space direction="vertical" size={16} style={{ width: "100%" }}>
      <Card>
        <Typography.Title level={4}>T06 已进入商品管理后台阶段</Typography.Title>
        <Typography.Paragraph>
          现在可以继续维护固定分类、创建商品、上传图片，并控制商品上下架状态。
        </Typography.Paragraph>
      </Card>
      <Card title="当前入口">
        <Typography.Paragraph>
          <Link to="/categories">前往分类管理</Link>
        </Typography.Paragraph>
        <Typography.Paragraph style={{ marginBottom: 0 }}>
          <Link to="/products">前往商品管理</Link>
        </Typography.Paragraph>
      </Card>
    </Space>
  );
}

export default DashboardPage;
