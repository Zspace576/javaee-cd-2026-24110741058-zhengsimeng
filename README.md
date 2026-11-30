# 奶茶店点单与团购管理系统（milktea-shop）

Java EE 8 课程个人项目：会员在线浏览饮品、使用积分下单，管理员维护饮品/团购活动、处理订单并记录操作日志。项目以 WAR 形式部署在 Tomcat 9，使用 `javax.*` 命名空间，不依赖 Spring Boot。

## 技术栈

| 层次 | 选型 |
| --- | --- |
| 技术基线 | Java EE 8（`javax.*`）、Servlet 4.0、JSP/JSTL 1.2 |
| Web 框架 | Struts 2.5.33 |
| Web 容器 | Apache Tomcat 9.0.121（**不支持 Tomcat 10+**） |
| 数据库 | MySQL 8.0（utf8mb4） |
| 持久层 | 原生 JDBC + `PreparedStatement` |
| 构建 | Maven 3.9，WAR 打包 |
| 运行环境 | JDK 11（编译目标 Java 8） |

## 核心功能

**会员端**

- 手机号注册/登录，Session 保存登录态，密码 MD5 存储
- 按分类浏览菜单、查看饮品详情，选择杯型/甜度/冰量/数量
- 购物车增删改，结算时使用积分抵扣
- 提交订单：事务内扣库存、扣积分、写订单与积分流水
- 我的订单、订单详情（仅本人可看）、我的积分

**管理端**

- 饮品与库存维护
- 团购活动列表与新增（杯数、团购价校验，立省金额服务端计算）
- 订单状态流转：`PAID → MAKING → DONE`
- 会员列表、管理员操作日志

**关键业务规则**

1. 库存扣减使用 `WHERE stock >= ?` 条件更新，库存不足整单回滚。
2. 100 积分 = 1 元，抵扣不超过订单金额与会员余额。
3. 订单状态单向流转，更新时携带期望状态，防止并发跳变。
4. 订单详情校验归属，禁止通过修改 `orderId` 越权查看。
5. 团购价必须低于原价合计，至少 2 杯。

## 目录结构

```
milktea-shop/
├─ pom.xml                       Maven 配置（WAR）
├─ Dockerfile                    Tomcat 9 多阶段构建
├─ docker-compose.yml            MySQL 8 + 应用一键启动
├─ .env.example                  Compose 环境变量模板
├─ DEPLOY.md                     从零部署文档
├─ docs/HARDENING.md             部署加固记录
├─ scripts/verify-deploy.ps1     部署后验证脚本
├─ sql/init.sql                  建库建表与测试数据
├─ src/main/java/com/example/    action / dao / entity / filter / util
├─ src/main/resources/           struts.xml、jdbc.properties.example
└─ src/main/webapp/              JSP 页面、静态资源、WEB-INF/web.xml
```

## 快速开始（本地）

1. 初始化数据库（会重建 `milktea` 库）：

```bat
mysql -uroot -p < sql/init.sql
```

2. 复制配置模板并填写数据库密码：

```bat
copy src\main\resources\jdbc.properties.example src\main\resources\jdbc.properties
```

也可以不改文件，启动 Tomcat 前用环境变量覆盖：
`MILKTEA_JDBC_URL`、`MILKTEA_JDBC_USERNAME`、`MILKTEA_JDBC_PASSWORD`。

3. 构建 WAR：

```bat
mvn clean package -DskipTests
```

4. 部署到 Tomcat 9（脱离 IDE）：

```bat
copy target\Struts2Demo2.war %CATALINA_BASE%\webapps\
"%CATALINA_HOME%\bin\catalina.bat" run
```

访问 `http://localhost:8090/Struts2Demo2/`。完整步骤、端口修改、环境变量与故障排查见 **[DEPLOY.md](DEPLOY.md)**。

## Docker 启动（可选）

```bash
copy .env.example .env
docker compose up -d --build
```

访问 `http://localhost:8090/Struts2Demo2/`。当前开发机未安装 Docker，本仓库的 Docker 工件已编写但未在本机实测；传统 Tomcat 9 部署已验证。

## 健康检查

```bash
curl http://localhost:8090/Struts2Demo2/health
```

正常返回：

```json
{"status":"UP","app":"milktea-shop","db":true,"error":"","time":"..."}
```

数据库不可用时返回 HTTP 503 且 `status=DOWN`。也可运行：

```powershell
powershell -ExecutionPolicy Bypass -File scripts\verify-deploy.ps1
```

## 默认账号

| 账号 | 密码 | 角色 |
| --- | --- | --- |
| `admin` | `123456` | 管理员 |
| `13800138000` | `123456` | 会员（小明，200 积分） |
| `13900139000` | `123456` | 会员（小红，50 积分） |

## 配对部署验证

| 验证人 | 环境 | 结果 | 证据 |
| --- | --- | --- | --- |
| 李林美（24110741056） | Windows 11 / JDK 11 / Tomcat 9 / MySQL 8 | 成功 | 搭档本机按 `DEPLOY.md` 部署，截图待补 |

本项目已由搭档李林美参照 `DEPLOY.md` 在其本机独立部署成功，能够登录并进入经营总览页；部署截图与更详细的环境信息待补充。

## 部署工件清单

| 工件 | 仓库路径 |
| --- | --- |
| Dockerfile（Tomcat 9 + Maven 多阶段） | `Dockerfile` |
| Compose 编排（MySQL 8 + 应用） | `docker-compose.yml` |
| 环境变量模板 | `.env.example` |
| 部署文档 | `DEPLOY.md` |
| 数据库初始化脚本 | `sql/init.sql` |
| 数据库配置模板 | `src/main/resources/jdbc.properties.example` |
| 部署验证脚本 | `scripts/verify-deploy.ps1` |
| 部署加固记录 | `docs/HARDENING.md` |

## 文档

- 部署与故障排查：[DEPLOY.md](DEPLOY.md)
- 部署加固记录：[docs/HARDENING.md](docs/HARDENING.md)

## 技术基线说明

项目全部 Servlet、Filter、JSP 使用 `javax.servlet.*`，`pom.xml` 固定 `javax.servlet-api 4.0.1`（provided），容器固定 Tomcat 9。仓库中不使用 `jakarta.*`、Tomcat 10+ 配置或 Jakarta EE 依赖。
