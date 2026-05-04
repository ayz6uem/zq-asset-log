import React from 'react'
import { Card, Form, Input, Select, DatePicker, InputNumber, Button, message, Row, Col } from 'antd'
import { useNavigate } from 'react-router-dom'
import { assetApi } from '../../services/api'

const { TextArea } = Input

const AssetCreate = () => {
  const navigate = useNavigate()
  const [form] = Form.useForm()
  const [loading, setLoading] = React.useState(false)

  const categoryOptions = [
    { value: 1, label: '台式电脑' },
    { value: 2, label: '笔记本电脑' },
    { value: 3, label: '显示器' },
    { value: 4, label: '打印机' },
    { value: 5, label: '路由器' },
    { value: 6, label: '服务器' },
  ]

  const onFinish = async (values) => {
    setLoading(true)
    try {
      message.success('资产入库成功')
      navigate('/admin/assets')
    } catch (error) {
      message.error('入库失败: ' + error.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div>
      <div className="page-header">
        <h2>资产入库</h2>
        <p style={{ color: '#666', marginTop: 4 }}>录入新资产信息</p>
      </div>

      <Card>
        <Form
          form={form}
          layout="vertical"
          onFinish={onFinish}
          initialValues={{
            depreciationYears: 5,
          }}
        >
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="categoryId"
                label="资产类别"
                rules={[{ required: true, message: '请选择资产类别' }]}
              >
                <Select placeholder="请选择资产类别" options={categoryOptions} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="name"
                label="资产名称"
                rules={[{ required: true, message: '请输入资产名称' }]}
              >
                <Input placeholder="例如：MacBook Pro 14寸" />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="brand"
                label="品牌"
                rules={[{ required: true, message: '请输入品牌' }]}
              >
                <Input placeholder="例如：Apple、Dell、Lenovo" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="model"
                label="型号"
                rules={[{ required: true, message: '请输入型号' }]}
              >
                <Input placeholder="例如：M3 Pro、OptiPlex 7010" />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="serialNumber"
                label="序列号"
              >
                <Input placeholder="资产序列号" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="specification"
                label="规格描述"
              >
                <Input placeholder="规格描述" />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="purchaseDate"
                label="购入日期"
                rules={[{ required: true, message: '请选择购入日期' }]}
              >
                <DatePicker style={{ width: '100%' }} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="purchasePrice"
                label="购入价格"
                rules={[{ required: true, message: '请输入购入价格' }]}
              >
                <InputNumber
                  style={{ width: '100%' }}
                  min={0}
                  precision={2}
                  prefix="¥"
                  placeholder="请输入购入价格"
                />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="warrantyExpiry"
                label="保修到期日"
              >
                <DatePicker style={{ width: '100%' }} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="depreciationYears"
                label="折旧年限"
                rules={[{ required: true, message: '请输入折旧年限' }]}
              >
                <InputNumber
                  style={{ width: '100%' }}
                  min={1}
                  addonAfter="年"
                  placeholder="例如：5"
                />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="location"
                label="存放位置"
                rules={[{ required: true, message: '请输入存放位置' }]}
              >
                <Input placeholder="例如：仓库-A区、研发部-工位A101" />
              </Form.Item>
            </Col>
          </Row>

          <Form.Item
            name="description"
            label="备注"
          >
            <TextArea rows={3} placeholder="其他备注信息" />
          </Form.Item>

          <Form.Item className="action-buttons">
            <Button onClick={() => navigate('/admin/assets')} style={{ marginRight: 8 }}>
              取消
            </Button>
            <Button type="primary" htmlType="submit" loading={loading}>
              确认入库
            </Button>
          </Form.Item>
        </Form>
      </Card>
    </div>
  )
}

export default AssetCreate
