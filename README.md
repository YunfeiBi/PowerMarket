# 智能电力市场预测管理系统

## 一、项目概述

本系统是一个基于Spring Boot + Vue.js的电力市场智能预测管理平台，集成了随机森林、LSTM、CNN三种预测模型，实现电力负荷预测、电价预测、需求预测、异常监测等功能，为电力市场决策提供数据支撑。

## 二、功能特性

1. **系统首页** - 仪表盘展示关键指标（负荷、电价、交易量、新能源占比等）
2. **数据管理** - 负荷数据管理、电价数据管理（CRUD + 分页 + 筛选）
3. **数据分析** - 负荷曲线分析、电价曲线分析、市场态势总览
4. **智能预测** - 支持RF/LSTM/CNN模型，预测负荷/电价/需求
5. **模型对比** - 多模型性能指标对比（MAE/RMSE/误差率），雷达图展示
6. **特征工程** - 特征重要性排序、相关性热力图
7. **异常监测** - 异常记录管理、严重程度/类型分布统计
8. **用户管理** - 登录认证(JWT)、角色权限(Spring Security)、用户CRUD
9. **修改密码** - 个人密码修改

## 三、技术栈

| 类别 | 技术 |
|------|------|
| 后端框架 | Spring Boot 2.7 |
| 安全框架 | Spring Security + JWT |
| ORM | MyBatis-Plus 3.5 |
| 数据库 | MySQL 8.0 |
| 连接池 | Druid |
| 前端框架 | Vue 3 + Vite |
| UI组件 | Element Plus |
| 可视化 | ECharts 5 |
| 状态管理 | Pinia |
| 深度学习 | PyTorch (训练脚本) |
| 机器学习 | Scikit-learn (随机森林) |

## 四、目录结构

```
xx1503187439/
├── backend/                    # 后端Spring Boot项目
│   ├── pom.xml                 # Maven依赖配置
│   └── src/main/
│       ├── java/com/power/
│       │   ├── PowerMarketApplication.java  # 启动类
│       │   ├── config/         # 配置类(Security/JWT/MyBatis)
│       │   ├── controller/     # 控制器(Auth/Data/Prediction/User)
│       │   ├── entity/         # 实体类
│       │   ├── mapper/         # MyBatis-Plus Mapper
│       │   ├── service/        # 业务逻辑层
│       │   ├── util/           # 工具类(JwtUtil)
│       │   └── vo/             # 视图对象
│       └── resources/
│           └── application.yml # 应用配置
├── frontend/                   # 前端Vue 3项目
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── api/                # Axios封装
│       ├── router/             # 路由配置
│       ├── store/              # Pinia状态管理
│       └── views/              # 页面组件(11个独立页面)
├── sql/
│   └── schema.sql              # 数据库DDL + 初始数据
├── dataset/
│   ├── train.py                # 模型训练脚本(RF/LSTM/CNN)
│   └── requirements.txt        # 训练环境依赖
└── README.md
```

## 五、安装部署

### 5.1 数据库初始化
```bash
mysql -u root -p
source sql/schema.sql
```

### 5.2 后端启动
```bash
cd backend
# 启动前配置环境变量：DB_PASSWORD、JWT_SECRET、QWEN_API_KEY
mvn clean package -DskipTests
java -jar target/power-market-prediction-1.0.0.jar
# 后端运行在 http://localhost:8089
```

### 5.3 前端启动
```bash
cd frontend
npm install
npm run dev
# 前端运行在 http://localhost:5173
```

### 5.4 模型训练（算力服务器）
```bash
cd dataset
pip install -r requirements.txt
python train.py
# 训练完成后模型保存在 dataset/models/ 目录
```

## 六、默认账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | 管理员 |
| user1 | admin123 | 普通用户 |

## 七、API文档

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/auth/login | POST | 登录 |
| /api/auth/register | POST | 注册 |
| /api/data/dashboard | GET | 仪表盘数据 |
| /api/data/load/list | GET | 负荷数据列表 |
| /api/data/load/curve | GET | 负荷曲线 |
| /api/data/price/list | GET | 电价数据列表 |
| /api/data/price/curve | GET | 电价曲线 |
| /api/data/anomaly/list | GET | 异常记录列表 |
| /api/data/anomaly/stats | GET | 异常统计 |
| /api/data/market/list | GET | 市场概览 |
| /api/data/model/comparison | GET | 模型对比 |
| /api/prediction/execute | POST | 执行预测 |
| /api/prediction/features | GET | 特征工程 |
| /api/admin/user/list | GET | 用户列表 |

## 八、算法说明

1. **随机森林(RF)** - 集成学习方法，200棵决策树，适合处理非线性特征
2. **LSTM** - 长短期记忆网络，2层128单元，捕捉时序长期依赖
3. **CNN** - 卷积神经网络，3层卷积提取局部模式特征
4. **特征工程** - 时间周期编码(sin/cos)、滞后特征(1h/24h/7d)、滑动均值
