# VehicleDispatching 后端快速入门指南

> 基于 `back/` 当前源码、数据库实际结构与仓库根 `README.md`、`CONTRIBUTING.md`、`docs/` 活文档整理。
> 仓库：<https://github.com/jinshihui88/VehicleDispatching>　在线演示：<https://www.aplicity.online>

## 1、先搞清楚这是什么项目

### 1.1 一句话定位

VehicleDispatching 是面向**园区短驳配送**场景的无人车调度平台（FMS 调度中台）。业务闭环是：

```text
移动端/管理端下单 → 订单吸附到路网 → 任务池 → 自动/手动派车 → 车端执行（SIM 仿真 / REAL / VDA5050）
→ 遥测上报与轨迹 → 充电/换电补能 → 任务完成 → 异常处置与运营报表
```

### 1.2 后端技术栈

| 项 | 版本/选型 |
| --- | --- |
| 语言/框架 | Java 21、Spring Boot 3.3.12、Maven 多模块 |
| 持久层 | MyBatis-Plus、Flyway（`baseline-version=20`） |
| 接口文档 | SpringDoc OpenAPI（`/swagger-ui.html`、`/api-docs`） |
| 状态与消息 | MySQL 8（真相源）、Redis（运行态缓存）、RabbitMQ（领域事件）、Mosquitto MQTT（VDA5050 车端） |
| 前端（配套） | Vue 3.5 + TypeScript + Vite 6 + Ant Design Vue（`front/`） |

### 1.3 三条必须先记住的架构前提

1. **MySQL 是真相，Redis 只放可重建的运行态**（锁、暂停开关缓存、实时轨迹/规划线；轨迹线 Redis flush 后会消失，历史回放走 `t_fleet_telemetry_point`）。
2. **当前是单副本设计，不要横向扩容**：`@Scheduled` 调度器无分布式锁、仿真运动状态在 JVM 内存（`SimulationMotionStore`）、SSE 连接实例本地、移动端限流在 JVM 内。
3. **有未接线的实验件**：`geo/GeoQueryService` 与 `geo-py/`（PostGIS 读侧）默认关闭且不在派单热路径上；`fsd.geo-service.enabled=false`，失败自动降级回 Java 手算。

## 2、后端模块与代码地图

### 2.1 模块依赖方向

```text
fsd-common  （枚举、异常、ApiResponse、坐标转换、字段加密）
   ▲
   ├── fsd-order      订单域（16 个主类）
   ├── fsd-vehicle    车辆域（19 个主类）
   │        ▲
   │        └── fsd-dispatch   调度/车队/园区设施/地理/事件/MAPF（310 个主类，核心）
   │                  ▲
   │                  └── fsd-admin-api   管理端聚合 API（238 个主类，30 个 Controller）
   │                             ▲
   └─────────────────────────────┴── fsd-bootstrap  启动模块（11 个主类）
```

规则：`fsd-order`、`fsd-vehicle` 不依赖 `fsd-dispatch`；`fsd-dispatch` 依赖订单与车辆；`fsd-admin-api` 只做接口聚合与 VO 组装；`fsd-bootstrap` 负责启动、鉴权拦截器、全局异常与配置。

### 2.2 各模块职责与关键类

| 模块 | 关键包 / 类 | 说明 |
| --- | --- | --- |
| `fsd-common` | `enums/*`（`OrderStatus`、`DispatchTaskStatus`、`VehicleDispatchStatus`、`DispatchAssignFailReason` 等）、`exception/BusinessException`、`model/ApiResponse`、`geo/Wgs84Gcj02Converter`、`security/FieldEncryptionService` | 全局共用契约，改枚举先看这里 |
| `fsd-order` | `OrderController`、`OrderServiceImpl`、`OrderStateServiceImpl`、`OrderMapper` | 下单、订单查询、状态流转 |
| `fsd-vehicle` | `VehicleController`、`VehicleServiceImpl`、`VehicleReportService`、`VehicleCredentialService` | 车辆档案、车端凭证、状态上报 |
| `fsd-dispatch` | `dispatch/DispatchVehicleAssignServiceImpl`、`dispatch/DispatchBatchAssignServiceImpl` | 单票派车与批量撮合 |
| | `core/DecisionPolicy`、`RulePolicy`、`ForecastAwarePolicy`、`GravityPolicy`、`AssignmentSolver`、`GrayBuckets`、`DecisionTrace` | 决策策略内核（纯计算，无写入副作用） |
| | `fleet/FleetAdapterRegistry`、`SimulationFleetAdapter`、`RealFleetAdapter`、`vda5050/Vda5050FleetAdapter`、`FleetRuntimeService`、`FleetChargePolicyImpl` | 三类车队适配与补能策略 |
| | `geo/ParkGeoTransformService`、`DispatchGeoDistanceService`、`VehiclePositionResolver`、`GeoPolygonUtils` | 像素 ↔ GCJ-02 坐标、距离、围栏判断 |
| | `road/ParkRoadGraph`、`service/ParkRoutePlannerService`、`mapf/MapfRoutePlannerService` | 路网建图、A*/Dijkstra 寻路、多车路径预约 |
| | `event/DispatchEventOutboxService`、`RabbitDispatchEventPublisher`、`WebhookDispatchListener`、`impl/DispatchEventRetryScheduler` | Outbox 可靠事件投递与 Webhook |
| | `scheduler/*`、`service/impl/*`、`mapper/*`、`entity/*` | 定时任务、业务服务、MyBatis-Plus Mapper 与实体 |
| `fsd-admin-api` | 30 个 `*Controller`、`service/*`、`vo/*`、`dto/*`、`auth/*` | 工作台、车辆监控、园区、报表、系统管理等管理端接口 |
| `fsd-bootstrap` | `FsdCoreApplication`、`config/AdminAuthInterceptor`、`OpenApiAuthInterceptor`、`VehicleGatewayAuthInterceptor`、`WebMvcSecurityConfig`、`GlobalExceptionHandler` | 启动入口、鉴权、全局异常、调度开关 |

### 2.3 接口入口速查

| 入口 | 前缀 | 说明 |
| --- | --- | --- |
| 登录/会话 | `/api/admin/auth`（`POST /login`、`/logout`、`GET /me`、改密、TOTP） | 管理端 DB 会话认证 |
| 订单 | `/api/orders`（`POST` 创建、`GET /{id}`） | 下单与订单详情 |
| 调度 | `/api/dispatch`（任务创建/自动派车/手动派车/任务池/异常处理/汇总） | 调度核心接口 |
| 车辆网关 | `/api/vehicle-gateway`（`telemetry`、`reports`、`commands/next`、`ack`、`fail`） | 车端上报与指令拉取 |
| 管理端聚合 | `/api/admin`（`orders`、`tasks`、`dispatch/workbench`、`park/*`、`vehicles`、`exceptions`、`dashboard/summary` 等） | 工作台与监控大屏 |
| 垂直场景 | `/api/admin/vertical`（线路、高峰模式、自动化规则） | 家纺短驳运营配置 |
| 开放集成 | `/api/open/v1` | 外部系统集成与 API Key |
| 健康检查 | `/api/health`、`/internal/actuator/health` | 探活与指标 |

鉴权模型：管理端用 `t_admin_session` 会话令牌；移动端下单可用 `X-Mobile-Api-Key`（`t_external_api_key`）；车端网关独立拦截器；OpenAPI 有单独鉴权拦截器。

## 3、数据层：表结构与迁移纪律

### 3.1 当前库表分组（`fsd_core`，48 张业务表 + `flyway_schema_history`）

| 分组 | 表 |
| --- | --- |
| 订单与任务 | `t_order`、`t_order_idempotency`、`t_dispatch_task`、`t_dispatch_task_operate_log`、`t_dispatch_route`、`t_dispatch_route_station` |
| 车辆与车队 | `t_vehicle`、`t_vehicle_command`、`t_vehicle_credential`、`t_vehicle_maintenance`、`t_fleet_telemetry_point` |
| 园区与地理 | `t_park`、`t_park_geofence`、`t_station`、`t_station_service_position`、`t_station_service_position_reservation`、`t_road_node`、`t_road_segment`、`t_road_node_component`、`t_parking_slot`、`t_charging_pile`、`t_building_block`、`t_map_data_version` |
| 能源补能 | `t_charging_session`、`t_battery_swap_cabinet`、`t_battery_swap_session`、`t_energy_forecast` |
| 调度策略与异常 | `t_dispatch_strategy_profile`、`t_dispatch_strategy_change_log`、`t_dispatch_decision_snapshot`、`t_dispatch_exception_record`、`t_dispatch_automation_rule`、`t_dispatch_automation_rule_audit`、`t_dispatch_pause_state`、`t_peak_mode_state`、`t_traffic_pause_zone`、`t_route_audit`、`t_route_health_metric` |
| 事件与集成 | `t_dispatch_event_outbox`、`t_webhook_subscription`、`t_webhook_delivery_log`、`t_external_api_key` |
| 运维与系统 | `t_admin_user`、`t_admin_session`、`t_user_alert_setting`、`t_field_ops_ticket`、`t_report_history`、`t_report_schedule`（操作日志查询复用 `t_dispatch_task_operate_log`） |

### 3.2 初始化链路（本机已按此完成）

```text
1) sql/init/00-run-migrations.sh 或手工：V01–V20（含 V13b、V20b）
2) 启动后端：Flyway baseline=20，自动执行 V21–V65
3) 停后端，按顺序手工灌 sql/seed/ 下 11 个文件（zjf_zone_east_input.sql 不执行）
```

迁移纪律（来自 `CONTRIBUTING.md`）：

- 已应用的迁移**永不修改**，否则 Flyway checksum 校验失败拒绝启动；变更只能新开 `V{n}__*.sql`。
- 迁移目录只放 DDL；园区地理数据属于 seed，用业务键幂等 upsert，不要往迁移里塞地图 DML。
- Flyway 10 会静默忽略 `V13b__`、`V20b__` 这类带字母后缀的文件，它们只能靠初始化脚本或手工执行。

## 4、核心业务链路（按这个顺序读代码）

### 4.1 链路 A：下单

```text
POST /api/orders
→ OrderController.createOrder
→ OrderServiceImpl.createOrder(request, resolution)
→ 校验端点：站点 ID 或 GCJ-02 坐标，二选一
→ 坐标必须吸附到路网节点（未吸附抛 ORDER_ENDPOINT_UNRESOLVED，避免"接了单但派不出去"的死单）
→ t_order 落库（幂等键走 t_order_idempotency）
```

读代码顺序：`OrderController` → `OrderServiceImpl` → `OrderStateServiceImpl` → `OrderMapper`。

### 4.2 链路 B：派单（核心中的核心）

```text
DispatchController / AdminDispatchController
→ DispatchVehicleAssignServiceImpl.selectBestVehicle(order)
→ buildPool()：候选车漏斗
   ① 遥测新鲜度门禁（TelemetryFreshnessPolicy）
   ② 约束过滤表：维保 → 车型 → 车队池 → 配送区 → 载重（同一张表既筛车也产出失败原因）
   ③ 全链路 SOC 校验：取货 + 送货 + 返航到最近充电站后 SOC 仍需高于安全余量
   ④ 可达性预筛：反向 BFS 剪掉送不到取货点的车，再跑 A*
   ⑤ MAPF 路径预约冲突检查
→ 决策策略：DecisionPolicyRouter → RulePolicy / ForecastAwarePolicy / GravityPolicy
   （模式 OFF/SHADOW/GRAY/PRIMARY，由 fsd.dispatch.policy.* 控制，可运行期切换）
→ 产出 DispatchAssignResult + DecisionTrace（写 t_dispatch_decision_snapshot）
→ Redis 每任务锁（fail-closed）→ 更新任务状态 → 写 t_dispatch_event_outbox
```

批量撮合看 `DispatchBatchAssignServiceImpl` 与 `core/AssignmentSolver`（匈牙利算法，默认关闭 `batch-enabled=false`）。

失败原因排查看 `common/enums/DispatchAssignFailReason` 与 `DispatchFailExplainSupport`。

### 4.3 链路 C：车队执行与补能

```text
FleetAdapterRegistry 按车辆 link_mode 选适配器
  ├── SimulationFleetAdapter（JVM 内 SimulationMotionStore 推进仿真）
  ├── RealFleetAdapter（真实车端，经 /api/vehicle-gateway 上报与拉指令）
  └── Vda5050FleetAdapter（MQTT，topic 与状态映射见 fleet/vda5050/*）
FleetRuntimeService 汇总运行态；FleetChargePolicyImpl 决定回补/充电
FleetAutomationScheduler 等定时任务推进自动流转
```

### 4.4 链路 D：事件与可靠性

- 事务内写 `t_dispatch_event_outbox`，提交后由 `DispatchEventOutboxService` 投递到 RabbitMQ；
- `DispatchEventRetryScheduler` 按 `fsd.dispatch.outbox.*` 重试，带租约（lease）避免多实例重复发送；
- 消费侧幂等表/Redis 幂等，Webhook 订阅投递记录在 `t_webhook_delivery_log`；
- 暂停派单开关：MySQL `t_dispatch_pause_state` 为真相，Redis 做 TTL 缓存。

### 4.5 链路 E：地图、路网与寻路

- 坐标：存储同时有示意图像素 `coord_x/coord_y` 与真实 GCJ-02 `coord_lng/coord_lat`，换算看 `ParkGeoTransformService`；WGS84↔GCJ-02 看 `Wgs84Gcj02Converter`。
- 路网：`ParkRoadGraph` 把 `t_road_node` / `t_road_segment` 建成内存图，`ParkRoutePlannerService` 做 A*（关闭时回退 Dijkstra），连通分量落 `t_road_node_component`。
- 围栏：`GeoPolygonUtils` 手算点面关系；`t_park_geofence` 中 ACTIVE 围栏决定受理范围。
- 多车预约：`mapf/MapfRoutePlannerService`、`MapfZonePartitioner`、`MapfReservationService`（`fsd.mapf.*` 配置）。

### 4.6 链路 F：管理端查询与大屏

- 30 个 Controller 大多只做参数校验、权限与 VO 组装，重逻辑在 `fsd-admin-api/service/impl` 与 `fsd-dispatch/service/impl`；
- 实时推送是 SSE：`AdminDispatchStreamController`、`AdminStreamController`、`FleetTelemetryStreamController`，先取 ticket 再建流（`fsd.admin.sse.*`）。

## 5、推荐学习路线（8 个里程碑）

### 5.1 里程碑 1：跑起来、看得见

1. 确认 MySQL（`fsd_core` 已初始化）、Redis、RabbitMQ 可用；`back` 下运行 `.\run-dev.ps1` 或 `mvn -pl fsd-bootstrap spring-boot:run`。
2. 打开 `http://localhost:8080/swagger-ui.html`（本地源码启动默认关闭，需先设置环境变量 `SPRINGDOC_API_DOCS_ENABLED=true`、`SPRINGDOC_SWAGGER_UI_ENABLED=true`；Docker Compose 已默认开启），用 `admin / admin123` 调 `POST /api/admin/auth/login` 拿 token，再调 `GET /api/admin/park/stations`、`GET /api/admin/park/overview` 看真实返回。
3. 启动前端 `front`（`npm run dev`，3000 端口），把「工作台 → 车辆监控 → 园区 GIS → 移动下单」四个页面点一遍，建立业务直觉。

### 5.2 里程碑 2：读入口与全局配置

1. `FsdCoreApplication`：`scanBasePackages = "com.fsd"`、Mapper 扫描四个包。
2. `application.yml`：先看 `spring.datasource/rabbitmq/flyway`，再通读 `fsd.*` 业务开关（园区、车队能量阈值、派单打分权重、策略模式、SSE、安全、VDA5050、高德、MAPF）。
3. `bootstrap/config` 重点看五个类：`AdminAuthInterceptor`、`VehicleGatewayAuthInterceptor`、`OpenApiAuthInterceptor`、`WebMvcSecurityConfig`、`GlobalExceptionHandler`，搞清楚「哪些路径免鉴权、token 从哪来、异常怎么统一返回」。

### 5.3 里程碑 3：读数据模型

1. 用 `SHOW CREATE TABLE` 看 `t_order`、`t_dispatch_task`、`t_vehicle`、`t_station`、`t_road_node`、`t_road_segment`、`t_dispatch_exception_record`、`t_dispatch_event_outbox`。
2. 对照 `sql/migrations/V01–V65` 理解字段演进（例如 V62 删除 version 列、V64 任意点下单、V65 删除 delivery_zone）。
3. 记住唯一键：订单号 `uk_order_no`、任务号 `uk_task_no`、站点 `(park_id, station_code)`、节点 `(park_id, node_code)`、边 `(park_id, from_node_code, to_node_code)`。

### 5.4 里程碑 4：跟通一条主链路（下单 → 派单 → 完成）

建议用「断点 + 查表」的方式，而不是只读代码：

1. 通过 Swagger 或前端下一单，记录订单号与任务号。
2. 依次查 `t_order`、`t_dispatch_task`、`t_dispatch_task_operate_log`、`t_dispatch_decision_snapshot`、`t_dispatch_event_outbox`，看每一步字段怎么变。
3. 在 `OrderServiceImpl.createOrder`、`DispatchVehicleAssignServiceImpl.selectBestVehicle`、`DispatchTaskStateServiceImpl` 打断点或加日志，对照代码与数据。
4. 故意构造失败场景（例如把车 SOC 调低、把围栏停用），观察 `DispatchAssignFailReason` 与异常表记录。

### 5.5 里程碑 5：车队与仿真

1. 读 `fleet/FleetAdapter`、`FleetAdapterRegistry`、`SimulationFleetAdapter`、`FleetRuntimeService`、`FleetChargePolicyImpl`。
2. 找到 `SimulationMotionStore`，理解为什么仿真状态不能跨实例。
3. 看 `scheduler/` 下定时任务：`FleetAutomationScheduler`、`TaskTimeoutScheduler`、`DataRetentionScheduler`、`PeakModeCronScheduler` 等各自负责什么。
4. 需要车端联调时再看 `fleet/vda5050/*` 与 `docker-compose.mqtt.yml`、`scripts/vda5050-sim-agv.py`。

### 5.6 里程碑 6：决策策略与算法

1. 先读 `docs/VehicleDispatching_面试讲解图_2026-09-27.md` 第 1 节的决策解释图，建立全局观。
2. 读 `core/`：`DecisionPolicy`、`RulePolicy`、`ForecastAwarePolicy`、`GravityPolicy`、`DecisionWeights`、`GrayBuckets`、`DecisionTrace`。
3. 读 `DispatchVehicleAssignServiceImpl.buildPool()` 的注释——候选漏斗每一层都写了设计原因与失败原因对应关系。
4. 再看 `mapf/` 与 `road/ParkRoadGraph`，理解多车冲突预约与 A* 寻路。

### 5.7 里程碑 7：可靠性与工程治理

1. Outbox：`DispatchEventOutboxServiceImpl`、`DispatchEventRetryScheduler`、`DispatchEventOutboxDeliveryScenariosTest`。
2. 并发：`DispatchConcurrencyIntegrationTest`、Redis 每任务锁、`DispatchLockMetrics`。
3. 幂等：`ParkOrderIdempotencyServiceImpl`、`DispatchEventConsumeIdempotencyService`。
4. 读根目录 README 的「状态边界」「副本模型」「未接线的实验件」「预测能力与已知局限」四段，避免把设计取舍当成缺陷，也避免把旁路组件当成已上线能力。

### 5.8 里程碑 8：测试与质量门禁

```bash
cd back
mvn -pl fsd-bootstrap -am test
mvn -pl fsd-bootstrap -am verify -Pquality   # Checkstyle / SpotBugs / JaCoCo
```

测试即规格：优先读 `DispatchVehicleAssignServiceImplTest`、`DispatchBatchAssignServiceImplTest`、`DispatchTaskStateContractTest`、`OrderEndpointResolverTest`、`ParkRoutePlannerAStarTest`、`MapfSimulationAcceptanceTest`、`VehicleDispatchingIntegrationTest`、`DispatchConcurrencyIntegrationTest`、`AdminPermissionMatrixTest`。

## 6、读代码的方法与技巧

1. **从接口反查**：Swagger 找路径 → `@RequestMapping` 搜 Controller → Service 接口 → `impl` → Mapper → 表。`fsd-admin-api` 的 Controller 多数只做转发，不要停在 Controller 就以为看完了。
2. **重视中文注释里的编号**：代码注释大量引用 `§7.2`、`§M5`、`ALG-04` 等设计条目，配合 `docs/` 路线图与 `CHANGELOG.md` 能还原「为什么这么写」。
3. **用测试当文档**：派单失败原因、状态机流转、权限矩阵都有对应测试类，比读实现更快抓住契约。
4. **用数据验证理解**：每读完一条链路，用 SQL 查对应表确认字段与状态变化；seed 灌完后库里有完整的园区、路网、站点、换电柜数据可对照。
5. **分清「真相」与「缓存」**：查问题先看 MySQL；Redis 里的轨迹、暂停开关、锁都可能是瞬态。
6. **注意文档时效**：根 README 的「项目结构」写的是 `V1 → V47`，实际迁移已到 V65；以 `sql/migrations/` 目录与 `flyway_schema_history` 为准。
7. **先跑再改**：任何改动前先跑一遍相关测试类；涉及迁移时遵守「已应用迁移不改、只加新版本」。

## 7、关键文件必读清单（按顺序）

| 顺序 | 文件 | 目的 |
| --- | --- | --- |
| 1 | `README.md`（仓库根） | 定位、功能、架构、启动、已知局限 |
| 2 | `CONTRIBUTING.md` | 模块边界、迁移纪律、本地启动注意事项 |
| 3 | `back/README.md` | 后端模块与命令 |
| 4 | `back/fsd-bootstrap/src/main/resources/application.yml` | 全部运行开关 |
| 5 | `back/fsd-bootstrap/src/main/java/com/fsd/bootstrap/FsdCoreApplication.java` | 启动与扫描范围 |
| 6 | `back/fsd-bootstrap/src/main/java/com/fsd/bootstrap/config/AdminAuthInterceptor.java` | 管理端鉴权 |
| 7 | `back/fsd-order/src/main/java/com/fsd/order/service/impl/OrderServiceImpl.java` | 下单校验与落库 |
| 8 | `back/fsd-dispatch/src/main/java/com/fsd/dispatch/dispatch/DispatchVehicleAssignServiceImpl.java` | 派单候选漏斗与打分 |
| 9 | `back/fsd-dispatch/src/main/java/com/fsd/dispatch/core/DecisionPolicy.java` 及三个实现 | 决策策略 |
| 10 | `back/fsd-dispatch/src/main/java/com/fsd/dispatch/fleet/FleetAdapterRegistry.java` | 车队适配入口 |
| 11 | `back/fsd-dispatch/src/main/java/com/fsd/dispatch/event/impl/DispatchEventOutboxServiceImpl.java` | 可靠事件投递 |
| 12 | `back/fsd-dispatch/src/main/java/com/fsd/dispatch/road/ParkRoadGraph.java` | 路网建图 |
| 13 | `back/sql/migrations/` 与 `back/sql/seed/` | 数据结构与现役数据 |
| 14 | `docs/VehicleDispatching_面试讲解图_2026-09-27.md` | 决策链与可靠投递一图流 |
| 15 | `back/fsd-bootstrap/src/test/java/com/fsd/bootstrap/VehicleDispatchingIntegrationTest.java` | 端到端主链路 |

## 8、常见误区与避坑

1. **不要只跑 `mvn -pl fsd-bootstrap spring-boot:run` 而不先 install**：依赖模块会用到本地仓库旧 jar，导致新接口 404。用 `-pl fsd-bootstrap -am clean install -DskipTests` 或 `run-dev.ps1`。
2. **`run-dev.ps1` 的迁移与 Flyway 修复只对 Docker 容器 `fsd-mysql` 生效**：本地原生 MySQL 会自动跳过，不会重复执行 V01–V20。
3. **seed 不是自动导入的**：必须在 Flyway 全部跑完、后端停止后按依赖顺序手工执行 11 个文件；`zjf_zone_east_input.sql` 不执行。
4. **Flyway 会忽略 `V13b`、`V20b`**：带字母后缀的文件名不是合法版本号，漏执行只能手工补。
5. **不要改已应用的迁移文件**：checksum 不一致会直接拒绝启动；需要变更就新增迁移。
6. **不要按「可水平扩展」理解代码**：单副本是当前设计前提；派单本身有 Redis 锁保护，但调度器、仿真状态、SSE、限流都不是分布式的。
7. **不要把 PostGIS / `GeoQueryService` 说成已接入**：默认关闭、无生产调用方，属于读侧预案。
8. **预测指标有口径限制**：`reports/energy_forecast_report.md` 的数字是历史口径，不能当现值引用。
9. **前端页面与后端接口一一对应**：`front/src/views` 下 workbench、dashboard、gis、vehicle、exception、mobile、analytics 等目录，可用来反查后端接口。

## 9、建议的下一步

1. 先完成里程碑 1–4，做到「能下一单、能查清这一单经过了哪些表、为什么派给这辆车」。
2. 再按工作方向选一条深入：调度算法（`core/` + `mapf/`）、车队与车端（`fleet/` + VDA5050）、可靠性（`event/` + 锁 + 幂等）、或数据与地理（`geo/` + `road/` + `sql/`）。
3. 每深入一块，补一条对应测试或用例，把理解固化成可回归的验证。
