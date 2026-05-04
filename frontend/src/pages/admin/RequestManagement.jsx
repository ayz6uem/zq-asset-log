import React, { useState, useEffect } from 'react'
import { Card, Table, Button, Tag, Space, Modal, Form, Select, Input, message, Tabs } from 'antd'
import { CheckOutlined, CloseOutlined, AppstoreAddOutlined, EyeOutlined } from '@ant-design/icons'
import { useNavigate } from 'react-router-dom'
import { requestApi } from '../../services/api'

const { TextArea } = Input

const statusConfig = {
  DRAFT: { text: '草稿', color: 'default' },
  SUBMITTED: { text: '已提交', color: 'processing' },
  APPROVED: { text: '已通过', color: 'success' },
  REJECTED: { text: '已驳回', color: 'error' },
  FULFILLED: { text: '已完成', color: 'cyan' },
  CANCELLED: { text: '已取消', color: 'default' },
}

const RequestManagement = () => {
  const navigate = useNavigate()
  const [requests, setRequests] = useState([])
  const [loading, setLoading] = useState(false)
  const [activeTab, setActiveTab] = useState('all')
  const [pagination, setPagination] = useState({ current: 1, pageSize: 10, total: 0 })
  
  const [approveModalVisible, setApproveModalVisible] = useState(false)
  const [rejectModalVisible, setRejectModalVisible] = useState(false)
  const [assignModalVisible, setAssignModalVisible] = useState(false)
  const [selectedRequest, setSelectedRequest] = useState(null)
  const [form] = Form.useForm()

  useEffect(() => {
    fetchRequests()
  }, [activeTab, pagination.current, pagination.pageSize])

  const fetchRequests = async () => {
    setLoading(true)
    try {
      const mockRequests = [
        { id: 1, requestNo: 'REQ-20240501-123456', category: 'REUSE', requesterName: '张三', departmentName: '技术部', purpose: '新项目开发需要', status: 'SUBMITTED', createdAt: '2024-05-01 10:30:00' },
        { id: 2, requestNo: 'REQ-20240502-234567', category: 'REPLACEMENT', requesterName: '李四', departmentName: '市场部', purpose: '旧设备老化', status: 'APPROVED', createdAt: '2024-05-02 09:15:00' },
        { id: 3, requestNo: 'REQ-20240428-345678', category: 'NEW_PURCHASE', requesterName: '王五', departmentName: '财务部', purpose: '新员工入职', status: 'FULFILLED', createdAt: '2024-04-28 14:20:00' },
        { id: 4, requestNo: 'REQ-20240425-456789', category: 'REUSE', requesterName: '赵六', departmentName: '人事部', purpose: '测试环境搭建', status: 'REJECTED', createdAt: '2024-04-25 16:45:00' },
      ]
      setRequests(mockRequests)
      setPagination(prev => ({ ...prev, total: mockRequests.length }))
    } catch (error) {
      message.error('获取申请列表失败')
    } finally {
      setLoading(false)
    }
  }

  const handleApprove = (record) => {
    setSelectedRequest(record)
    setApproveModalVisible(true)
  }

  const handleReject = (record) => {
    setSelectedRequest(record)
    setRejectModalVisible(true)
  }

  const handleAssign = (record) => {
    setSelectedRequest(record)
    setAssignModalVisible(true)
  }

  const handleApproveSubmit = (values) => {
    message.success('审批通过')
    setApproveModalVisible(false)
    form.resetFields()
  }

  const handleRejectSubmit = (values) => {
    message.success('已驳回')
    setRejectModalVisible(false)
    form.resetFields()
  }

  const handleAssignSubmit = (values) => {
    message.success('资产分配成功')
    setAssignModalVisible(false)
    form.resetFields()
  }

  const columns = [
    {
      title: '申请单号',
      dataIndex: 'requestNo',
      key: 'requestNo',
    },
    {
      title: '申请人',
      dataIndex: 'requesterName',
      key: 'requesterName',
    },
    {
      title: '部门',
      dataIndex: 'departmentName',
      key: 'departmentName',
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
        <Space size="small">
          <Button
            type="link"
            size="small"
            icon={<EyeOutlined />}
            onClick={() => navigate(`/requests/${record.id}`)}
          >
            详情
          </Button>
          {record.status === 'SUBMITTED' && (
            <>
              <Button
                type="link"
                size="small"
                icon={<CheckOutlined />}
                onClick={() => handleApprove(record)}
              >
                通过
              </Button>
              <Button
                type="link"
                size="small"
                danger
                icon={<CloseOutlined />}
                onClick={() => handleReject(record)}
              >
                驳回
              </Button>
            </>
          )}
          {record.status === 'APPROVED' && (
            <Button
              type="link"
              size="small"
              icon={<AppstoreAddOutlined />}
              onClick={() => handleAssign(record)}
            >
              分配资产
            </Button>
          )}
        </Space>
      ),
    },
  ]

  const tabItems = [
    { key: 'all', label: '全部' },
    { key: 'SUBMITTED', label: '待审批' },
    { key: 'APPROVED', label: '待分配' },
    { key: 'FULFILLED', label: '已完成' },
    { key: 'REJECTED', label: '已驳回' },
  ]

  const availableAssets = [
    { value: 2, label: 'LAP-2024-000002 - MacBook Pro 16寸 (Apple M3 Max)' },
    { value: 3, label: 'DESK-2024-000005 - 台式电脑 (Dell OptiPlex 7010)' },
    { value: 4, label: 'MONITOR-2024-000006 - 显示器 (Dell U2723QE)' },
  ]

  return (
    <div>
      <div className="page-header">
        <h2>申请管理</h2>
        <p style={{ color: '#666', marginTop: 4 }}>审批和管理资产申请</p>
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

      <Modal
        title="审批通过"
        open={approveModalVisible}
        onCancel={() => setApproveModalVisible(false)}
        footer={null}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleApproveSubmit}
        >
          <Form.Item
            name="remark"
            label="审批意见"
          >
            <TextArea rows={3} placeholder="请输入审批意见（可选）" />
          </Form.Item>
          <Form.Item style={{ marginBottom: 0, textAlign: 'right' }}>
            <Button onClick={() => setApproveModalVisible(false)} style={{ marginRight: 8 }}>
              取消
            </Button>
            <Button type="primary" htmlType="submit">
              确认通过
            </Button>
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="驳回申请"
        open={rejectModalVisible}
        onCancel={() => setRejectModalVisible(false)}
        footer={null}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleRejectSubmit}
        >
          <Form.Item
            name="rejectReason"
            label="驳回原因"
            rules={[{ required: true, message: '请输入驳回原因' }]}
          >
            <TextArea rows={3} placeholder="请输入驳回原因" />
          </Form.Item>
          <Form.Item style={{ marginBottom: 0, textAlign: 'right' }}>
            <Button onClick={() => setRejectModalVisible(false)} style={{ marginRight: 8 }}>
              取消
            </Button>
            <Button type="primary" danger htmlType="submit">
              确认驳回
            </Button>
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="分配资产"
        open={assignModalVisible}
        onCancel={() => setAssignModalVisible(false)}
        footer={null}
        width={600}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleAssignSubmit}
        >
          <Form.Item label="申请信息">
            <div style={{ padding: 12, background: '#f5f5f5', borderRadius: 4 }}>
              <p style={{ margin: 0 }}><strong>申请单号：</strong>{selectedRequest?.requestNo}</p>
              <p style={{ margin: 4 }}><strong>申请人：</strong>{selectedRequest?.requesterName}</p>
              <p style={{ margin: 4 }}><strong>用途：</strong>{selectedRequest?.purpose}</p>
            </div>
          </Form.Item>

          <Form.Item
            name="assetId"
            label="选择资产"
            rules={[{ required: true, message: '请选择要分配的资产' }]}
          >
            <Select placeholder="请从库存中选择资产" options={availableAssets} />
          </Form.Item>

          <Form.Item
            name="expectedReturnAt"
            label="预计归还日期"
          >
            <Input type="date" style={{ width: '100%' }} />
          </Form.Item>

          <Form.Item
            name="conditionOnAssign"
            label="领用状态"
            initialValue="GOOD"
          >
            <Select>
              <Select.Option value="EXCELLENT">优秀</Select.Option>
              <Select.Option value="GOOD">良好</Select.Option>
              <Select.Option value="FAIR">一般</Select.Option>
            </Select>
          </Form.Item>

          <Form.Item style={{ marginBottom: 0, textAlign: 'right' }}>
            <Button onClick={() => setAssignModalVisible(false)} style={{ marginRight: 8 }}>
              取消
            </Button>
            <Button type="primary" htmlType="submit">
              确认分配
            </Button>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}

export default RequestManagement
