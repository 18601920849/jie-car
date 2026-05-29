# 运输管理系统 (Transport Management System)

运输业务的明细录入、数据统计、对账单导出管理系统。

## 技术栈

### 后端
- Java 17
- Spring Boot 3.2.5
- MyBatis Plus 3.5.6
- H2 Database（嵌入式数据库）
- Apache POI（Excel导出）
- EasyExcel（Excel导入）

### 前端
- Vue 3
- Vue Router 4
- Element Plus
- Axios
- Vite 5

## 项目结构

```
├── backend/                    # 后端 Spring Boot 项目
│   ├── pom.xml
│   ├── src/main/java/com/zhtransport/
│   │   ├── config/             # 配置类（CORS、MyBatis Plus、Web等）
│   │   ├── controller/         # REST API 控制器
│   │   ├── dto/                # 数据传输对象
│   │   ├── entity/             # 实体类
│   │   ├── mapper/             # MyBatis Plus Mapper
│   │   ├── service/            # 业务逻辑层
│   │   └── util/               # 工具类
│   └── src/main/resources/
│       ├── application.yml     # 应用配置
│       └── schema.sql          # 数据库初始化脚本
│
├── frontend/                   # 前端 Vue 3 项目
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── api/                # API 请求封装
│       ├── router/             # 路由配置
│       ├── utils/              # 工具函数
│       └── views/              # 页面组件
│           ├── detail/         # 明细录入
│           ├── import/         # 数据导入
│           ├── layout/         # 布局
│           ├── master/         # 基础数据管理
│           └── statistics/     # 统计报表
│
├── start.bat                   # 一键启动脚本
└── stop.bat                    # 一键停止脚本
```

## 功能模块

### 数据管理
- **明细录入** — 手动录入运输明细记录
- **数据导入** — 通过Excel批量导入运输数据（支持下载导入模板）
- **司机管理** — 维护司机信息
- **车牌管理** — 维护车牌信息
- **站点管理** — 维护站点信息

### 统计报表
- **汇总表** — 按日期和司机汇总运费数据，支持导出Excel
- **每日收支** — 查看每日收入和支出明细
- **对账单-按司机** — 按司机维度生成对账单
- **对账单-按车牌** — 按车牌维度生成对账单
- **对账单-按站点** — 按站点维度生成对账单
- **对账单-按日期** — 按日期维度生成对账单

所有报表均支持Excel导出。

## 快速启动

### 方式一：一键启动（Windows）

双击 `start.bat`，将自动启动前后端服务。

访问地址：http://localhost:5173

### 方式二：手动启动

**启动后端：**
```bash
cd backend
./mvnw.cmd spring-boot:run
```
后端运行在 http://localhost:8080

**启动前端：**
```bash
cd frontend
npm install
npm run dev
```
前端运行在 http://localhost:5173

### 停止服务

双击 `stop.bat`，或手动关闭后端和前端的命令行窗口。

## API 接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/import/excel` | POST | Excel数据导入 |
| `/api/export/template` | GET | 下载导入模板 |
| `/api/export/summary` | GET | 导出汇总表 |
| `/api/export/detail` | GET | 导出明细数据 |
| `/api/export/daily/{date}` | GET | 导出每日收支 |
| `/api/export/reconciliation/driver` | GET | 导出对账单-按司机 |
| `/api/export/reconciliation/plate` | GET | 导出对账单-按车牌 |
| `/api/export/reconciliation/station` | GET | 导出对账单-按站点 |
| `/api/export/reconciliation/date` | GET | 导出对账单-按日期 |
| `/api/drivers` | CRUD | 司机管理 |
| `/api/plates` | CRUD | 车牌管理 |
| `/api/stations` | CRUD | 站点管理 |
| `/api/details` | CRUD | 运输明细管理 |

## 数据库

使用H2嵌入式数据库，数据文件存储在 `backend/data/zhtransport.mv.db`。

H2控制台：http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:file:./data/zhtransport`
- 用户名: `sa`
- 密码: （空）
