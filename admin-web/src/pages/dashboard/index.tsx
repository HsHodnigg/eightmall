import { Card, Space, Typography } from "antd";

// 后台首页占位页，用于验证登录后的受保护路由和基础布局是否生效。
function DashboardPage() {
  return (
    <Space direction="vertical" size={16} style={{ width: "100%" }}>
      <Card>
        <Typography.Title level={4}>项目骨架已初始化</Typography.Title>
        <Typography.Paragraph>
          当前阶段仅完成目录、路由、布局、请求封装与开发规范占位，尚未接入业务接口。
        </Typography.Paragraph>
      </Card>
    </Space>
  );
}

export default DashboardPage;
