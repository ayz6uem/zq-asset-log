import React, { useState, useEffect } from 'react'
import { Row, Col, Card, Tag, Button, Modal, Form, Select, Input, message, Empty } from 'antd'
import { ReturnOutlined, QrcodeOutlined, ClockCircleOutlined } from '@ant-design/icons'
import { assetApi } from '../services/api'

const { TextArea } = Input

const MyAssets = () => {
  const [assets, setAssets] = useState([])
  const [loading, setLoading] = useState(false)
  const [returnModalVisible, setReturnModalVisible] = useState(false)
  const [selectedAsset, setSelectedAsset] = useState(null)
  const [returnForm] = Form.useForm()

  useEffect(() => {
    fetchMyAssets()
  }, [])

  const fetchMyAssets = async () => {
    setLoading(true)
    try {
      const mockAssets = [
        {
          id: 1,
          assetId: 101,
          assetCode: 'LAP-2024-000001',
          assetName: 'MacBook Pro 14寸',
          brand: 'Apple',
          model: 'M3 Pro',
          assignedAt: '2024-03-15 10:00:00',
          expectedReturnAt: '2025-03-15',
          status: 'ACTIVE',
          conditionOnAssign: 'GOOD',
        },
        {
          id: 2,
          assetId: 102,
          assetCode: 'MONITOR-2024-000002',
          assetName: 'Dell 27寸 4K显示器',
          brand: 'Dell',
          model: 'U2723QE',
          assignedAt: '2024-03-15 10:30:00',
          expectedReturnAt: '2025-03-15',
          status: 'ACTIVE',
          conditionOnAssign: 'EXCELLENT',
        },
        {
          id: 3,
          assetId: 103,
          assetCode: 'KEYBOARD-2023-000123',
          assetName: '机械键盘',
          brand: 'Cherry',
          model: 'MX 3.0S',
          assignedAt: '2023-06-20 14:00:00',
          expectedReturnAt: '2024-06-20',
          status: 'OVERDUE',
          conditionOnAssign: 'GOOD',
        },
      ]
      setAssets(mockAssets)
    } catch (error) {
      message.error('获取资产列表失败')
    } finally {
      setLoading(false)
    }
  }

  const handleReturn = (asset) => {
    setSelectedAsset(asset)
    setReturnModalVisible(true)
  }

  const handleReturnSubmit = async (values) => {
    try {
      message.success('归还申请已提交')
      setReturnModalVisible(false)
      returnForm.resetFields()
    } catch (error) {
      message.error('归还失败')
    }
  }

  const conditionOptions = [
    { value: 'EXCELLENT', label: '优秀' },
    { value: 'GOOD', label: '良好' },
    { value: 'FAIR', label: '一般' },
    { value: 'POOR', label: '较差' },
  ]

  return (
    <div>
      <div className="page-header">
        <h2>我的资产</h2>
        <p style={{ color: '#666', marginTop: 4 }}>查看和管理您当前领用的资产</p>
      </div>

      {assets.length === 0 ? (
        <Empty description="暂无领用的资产" />
      ) : (
        <Row gutter={[16, 16]}>
          {assets.map((item) => (
            <Col xs={24} sm={12} lg={8} key={item.id}>
              <Card
                className="asset-card"
                hoverable
                cover={
                  <div className="asset-image" style={{ display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                    <QrcodeOutlined style={{ fontSize: 48, color: '#ccc' }} />
                  </div>
                }
                actions={[
                  <Button
                    type="link"
                    icon={<ReturnOutlined />}
                    onClick={() => handleReturn(item)}
                  >
                    归还
                  </Button>,
                ]}
              >
                <Card.Meta
                  title={
                    <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                      <span>{item.assetName}</span>
                      {item.status === 'OVERDUE' && (
                        <Tag color="error">已逾期</Tag>
                      )}
                    </div>
                  }
                  description={
                    <div style={{ marginTop: 8 }}>
                      <p style={{ margin: 4, color: '#666' }}>
                        资产编码：{item.assetCode}
                      </p>
                      <p style={{ margin: 4, color: '#666' }}>
                        {item.brand} {item.model}
                      </p>
                      <p style={{ margin: 4, color: '#666' }}>
                        <ClockCircleOutlined style={{ marginRight: 4 }} />
                        领用日期：{item.assignedAt.split(' ')[0]}
                      </p>
                      <p style={{ margin: 4, color: item.status === 'OVERDUE' ? '#ff4d4f' : '#666' }}>
                        <ClockCircleOutlined style={{ marginRight: 4 }} />
                        预计归还：{item.expectedReturnAt}
                      </p>
                    </div>
                  }
                />
              </Card>
            </Col>
          ))}
        </Row>
      )}

      <Modal
        title="归还资产"
        open={returnModalVisible}
        onCancel={() => setReturnModalVisible(false)}
        footer={null}
      >
        <Form
          form={returnForm}
          layout="vertical"
          onFinish={handleReturnSubmit}
        >
          <Form.Item label="资产信息">
            <div style={{ padding: 12, background: '#f5f5f5', borderRadius: 4 }}>
              <p style={{ margin: 0 }}>
                <strong>{selectedAsset?.assetName}</strong>
              </p>
              <p style={{ margin: 4, color: '#666' }}>
                编码：{selectedAsset?.assetCode}
              </p>
            </div>
          </Form.Item>

          <Form.Item
            name="conditionOnReturn"
            label="归还时状态"
            rules={[{ required: true, message: '请选择资产状态' }]}
          >
            <Select placeholder="请选择归还时资产的状态" options={conditionOptions} />
          </Form.Item>

          <Form.Item
            name="returnRemark"
            label="备注说明"
          >
            <TextArea rows={3} placeholder="请填写归还说明（如有损坏等情况请注明）" />
          </Form.Item>

          <Form.Item style={{ marginBottom: 0, textAlign: 'right' }}>
            <Button onClick={() => setReturnModalVisible(false)} style={{ marginRight: 8 }}>
              取消
            </Button>
            <Button type="primary" htmlType="submit">
              确认归还
            </Button>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}

export default MyAssets
