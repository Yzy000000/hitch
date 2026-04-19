# Hitch - 同城顺风车平台

基于 Spring Cloud 微服务架构的 O2O 同城顺风车系统，支持司机发布行程、乘客搜索匹配、实时消息、在线支付的全流程。

## 技术栈

| 层面 | 技术 |
|------|------|
| 微服务框架 | Spring Cloud Hoxton + Spring Cloud Alibaba |
| 注册/配置中心 | Nacos |
| API 网关 | Spring Cloud Gateway（自定义 Token 鉴权过滤器） |
| 服务间通信 | OpenFeign（同步）+ RabbitMQ（异步） |
| 关系数据库 | MySQL 8.0 + Druid 连接池 + MyBatis |
| 缓存 | Redis（GEO 地理匹配 / ZSET 排序 / Hash 状态管理 / Session 会话） |
| NoSQL | MongoDB（实时位置 + 聊天记录） |
| 实时通信 | WebSocket |
| 对象存储 | MinIO |
| AI 能力 | 百度 AI 人脸识别（实名认证） |
| 支付 | 微信支付 SDK |
| 容器化 | Docker Compose |
| 前端 | jQuery Mobile H5 + 微信小程序 |

## 系统架构

`
Client (H5 / 小程序)
        |
      Nginx (静态资源 + WebSocket 代理)
        |
   Gateway :8888 (Token 鉴权 + 路由)
        |
   +---------+---------+---------+---------+---------+
   |         |         |         |         |         |
Account  Stroke    Order    Payment  Notice   Storage
 :8007    :8002    :8005     :8004   :8006    :8003
   |         |         |         |         |         |
   +----+----+----+----+----+----+----+----+----+----+
        |         |         |         |         |
      MySQL    MongoDB    Redis   RabbitMQ    MinIO
`

## 模块说明

| 模块 | 端口 | 功能 |
|------|------|------|
| hitch-gateway | 8888 | API 网关，Token 鉴权，路由转发 |
| hitch-account | 8007 | 用户注册/登录、实名认证（百度AI人脸比对）、车辆认证 |
| hitch-stroke | 8002 | 行程发布、GeoHash 地理匹配、邀请/确认、RabbitMQ 超时处理 |
| hitch-order | 8005 | 订单生成（装饰器模式动态定价）、订单查询 |
| hitch-payment | 8004 | 微信支付对接、确认收款 |
| hitch-notice | 8006 | WebSocket 实时消息、MongoDB 持久化 |
| hitch-storage | 8003 | MinIO 文件上传、Redis 缓存 |
| hitch-commons | - | 公共工具类（Redis Helper、Session 管理、AI 封装） |
| hitch-modules | - | 共享数据模型（PO / VO / BO） |

## 核心业务流程

### 行程匹配
1. 司机/乘客发布行程 → Redis GEO 索引出发地和目的地
2. 搜索附近行程 → GEORADIUS 100km 范围检索 → 起终点交集
3. 匹配得分 = (1 - 平均距离/100km) × 100 → ZSET 排序取 Top20

### 邀请与订单
1. 发起邀请 → Redis Hash 存储状态 (UNCONFIRMED)
2. RabbitMQ 延时消息 30s → 死信队列消费 → 超时自动标记
3. 接受邀请 → 创建订单 → 装饰器链计算费用（起步价 + 里程费 + 燃油费）

### 动态定价（装饰器模式）
`
BasicValuation(2.3元/km)
  → StartPriceValuation(≤3km 固定13元)
    → FuelCostValuation(+1元燃油费)
`

## 快速开始

### 环境要求
- JDK 1.8+
- Maven 3.6+
- Docker & Docker Compose

### 中间件部署
`ash
# 启动 MySQL、Redis、MongoDB、RabbitMQ、MinIO
# 可使用 Docker 一键部署，或参考各中间件官方文档
`

### 配置
各服务通过环境变量配置中间件地址，默认 localhost：

`ash
export MIDDLEWARE_HOST=localhost    # MySQL/Redis/MongoDB/RabbitMQ/MinIO 地址
export NACOS_ADDR=localhost:8848   # Nacos 地址
export DB_USERNAME=root            # MySQL 用户名
export DB_PASSWORD=root            # MySQL 密码
`

### 数据库初始化
`ash
mysql -u root -p < hitch.sql
`

### 编译与启动
`ash
cd backend
mvn clean package -DskipTests

# 使用 Docker Compose
docker-compose up -d
`

## API 文档

启动后访问各服务的 Swagger 文档：
- Account: http://localhost:8007/account/doc.html
- Stroke: http://localhost:8002/stroke/doc.html
- Order: http://localhost:8005/order/doc.html
- Payment: http://localhost:8004/payment/doc.html
- Notice: http://localhost:8006/notice/doc.html
- Storage: http://localhost:8003/storage/doc.html

## 项目结构

`
├── backend/                # 后端微服务
│   ├── hitch-gateway/      # API 网关
│   ├── hitch-account/      # 账户服务
│   ├── hitch-stroke/       # 行程服务
│   ├── hitch-order/        # 订单服务
│   ├── hitch-payment/      # 支付服务
│   ├── hitch-notice/       # 通知服务
│   ├── hitch-storage/      # 存储服务
│   ├── hitch-commons/      # 公共模块
│   └── hitch-modules/      # 数据模型
├── web/                    # H5 前端
├── wechatapp/              # 微信小程序
├── docker-compose.yml      # 容器编排
├── nginx.conf              # Nginx 配置
└── hitch.sql               # 数据库初始化脚本
`
