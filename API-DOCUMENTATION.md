# 企业 IT 资产领用与归还系统 API 文档

## 目录

1. [项目概述](#项目概述)
2. [技术栈](#技术栈)
3. [API 基础信息](#api-基础信息)
4. [统一响应格式](#统一响应格式)
5. [API 接口列表](#api-接口列表)
   - [5.1 认证接口](#51-认证接口)
   - [5.2 资产申请接口](#52-资产申请接口)
   - [5.3 资产管理接口](#53-资产管理接口)
   - [5.4 盘点管理接口](#54-盘点管理接口)
   - [5.5 维保管理接口](#55-维保管理接口)
   - [5.6 统计接口](#56-统计接口)
6. [核心业务说明](#核心业务说明)
   - [6.1 资产状态流转图](#61-资产状态流转图)
   - [6.2 申请状态流转图](#62-申请状态流转图)
   - [6.3 折旧计算公式](#63-折旧计算公式)
   - [6.4 盘点流程说明](#64-盘点流程说明)
   - [6.5 二维码编码规范](#65-二维码编码规范)
   - [6.6 资产编码规则](#66-资产编码规则)
   - [6.7 定时任务说明](#67-定时任务说明)
7. [枚举定义](#枚举定义)
8. [部署说明](#部署说明)

---

## 项目概述

企业 IT 资产领用与归还系统是一个完整的企业级资产管理解决方案，支持资产的全生命周期管理，包括：

- 资产入库与二维码生成
- 资产领用申请与审批
- 资产分配与归还
- 资产盘点
- 维保管理
- 报废处理
- 统计分析

---

## 技术栈

### 后端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17 | 开发语言 |
| Spring Boot | 3.2.5 | 主框架 |
| MyBatis-Plus | 3.5.5 | ORM 框架 |
| MySQL | 8.0 | 数据库 |
| Spring Security | 6.x | 安全框架 |
| EasyExcel | 3.3.3 | Excel 导入导出 |
| ZXing | 3.5.2 | 二维码生成/解析 |
| Springdoc OpenAPI | 2.3.0 | API 文档 |
| PMD | 7.x | 代码质量检查 |
| JaCoCo | 0.8.11 | 代码覆盖率检查 |

### 前端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| React | 18.2.0 | 前端框架 |
| Vite | 5.1.0 | 构建工具 |
| Ant Design | 5.14.0 | UI 组件库 |
| React Router | 6.22.0 | 路由管理 |
| Axios | 1.6.7 | HTTP 客户端 |
| Zustand | 4.5.0 | 状态管理 |
| Day.js | 1.11.10 | 日期处理 |

---

## API 基础信息

| 项目 | 说明 |
|------|------|
| 基础 URL | `http://localhost:8080/api` |
| 协议 | HTTP/HTTPS |
| 字符编码 | UTF-8 |
| 数据格式 | JSON |
| 时间格式 | `yyyy-MM-dd HH:mm:ss` |
| API 文档 | `http://localhost:8080/swagger-ui.html` |
| API 接口 JSON | `http://localhost:8080/api-docs` |

### 认证方式

系统使用 Spring Security 进行认证。当前实现为模拟认证，默认账号：

- 用户名：`admin`
- 密码：`admin123`

生产环境建议集成 LDAP/AD 域认证。

---

## 统一响应格式

所有 API 接口返回统一的 JSON 格式：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... },
  "timestamp": 1714567890123
}
```

### 响应字段说明

| 字段 | 类型 | 说明 |
|------|------|------|
| code | Integer | 状态码 |
| message | String | 提示信息 |
| data | Object/Array | 响应数据 |
| timestamp | Long | 时间戳 |

### 状态码定义

| 状态码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未授权/未登录 |
| 403 | 无权限访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |
| 1001 | 业务异常 - 资产不存在 |
| 1002 | 业务异常 - 资产状态错误 |
| 1003 | 业务异常 - 申请状态错误 |
| 1004 | 业务异常 - 资产已被领用 |
| 1005 | 业务异常 - 资产已报废 |

### 分页响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [ ... ],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  },
  "timestamp": 1714567890123
}
```

---

## API 接口列表

### 5.1 认证接口

#### 5.1.1 用户登录

```
POST /api/auth/login
```

**请求参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| username | String | 是 | 用户名 |
| password | String | 是 | 密码 |

**请求示例：**

```json
{
  "username": "admin",
  "password": "admin123"
}
```

**响应示例：**

```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "mock-token-123456",
    "user": {
      "id": 1,
      "username": "admin",
      "realName": "系统管理员",
      "role": 2
    }
  },
  "timestamp": 1714567890123
}
```

#### 5.1.2 获取当前用户信息

```
GET /api/auth/me
```

**请求头：**

```
Authorization: Bearer {token}
```

#### 5.1.3 用户登出

```
POST /api/auth/logout
```

---

### 5.2 资产申请接口

#### 5.2.1 提交资产申请

```
POST /api/requests
```

**请求参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| categoryId | Long | 是 | 资产类别 ID |
| category | String | 是 | 申请类型：NEW_PURCHASE/REUSE/REPLACEMENT/RETURN |
| purpose | String | 是 | 用途说明 |
| specification | String | 否 | 配置需求（JSON 格式） |
| acceptUsed | Boolean | 否 | 是否接受二手资产，默认 true |

**请求示例：**

```json
{
  "categoryId": 2,
  "category": "REUSE",
  "purpose": "新项目开发需要高性能开发机",
  "specification": "{\"cpu\":\"i7\",\"memory\":\"16GB\",\"storage\":\"512GB SSD\"}",
  "acceptUsed": true
}
```

#### 5.2.2 获取我的申请列表

```
GET /api/requests/mine
```

**请求参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| status | String | 否 | 状态筛选 |
| current | Integer | 否 | 页码，默认 1 |
| size | Integer | 否 | 每页数量，默认 10 |

#### 5.2.3 获取所有申请列表（管理员）

```
GET /api/requests
```

#### 5.2.4 获取申请详情

```
GET /api/requests/{id}
```

#### 5.2.5 审批通过

```
PUT /api/requests/{id}/approve
```

**请求参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| remark | String | 否 | 审批意见 |

#### 5.2.6 审批驳回

```
PUT /api/requests/{id}/reject
```

**请求参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| rejectReason | String | 是 | 驳回原因 |

#### 5.2.7 分配具体资产

```
PUT /api/requests/{id}/assign
```

**请求参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| assetId | Long | 是 | 资产 ID |
| expectedReturnAt | Date | 否 | 预计归还日期 |
| conditionOnAssign | String | 否 | 领用时状态：EXCELLENT/GOOD/FAIR |

#### 5.2.8 取消申请

```
PUT /api/requests/{id}/cancel
```

---

### 5.3 资产管理接口

#### 5.3.1 资产入库

```
POST /api/assets
```

**请求参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| categoryId | Long | 是 | 资产类别 ID |
| name | String | 是 | 资产名称 |
| brand | String | 是 | 品牌 |
| model | String | 是 | 型号 |
| serialNumber | String | 否 | 序列号 |
| specification | String | 否 | 规格描述 |
| purchaseDate | Date | 是 | 购入日期 |
| purchasePrice | BigDecimal | 是 | 购入价格 |
| warrantyExpiry | Date | 否 | 保修到期日 |
| depreciationYears | Integer | 是 | 折旧年限 |
| location | String | 是 | 存放位置 |

**请求示例：**

```json
{
  "categoryId": 2,
  "name": "MacBook Pro 14寸",
  "brand": "Apple",
  "model": "M3 Pro",
  "serialNumber": "C02F1234GXXX",
  "specification": "CPU: M3 Pro, 18GB RAM, 512GB SSD",
  "purchaseDate": "2024-05-01",
  "purchasePrice": 14999.00,
  "warrantyExpiry": "2025-05-01",
  "depreciationYears": 5,
  "location": "仓库-A区01"
}
```

**响应示例：**

```json
{
  "code": 200,
  "message": "资产入库成功",
  "data": {
    "id": 1,
    "assetCode": "LAP-2024-000001",
    "name": "MacBook Pro 14寸",
    "brand": "Apple",
    "model": "M3 Pro",
    "status": "IN_STOCK",
    "purchasePrice": 14999.00,
    "currentValue": 14999.00,
    "qrCode": "/9j/4AAQSkZJRg...",
    "createdAt": "2024-05-01 10:00:00"
  },
  "timestamp": 1714567890123
}
```

> **说明**：资产入库时系统会自动生成资产编码和二维码。

#### 5.3.2 更新资产信息

```
PUT /api/assets/{id}
```

#### 5.3.3 获取资产详情

```
GET /api/assets/{id}
```

#### 5.3.4 资产台账查询

```
GET /api/assets
```

**请求参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| keyword | String | 否 | 关键词搜索（编码/名称） |
| status | String | 否 | 资产状态 |
| categoryId | Long | 否 | 类别 ID |
| location | String | 否 | 位置 |
| startDate | Date | 否 | 购入日期开始 |
| endDate | Date | 否 | 购入日期结束 |
| current | Integer | 否 | 页码 |
| size | Integer | 否 | 每页数量 |

#### 5.3.5 获取我的在用资产

```
GET /api/assets/mine
```

#### 5.3.6 归还资产

```
POST /api/assets/{id}/return
```

**请求参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| conditionOnReturn | String | 是 | 归还时状态：EXCELLENT/GOOD/FAIR/POOR |
| returnRemark | String | 否 | 归还备注 |

> **业务规则**：当归还状态为 FAIR 或 POOR 时，系统会自动创建维修记录。

#### 5.3.7 获取资产二维码

```
GET /api/assets/{id}/qrcode
```

**响应：** 返回 PNG 格式图片二进制数据

**Content-Type:** `image/png`

#### 5.3.8 资产报废

```
PUT /api/assets/{id}/scrap
```

**请求参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| reason | String | 否 | 报废原因 |

> **业务规则**：报废后资产不可再分配。

#### 5.3.9 导出台账 Excel

```
GET /api/assets/export
```

**请求参数：** 同资产台账查询参数

**响应：** 返回 Excel 文件下载

**Content-Type:** `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`

**Content-Disposition:** `attachment; filename=assets.xlsx`

**导出字段：**

| 字段名 | 说明 |
|--------|------|
| 资产编码 | 自动生成的资产编码 |
| 资产名称 | 资产名称 |
| 类别 | 资产类别 |
| 品牌 | 品牌 |
| 型号 | 型号 |
| 序列号 | 序列号 |
| 状态 | 资产状态 |
| 购入日期 | 购入日期 |
| 购入价格 | 购入价格 |
| 当前净值 | 当前净值 |
| 位置 | 存放位置 |
| 保修到期日 | 保修到期日 |

---

### 5.4 盘点管理接口

#### 5.4.1 创建盘点任务

```
POST /api/inventories
```

**请求参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| name | String | 是 | 盘点名称 |
| plannedDate | Date | 是 | 计划盘点日期 |
| description | String | 否 | 备注说明 |

#### 5.4.2 开始盘点

```
PUT /api/inventories/{id}/start
```

#### 5.4.3 完成盘点

```
PUT /api/inventories/{id}/complete
```

#### 5.4.4 录入盘点结果

```
POST /api/inventories/{id}/records
```

**请求参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| assetId | Long | 是 | 资产 ID |
| actualLocation | String | 是 | 实际位置 |
| status | String | 是 | 盘点状态：MATCH/MISMATCH/MISSING/FOUND |
| remark | String | 否 | 备注 |

#### 5.4.5 获取盘点详情

```
GET /api/inventories/{id}
```

#### 5.4.6 获取盘点记录

```
GET /api/inventories/{id}/records
```

#### 5.4.7 生成盘点差异报告

```
GET /api/inventories/{id}/report
```

**响应示例：**

```json
{
  "code": 200,
  "data": {
    "inventoryId": 1,
    "inventoryName": "2024年Q2季度盘点",
    "totalAssets": 150,
    "checkedCount": 148,
    "matchCount": 145,
    "mismatchCount": 2,
    "missingCount": 1,
    "mismatchRecords": [
      {
        "assetCode": "LAP-2023-000045",
        "assetName": "MacBook Pro 13寸",
        "expectedLocation": "研发部-工位A101",
        "actualLocation": "研发部-工位A203"
      }
    ],
    "missingRecords": [
      {
        "assetCode": "DESK-2023-000088",
        "assetName": "台式电脑",
        "expectedLocation": "市场部-工位B105"
      }
    ]
  }
}
```

---

### 5.5 维保管理接口

#### 5.5.1 创建维保记录

```
POST /api/assets/{assetId}/maintenance
```

**请求参数：**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| type | String | 是 | 维保类型：SCHEDULED/REPAIR/UPGRADE |
| description | String | 是 | 维保描述 |
| vendor | String | 否 | 服务商 |
| cost | BigDecimal | 否 | 费用 |
| startDate | Date | 否 | 开始日期 |

#### 5.5.2 获取资产维保记录

```
GET /api/assets/{assetId}/maintenance
```

#### 5.5.3 开始维保

```
PUT /api/assets/{assetId}/maintenance/{id}/start
```

#### 5.5.4 完成维保

```
PUT /api/assets/{assetId}/maintenance/{id}/complete
```

---

### 5.6 统计接口

#### 5.6.1 统计概览

```
GET /api/stats/overview
```

**响应示例：**

```json
{
  "code": 200,
  "data": {
    "totalAssets": 256,
    "totalValue": 2560000.00,
    "inStockCount": 86,
    "inUseCount": 152,
    "repairingCount": 12,
    "scrappedCount": 6,
    "lostCount": 0,
    "statusDistribution": [
      { "status": "IN_STOCK", "count": 86, "percentage": 33.6 },
      { "status": "IN_USE", "count": 152, "percentage": 59.4 },
      { "status": "REPAIRING", "count": 12, "percentage": 4.7 },
      { "status": "SCRAPPED", "count": 6, "percentage": 2.3 }
    ],
    "departmentDistribution": [
      { "departmentName": "技术部", "count": 80 },
      { "departmentName": "市场部", "count": 45 },
      { "departmentName": "财务部", "count": 25 }
    ],
    "upcomingWarrantyAssets": [
      {
        "id": 1,
        "assetCode": "LAP-2024-000001",
        "name": "MacBook Pro 14寸",
        "warrantyExpiry": "2024-06-15",
        "daysLeft": 15
      }
    ],
    "overdueAssignments": [
      {
        "id": 1,
        "assetCode": "KEYBOARD-2023-000123",
        "assetName": "机械键盘",
        "userName": "张三",
        "expectedReturnAt": "2024-06-20",
        "daysOverdue": 15
      }
    ]
  }
}
```

---

## 核心业务说明

### 6.1 资产状态流转图

```
                    ┌──────────────┐
                    │  资产入库     │
                    │  (创建)      │
                    └──────┬───────┘
                           │
                           ▼
                    ┌──────────────┐
                    │  IN_STOCK    │◄────────────────────┐
                    │   (在库)      │                     │
                    └──────┬───────┘                     │
                           │                             │
                           │ 领用分配                      │ 归还入库
                           │                             │
                           ▼                             │
                    ┌──────────────┐                     │
                    │   IN_USE     │                     │
                    │   (在用)      │                     │
                    └──────┬───────┘                     │
                           │                             │
            ┌──────────────┼──────────────┐             │
            │              │              │             │
            ▼              ▼              │             │
     ┌──────────────┐ ┌──────────────┐   │             │
     │  REPAIRING   │ │  SCRAPPED    │   │             │
     │  (维修中)     │ │  (已报废)    │   │             │
     └──────┬───────┘ └──────────────┘   │             │
            │                              │             │
            │ 维修完成                      │             │
            │                              │             │
            └──────────────────────────────┘             │
                                   │                       │
                                   │ 归还入库               │
                                   ▼                       │
                            ┌──────────────┐              │
                            │   RETURN     │──────────────┘
                            │   (归还)     │
                            └──────────────┘
```

**资产状态说明：**

| 状态 | 编码 | 说明 |
|------|------|------|
| 在库 | IN_STOCK | 资产在仓库中，可分配 |
| 在用 | IN_USE | 资产已被领用，正在使用 |
| 维修中 | REPAIRING | 资产正在维修 |
| 已报废 | SCRAPPED | 资产已报废，不可再用 |
| 已丢失 | LOST | 资产已丢失 |

---

### 6.2 申请状态流转图

```
        ┌──────────┐
        │  创建    │
        │ (草稿)   │
        └────┬─────┘
             │
             ▼
     ┌────────────────┐
     │    DRAFT       │
     │    (草稿)      │
     └───────┬────────┘
             │
             │ 提交申请
             │
             ▼
     ┌────────────────┐
     │   SUBMITTED    │
     │   (已提交)      │
     └───────┬────────┘
             │
     ┌───────┴───────┐
     │               │
     │ 审批通过        │ 审批驳回
     │               │
     ▼               ▼
┌──────────┐  ┌──────────┐
│ APPROVED │  │ REJECTED │
│ (已通过)  │  │ (已驳回)  │
└────┬─────┘  └──────────┘
     │
     │ 分配资产
     │
     ▼
┌──────────┐
│FULFILLED │
│ (已完成)  │
└──────────┘
```

**申请状态说明：**

| 状态 | 编码 | 可流转到 | 说明 |
|------|------|----------|------|
| 草稿 | DRAFT | SUBMITTED, CANCELLED | 新建的申请草稿 |
| 已提交 | SUBMITTED | APPROVED, REJECTED, CANCELLED | 已提交等待审批 |
| 已通过 | APPROVED | FULFILLED, CANCELLED | 审批通过，待分配 |
| 已驳回 | REJECTED | 无 | 审批驳回 |
| 已完成 | FULFILLED | 无 | 资产已分配 |
| 已取消 | CANCELLED | 无 | 申请已取消 |

---

### 6.3 折旧计算公式

系统采用**直线法**进行折旧计算。

#### 公式

```
当前净值 = 购入价格 × (1 - 已使用月数 / 折旧总月数)
```

#### 详细说明

| 参数 | 说明 |
|------|------|
| 购入价格 (purchasePrice) | 资产购入时的价格 |
| 购入日期 (purchaseDate) | 资产购入日期 |
| 折旧年限 (depreciationYears) | 资产的折旧年限 |
| 当前日期 (currentDate) | 计算折旧时的日期 |

#### 计算步骤

1. **计算已使用月数**：
   ```
   已使用月数 = MONTHS_BETWEEN(购入日期, 当前日期)
   ```

2. **计算折旧总月数**：
   ```
   折旧总月数 = 折旧年限 × 12
   ```

3. **判断是否已折旧完毕**：
   - 如果 已使用月数 >= 折旧总月数，则当前净值 = 0

4. **计算剩余比例**：
   ```
   剩余比例 = (折旧总月数 - 已使用月数) / 折旧总月数
   ```

5. **计算当前净值**：
   ```
   当前净值 = 购入价格 × 剩余比例
   ```

#### 示例

假设：
- 购入价格：¥14,999
- 购入日期：2024-01-15
- 折旧年限：5年
- 当前日期：2024-07-15

计算过程：
1. 已使用月数 = 6个月
2. 折旧总月数 = 5 × 12 = 60个月
3. 剩余比例 = (60 - 6) / 60 = 0.9
4. 当前净值 = 14,999 × 0.9 = ¥13,499.10

#### 月折旧额

```
月折旧额 = 购入价格 / (折旧年限 × 12)
```

示例：月折旧额 = 14,999 / 60 ≈ ¥249.98

---

### 6.4 盘点流程说明

#### 盘点流程图

```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│  创建盘点任务 │───▶│  开始盘点   │───▶│  录入盘点结果│───▶│  完成盘点   │
│             │    │             │    │             │    │             │
│  填写名称、   │    │  状态变为   │    │  扫码确认    │    │  生成差异报告│
│  日期       │    │  IN_PROGRESS│    │  记录位置    │    │             │
└─────────────┘    └─────────────┘    └─────────────┘    └─────────────┘
```

#### 详细步骤

**步骤 1：创建盘点任务**
- 填写盘点名称（如：2024年Q2季度盘点）
- 选择计划盘点日期
- 可选填写备注说明

**步骤 2：开始盘点**
- 盘点任务状态变为 `IN_PROGRESS`
- 系统锁定盘点基准数据

**步骤 3：录入盘点结果**
- 支持扫码方式逐个确认资产
- 记录资产实际位置
- 标记盘点状态：
  - `MATCH`（匹配）：位置与系统一致
  - `MISMATCH`（不匹配）：位置与系统不一致
  - `MISSING`（缺失）：未找到资产
  - `FOUND`（找到）：之前标记为缺失的资产被找到

**步骤 4：完成盘点**
- 盘点任务状态变为 `COMPLETED`
- 系统自动生成差异报告

#### 盘点差异报告内容

差异报告包含以下信息：
1. **盘点概况**：总资产数、已盘数、匹配数、不匹配数、缺失数
2. **位置不匹配列表**：资产编码、名称、预期位置、实际位置
3. **缺失资产列表**：资产编码、名称、预期位置

---

### 6.5 二维码编码规范

#### 二维码内容格式

```
ASSET:{assetId}:{assetCode}:{assetName}
```

#### 字段说明

| 字段 | 说明 | 示例 |
|------|------|------|
| 前缀 | 固定标识 | `ASSET` |
| assetId | 资产 ID（数据库主键） | `1` |
| assetCode | 资产编码 | `LAP-2024-000001` |
| assetName | 资产名称 | `MacBook Pro 14寸` |

#### 示例

```
ASSET:1:LAP-2024-000001:MacBook Pro 14寸
```

#### 二维码生成参数

| 参数 | 值 | 说明 |
|------|------|------|
| 尺寸 | 300 × 300 像素 | 默认尺寸 |
| 格式 | PNG | 图片格式 |
| 纠错级别 | H (高) | 可恢复 30% 数据 |
| 边距 | 2 | 二维码边距 |
| 编码 | UTF-8 | 字符编码 |

#### 使用场景

1. **资产标签打印**：打印二维码贴在资产上
2. **扫码盘点**：通过扫码设备识别资产
3. **快速查询**：扫码后快速定位资产信息

---

### 6.6 资产编码规则

#### 编码格式

```
{类别代码}-{购入年份}-{6位序号}
```

#### 字段说明

| 字段 | 说明 | 示例 |
|------|------|------|
| 类别代码 | 资产类别的代码 | `LAP`（笔记本电脑） |
| 购入年份 | 资产购入年份（4位） | `2024` |
| 序号 | 年度内序号（6位，不足补零） | `000001` |

#### 示例

| 资产类别 | 类别代码 | 购入年份 | 序号 | 生成编码 |
|----------|----------|----------|------|----------|
| 笔记本电脑 | LAP | 2024 | 1 | LAP-2024-000001 |
| 台式电脑 | DESK | 2024 | 123 | DESK-2024-000123 |
| 显示器 | MONITOR | 2023 | 45 | MONITOR-2023-000045 |

#### 序号获取方式

序号通过数据库查询获取：
```sql
SELECT MAX(CAST(SUBSTRING_INDEX(asset_code, '-', -1) AS UNSIGNED))
FROM asset
WHERE category_code = ? AND YEAR(purchase_date) = ?
```

#### 类别代码建议

| 资产类别 | 建议代码 |
|----------|----------|
| 笔记本电脑 | LAP |
| 台式电脑 | DESK |
| 显示器 | MONITOR |
| 键盘 | KEYBOARD |
| 鼠标 | MOUSE |
| 打印机 | PRINTER |
| 路由器 | ROUTER |
| 交换机 | SWITCH |
| 服务器 | SERVER |
| 投影仪 | PROJECTOR |

---

### 6.7 定时任务说明

系统使用 Spring Scheduling 实现定时任务。

#### 定时任务列表

| 任务名称 | Cron 表达式 | 执行时间 | 说明 |
|----------|-------------|----------|------|
| 更新折旧 | `0 0 1 * * ?` | 每天凌晨 1:00 | 更新所有资产的当前净值 |
| 检查逾期 | `0 0 2 * * ?` | 每天凌晨 2:00 | 检查超过预计归还日期的领用 |
| 维保提醒 | `0 0 9 * * ?` | 每天上午 9:00 | 检查保修即将到期的资产 |

#### 详细说明

**1. 更新折旧任务**
- 遍历所有未报废的资产
- 重新计算每个资产的当前净值
- 更新 `current_value` 字段

**2. 检查逾期任务**
- 查询所有状态为 `ACTIVE` 的领用记录
- 比较 `expected_return_at` 与当前日期
- 超过日期的记录状态更新为 `OVERDUE`
- 可扩展：发送通知邮件

**3. 维保提醒任务**
- 查询所有状态为 `IN_USE` 的资产
- 筛选 `warranty_expiry` 在未来 30 天内的资产
- 生成提醒列表
- 可扩展：发送通知邮件

---

## 枚举定义

### 资产状态 (AssetStatus)

| 编码 | 描述 |
|------|------|
| IN_STOCK | 在库 |
| IN_USE | 在用 |
| REPAIRING | 维修中 |
| SCRAPPED | 已报废 |
| LOST | 已丢失 |

### 申请类型 (RequestCategory)

| 编码 | 描述 |
|------|------|
| NEW_PURCHASE | 新购 |
| REUSE | 领用 |
| REPLACEMENT | 更换 |
| RETURN | 归还 |

### 申请状态 (RequestStatus)

| 编码 | 描述 |
|------|------|
| DRAFT | 草稿 |
| SUBMITTED | 已提交 |
| APPROVED | 已通过 |
| REJECTED | 已驳回 |
| FULFILLED | 已完成 |
| CANCELLED | 已取消 |

### 分配状态 (AssignmentStatus)

| 编码 | 描述 |
|------|------|
| ACTIVE | 在用 |
| RETURNED | 已归还 |
| OVERDUE | 逾期 |

### 资产状况 (AssetCondition)

| 编码 | 描述 | 是否需要维修 |
|------|------|--------------|
| EXCELLENT | 优秀 | 否 |
| GOOD | 良好 | 否 |
| FAIR | 一般 | 是 |
| POOR | 较差 | 是 |

### 维保类型 (MaintenanceType)

| 编码 | 描述 |
|------|------|
| SCHEDULED | 定期保养 |
| REPAIR | 维修 |
| UPGRADE | 升级 |

### 维保状态 (MaintenanceStatus)

| 编码 | 描述 |
|------|------|
| PLANNING | 计划中 |
| IN_PROGRESS | 进行中 |
| COMPLETED | 已完成 |

### 盘点状态 (InventoryStatus)

| 编码 | 描述 |
|------|------|
| PLANNING | 计划中 |
| IN_PROGRESS | 进行中 |
| COMPLETED | 已完成 |

### 盘点记录状态 (InventoryRecordStatus)

| 编码 | 描述 |
|------|------|
| MATCH | 匹配 |
| MISMATCH | 不匹配 |
| MISSING | 缺失 |
| FOUND | 找到 |

---

## 部署说明

### 后端部署

#### 1. 环境要求

| 软件 | 版本 |
|------|------|
| JDK | 17+ |
| Maven | 3.8+ |
| MySQL | 8.0+ |

#### 2. 数据库初始化

```sql
-- 创建数据库
CREATE DATABASE asset_management DEFAULT CHARACTER SET utf8mb4;

-- 执行初始化脚本
-- 位置：asset-web/src/main/resources/schema.sql
```

#### 3. 修改配置文件

编辑 `asset-web/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://${DB_HOST}:3306/asset_management
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
```

#### 4. 构建项目

```bash
# 进入项目根目录
cd zq-asset-log

# 构建项目（跳过测试）
mvn clean package -DskipTests

# 或运行完整构建（包含测试和代码质量检查）
mvn clean verify
```

#### 5. 运行项目

```bash
# 运行 JAR 包
java -jar asset-web/target/asset-web-1.0.0-SNAPSHOT.jar

# 或使用 Maven 运行
mvn spring-boot:run -pl asset-web
```

#### 6. 访问地址

| 服务 | 地址 |
|------|------|
| 应用 | http://localhost:8080 |
| API 文档 | http://localhost:8080/swagger-ui.html |
| API JSON | http://localhost:8080/api-docs |

### 前端部署

#### 1. 环境要求

| 软件 | 版本 |
|------|------|
| Node.js | 18+ |
| npm/yarn | 最新版 |

#### 2. 安装依赖

```bash
cd frontend
npm install
```

#### 3. 开发模式运行

```bash
npm run dev
```

访问地址：http://localhost:3000

#### 4. 生产构建

```bash
npm run build
```

构建产物在 `dist` 目录。

### Docker 部署（可选）

#### 后端 Dockerfile

```dockerfile
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY asset-web/target/asset-web-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

#### 前端 Dockerfile

```dockerfile
FROM node:18-alpine as builder
WORKDIR /app
COPY frontend/package*.json ./
RUN npm install
COPY frontend/ ./
RUN npm run build

FROM nginx:alpine
COPY --from=builder /app/dist /usr/share/nginx/html
COPY frontend/nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

#### nginx.conf

```nginx
server {
    listen 80;
    server_name localhost;
    
    location / {
        root /usr/share/nginx/html;
        try_files $uri $uri/ /index.html;
    }
    
    location /api {
        proxy_pass http://backend:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

---

## 项目结构

### Maven 多模块结构

```
zq-asset-log/
├── pom.xml                          # 父 POM
├── asset-common/                    # 公共模块
│   ├── pom.xml
│   └── src/main/java/com/zq/asset/common/
│       ├── exception/               # 异常定义
│       ├── result/                  # 统一响应
│       └── util/                    # 工具类
│           ├── AssetCodeGenerator.java
│           ├── DepreciationCalculator.java
│           ├── QRCodeUtil.java
│           └── RequestNoGenerator.java
├── asset-entity/                    # 实体模块
│   ├── pom.xml
│   └── src/main/java/com/zq/asset/
│       ├── dto/                     # DTO
│       ├── entity/                  # 实体类
│       └── enums/                   # 枚举
├── asset-dao/                       # 数据访问层
│   ├── pom.xml
│   └── src/main/java/com/zq/asset/mapper/
├── asset-service/                   # 业务逻辑层
│   ├── pom.xml
│   └── src/main/java/com/zq/asset/service/
│       └── ScheduledTasks.java      # 定时任务
├── asset-web/                       # Web 层
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/zq/asset/
│       │   ├── config/              # 配置类
│       │   ├── controller/          # Controller
│       │   └── AssetApplication.java
│       └── main/resources/
│           ├── application.yml
│           └── schema.sql
├── frontend/                        # 前端项目
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   └── src/
│       ├── main.jsx
│       ├── App.jsx
│       ├── index.css
│       ├── layouts/                 # 布局
│       ├── pages/                   # 页面
│       │   ├── admin/               # 管理后台页面
│       │   ├── Login.jsx
│       │   ├── Dashboard.jsx
│       │   ├── MyAssets.jsx
│       │   └── ...
│       ├── services/                # API 服务
│       └── stores/                  # 状态管理
└── API-DOCUMENTATION.md             # 本文档
```

---

## 许可证

本项目仅供学习和参考使用。

---

**文档版本**：v1.0  
**更新日期**：2024-05-01  
**维护者**：资产管理系统开发团队
