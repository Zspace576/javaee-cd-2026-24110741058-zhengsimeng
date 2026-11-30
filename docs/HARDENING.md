# 部署加固记录（实验七）

记录时间：2026-11-30
基线：Java EE 8（`javax.*`）+ Tomcat 9.0.121 + MySQL 8.0 + JDK 11

## 加固一：增加健康检查端点与部署验证脚本

**加固前问题**

- 部署后只能凭首页是否返回 200 判断“应用起来了”，无法确认数据库是否连通。
- 数据库密码错误、MySQL 未启动时，首页仍可能返回 200，直到用户登录或查询时才报 500。
- 每次验收都要手工点登录、菜单、下单，步骤多且容易漏。

**加固措施**

- 新增 `com.example.action.HealthAction`，映射 `/health`，在服务端执行 `Connection.isValid(2)`，返回 JSON：
  - 正常：HTTP 200，`{"status":"UP","db":true,...}`
  - 数据库异常：HTTP 503，`{"status":"DOWN","db":false,"error":"..."}`
- `LoginFilter` 将 `/health` 加入公开路径，健康检查不需要登录。
- 新增 `scripts/verify-deploy.ps1`，依次检查首页与 `/health`，任一失败返回非 0 退出码，可直接用于部署流水线。

**加固后验证**

```text
[1/2] Check home page: http://localhost:8090/Struts2Demo2/
      HTTP 200
[2/2] Check health endpoint: http://localhost:8090/Struts2Demo2/health
      status=UP db=True time=2026-11-30T13:12:30
PASS: application and database are available.
```

**遇到的实际问题**

最初把健康检查写成 `@WebServlet("/health")`，但项目的 Struts 过滤器映射为 `/*`，`/health` 被当作 Action 处理并返回 404。改为 Struts Action 映射后恢复正常。这一问题的判断依据是：Java EE 8 下 Filter 先于 Servlet 执行，Struts 的 `/*` 映射会拦截所有请求；在不改变全局过滤器映射的前提下，用 Action 暴露端点风险最小。

## 加固二：数据库配置外置与生产模式

**加固前问题**

- 数据库账号密码写在 `jdbc.properties` 中，早期版本曾把该文件提交进 Git。
- `struts.devMode=true` 会在错误页输出完整堆栈和配置路径，部署到公网时泄露内部信息。
- 换机器部署时必须修改源码目录下的配置文件，容易误提交密码。

**加固措施**

- `DBUtil` 读取顺序改为“环境变量优先，配置文件兜底”：`MILKTEA_JDBC_URL`、`MILKTEA_JDBC_USERNAME`、`MILKTEA_JDBC_PASSWORD`、`MILKTEA_JDBC_DRIVER`。
- `jdbc.properties` 加入 `.gitignore`，仓库只保留 `jdbc.properties.example` 模板。
- `struts.xml` 将 `struts.devMode` 改为 `false`，错误页不再输出堆栈。
- 新增 `.env.example` 作为 Docker Compose 的密码与端口模板。

**加固后验证**

- `git ls-files` 确认仓库只跟踪 `jdbc.properties.example`，不包含真实密码文件。
- 本机 Tomcat 9 使用环境变量与配置文件均可启动，`/health` 返回 `db=true`。
- 关闭 devMode 后，访问不存在的 Action 不再显示 Struts 堆栈页，只返回标准错误页。

## 加固三（工件准备，未实测）：Docker 一键启动

**加固前问题**

- 新环境需要手工安装 JDK、Maven、Tomcat、MySQL，步骤多，版本容易不一致。

**加固措施**

- `Dockerfile`：Maven 3.9 + JDK 11 构建 WAR，复制到 `tomcat:9.0-jdk11-temurin`，显式使用 Tomcat 9 以保持 `javax.*` 兼容。
- `docker-compose.yml`：MySQL 8.0 + 应用两个服务，MySQL 通过 `sql/init.sql` 初始化，应用等待数据库健康后启动，连接信息通过环境变量注入。
- `.env.example`：密码与宿主机端口模板。

**验证状态**

当前开发机未安装 Docker，`docker compose up` 未在本机执行，因此该项只完成工件编写，未做运行验证；传统 Tomcat 9 部署路径已完整验证。Docker 方案作为后续迁移备选，不作为本次实验的主要验收依据。

## 与 JavaEE8 基线的兼容性判断

- Docker 基础镜像必须使用 `tomcat:9.0-jdk11-temurin`；若使用 `tomcat:10`，容器只提供 `jakarta.servlet.*`，本项目所有 `javax.servlet.*` 代码会在启动时报 `ClassNotFoundException`。
- 健康检查使用 Struts 2 Action 而不是 Spring Boot Actuator，避免引入与 Java EE 8 基线无关的框架。
- 环境变量读取使用 JDK 自带的 `System.getenv`，不依赖任何第三方配置库。
