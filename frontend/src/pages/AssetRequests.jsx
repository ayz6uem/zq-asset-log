import React, { useState, useEffect } from 'react'
import { Tabs, Table, Button, Tag, Space, message } from 'antd'
import { PlusOutlined, EyeOutlined, EditOutlined } from '@ant-design/icons'
import { useNavigate } from 'react-router-dom'
import { requestApi } from '../services/api'

const statusConfig = {
  DRAFT: { text: '草稿', color: 'default' },
  SUBMITTED: { text: '已提交', color: 'processing' },
  APPROVED: { text: '已通过', color: 'success' },
  REJECTED: { text: '已驳回', color: 'error' },
  FULFILLED: { text: '已完成', color: 'cyan' },
  CANCELLED: { text: '已取消', color: 'default' },
}

const AssetRequests = () => {
  const navigate = useNavigate()
  const [activeTab, setActiveTab] = useState('all')
  const [requests, setRequests] = useState([])
  const [loading, setLoading] = useState(false)
  const [pagination, setPagination] = useState({ current: 1, pageSize: 10, total: 0 })

  useEffect(() => {
    fetchRequests()
  }, [activeTab, pagination.current, pagination.pageSize])

  const fetchRequests = async () => {
    setLoading(true)
    try {
      const mockRequests = [
        { id: 1, requestNo: 'REQ-20240501-123456', category: 'REUSE', purpose: '新项目开发需要', status: 'SUBMITTED', createdAt: '2024-05-01 10:30:00' },
        { id: 2, requestNo: 'REQ-20240502-234567', category: 'REPLACEMENT', purpose: '旧设备老化', status: 'APPROVED', createdAt: '2024-05-02 09:15:00' },
        { id: 3, requestNo: 'REQ-20240428-345678', category: 'NEW_PURCHASE', purpose: '新员工入职', status: 'FULFILLED', createdAt: '2024-04-28 14:20:00' },
        { id: 4, requestNo: 'REQ-20240425-456789', category: 'REUSE', purpose: '测试环境搭建', status: 'REJECTED', createdAt: '2024-04-25 16:45:00' },
      ]
      setRequests(mockRequests)
      setPagination(prev => ({ ...prev, total: mockRequests.length }))
    } catch (error) {
      message.error('获取申请列表失败')
    } finally {
      setLoading(false)
    }
  }

  const columns = [
    {
      title: '申请单号',
      dataIndex: 'requestNo',
      key: 'requestNo',
    },
    {
      title: '申请类型',
      dataIndex: 'category',
      key: 'category',
      render: (category) => {
        const categoryMap = {
          NEW_PURCHASE: '新购',
          REUSE: '领用',
          REPLACEMENT: '更换',
          RETURN: '归还',
        }
        return categoryMap[category] || category
      },
    },
    {
      title: '用途说明',
      dataIndex: 'purpose',
      key: 'purpose',
      ellipsis: true,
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
      title: '申请时间',
      dataIndex: 'createdAt',
      key: 'createdAt',
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          <Button
            type="link"
            size="small"
            icon={<EyeOutlined />}
            onClick={() => navigate(`/requests/${record.id}`)}
          >
            查看
          </Button>
          {record.status === 'DRAFT' && (
            <Button
              type="link"
              size="small"
              icon={<EditOutlined />}
            >
              编辑
            </Button>
          )}
        </Space>
      ),
    },
  ]

  const tabItems = [
    { key: 'all', label: '全部' },
    { key: 'DRAFT', label: '草稿' },
    { key: 'SUBMITTED', label: '已提交' },
    { key: 'APPROVED', label: '已通过' },
    { key: 'FULFILLED', label: '已完成' },
    { key: 'REJECTED', label: '已驳回' },
  ]

  return (
    <div>
      <div className="page-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <div>
          <h2>我的资产申请</h2>
          <p style={{ color: '#666', marginTop: 4 }}>查看和管理您的资产领用申请</p>
        </div>
        <Button
          type="primary"
          icon={<PlusOutlined />}
          onClick={() => navigate('/requests/create')}
        >
          新建申请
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
          dataSource={requests}
          rowKey="id"
          loading={loading}
          pagination={{
            ...pagination,
            showSizeChanger: true,
            showTotal: (total) => `共 ${total} 条`,
            onChange: (page, pageSize) => setPagination(prev => ({ ...prev, current: page, pageSize })),
          }}
        />
      </Card>
    </div>
  )
}

export default AssetRequests
