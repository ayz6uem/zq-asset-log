import React from 'react'
import { Form, Input, Button, message } from 'antd'
import { UserOutlined, LockOutlined } from '@ant-design/icons'
import { useNavigate } from 'react-router-dom'
import { useUserStore } from '../stores/userStore'

const Login = () => {
  const navigate = useNavigate()
  const { login } = useUserStore()
  const [loading, setLoading] = React.useState(false)

  const onFinish = async (values) => {
    setLoading(true)
    try {
      const mockUser = {
        id: 1,
        username: values.username,
        realName: '系统管理员',
        role: 2,
      }
      
      login(mockUser, 'mock-token-' + Date.now())
      message.success('登录成功')
      navigate('/dashboard')
    } catch (error) {
      message.error('登录失败: ' + error.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="login-container">
      <div className="login-form">
        <div className="login-title">
          <h2>企业 IT 资产管理系统</h2>
          <p style={{ color: '#666', marginTop: 8 }}>Enterprise IT Asset Management System</p>
        </div>
        <Form
          name="login"
          initialValues={{ remember: true }}
          onFinish={onFinish}
          size="large"
        >
          <Form.Item
            name="username"
            rules={[{ required: true, message: '请输入用户名' }]}
          >
            <Input
              prefix={<UserOutlined />}
              placeholder="用户名 (默认: admin)"
              autoComplete="username"
            />
          </Form.Item>

          <Form.Item
            name="password"
            rules={[{ required: true, message: '请输入密码' }]}
          >
            <Input.Password
              prefix={<LockOutlined />}
              placeholder="密码 (默认: admin123)"
              autoComplete="current-password"
            />
          </Form.Item>

          <Form.Item>
            <Button
              type="primary"
              htmlType="submit"
              loading={loading}
              style={{ width: '100%' }}
            >
              登录
            </Button>
          </Form.Item>

          <p style={{ textAlign: 'center', color: '#999', fontSize: 12 }}>
            默认账号: admin / admin123
          </p>
        </Form>
      </div>
    </div>
  )
}

export default Login
