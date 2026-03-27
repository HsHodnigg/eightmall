import { Button, Layout, Menu, Space, Typography } from "antd";
import type { MenuProps } from "antd";
import { Outlet, useLocation, useNavigate } from "react-router-dom";
import { clearAdminSession, getAdminProfile } from "@/utils/storage";
import { FileTextOutlined, SettingOutlined, CalendarOutlined } from "@ant-design/icons";

const { Header, Sider, Content } = Layout;

function AdminLayout() {
  const navigate = useNavigate();
  const location = useLocation();
  const profile = getAdminProfile();
  const menuItems: MenuProps["items"] = [
    { key: "/", label: "工作台" },
    { key: "/categories", label: "分类管理" },
    { key: "/products", label: "商品管理" },
    { key: "/orders", label: "订单管理" },
    { key: "/demands", label: "需求单管理", icon: <FileTextOutlined /> },
    { key: "/appointments", label: "预约管理", icon: <CalendarOutlined /> },
    { key: "/settings", label: "系统配置", icon: <SettingOutlined /> },
  ];

  function handleLogout() {
    clearAdminSession();
    navigate("/login", { replace: true });
  }

  return (
    <Layout style={{ minHeight: "100vh" }}>
      <Sider width={220} theme="light">
        <div style={{ padding: 24, fontWeight: 700 }}>EightMall Admin</div>
        <Menu
          mode="inline"
          selectedKeys={[location.pathname]}
          items={menuItems}
          onClick={({ key }) => {
            if (key === location.pathname) {
              return;
            }
            navigate(key);
          }}
        />
      </Sider>
      <Layout>
        <Header style={{ background: "#fff", padding: "0 24px" }}>
          <div
            style={{
              height: "100%",
              display: "flex",
              alignItems: "center",
              justifyContent: "space-between",
            }}
          >
            <Typography.Title level={4} style={{ margin: 0 }}>
              管理后台
            </Typography.Title>
            <Space size={12}>
              <Typography.Text type="secondary">
                {profile?.name ?? "管理员"}
              </Typography.Text>
              <Button onClick={handleLogout}>退出登录</Button>
            </Space>
          </div>
        </Header>
        <Content style={{ margin: 24 }}>
          <Outlet />
        </Content>
      </Layout>
    </Layout>
  );
}

export default AdminLayout;
