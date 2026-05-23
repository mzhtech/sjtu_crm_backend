# 后端部署说明

后端为 Spring Boot 2.7 + JPA + MySQL 服务，提供 `/api/projects` 项目管理接口、附件上传接口和 `/api/health` 健康检查。

- Dockerfile 位于本目录
- 环境示例：`.env.local.example`、`.env.dev.example`、`.env.prod.example`
- Spring 配置：`src/main/resources/application-local.yml`、`application-dev.yml`、`application-prod.yml`

在完整工作区中使用根目录一键脚本：

```bash
cd /Users/joe/claudetest
./scripts/deploy-local.sh
```

单独运行后端：

```bash
mvn test
SPRING_PROFILES_ACTIVE=local mvn spring-boot:run
```
