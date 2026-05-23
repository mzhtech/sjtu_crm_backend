# SJTU CRM Backend

基于原型图搭建的科研项目管理后端骨架，技术栈为 Java 8、Spring Boot 2.7.7、Maven、MySQL、Spring Data JPA，并提供 RESTful API。

## 功能范围

- 科研项目 CRUD 与分页检索
- 项目成员管理
- 项目阶段/里程碑/验收目标管理
- 项目产出管理
- 项目日报、周报管理
- 统一响应结构与全局异常处理
- MySQL 运行配置与 H2 测试配置

## 本地启动

1. 创建 MySQL 数据库：

```sql
CREATE DATABASE sjtu_crm DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 配置数据库环境变量，或直接使用 `src/main/resources/application.yml` 中的默认值：

```bash
export DB_URL='jdbc:mysql://localhost:3306/sjtu_crm?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true'
export DB_USERNAME='root'
export DB_PASSWORD='password'
```

3. 启动服务：

```bash
mvn spring-boot:run
```

默认端口为 `8080`，接口前缀为 `/api`。

## 常用接口

```bash
# 健康检查
curl http://localhost:8080/api/health

# 创建项目
curl -X POST http://localhost:8080/api/projects \
  -H 'Content-Type: application/json' \
  -d '{
    "name": "测试项目 pytorch 移植",
    "projectCode": "SJTU-2026-001",
    "status": "COMMUNICATING",
    "type": "开发项目",
    "demandUnit": "电院",
    "principalName": "王星泽",
    "executionDepartment": "数据业务部",
    "summary": "将 pytorch 移植到昇腾上"
  }'

# 分页查询项目
curl 'http://localhost:8080/api/projects?page=0&size=10&keyword=pytorch'

# 添加成员
curl -X POST http://localhost:8080/api/projects/1/members \
  -H 'Content-Type: application/json' \
  -d '{"name":"王星泽","role":"项目负责人","department":"数据业务部"}'

# 添加里程碑
curl -X POST http://localhost:8080/api/projects/1/stages \
  -H 'Content-Type: application/json' \
  -d '{"name":"完成昇腾适配","type":"MILESTONE","status":"IN_PROGRESS","plannedDate":"2026-04-30"}'
```

## 枚举值

项目状态 `ProjectStatus`：

- `DEMAND_SUBMITTED`
- `COMMUNICATING`
- `APPROVAL_PENDING`
- `APPROVED`
- `ACTIVE`
- `COMPLETED`
- `SUSPENDED`
- `ARCHIVED`

阶段类型 `StageType`：

- `TIMELINE`
- `MILESTONE`
- `ACCEPTANCE`

阶段状态 `StageStatus`：

- `NOT_STARTED`
- `IN_PROGRESS`
- `DONE`
- `DELAYED`

产出类型 `OutputType`：

- `PAPER`
- `PATENT`
- `SOFTWARE_COPYRIGHT`
- `TECHNICAL_REPORT`
- `SYSTEM`
- `OTHER`
