# VehicleDispatching

[![CI](https://github.com/jinshihui88/VehicleDispatching/actions/workflows/ci.yml/badge.svg)](https://github.com/jinshihui88/VehicleDispatching/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

面向园区物流场景的无人车调度平台，覆盖「移动端下单 → 订单/任务生成 → 自动派车 → 车辆执行 → 运营分析」完整闭环。后端为 Java 21 / Spring Boot 3 模块化单体，前端为 Vue 3 管理台 + PWA 移动端，另提供可选的 PostGIS 地理服务。

## 1、核心能力

- **订单与调度闭环**：移动端叫车下单、管理端补单；订单创建同时生成调度任务，支持自动派车、改派、取消、异常任务处置与现场工单。
- **调度决策**：距离、电量裕度、驻车充电加成多因子评分；批量撮合、策略灰度（OFF / SHADOW / GRAY / PRIMARY）、决策快照、紧急暂停/恢复派单；A* 路网寻路、MAPF 冲突消解、高德驾车路径（可配）。
- **车队与补能**：车辆在线/调度状态、遥测与轨迹、电量消耗与回充策略（SOC ≤ 30% 自动回补）、充电桩/换电柜/停车位管理，内置仿真车队演示全链路。
- **地图与数字孪生**：园区、电子围栏、路网、站点、服务范围；高德 JS API + Leaflet 双底图，多园区总览、车辆监控大屏、轨迹回放。
- **运营与治理**：调度工作台、调度看板、运营分析、充电报表、自定义/定时报表、告警设置、操作日志、角色权限（ADMIN / OPERATOR / VIEWER / FIELD_OPS）、系统健康与配置自检。
- **集成与安全**：管理端会话令牌（HMAC 签名）、移动端 API Key、外部集成 / Webhook、Open API、VDA5050 MQTT（默认关闭）。

## 2、技术栈

| 层次 | 技术 |
|---|---|
| 后端 | Java 21、Spring Boot 3.3.12、MyBatis-Plus 3.5.7、Flyway、SpringDoc 2.6、SSE、Actuator + Prometheus |
| 前端 | Vue 3.5、TypeScript 5.7、Vite 6、Pinia、Vue Router 4、Ant Design Vue 4、Leaflet、高德 JS API 2.0、PWA、Capacitor Android |
| 数据与中间件 | MySQL 8.0.45（本地）、Redis（本地 6379）、RabbitMQ 3.13、MQTT（可选） |
| 地理与部署 | 可选 FastAPI + PostGIS（`geo-py`）、Docker Compose、Kubernetes、Nginx |

## 3、工程结构

```text
VehicleDispatching/
├── back/                 # 后端 Maven 多模块工程
│   ├── fsd-common/       # 公共枚举、异常、响应模型、坐标与安全工具
│   ├── fsd-order/        # 订单域
│   ├── fsd-dispatch/     # 调度任务、评分/撮合策略、车队与仿真、MQTT、MAPF
│   ├── fsd-vehicle/      # 车辆与执行上报
│   ├── fsd-admin-api/    # 管理端 REST / SSE / Open API 聚合
│   ├── fsd-bootstrap/    # 启动入口、鉴权拦截器、全局配置
│   └── sql/              # migrations（Flyway）与 seed（园区地理数据）
├── front/                # Vue 3 管理台 + 移动端（/mobile/*）
├── geo-py/               # 可选 PostGIS 地理服务（FastAPI，默认不接线）
├── deploy/k8s/           # Kubernetes 清单
├── scripts/              # 开发、部署、备份、压测、实验脚本
├── data/                 # OSM / OpenDRIVE / 仿真素材
├── docs/                 # 业务流程实操记录与路线图
└── reports/              # 算法与性能评估报告
```

## 4、快速开始

环境要求：JDK 21、Maven 3.9+、Node.js 20、本地 MySQL 8.0.45（3306）+ Redis（6379），或 Docker（可选）。

### 4.1 Docker 启动后端与基础设施

```bash
# 仓库根目录：启动 MySQL(3307)、Redis(6380)、RabbitMQ(5673/15673) 与后端(8080)
# 注意：Compose 映射的是 3307/6380，与本地原生 3306/6379 不同
docker compose up -d

# 前端另起终端
cd front && npm install && npm run dev
```

### 4.2 源码启动后端

```bash
# 使用本机 MySQL 8.0.45（3306）与 Redis（6379），连接参数按 application.yml 默认值或环境变量覆盖
cd back
mvn -pl fsd-bootstrap -am clean install -DskipTests
mvn -pl fsd-bootstrap spring-boot:run
```

> 若基础设施改由 Docker 启动，则运行 `docker compose -f back/docker-compose.yml up -d mysql redis rabbitmq`（宿主机端口 3307/6380/5673），并用 `bash scripts/dev/run-backend-local.sh` 启动后端，脚本会自动对齐端口与本地容器凭据。

### 4.3 访问地址与账号

| 项目 | 地址 |
|---|---|
| 前端开发服务 | http://localhost:5173（`/api` 代理至 8080） |
| 后端 API | http://localhost:8080 |
| Swagger UI / OpenAPI | http://localhost:8080/swagger-ui.html 、/api-docs |
| 健康检查 | http://localhost:8080/internal/actuator/health |

种子账号：`admin / admin123`（管理员）、`operator / operator123`（调度员）、`viewer / viewer123`（观察员）。生产环境请立即修改密码并配置独立密钥。

### 4.4 生产部署

```bash
# 按 .env.production 填写服务器 .env 后执行（宿主机 Nginx 终止 SSL，前端容器监听 8081）
docker compose -f docker-compose.prod.yml up -d --build
```

K8s 清单位于 `deploy/k8s/`，发布/备份/巡检脚本见 `scripts/`（`deploy.sh`、`backup-mysql.sh`、`prod-healthcheck.sh`、`restore-drill.sh`）。

## 5、配置说明

- 本地变量模板：根目录 `.env.example`、`front/.env.example`；生产模板：`.env.production`。真实密钥只写入本地 `.env` / 服务器 `.env`，不要提交。
- 后端核心变量：`DB_*`、`REDIS_*`、`RABBITMQ_*`、`FSD_AMAP_WEB_SERVICE_KEY`、`FSD_ADMIN_TOKEN_HMAC_KEY`、`FSD_FIELD_ENCRYPTION_KEY`、`FSD_CORS_ALLOWED_ORIGINS`、`MOBILE_ORDER_REQUIRE_KEY`、`FSD_PARK_SIMULATION_TICK_INTERVAL_MS`（仿真倍速）等，完整清单见 `back/fsd-bootstrap/src/main/resources/application.yml`。
- 前端变量：`VITE_API_PROXY`、`VITE_AMAP_KEY`、`VITE_AMAP_SECURITY_CODE`、`VITE_MOBILE_API_KEY`。
- 本地免鉴权开关（`FSD_ADMIN_AUTH_ENABLED=false`、`MOBILE_ORDER_REQUIRE_KEY=false` 等）仅用于本机调试，禁止带入生产配置。
- 可选的 PostGIS 地理服务默认关闭（`FSD_GEO_SERVICE_ENABLED=false`），开启后仅承担读侧空间查询，失败自动降级为 Java 本地计算；详见 `geo-py/README.md`。

## 6、数据库与迁移

- 初始化由 `back/sql/migrations/V01–V20`（含 `V13b`、`V20b`）在 MySQL 容器首次启动时执行，作为 Flyway 基线（`baseline-version=20`）。
- 之后 `V21` 及以上的迁移由后端启动时 Flyway 自动执行；当前最新至 `V65`。
- 园区、围栏、站点、路网等地理内容在 `back/sql/seed/` 以业务键幂等 upsert 维护；迁移文件只做 DDL，已执行迁移禁止修改，变更请新增版本。
- 迁移校验：`node scripts/check-migration-checksums.js`（读取 `flyway_schema_history`，见 `CONTRIBUTING.md`）。

## 7、测试与质量门禁

```bash
# 后端单测 + 集成测试
mvn -f back/pom.xml -pl fsd-bootstrap -am test

# 后端质量门禁（Checkstyle + SpotBugs + JaCoCo）
mvn -f back/pom.xml -pl fsd-bootstrap -am verify -Pquality

# 前端类型检查、构建、Lint、E2E
cd front && npm run typecheck && npm run build && npm run lint && npm run test:e2e
```

CI（`.github/workflows/ci.yml`）执行三项：文档链接检查、后端测试与质量门禁、前端构建与 Playwright E2E。

## 8、文档

- 业务流程实操与页面链路：`docs/VehicleDispatching_业务流程实操记录_2026-12-21.md`
- 路线图与面试材料：`docs/` 其余文档
- 算法与容量评估：`reports/`
- 版本变更记录：`CHANGELOG.md`；协作规范：`CONTRIBUTING.md`；安全策略：`SECURITY.md`
