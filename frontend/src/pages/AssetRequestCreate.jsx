import React from 'react'
import { Form, Input, Select, Button, Card, message } from 'antd'
import { useNavigate } from 'react-router-dom'
import { requestApi } from '../services/api'

const { TextArea } = Input

const AssetRequestCreate = () => {
  const navigate = useNavigate()
  const [form] = Form.useForm()
  const [loading, setLoading] = React.useState(false)

  const categoryOptions = [
    { value: 'NEW_PURCHASE', label: '新购' },
    { value: 'REUSE', label: '领用' },
    { value: 'REPLACEMENT', label: '更换' },
    { value: 'RETURN', label: '归还' },
  ]

  const categoryOptions2 = [
    { value: 1, label: '台式电脑' },
    { value: 2, label: '笔记本电脑' },
    { value: 3, label: '显示器' },
    { value: 4, label: '打印机' },
    { value: 5, label: '路由器' },
  ]

  const onFinish = async (values) => {
    setLoading(true)
    try {
      message.success('申请提交成功')
      navigate('/requests')
    } catch (error) {
      message.error('提交失败: ' + error.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div>
      <div className="page-header">
        <h2>新建资产申请</h2>
        <p style={{ color: '#666', marginTop: 4 }}>填写资产领用或购买申请</p>
      </div>

      <Card>
        <Form
          form={form}
          layout="vertical"
          onFinish={onFinish}
          initialValues={{ acceptUsed: true }}
        >
          <Form.Item
            name="categoryId"
            label="资产类别"
            rules={[{ required: true, message: '请选择资产类别' }]}
          >
            <Select placeholder="请选择资产类别" options={categoryOptions2} />
          </Form.Item>

          <Form.Item
            name="category"
            label="申请类型"
            rules={[{ required: true, message: '请选择申请类型' }]}
          >
            <Select placeholder="请选择申请类型" options={categoryOptions} />
          </Form.Item>

          <Form.Item
            name="purpose"
            label="用途说明"
            rules={[{ required: true, message: '请填写用途说明' }]}
          >
            <TextArea rows={4} placeholder="请详细说明资产的使用用途" />
          </Form.Item>

          <Form.Item
            name="specification"
            label="配置需求"
          >
            <TextArea rows={3} placeholder="请描述所需的配置规格（如：CPU、内存、硬盘等要求）" />
          </Form.Item>

          <Form.Item
            name="acceptUsed"
            label="是否接受二手资产"
            valuePropName="checked"
          >
            <Select>
              <Select.Option value={true}>接受</Select.Option>
              <Select.Option value={false}>不接受</Select.Option>
            </Select>
          </Form.Item>

          <Form.Item className="action-buttons">
            <Button onClick={() => navigate('/requests')} style={{ marginRight: 8 }}>
              取消
            </Button>
            <Button type="primary" htmlType="submit" loading={loading}>
              提交申请
            </Button>
          </Form.Item>
        </Form>
      </Card>
    </div>
  )
}

export default AssetRequestCreate
