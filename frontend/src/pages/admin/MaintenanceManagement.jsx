import React, { useState, useEffect } from 'react'
import { Card, Table, Button, Tag, Space, Modal, Form, Input, DatePicker, Select, message, Tabs } from 'antd'
import { PlusOutlined, PlayCircleOutlined, CheckCircleOutlined } from '@ant-design/icons'
import { maintenanceApi, assetApi } from '../../services/api'

const { TextArea } = Input

const typeConfig = {
  SCHEDULED: { text: '定期保养', color: 'blue' },
  REPAIR: { text: '维修', color: 'orange' },
  UPGRADE: { text: '升级', color: 'purple' },
}

const statusConfig = {
  PLANNING: { text: '计划中', color: 'default' },
  IN_PROGRESS: { text: '进行中', color: 'processing' },
  COMPLETED: { text: '已完成', color: 'success' },
}

const MaintenanceManagement = () => {
  const [maintenances, setMaintenances] = useState([])
  const [loading, setLoading] = useState(false)
  const [activeTab, setActiveTab] = useState('all')
  const [createModalVisible, setCreateModalVisible] = useState(false)
  const [selectedMaintenance, setSelectedMaintenance] = useState(null)
  const [form] = Form.useForm()

  useEffect(() => {
    fetchMaintenances()
  }, [activeTab])

  const fetchMaintenances = async () => {
    setLoading(true)
    try {
      const mockMaintenances = [
        { id: 1, assetCode: 'LAP-2024-000001', assetName: 'MacBook Pro 14寸', type: 'REPAIR', description: '键盘按键失灵，需要更换', vendor: 'Apple授权服务商', cost: 1500, status: 'IN_PROGRESS', startDate: '2024-05-05', createdAt: '2024-05-01 10:00:00' },
        { id: 2, assetCode: 'DESK-2023-000123', assetName: 'Dell台式电脑', type: 'UPGRADE', description: '内存升级到32GB', vendor: 'Dell官方', cost: 800, status: 'COMPLETED', startDate: '2024-04-15', endDate: '2024-04-16', createdAt: '2024-04-10 09:00:00' },
        { id: 3, assetCode: 'MONITOR-2023-000045', assetName: 'Dell 27寸显示器', type: 'REPAIR', description: '屏幕闪屏问题', vendor: 'Dell售后', cost: 1200, status: 'PLANNING', startDate: '2024-05-10', createdAt: '2024-05-03 14:00:00' },
        { id: 4, assetCode: 'LAP-2023-000088', assetName: 'ThinkPad X1 Carbon', type: 'SCHEDULED', description: '季度保养 - 清洁和电池检测', vendor: 'Lenovo服务中心', cost: 200, status: 'COMPLETED', startDate: '2024-03-20', endDate: '2024-03-20', createdAt: '2024-03-18 11:00:00' },
      ]
      setMaintenances(mockMaintenances)
    } catch (error) {
      message.error('获取维保记录失败')
    } finally {
      setLoading(false)
    }
  }

  const handleCreate = (values) => {
    message.success('维保记录创建成功')
    setCreateModalVisible(false)
    form.resetFields()
  }

  const handleStart = (record) => {
    message.success('维保已开始')
  }

  const handleComplete = (record) => {
    message.success('维保已完成')
  }

  const columns = [
    {
      title: '资产编码',
      dataIndex: 'assetCode',
      key: 'assetCode',
    },
    {
      title: '资产名称',
      dataIndex: 'assetName',
      key: 'assetName',
    },
    {
      title: '维保类型',
      dataIndex: 'type',
      key: 'type',
      render: (type) => {
        const config = typeConfig[type] || { text: type, color: 'default' }
        return <Tag color={config.color}>{config.text}</Tag>
      },
    },
    {
      title: '描述',
      dataIndex: 'description',
      key: 'description',
      ellipsis: true,
    },
    {
      title: '服务商',
      dataIndex: 'vendor',
      key: 'vendor',
    },
    {
      title: '费用',
      dataIndex: 'cost',
      key: 'cost',
      render: (cost) => `¥${cost?.toLocaleString() || 0}`,
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        const config = statusConfig[status] || { text: status, color: 'default' }
        return <Tag color={config.color}>{config.text}</Tag>
      },
    },
    {
      title: '开始日期',
      dataIndex: 'startDate',
      key: 'startDate',
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space size="small">
          {record.status === 'PLANNING' && (
            <Button
              type="link"
              size="small"
              icon={<PlayCircleOutlined />}
              onClick={() => handleStart(record)}
            >
              开始
            </Button>
          )}
          {record.status === 'IN_PROGRESS' && (
            <Button
              type="link"
              size="small"
              icon={<CheckCircleOutlined />}
              onClick={() => handleComplete(record)}
            >
              完成
            </Button>
          )}
        </Space>
      ),
    },
  ]

  const tabItems = [
    { key: 'all', label: '全部' },
    { key: 'PLANNING', label: '计划中' },
    { key: 'IN_PROGRESS', label: '进行中' },
    { key: 'COMPLETED', label: '已完成' },
  ]

  const assetOptions = [
    { value: 1, label: 'LAP-2024-000001 - MacBook Pro 14寸' },
    { value: 2, label: 'DESK-2023-000123 - Dell台式电脑' },
    { value: 3, label: 'MONITOR-2023-000045 - Dell 27寸显示器' },
  ]

  return (
    <div>
      <div className="page-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <div>
          <h2>维保管理</h2>
          <p style={{ color: '#666', marginTop: 4 }}>管理资产的维修和保养记录</p>
        </div>
        <Button
          type="primary"
          icon={<PlusOutlined />}
          onClick={() => setCreateModalVisible(true)}
        >
          创建维保记录
        </Button>
      </div>

      <Card>
        <Tabs
          activeKey={activeTab}
          onChange={setActiveTab}
          items={tabItems}
        />
        <Table
          columns={columns}
          dataSource={maintenances}
          rowKey="id"
          loading={loading}
          pagination={{ showSizeChanger: true, showTotal: (total) => `共 ${total} 条` }}
        />
      </Card>

      <Modal
        title="创建维保记录"
        open={createModalVisible}
        onCancel={() => setCreateModalVisible(false)}
        footer={null}
        width={600}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleCreate}
        >
          <Form.Item
            name="assetId"
            label="选择资产"
            rules={[{ required: true, message: '请选择资产' }]}
          >
            <Select placeholder="请选择要维保的资产" options={assetOptions} />
          </Form.Item>

          <Form.Item
            name="type"
            label="维保类型"
            rules={[{ required: true, message: '请选择维保类型' }]}
          >
            <Select>
              <Select.Option value="SCHEDULED">定期保养</Select.Option>
              <Select.Option value="REPAIR">维修</Select.Option>
              <Select.Option value="UPGRADE">升级</Select.Option>
            </Select>
          </Form.Item>

          <Form.Item
            name="description"
            label="维保描述"
            rules={[{ required: true, message: '请输入维保描述' }]}
          >
            <TextArea rows={3} placeholder="请详细描述维保内容" />
          </Form.Item>

          <Form.Item
            name="vendor"
            label="服务商"
          >
            <Input placeholder="服务商名称" />
          </Form.Item>

          <Form.Item
            name="cost"
            label="预估费用"
          >
            <Input.Number style={{ width: '100%' }} min={0} precision={2} prefix="¥" placeholder="预估费用" />
          </Form.Item>

          <Form.Item
            name="startDate"
            label="计划开始日期"
          >
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>

          <Form.Item style={{ marginBottom: 0, textAlign: 'right' }}>
            <Button onClick={() => setCreateModalVisible(false)} style={{ marginRight: 8 }}>
              取消
            </Button>
            <Button type="primary" htmlType="submit">
              创建
            </Button>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}

export default MaintenanceManagement
