import React, { useState, useEffect } from 'react'
import { Row, Col, Card, Statistic, Table, Tag, message } from 'antd'
import {
  LaptopOutlined,
  InboxOutlined,
  ToolOutlined,
  WarningOutlined,
  CheckCircleOutlined,
  ClockCircleOutlined,
} from '@ant-design/icons'
import { statsApi } from '../services/api'

const Dashboard = () => {
  const [stats, setStats] = useState({})
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    fetchStats()
  }, [])

  const fetchStats = async () => {
    setLoading(true)
    try {
      const mockStats = {
        totalAssets: 256,
        totalValue: 2560000,
        inStockCount: 86,
        inUseCount: 152,
        repairingCount: 12,
        scrappedCount: 6,
        upcomingWarrantyAssets: [
          { id: 1, assetCode: 'LAP-2024-000001', name: 'MacBook Pro 14寸', warrantyExpiry: '2024-06-15' },
          { id: 2, assetCode: 'DESK-2023-000123', name: 'Dell OptiPlex 7010', warrantyExpiry: '2024-06-20' },
          { id: 3, assetCode: 'COMP-2023-000045', name: 'ThinkStation P340', warrantyExpiry: '2024-06-25' },
        ],
      }
      setStats(mockStats)
    } catch (error) {
      message.error('获取统计数据失败')
    } finally {
      setLoading(false)
    }
  }

  const statusColumns = [
    {
      title: '资产编码',
      dataIndex: 'assetCode',
      key: 'assetCode',
    },
    {
      title: '资产名称',
      dataIndex: 'name',
      key: 'name',
    },
    {
      title: '保修到期日',
      dataIndex: 'warrantyExpiry',
      key: 'warrantyExpiry',
      render: (date) => (
        <Tag color="orange">
          <ClockCircleOutlined /> {date}
        </Tag>
      ),
    },
  ]

  return (
    <div>
      <div className="page-header">
        <h2>统计仪表盘</h2>
        <p style={{ color: '#666', marginTop: 4 }}>资产概览与关键指标</p>
      </div>

      <Row gutter={[16, 16]}>
        <Col xs={24} sm={12} md={6}>
          <Card className="stat-card-blue" bordered={false}>
            <Statistic
              title="资产总数"
              value={stats.totalAssets || 0}
              prefix={<LaptopOutlined />}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} md={6}>
          <Card className="stat-card-green" bordered={false}>
            <Statistic
              title="在库资产"
              value={stats.inStockCount || 0}
              prefix={<InboxOutlined />}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} md={6}>
          <Card className="stat-card-orange" bordered={false}>
            <Statistic
              title="维修中"
              value={stats.repairingCount || 0}
              prefix={<ToolOutlined />}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} md={6}>
          <Card className="stat-card-purple" bordered={false}>
            <Statistic
              title="在用资产"
              value={stats.inUseCount || 0}
              prefix={<CheckCircleOutlined />}
            />
          </Card>
        </Col>
      </Row>

      <Row gutter={[16, 16]} style={{ marginTop: 16 }}>
        <Col span={24}>
          <Card
            title={
              <span>
                <WarningOutlined style={{ color: '#fa8c16', marginRight: 8 }} />
                即将过保资产（30天内）
              </span>
            }
            loading={loading}
          >
            <Table
              columns={statusColumns}
              dataSource={stats.upcomingWarrantyAssets || []}
              rowKey="id"
              pagination={false}
            />
          </Card>
        </Col>
      </Row>
    </div>
  )
}

export default Dashboard
