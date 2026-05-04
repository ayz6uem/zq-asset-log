import React, { useState, useEffect } from 'react'
import { Card, Table, Button, Tag, Space, Modal, Form, Input, DatePicker, Select, message, Tabs, Descriptions } from 'antd'
import { PlusOutlined, PlayCircleOutlined, CheckCircleOutlined, FileTextOutlined } from '@ant-design/icons'
import { inventoryApi } from '../../services/api'

const { TextArea } = Input
const { RangePicker } = DatePicker

const statusConfig = {
  PLANNING: { text: '计划中', color: 'default' },
  IN_PROGRESS: { text: '进行中', color: 'processing' },
  COMPLETED: { text: '已完成', color: 'success' },
}

const InventoryManagement = () => {
  const [inventories, setInventories] = useState([])
  const [loading, setLoading] = useState(false)
  const [activeTab, setActiveTab] = useState('all')
  const [createModalVisible, setCreateModalVisible] = useState(false)
  const [detailModalVisible, setDetailModalVisible] = useState(false)
  const [reportModalVisible, setReportModalVisible] = useState(false)
  const [selectedInventory, setSelectedInventory] = useState(null)
  const [form] = Form.useForm()

  useEffect(() => {
    fetchInventories()
  }, [activeTab])

  const fetchInventories = async () => {
    setLoading(true)
    try {
      const mockInventories = [
        { id: 1, inventoryNo: 'INV-20240501-0001', name: '2024年Q2季度盘点', status: 'PLANNING', plannedDate: '2024-05-15', createdAt: '2024-05-01 10:00:00', totalAssets: 156, matched: 0, mismatched: 0, missing: 0 },
        { id: 2, inventoryNo: 'INV-20240401-0002', name: '2024年Q1季度盘点', status: 'COMPLETED', plannedDate: '2024-04-01', createdAt: '2024-04-01 09:00:00', completedAt: '2024-04-05 17:30:00', totalAssets: 150, matched: 145, mismatched: 3, missing: 2 },
        { id: 3, inventoryNo: 'INV-20240315-0003', name: '研发部专项盘点', status: 'IN_PROGRESS', plannedDate: '2024-03-15', createdAt: '2024-03-15 11:00:00', totalAssets: 80, matched: 45, mismatched: 2, missing: 0 },
      ]
      setInventories(mockInventories)
    } catch (error) {
      message.error('获取盘点任务失败')
    } finally {
      setLoading(false)
    }
  }

  const handleCreate = (values) => {
    message.success('盘点任务创建成功')
    setCreateModalVisible(false)
    form.resetFields()
  }

  const handleStart = (record) => {
    message.success('盘点任务已开始')
  }

  const handleComplete = (record) => {
    message.success('盘点任务已完成')
  }

  const handleViewDetail = (record) => {
    setSelectedInventory(record)
    setDetailModalVisible(true)
  }

  const handleViewReport = (record) => {
    setSelectedInventory(record)
    setReportModalVisible(true)
  }

  const columns = [
    {
      title: '盘点单号',
      dataIndex: 'inventoryNo',
      key: 'inventoryNo',
    },
    {
      title: '盘点名称',
      dataIndex: 'name',
      key: 'name',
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
      title: '计划日期',
      dataIndex: 'plannedDate',
      key: 'plannedDate',
    },
    {
      title: '资产总数',
      dataIndex: 'totalAssets',
      key: 'totalAssets',
    },
    {
      title: '盘点进度',
      key: 'progress',
      render: (_, record) => {
        if (record.status === 'PLANNING') {
          return <span style={{ color: '#999' }}>未开始</span>
        }
        const checked = (record.matched || 0) + (record.mismatched || 0) + (record.missing || 0)
        return `${checked}/${record.totalAssets} (${Math.round(checked / record.totalAssets * 100)}%)`
      },
    },
    {
      title: '创建时间',
      dataIndex: 'createdAt',
      key: 'createdAt',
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
              开始盘点
            </Button>
          )}
          {record.status === 'IN_PROGRESS' && (
            <Button
              type="link"
              size="small"
              icon={<CheckCircleOutlined />}
              onClick={() => handleComplete(record)}
            >
              完成盘点
            </Button>
          )}
          {record.status === 'COMPLETED' && (
            <Button
              type="link"
              size="small"
              icon={<FileTextOutlined />}
              onClick={() => handleViewReport(record)}
            >
              差异报告
            </Button>
          )}
          <Button
            type="link"
            size="small"
            onClick={() => handleViewDetail(record)}
          >
            详情
          </Button>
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

  return (
    <div>
      <div className="page-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <div>
          <h2>资产盘点</h2>
          <p style={{ color: '#666', marginTop: 4 }}>创建和管理资产盘点任务</p>
        </div>
        <Button
          type="primary"
          icon={<PlusOutlined />}
          onClick={() => setCreateModalVisible(true)}
        >
          创建盘点任务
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
          dataSource={inventories}
          rowKey="id"
          loading={loading}
          pagination={{ showSizeChanger: true, showTotal: (total) => `共 ${total} 条` }}
        />
      </Card>

      <Modal
        title="创建盘点任务"
        open={createModalVisible}
        onCancel={() => setCreateModalVisible(false)}
        footer={null}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleCreate}
        >
          <Form.Item
            name="name"
            label="盘点名称"
            rules={[{ required: true, message: '请输入盘点名称' }]}
          >
            <Input placeholder="例如：2024年Q2季度盘点" />
          </Form.Item>

          <Form.Item
            name="plannedDate"
            label="计划盘点日期"
            rules={[{ required: true, message: '请选择计划日期' }]}
          >
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>

          <Form.Item
            name="description"
            label="备注说明"
          >
            <TextArea rows={3} placeholder="盘点任务说明" />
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

      <Modal
        title="盘点任务详情"
        open={detailModalVisible}
        onCancel={() => setDetailModalVisible(false)}
        footer={[
          <Button key="close" onClick={() => setDetailModalVisible(false)}>关闭</Button>
        ]}
        width={700}
      >
        <Descriptions bordered column={2}>
          <Descriptions.Item label="盘点单号">{selectedInventory?.inventoryNo}</Descriptions.Item>
          <Descriptions.Item label="盘点名称">{selectedInventory?.name}</Descriptions.Item>
          <Descriptions.Item label="状态">
            <Tag color={statusConfig[selectedInventory?.status]?.color}>
              {statusConfig[selectedInventory?.status]?.text}
            </Tag>
          </Descriptions.Item>
          <Descriptions.Item label="计划日期">{selectedInventory?.plannedDate}</Descriptions.Item>
          <Descriptions.Item label="资产总数">{selectedInventory?.totalAssets}</Descriptions.Item>
          <Descriptions.Item label="盘点时间">{selectedInventory?.completedAt || '-'}</Descriptions.Item>
          <Descriptions.Item label="匹配数量">{selectedInventory?.matched || 0}</Descriptions.Item>
          <Descriptions.Item label="差异数量">{(selectedInventory?.mismatched || 0) + (selectedInventory?.missing || 0)}</Descriptions.Item>
        </Descriptions>
      </Modal>

      <Modal
        title="盘点差异报告"
        open={reportModalVisible}
        onCancel={() => setReportModalVisible(false)}
        footer={[
          <Button key="close" onClick={() => setReportModalVisible(false)}>关闭</Button>
        ]}
        width={800}
      >
        <Descriptions bordered column={3}>
          <Descriptions.Item label="总盘点数">{selectedInventory?.totalAssets}</Descriptions.Item>
          <Descriptions.Item label="匹配数" style={{ color: '#52c41a' }}>{selectedInventory?.matched}</Descriptions.Item>
          <Descriptions.Item label="差异数" style={{ color: '#ff4d4f' }}>
            {(selectedInventory?.mismatched || 0) + (selectedInventory?.missing || 0)}
          </Descriptions.Item>
        </Descriptions>

        <Card title="差异明细" style={{ marginTop: 16 }}>
          <Table
            dataSource={[
              { assetCode: 'LAP-2023-000045', assetName: 'MacBook Pro 13寸', status: 'MISMATCH', expectedLocation: '研发部-工位A101', actualLocation: '研发部-工位A203' },
              { assetCode: 'DESK-2023-000088', assetName: '台式电脑', status: 'MISSING', expectedLocation: '市场部-工位B105', actualLocation: '-' },
            ]}
            rowKey="assetCode"
            pagination={false}
            columns={[
              { title: '资产编码', dataIndex: 'assetCode', key: 'assetCode' },
              { title: '资产名称', dataIndex: 'assetName', key: 'assetName' },
              { title: '状态', dataIndex: 'status', key: 'status', render: (s) => <Tag color={s === 'MISMATCH' ? 'orange' : 'red'}>{s === 'MISMATCH' ? '位置不符' : '缺失'}</Tag> },
              { title: '预期位置', dataIndex: 'expectedLocation', key: 'expectedLocation' },
              { title: '实际位置', dataIndex: 'actualLocation', key: 'actualLocation' },
            ]}
          />
        </Card>
      </Modal>
    </div>
  )
}

export default InventoryManagement
