# API文档

## 1. 基础说明

后端服务默认地址：

```text
http://localhost:8080
```

接口统一返回 JSON，基础结构如下：

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

字段说明：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| code | number | 业务状态码 |
| message | string | 响应消息 |
| data | object / array / null | 响应数据 |

## 2. 状态码说明

| HTTP状态码 | code | 说明 |
| --- | --- | --- |
| 200 | 200 | 请求成功 |
| 400 | 400 | 请求参数错误或业务规则校验失败 |
| 409 | 409 | 数据重复或违反唯一约束 |
| 500 | 500 | 服务端异常 |

常见业务错误示例：

```json
{
  "code": 400,
  "message": "账号或密码错误",
  "data": null
}
```

```json
{
  "code": 409,
  "message": "数据已存在或不满足唯一约束",
  "data": null
}
```

## 3. 接口列表

### 3.1 用户认证

| 接口 | 方法 | 路径 | 说明 |
| --- | --- | --- | --- |
| 用户注册 | POST | `/auth/register` | 患者账号注册 |
| 用户登录 | POST | `/auth/login` | 患者或管理员登录 |

### 3.2 医院目录

| 接口 | 方法 | 路径 | 说明 |
| --- | --- | --- | --- |
| 科室列表 | GET | `/hospital/departments` | 查询全部科室 |
| 科室搜索 | GET | `/hospital/departments/search` | 按科室名称模糊搜索 |
| 科室医生列表 | GET | `/hospital/departments/{departmentId}/doctors` | 查询科室下医生 |
| 医生搜索 | GET | `/hospital/doctors/search` | 按医生姓名模糊搜索 |
| 医生排班查询 | GET | `/hospital/doctors/{doctorId}/schedules` | 查询医生未来号源 |

### 3.3 就诊人管理

| 接口 | 方法 | 路径 | 说明 |
| --- | --- | --- | --- |
| 就诊人列表 | GET | `/patients` | 查询账号下就诊人 |
| 新增就诊人 | POST | `/patients` | 添加就诊人 |
| 删除就诊人 | DELETE | `/patients/{patientId}` | 删除就诊人 |

### 3.4 预约挂号

| 接口 | 方法 | 路径 | 说明 |
| --- | --- | --- | --- |
| 提交预约 | POST | `/appointments` | 创建预约挂号 |
| 预约记录查询 | GET | `/appointments` | 查询我的预约 |
| 取消预约 | PUT | `/appointments/{appointmentId}/cancel` | 取消预约 |

### 3.5 管理端

| 接口 | 方法 | 路径 | 说明 |
| --- | --- | --- | --- |
| 管理端排班列表 | GET | `/admin/schedules` | 查询医生排班 |
| 新增排班 | POST | `/admin/schedules` | 新增医生排班 |
| 修改排班 | PUT | `/admin/schedules/{scheduleId}` | 修改号源数或状态 |
| 管理端医生列表 | GET | `/admin/doctors` | 查询医生 |
| 新增医生 | POST | `/admin/doctors` | 新增医生 |
| 修改医生 | PUT | `/admin/doctors/{doctorId}` | 修改医生信息 |
| 删除医生 | DELETE | `/admin/doctors/{doctorId}` | 删除医生 |
| 管理端预约列表 | GET | `/admin/appointments` | 查询全部预约 |
| 发送通知 | POST | `/admin/appointments/{appointmentId}/send-notification` | 标记预约通知已发送 |
| 签到 | PUT | `/admin/appointments/{appointmentId}/check-in` | 预约签到 |
| 完成就诊 | PUT | `/admin/appointments/{appointmentId}/complete` | 完成就诊 |
| 操作日志查询 | GET | `/admin/operation-logs` | 查询操作日志 |
| 每日预约量 | GET | `/admin/statistics/daily-appointments` | 查询每日预约统计 |
| 热门科室 | GET | `/admin/statistics/popular-departments` | 查询热门科室统计 |

## 4. 重点接口详情

### 4.1 登录

接口地址：

```text
POST /auth/login
```

请求体：

```json
{
  "account": "13800000001",
  "password": "123456"
}
```

请求字段：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| account | string | 是 | 手机号或邮箱 |
| password | string | 是 | 密码 |

成功响应：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "userId": 1,
    "phone": "13800000001",
    "email": "demo@example.com",
    "role": "ADMIN"
  }
}
```

失败响应：

```json
{
  "code": 400,
  "message": "账号或密码错误",
  "data": null
}
```

### 4.2 科室列表

接口地址：

```text
GET /hospital/departments
```

请求参数：无。

成功响应：

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "内科",
      "description": "常见内科疾病、慢病管理与健康咨询。",
      "sortOrder": 10,
      "createdAt": "2026-05-11T08:00:00",
      "updatedAt": "2026-05-11T08:00:00"
    }
  ]
}
```

### 4.3 科室医生列表

接口地址：

```text
GET /hospital/departments/{departmentId}/doctors
```

路径参数：

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| departmentId | number | 是 | 科室ID |

请求示例：

```text
GET /hospital/departments/1/doctors
```

成功响应：

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "departmentId": 1,
      "name": "陈明",
      "title": "主任医师",
      "specialty": "高血压、糖尿病、慢性胃炎",
      "introduction": "从事内科临床工作二十年，擅长慢病综合管理。"
    }
  ]
}
```

### 4.4 医生排班查询

接口地址：

```text
GET /hospital/doctors/{doctorId}/schedules
```

路径参数：

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| doctorId | number | 是 | 医生ID |

请求示例：

```text
GET /hospital/doctors/1/schedules
```

成功响应：

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "doctorId": 1,
      "workDate": "2026-05-11",
      "period": "AM",
      "totalQuota": 15,
      "bookedQuota": 3,
      "availableQuota": 12,
      "status": "AVAILABLE"
    }
  ]
}
```

排班状态说明：

| 状态 | 中文说明 |
| --- | --- |
| AVAILABLE | 可预约 |
| FULL | 已约满 |
| STOPPED | 停诊 |
| EXPIRED | 停止预约 |

时段说明：

| 值 | 说明 |
| --- | --- |
| AM | 上午 |
| PM | 下午 |

### 4.5 就诊人列表

接口地址：

```text
GET /patients?userId=1
```

请求参数：

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| userId | number | 是 | 当前登录账号ID |

成功响应：

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "userId": 1,
      "name": "张三",
      "idCard": "110101********1234",
      "phone": "138****0001",
      "createdAt": "2026-05-11T08:00:00",
      "updatedAt": "2026-05-11T08:00:00"
    }
  ]
}
```

### 4.6 新增就诊人

接口地址：

```text
POST /patients
```

请求体：

```json
{
  "userId": 1,
  "name": "张三",
  "idCard": "110101199003151234",
  "phone": "13800000001"
}
```

请求字段：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| userId | number | 是 | 所属账号ID |
| name | string | 是 | 就诊人姓名 |
| idCard | string | 是 | 身份证号 |
| phone | string | 是 | 手机号 |

成功响应：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "userId": 1,
    "name": "张三",
    "idCard": "110101********1234",
    "phone": "138****0001"
  }
}
```

### 4.7 提交预约

接口地址：

```text
POST /appointments
```

请求体：

```json
{
  "userId": 1,
  "patientId": 1,
  "scheduleId": 1
}
```

请求字段：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| userId | number | 是 | 当前登录账号ID |
| patientId | number | 是 | 就诊人ID |
| scheduleId | number | 是 | 排班ID |

成功响应：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 100,
    "appointmentNo": "YY20260511103000123456",
    "status": "BOOKED",
    "visitDate": "2026-05-11",
    "period": "AM",
    "cancelDeadline": "2026-05-11T07:00:00",
    "notificationSent": false,
    "notificationSentAt": null,
    "patientName": "张三",
    "patientIdCard": "110101********1234",
    "patientPhone": "138****0001",
    "departmentName": "内科",
    "doctorName": "陈明",
    "doctorTitle": "主任医师"
  }
}
```

业务规则：

| 规则 | 说明 |
| --- | --- |
| 预约范围 | 只能预约未来7天内号源 |
| 排班状态 | 只有 AVAILABLE 可预约 |
| 时间限制 | 到达排班开始时间后显示停止预约，不能提交预约 |
| 重复预约 | 同一就诊人同一科室同一天只能预约一次 |
| 号源限制 | 号源数量有限，约满即止 |
| 爽约限制 | 同一就诊人爽约达到配置次数后限制挂号 |

失败响应示例：

```json
{
  "code": 400,
  "message": "同一就诊人同一科室同一天只能预约一次",
  "data": null
}
```

### 4.8 预约记录查询

接口地址：

```text
GET /appointments?userId=1
```

请求参数：

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| userId | number | 是 | 当前登录账号ID |

成功响应：

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 100,
      "appointmentNo": "YY20260511103000123456",
      "status": "BOOKED",
      "visitDate": "2026-05-11",
      "period": "AM",
      "cancelDeadline": "2026-05-11T07:00:00",
      "notificationSent": false,
      "notificationSentAt": null,
      "patientName": "张三",
      "patientIdCard": "110101********1234",
      "patientPhone": "138****0001",
      "departmentName": "内科",
      "doctorName": "陈明",
      "doctorTitle": "主任医师"
    }
  ]
}
```

预约状态说明：

| 状态 | 中文说明 | 说明 |
| --- | --- | --- |
| BOOKED | 待就诊 | 已预约成功，等待到院签到 |
| CANCELLED | 已取消 | 患者已取消预约 |
| CHECKED_IN | 已签到 | 管理员已确认患者到院 |
| COMPLETED | 已完成 | 就诊已完成 |
| NO_SHOW | 爽约 | 超过就诊时段结束仍未签到 |

### 4.9 取消预约

接口地址：

```text
PUT /appointments/{appointmentId}/cancel?userId=1
```

路径参数：

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| appointmentId | number | 是 | 预约记录ID |

查询参数：

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| userId | number | 是 | 当前登录账号ID |

成功响应：

```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

失败响应示例：

```json
{
  "code": 400,
  "message": "已到就诊前60分钟内，不可取消预约",
  "data": null
}

```

## 5. 管理端接口详情

管理端接口通过 `adminUserId` 查询参数校验管理员身份。示例：

```text
GET /admin/appointments?adminUserId=1
```

如果账号不是管理员，返回：

```json
{
  "code": 400,
  "message": "无管理员权限",
  "data": null
}
```

### 5.1 管理端排班列表

```text
GET /admin/schedules?adminUserId=1&doctorId=1
```

成功响应：

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "doctorId": 1,
      "workDate": "2026-05-11",
      "period": "AM",
      "totalQuota": 15,
      "bookedQuota": 3,
      "status": "AVAILABLE"
    }
  ]
}
```

### 5.2 新增排班

```text
POST /admin/schedules?adminUserId=1
```

请求体：

```json
{
  "doctorId": 1,
  "workDate": "2026-05-12",
  "period": "AM",
  "totalQuota": 15,
  "status": "AVAILABLE"
}
```

### 5.3 修改排班

```text
PUT /admin/schedules/1?adminUserId=1
```

请求体：

```json
{
  "totalQuota": 20,
  "status": "AVAILABLE"
}
```

### 5.4 管理端预约列表

```text
GET /admin/appointments?adminUserId=1
```

成功响应：

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 100,
      "appointmentNo": "YY20260511103000123456",
      "status": "BOOKED",
      "visitDate": "2026-05-11",
      "period": "AM",
      "notificationSent": false,
      "notificationSentAt": null,
      "patientName": "张三",
      "patientPhone": "138****0001",
      "departmentName": "内科",
      "doctorName": "陈明"
    }
  ]
}
```

### 5.5 签到

```text
PUT /admin/appointments/100/check-in?adminUserId=1
```

成功响应：

```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

### 5.6 完成就诊

```text
PUT /admin/appointments/100/complete?adminUserId=1
```

成功响应：

```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

### 5.7 数据统计

### 5.7 操作日志查询

```text
GET /admin/operation-logs?adminUserId=1&module=APPOINTMENT&operatorRole=ADMIN&limit=100
```

请求参数：

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| adminUserId | number | 是 | 管理员账号ID |
| operatorId | number | 否 | 操作人ID |
| operatorRole | string | 否 | 操作人角色：`PATIENT`、`ADMIN`、`SYSTEM` |
| module | string | 否 | 业务模块，如 `APPOINTMENT`、`SCHEDULE`、`DOCTOR`、`PATIENT` |
| limit | number | 否 | 返回条数，默认 100，最大 500 |

成功响应：

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "operatorId": 3,
      "operatorRole": "ADMIN",
      "module": "APPOINTMENT",
      "action": "CHECK_IN_APPOINTMENT",
      "targetId": 100,
      "detail": "预约签到：YY20260511103000123456",
      "createdAt": "2026-05-11T16:49:31"
    }
  ]
}
```

### 5.8 数据统计

每日预约量：

```text
GET /admin/statistics/daily-appointments?adminUserId=1
```

响应示例：

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "visitDate": "2026-05-11",
      "appointmentCount": 12
    }
  ]
}
```

热门科室：

```text
GET /admin/statistics/popular-departments?adminUserId=1
```

响应示例：

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "departmentId": 1,
      "departmentName": "内科",
      "appointmentCount": 28
    }
  ]
}
```
