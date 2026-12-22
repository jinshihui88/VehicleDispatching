# VehicleDispatching 后端

面向园区物流场景的无人车调度平台，采用 Java 21 / Spring Boot 3 的模块化单体架构。

## 模块

| 模块 | 说明 |
|--------|-------------|
| `fsd-common` | 公共枚举、异常、API 响应模型 |
| `fsd-order` | 订单域 |
| `fsd-dispatch` | 调度任务、车队运行态、仿真、异常、事件 |
| `fsd-vehicle` | 车辆占用与执行上报 |
| `fsd-admin-api` | 管理端 REST API 聚合 |
| `fsd-bootstrap` | 应用启动入口 |

## 快速开始

```bash
# 基础设施（在仓库根目录执行）
docker compose up -d mysql redis rabbitmq

# 后端
mvn -pl fsd-bootstrap -am clean install -DskipTests
mvn -pl fsd-bootstrap spring-boot:run
```

Windows：`.\run-dev.ps1`

## API 文档

- Swagger UI：`http://localhost:8080/swagger-ui.html`
- OpenAPI JSON：`http://localhost:8080/api-docs`

## 数据库

初始化：`sql/migrations/V01__init_schema.sql` 至 `V20__task_pool_index.sql`（含 `V13b__road_segment_traffic_columns.sql`、`V20b__report_history.sql`），由 `sql/init/00-run-migrations.sh` 在 Docker MySQL 首次启动时执行；V21–V65 由后端启动时 Flyway 执行。

全新的 Docker MySQL 容器会自动执行全部脚本。启动方式、配置说明和质量门禁详见根目录 [README.md](../README.md)。

## 测试

```bash
mvn -pl fsd-bootstrap -am test
```

## Docker

完整栈（含后端镜像）：

```bash
docker compose up -d
```

Compose 文件：[docker-compose.yml](docker-compose.yml)
