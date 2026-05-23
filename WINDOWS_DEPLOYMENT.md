# Windows 后端部署手册

适用环境：Windows 服务器没有 Docker，但已有 MySQL。后端以 Spring Boot jar 方式运行。

## 1. 环境要求

- Windows Server 或 Windows 10/11
- JRE/JDK 8 或更高版本，命令行可执行 `java -version`
- MySQL 8，后端机器可访问 MySQL 端口
- 如需在 Windows 上构建 jar，还需要 Maven 3.8+，命令行可执行 `mvn -version`

## 2. 初始化数据库

在 MySQL 中执行：

```sql
CREATE DATABASE sjtu_crm DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'sjtu'@'%' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON sjtu_crm.* TO 'sjtu'@'%';
FLUSH PRIVILEGES;
```

如果使用已有账号，只需要确认该账号有 `sjtu_crm` 的建表、读写权限。

## 3. 一键启动脚本

在 PowerShell 中进入后端项目目录：

```powershell
cd D:\deploy\sjtu_crm_backend
.\scripts\deploy-windows.ps1 `
  -DbHost "127.0.0.1" `
  -DbPort 3306 `
  -DbName "sjtu_crm" `
  -DbUsername "sjtu" `
  -DbPassword "your_password" `
  -ServerPort 8080 `
  -CorsAllowedOrigins "http://localhost:8088" `
  -UploadDir "D:\sjtu-crm\uploads" `
  -JpaDdlAuto update
```

说明：

- 首次部署可用 `-JpaDdlAuto update` 自动建表。
- 稳定生产环境建议改为 `-JpaDdlAuto validate`，数据库结构变更由人工或迁移工具控制。
- `-CorsAllowedOrigins` 必须填前端访问地址，例如 `http://192.168.1.20:8088`。
- `-UploadDir` 是附件落盘目录，需要给运行用户写入权限。
- 如果已经有构建好的 jar，可加 `-SkipBuild`。
- 如果只想生成环境变量并查看 jar 路径，不启动服务，可加 `-NoRun`。

## 4. 健康检查

启动后访问：

```text
http://localhost:8080/api/health
```

返回 `success: true` 即服务正常。

## 5. 与前端联调

如果前端部署在 `http://localhost:8088`，后端启动参数必须包含：

```powershell
-CorsAllowedOrigins "http://localhost:8088"
```

如果前端部署在局域网地址，例如 `http://192.168.1.20:8088`，则改成对应地址。

## 6. 注册为 Windows 服务

生产环境建议用 NSSM 或 Windows 服务管理工具托管 jar。命令示例：

```powershell
nssm install sjtu-crm-backend
```

在 NSSM 界面中：

- Application path：`C:\Program Files\Java\...\bin\java.exe`
- Arguments：`-jar D:\deploy\sjtu_crm_backend\target\sjtu-crm-backend-0.0.1-SNAPSHOT.jar`
- Startup directory：`D:\deploy\sjtu_crm_backend`
- Environment：填入脚本中的 `SPRING_PROFILES_ACTIVE`、`DB_URL`、`DB_USERNAME`、`DB_PASSWORD` 等变量

## 7. 常见问题

- 端口占用：修改 `-ServerPort`，并同步前端 `ApiBaseUrl`。
- 数据库连接失败：检查 MySQL 防火墙、账号权限、`DB_URL` 中的主机和端口。
- 附件上传失败：检查 `UploadDir` 是否存在、运行用户是否有写入权限。
- 跨域失败：确认 `-CorsAllowedOrigins` 精确匹配浏览器里的前端地址。
