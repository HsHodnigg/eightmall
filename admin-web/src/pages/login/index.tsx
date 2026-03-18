import { useEffect, useState } from "react";
import { Alert, Button, Card, Form, Input, Space, Typography } from "antd";
import { useLocation, useNavigate } from "react-router-dom";
import { adminLogin, type AdminLoginMethod } from "@/services/auth";
import { getAdminToken, setAdminProfile, setAdminToken } from "@/utils/storage";

interface LoginFormValues {
  account: string;
  password: string;
}

// 后台登录页，负责账号密码登录、登录态写入和登录后跳转。
function LoginPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const [submitting, setSubmitting] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");
  const loginMethod: AdminLoginMethod = "password";

  useEffect(() => {
    if (getAdminToken()) {
      navigate("/", { replace: true });
    }
  }, [navigate]);

  // 提交登录表单并在成功后写入本地登录态。
  async function handleSubmit(values: LoginFormValues) {
    try {
      setSubmitting(true);
      setErrorMessage("");
      const result = await adminLogin({
        account: values.account,
        password: values.password,
        loginMethod,
      });
      setAdminToken(result.token);
      setAdminProfile(result.admin);

      const from = (location.state as { from?: string } | null)?.from ?? "/";
      navigate(from, { replace: true });
    } catch (error) {
      setErrorMessage(error instanceof Error ? error.message : "登录失败");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div
      style={{
        minHeight: "100vh",
        display: "flex",
        alignItems: "center",
        justifyContent: "center",
        background: "#f5f6f8",
      }}
    >
      <Card style={{ width: 420 }}>
        <Space direction="vertical" size={20} style={{ width: "100%" }}>
          <div>
            <Typography.Title level={3}>EightMall Admin</Typography.Title>
            <Typography.Paragraph type="secondary" style={{ marginBottom: 0 }}>
              当前已启用账号密码登录，并为后续短信验证码登录预留了结构扩展。
            </Typography.Paragraph>
          </div>

          {errorMessage ? <Alert type="error" showIcon message={errorMessage} /> : null}

          <Form<LoginFormValues> layout="vertical" onFinish={handleSubmit} initialValues={{ account: "admin" }}>
            <Form.Item
              label="账号"
              name="account"
              rules={[{ required: true, message: "请输入管理员账号" }]}
            >
              <Input placeholder="请输入账号" autoComplete="username" />
            </Form.Item>

            <Form.Item
              label="密码"
              name="password"
              rules={[{ required: true, message: "请输入密码" }]}
            >
              <Input.Password placeholder="请输入密码" autoComplete="current-password" />
            </Form.Item>

            <Form.Item style={{ marginBottom: 0 }}>
              <Button type="primary" htmlType="submit" block loading={submitting}>
                登录后台
              </Button>
            </Form.Item>
          </Form>

          <Typography.Text type="secondary">
            预留扩展：后续可在当前认证模块下新增短信验证码登录，不影响现有账号密码流程。
          </Typography.Text>
        </Space>
      </Card>
    </div>
  );
}

export default LoginPage;
