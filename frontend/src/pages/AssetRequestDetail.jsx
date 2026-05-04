import React, { useState, useEffect } from 'react'
import { Card, Descriptions, Steps, Tag, Button, Row, Col, message, Empty } from 'antd'
import { ArrowLeftOutlined } from '@ant-design/icons'
import { useParams, useNavigate } from 'react-router-dom'
import { requestApi } from '../services/api'

const statusConfig = {
  DRAFT: { text: '草稿', color: 'default' },
  SUBMITTED: { text: '已提交', color: 'processing' },
  APPROVED: { text: '已通过', color: 'success' },
  REJECTED: { text: '已驳回', color: 'error' },
  FULFILLED: { text: '已完成', color: 'cyan' },
  CANCELLED: { text: '已取消', color: 'default' },
}

const AssetRequestDetail = () => {
  const { id } = useParams()
  const navigate = useNavigate()
  const [request, setRequest] = useState(null)
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    fetchRequestDetail()
  }, [id])

  const fetchRequestDetail = async () => {
    setLoading(true)
    try {
      const mockRequest = {
        id: 1,
        requestNo: 'REQ-20240501-123456',
        category: 'REUSE',
        requesterName: '张三',
        departmentName: '技术部',
        purpose: '新项目开发需要，需要一台高性能笔记本电脑进行开发测试工作',
        specification: JSON.stringify({ cpu: 'i7', memory: '16GB', storage: '512GB SSD' }),
        status: 'SUBMITTED',
        createdAt: '2024-05-01 10:30:00',
        acceptedUsed: true,
      }
      setRequest(mockRequest)
    } catch (error) {
      message.error('获取申请详情失败')
    } finally {
      setLoading(false)
    }
  }

  const getSteps = () => {
    if (!request) return []
    
    const steps = [
      { title: '创建申请', description: '2024-05-01 10:30', status: 'finish' },
    ]

    if (request.status !== 'DRAFT') {
      steps.push({ title: '提交申请', description: '2024-05-01 10:35', status: 'finish' })
    }

    if (request.status === 'APPROVED' || request.status === 'FULFILLED') {
      steps.push({ title: '审批通过', description: '2024-05-01 14:00', status: 'finish' })
    }

    if (request.status === 'REJECTED') {
      steps.push({ title: '审批驳回', description: '2024-05-01 14:00', status: 'error' })
    }

    if (request.status === 'FULFILLED') {
      steps.push({ title: '已分配资产', description: '2024-05-02 09:00', status: 'finish' })
    }

    if (request.status === 'SUBMITTED') {
      steps.push({ title: '待审批', status: 'process' })
    }

    return steps
  }

  if (!request && !loading) {
    return <Empty description="申请不存在" />
  }

  const categoryMap = {
    NEW_PURCHASE: '新购',
    REUSE: '领用',
    REPLACEMENT: '更换',
    RETURN: '归还',
  }

  return (
    <div>
      <div className="page-header" style={{ display: 'flex', alignItems: 'center' }}>
        <Button
          type="text"
          icon={<ArrowLeftOutlined />}
          onClick={() => navigate('/requests')}
          style={{ marginRight: 16 }}
        >
          返回
        </Button>
        <div>
          <h2>申请详情</h2>
          <p style={{ color: '#666', marginTop: 4 }}>
            申请单号：{request?.requestNo}
          </p>
        </div>
      </div>

      <Row gutter={[16, 16]}>
        <Col span={24}>
          <Card title="基本信息" loading={loading}>
            <Descriptions bordered column={2}>
              <Descriptions.Item label="申请单号">{request?.requestNo}</Descriptions.Item>
              <Descriptions.Item label="申请类型">
                {categoryMap[request?.category] || request?.category}
              </Descriptions.Item>
              <Descriptions.Item label="申请人">{request?.requesterName}</Descriptions.Item>
              <Descriptions.Item label="部门">{request?.departmentName}</Descriptions.Item>
              <Descriptions.Item label="申请时间">{request?.createdAt}</Descriptions.Item>
              <Descriptions.Item label="状态">
                <Tag color={statusConfig[request?.status]?.color}>
                  {statusConfig[request?.status]?.text}
                </Tag>
              </Descriptions.Item>
              <Descriptions.Item label="用途说明" span={2}>
                {request?.purpose}
              </Descriptions.Item>
              <Descriptions.Item label="配置需求" span={2}>
                {request?.specification ? (
                  <pre style={{ margin: 0, whiteSpace: 'pre-wrap' }}>
                    {JSON.stringify(JSON.parse(request.specification), null, 2)}
                  </pre>
                ) : '-'}
              </Descriptions.Item>
              <Descriptions.Item label="是否接受二手资产">
                {request?.acceptedUsed ? '是' : '否'}
              </Descriptions.Item>
            </Descriptions>
          </Card>
        </Col>

        <Col span={24}>
          <Card title="审批进度">
            <Steps
              direction="vertical"
              items={getSteps()}
            />
          </Card>
        </Col>
      </Row>
    </div>
  )
}

export default AssetRequestDetail
