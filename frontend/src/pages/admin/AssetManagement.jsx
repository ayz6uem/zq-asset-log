import React, { useState, useEffect } from 'react'
import { Card, Table, Button, Tag, Space, Input, Select, DatePicker, message } from 'antd'
import { PlusOutlined, ExportOutlined, EditOutlined, QrcodeOutlined, DeleteOutlined } from '@ant-design/icons'
import { useNavigate } from 'react-router-dom'
import { assetApi } from '../../services/api'

const { RangePicker } = DatePicker

const statusConfig = {
  IN_STOCK: { text: '在库', color: 'blue' },
  IN_USE: { text: '在用', color: 'green' },
  REPAIRING: { text: '维修中', color: 'orange' },
  SCRAPPED: { text: '已报废', color: 'default' },
  LOST: { text: '丢失', color: 'red' },
}

const AssetManagement = () => {
  const navigate = useNavigate()
  const [assets, setAssets] = useState([])
  const [loading, setLoading] = useState(false)
  const [pagination, setPagination] = useState({ current: 1, pageSize: 10, total: 0 })
  const [filters, setFilters] = useState({
    keyword: '',
    status: undefined,
    categoryId: undefined,
  })

  useEffect(() => {
    fetchAssets()
  }, [pagination.current, pagination.pageSize, filters])

  const fetchAssets = async () => {
    setLoading(true)
    try {
      const mockAssets = [
        { id: 1, assetCode: 'LAP-2024-000001', name: 'MacBook Pro 14寸', brand: 'Apple', model: 'M3 Pro', status: 'IN_USE', purchaseDate: '2024-01-15', purchasePrice: 14999, currentValue: 12499, location: '研发部-工位A101', categoryName: '笔记本电脑' },
        { id: 2, assetCode: 'LAP-2024-000002', name: 'MacBook Pro 16寸', brand: 'Apple', model: 'M3 Max', status: 'IN_STOCK', purchaseDate: '2024-02-01', purchasePrice: 18999, currentValue: 16574, location: '仓库-A区', categoryName: '笔记本电脑' },
        { id: 3, assetCode: 'MONITOR-2023-000123', name: 'Dell 27寸 4K显示器', brand: 'Dell', model: 'U2723QE', status: 'REPAIRING', purchaseDate: '2023-06-10', purchasePrice: 3999, currentValue: 2999, location: '维修部', categoryName: '显示器' },
        { id: 4, assetCode: 'DESK-2023-000088', name: '台式电脑', brand: 'Dell', model: 'OptiPlex 7010', status: 'SCRAPPED', purchaseDate: '2021-03-20', purchasePrice: 5999, currentValue: 599, location: '报废区', categoryName: '台式电脑' },
      ]
      setAssets(mockAssets)
      setPagination(prev => ({ ...prev, total: mockAssets.length }))
    } catch (error) {
      message.error('获取资产列表失败')
    } finally {
      setLoading(false)
    }
  }

  const handleExport = () => {
    message.success('导出任务已开始')
  }

  const columns = [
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
      title: '品牌型号',
      key: 'model',
      render: (_, record) => `${record.brand} ${record.model}`,
    },
    {
      title: '类别',
      dataIndex: 'categoryName',
      key: 'categoryName',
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
      title: '购入价格',
      dataIndex: 'purchasePrice',
      key: 'purchasePrice',
      render: (price) => `¥${price?.toLocaleString() || 0}`,
    },
    {
      title: '当前净值',
      dataIndex: 'currentValue',
      key: 'currentValue',
      render: (price) => `¥${price?.toLocaleString() || 0}`,
    },
    {
      title: '位置',
      dataIndex: 'location',
      key: 'location',
      ellipsis: true,
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space size="small">
          <Button type="link" size="small" icon={<EditOutlined />}>编辑</Button>
          <Button type="link" size="small" icon={<QrcodeOutlined />}>二维码</Button>
        </Space>
      ),
    },
  ]

  return (
    <div>
      <div className="page-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <div>
          <h2>资产台账</h2>
          <p style={{ color: '#666', marginTop: 4 }}>管理所有资产信息</p>
        </div>
        <Space>
          <Button icon={<ExportOutlined />} onClick={handleExport}>
            导出Excel
          </Button>
          <Button
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => navigate('/admin/assets/create')}
          >
            资产入库
          </Button>
        </Space>
      </div>

      <Card>
        <div className="filter-bar" style={{ marginBottom: 16 }}>
          <Space wrap>
            <Input
              placeholder="搜索资产编码/名称"
              style={{ width: 200 }}
              value={filters.keyword}
              onChange={(e) => setFilters(prev => ({ ...prev, keyword: e.target.value }))}
            />
            <Select
              placeholder="资产状态"
              style={{ width: 150 }}
              allowClear
              value={filters.status}
              onChange={(value) => setFilters(prev => ({ ...prev, status: value }))}
            >
              {Object.entries(statusConfig).map(([key, value]) => (
                <Select.Option key={key} value={key}>{value.text}</Select.Option>
              ))}
            </Select>
            <RangePicker style={{ width: 280 }} />
            <Button type="primary" onClick={fetchAssets}>搜索</Button>
          </Space>
        </div>

        <Table
          columns={columns}
          dataSource={assets}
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

export default AssetManagement
