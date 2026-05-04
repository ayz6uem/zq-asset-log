import React, { useState } from 'react'
import { Layout, Menu, Dropdown, Avatar, theme } from 'antd'
import {
  DashboardOutlined,
  FileTextOutlined,
  InboxOutlined,
  SettingOutlined,
  UserOutlined,
  LogoutOutlined,
  MenuFoldOutlined,
  MenuUnfoldOutlined,
  InventoryOutlined,
  ToolOutlined,
} from '@ant-design/icons'
import { Outlet, useNavigate, useLocation } from 'react-router-dom'
import { useUserStore } from '../stores/userStore'

const { Header, Sider, Content } = Layout

const MainLayout = () => {
  const [collapsed, setCollapsed] = useState(false)
  const {
    token: { colorBgContainer },
  } = theme.useToken()
  const navigate = useNavigate()
  const location = useLocation()
  const { user, logout } = useUserStore()

  const menuItems = [
    {
      key: '/dashboard',
      icon: <DashboardOutlined />,
      label: '统计仪表盘',
      onClick: () => navigate('/dashboard'),
    },
    {
      key: '/requests',
      icon: <FileTextOutlined />,
      label: '资产领用申请',
      children: [
        {
          key: '/requests',
          label: '我的申请',
          onClick: () => navigate('/requests'),
        },
        {
          key: '/requests/create',
          label: '新建申请',
          onClick: () => navigate('/requests/create'),
        },
      ],
    },
    {
      key: '/my-assets',
      icon: <InboxOutlined />,
      label: '我的资产',
      onClick: () => navigate('/my-assets'),
    },
    {
      key: 'admin',
      icon: <SettingOutlined />,
      label: '资产管理后台',
      children: [
        {
          key: '/admin/assets',
          label: '资产台账',
          onClick: () => navigate('/admin/assets'),
        },
        {
          key: '/admin/requests',
          label: '申请管理',
          onClick: () => navigate('/admin/requests'),
        },
        {
          key: '/admin/inventories',
          label: '资产盘点',
          onClick: () => navigate('/admin/inventories'),
        },
        {
          key: '/admin/maintenance',
          label: '维保管理',
          onClick: () => navigate('/admin/maintenance'),
        },
      ],
    },
  ]

  const selectedKeys = [location.pathname]
  const openKeys = location.pathname.startsWith('/requests') 
    ? ['/requests'] 
    : location.pathname.startsWith('/admin') 
      ? ['admin'] 
      : []

  const userMenuItems = [
    {
      key: 'profile',
      icon: <UserOutlined />,
      label: '个人信息',
    },
    {
      key: 'logout',
      icon: <LogoutOutlined />,
      label: '退出登录',
      onClick: () => {
        logout()
        navigate('/login')
      },
    },
  ]

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider trigger={null} collapsible collapsed={collapsed}>
        <div
          style={{
            height: 64,
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            color: '#fff',
            fontSize: collapsed ? 12 : 16,
            fontWeight: 'bold',
            background: 'rgba(255, 255, 255, 0.1)',
            margin: 16,
            borderRadius: 4,
          }}
        >
          {collapsed ? 'AMS' : '资产管理系统'}
        </div>
        <Menu
          theme="dark"
          mode="inline"
          selectedKeys={selectedKeys}
          defaultOpenKeys={openKeys}
          items={menuItems}
        />
      </Sider>
      <Layout>
        <Header style={{ padding: '0 24px', background: colorBgContainer }}>
          <div style={{ display: 'flex', alignItems: 'center' }}>
            {React.createElement(
              collapsed ? MenuUnfoldOutlined : MenuFoldOutlined,
              {
                className: 'trigger',
                onClick: () => setCollapsed(!collapsed),
                style: { fontSize: 18, cursor: 'pointer' },
              }
            )}
          </div>
          <Dropdown menu={{ items: userMenuItems }}>
            <div style={{ display: 'flex', alignItems: 'center', cursor: 'pointer' }}>
              <Avatar icon={<UserOutlined />} style={{ marginRight: 8 }} />
              <span>{user?.username || '管理员'}</span>
            </div>
          </Dropdown>
        </Header>
        <Content
          style={{
            margin: 24,
            padding: 24,
            minHeight: 280,
            background: colorBgContainer,
            borderRadius: 6,
          }}
        >
          <Outlet />
        </Content>
      </Layout>
    </Layout>
  )
}

export default MainLayout
