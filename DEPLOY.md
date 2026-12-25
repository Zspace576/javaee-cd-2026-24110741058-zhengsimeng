# 奶茶店点单系统 部署文档（DEPLOY.md）

本文档描述如何在**不依赖 IntelliJ IDEA** 的机器上，从零构建并运行本项目。
按顺序执行即可完成：环境准备 → 数据库初始化 → 构建 WAR → 部署到 Tomcat 9 → 验证访问（可选：公网隧道）。

## 1. 项目与技术基线

| 项 | 取值 |
| --- | --- |
| 技术栈 | Java EE 8（`javax.*`）+ Struts 2.5.33 |
| Web 容器 | Apache Tomcat 9.0.x（**不能用 Tomcat 10+**） |
| JDK | JDK 8 或 JDK 11（本文使用 JDK 11.0.32） |
| 构建工具 | Maven 3.9.x |
| 数据库 | MySQL 8.0 |
| 持久层 | 原生 JDBC + `PreparedStatement` |
| 打包方式 | WAR，上下文路径 `/Struts2Demo2` |

> 基线约束：项目使用 `javax.servlet.*` 与 Servlet 4.0 描述符。Tomcat 10+ 使用 `jakarta.*`，直接部署会因类找不到而失败。

## 2. 环境前提

- Windows 10/11 或 Linux
- 已安装 JDK 8/11，且 `JAVA_HOME` 指向 JDK 安装目录
- 已安装 Maven 3.9+，`mvn -v` 可正常输出
- 已安装 MySQL 8.0，服务已启动，已知 root 密码
- 已下载 Apache Tomcat 9.0.x（本文示例：`D:\Tomcat9\apache-tomcat-9.0.121-windows-x64\apache-tomcat-9.0.121`）

检查环境：

```bat
java -version
mvn -v
mysql --version
```

## 3. 目录说明

```
Struts2Demo2/
├─ pom.xml                     Maven 配置（packaging=war，finalName=Struts2Demo2）
├─ sql/init.sql                建库建表 + 测试数据（会 DROP 已有 milktea 库）
├─ src/main/java/com/example/  action / dao / entity / filter / util
├─ src/main/resources/         struts.xml、log4j2.xml、jdbc.properties.example（真实配置走环境变量/.env）
├─ src/main/webapp/            JSP 页面与静态资源
└─ DEPLOY.md
```

## 4. 数据库初始化

`sql/init.sql` 会删除并重建 `milktea` 数据库，**请确认没有需要保留的数据**。

```bat
mysql -uroot -p < sql/init.sql
```

或进入 MySQL 客户端后执行：

```sql
SOURCE D:/javaEE/Struts2Demo2/sql/init.sql;
```

初始化完成后自带测试账号（密码均为 `123456`，PBKDF2-SHA256 加盐哈希存储）：

| 账号 | 角色 | 说明 |
| --- | --- | --- |
| `admin` | 管理员 | 登录后进入管理端 |
| `13800138000` | 会员 | 小明，200 积分 |
| `13900139000` | 会员 | 小红，50 积分 |

已有旧库（密码仍是 MD5）执行 `sql/migrate_password_pbkdf2.sql` 即可原地迁移；
不执行也能登录，服务端会在登录成功后自动把 MD5 升级为 PBKDF2 哈希。

验证：

```bat
mysql -uroot -p -D milktea -e "select count(*) from t_drink;"
```

预期输出 `16`（16 款饮品）。

## 5. 数据库连接配置

把 `.env.example` 复制为 `.env` 并填写自己的密码。`.env` 已被 `.gitignore` 排除，
Tomcat 部署时放在 `CATALINA_BASE` 目录，本地直接运行时放在项目根目录：

```bat
copy .env.example .env
```

`.env` 内容示例：

```properties
MILKTEA_JDBC_URL=jdbc:mysql://localhost:3306/milktea?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=UTF-8&allowPublicKeyRetrieval=true
MILKTEA_JDBC_USERNAME=root
MILKTEA_JDBC_PASSWORD=你的MySQL密码
```

也可以在启动 Tomcat 前用环境变量覆盖（优先级最高）：

```bat
set MILKTEA_JDBC_URL=jdbc:mysql://localhost:3306/milktea?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=UTF-8&allowPublicKeyRetrieval=true
set MILKTEA_JDBC_USERNAME=root
set MILKTEA_JDBC_PASSWORD=你的MySQL密码
```

优先级：环境变量 > `.env` > 可选的 `jdbc.properties`（仅本机临时覆盖，不入库）。

## 6. 构建 WAR

在项目根目录执行：

```bat
set JAVA_HOME=D:\JDK8
set PATH=%JAVA_HOME%\bin;D:\maven\apache-maven-3.9.14-bin\apache-maven-3.9.14\bin;%PATH%
mvn clean package -DskipTests
```

成功标志：

```
[INFO] Building war: ...\target\Struts2Demo2.war
[INFO] BUILD SUCCESS
```

产物：`target/Struts2Demo2.war`（约 12.5 MB）。

## 7. 部署到独立 Tomcat 9（脱离 IDE）

推荐使用独立的 `CATALINA_BASE`，避免污染 Tomcat 安装目录。以下以 Windows 为例。

### 7.1 准备 CATALINA_BASE

```bat
set CATALINA_HOME=D:\Tomcat9\apache-tomcat-9.0.121-windows-x64\apache-tomcat-9.0.121
set CATALINA_BASE=C:\Users\Public\Struts2Demo2-tomcat

mkdir %CATALINA_BASE%\conf %CATALINA_BASE%\logs %CATALINA_BASE%\temp %CATALINA_BASE%\webapps %CATALINA_BASE%\work
xcopy %CATALINA_HOME%\conf %CATALINA_BASE%\conf /E /I /Y
```

修改 `%CATALINA_BASE%\conf\server.xml` 中的端口，避免与本机其他 Tomcat 冲突：

- `<Server port="8005"` → `8015`
- `<Connector port="8080" protocol="HTTP/1.1"` → `8090`

### 7.2 复制 WAR 并启动

```bat
copy target\Struts2Demo2.war %CATALINA_BASE%\webapps\
set JAVA_HOME=D:\JDK8
set CATALINA_OPTS=-Dfile.encoding=UTF-8
"%CATALINA_HOME%\bin\catalina.bat" run
```

看到以下日志表示部署成功：

```
org.apache.catalina.startup.HostConfig.deployWAR 正在部署web应用程序存档文件 [...\Struts2Demo2.war]
org.apache.catalina.startup.Catalina.start [xxxx] 毫秒后服务器启动
```

Linux 服务器同理，只需把命令换成：

```bash
export JAVA_HOME=/usr/local/jdk11
export CATALINA_HOME=/opt/tomcat9
export CATALINA_BASE=/opt/tomcat9-base
export CATALINA_OPTS="-Dfile.encoding=UTF-8"
mkdir -p $CATALINA_BASE/{conf,logs,temp,webapps,work}
cp -r $CATALINA_HOME/conf/* $CATALINA_BASE/conf/
cp target/Struts2Demo2.war $CATALINA_BASE/webapps/
$CATALINA_HOME/bin/catalina.sh run
```

> 云服务器需在安全组放行 8090/tcp（若改回 8080 则放行 8080）。

## 8. 验证访问

本机浏览器访问：

```
http://localhost:8090/Struts2Demo2/
```

验证清单：

1. 首页显示“新鲜好茶，每一杯都用心”。
2. 点击“登录”，用 `13800138000 / 123456` 登录，能进入菜单页并看到积分。
3. 选择饮品 → 加入购物车 → 去结算 → 提交订单，出现“下单成功”页。
4. 用 `admin / 123456` 登录，进入 `/admin/menu.action`，可看到“团购管理”“订单处理”等菜单。
5. 管理端“订单处理”中可把订单从 `PAID` 流转为 `MAKING`，再标记 `DONE`。

命令行验证：

```bat
curl -I http://localhost:8090/Struts2Demo2/
curl http://localhost:8090/Struts2Demo2/health
```

预期首页返回 `HTTP/1.1 200`，健康检查返回：

```json
{"status":"UP","app":"milktea-shop","db":true,"error":"","time":"..."}
```

数据库不可用时 `/health` 返回 HTTP 503 且 `status=DOWN`。也可以直接运行验证脚本：

```powershell
powershell -ExecutionPolicy Bypass -File scripts\verify-deploy.ps1
```

## 9. 公网访问（可选，Cloudflare 临时隧道）

没有云服务器时，可用 Cloudflare Quick Tunnel 把本机 8090 端口映射为公网 HTTPS 地址。

```bat
cloudflared tunnel --url http://localhost:8090 --no-autoupdate
```

日志会输出形如：

```
https://xxxx-xxxx-xxxx.trycloudflare.com
```

公网访问地址为：

```
https://xxxx-xxxx-xxxx.trycloudflare.com/Struts2Demo2/
```

注意：

- 每次启动隧道域名都会变化；
- 隧道依赖本机进程，关闭 cloudflared 或 Tomcat 后公网地址立即失效；
- 仅用于课程演示，不适合生产环境。

## 10. 常见问题

| 现象 | 原因 | 处理 |
| --- | --- | --- |
| 404 请求的资源不可用 | 漏写上下文路径 | 使用 `/Struts2Demo2/...`，不要直接访问 `/menu.action` |
| 启动报 `ClassNotFoundException: javax.servlet.*` | 用了 Tomcat 10+ / Jakarta | 换回 Tomcat 9，依赖保持 `javax.servlet-api 4.0.1` |
| 登录报“手机号或密码错误” | 数据库未初始化或旧库密码哈希未迁移 | 重新执行 `sql/init.sql`，或执行 `sql/migrate_password_pbkdf2.sql` |
| 页面 500，日志提示 `Access denied for user` | 数据库连接密码错误 | 修改 `.env` 或 `MILKTEA_JDBC_PASSWORD` |
| 启动报端口被占用 | 8080/8005 已被其他 Tomcat 使用 | 修改 `server.xml` 的 Connector/Server 端口 |
| 中文乱码 | 启动未指定 UTF-8 | 设置 `CATALINA_OPTS=-Dfile.encoding=UTF-8` |
| 公网访问 502 | Tomcat 未启动或端口不对 | 先确认 `http://localhost:8090/Struts2Demo2/` 可访问 |
| 访问购物车被跳回登录页 | 未登录 | 先登录，购物车/订单/管理端均需登录 |
| `/health` 返回 404 | 健康检查被 Struts 过滤器拦截 | 确认 `struts.xml` 中已配置 `health` Action，且 `LoginFilter` 放行了 `/health` |
| `/health` 返回 503 | 数据库连不上 | 检查 MySQL 是否启动、`MILKTEA_JDBC_*` 是否正确 |
| WAR 放入 webapps 后仍 404 | WAR 未解压或上下文路径写错 | 查看日志中的 `deployWAR`，访问时带 `/Struts2Demo2` |
| 页面显示 Struts 堆栈 | 开发模式未关闭 | 确认 `struts.devMode=false` |

## 11. 关键业务规则（部署后可按此验收）

1. **库存扣减**：下单事务中执行 `UPDATE t_drink SET stock = stock - ? WHERE id = ? AND stock >= ?`，库存不足则整单回滚。
2. **积分抵扣**：100 积分 = 1 元，抵扣不能超过订单金额，也不能超过会员积分余额。
3. **订单状态单向流转**：`PAID → MAKING → DONE`，更新时带 `WHERE status = ?` 条件，完成后不可回退。
4. **订单归属校验**：`order_detail` 只允许查看自己的订单，修改 `orderId` 越权会被拦截。
5. **团购价校验**：新增团购时，团购价必须低于原价合计，至少 2 杯，立省金额由服务端计算。
6. **团购购买闭环**：菜单“限时团购”进入 `drink_detail.action?id=<饮品>&dealId=<团购>`，购物车按券计价；下单事务内先按券数扣 `t_group_deal.stock`，再按杯数扣 `t_drink.stock`，任一不足返回 `FAIL_DEAL`/`FAIL_STOCK` 并整单回滚；订单明细写入 `deal_id` 标记团购来源。

## 12. Docker 部署（可选）

适用场景：希望一条命令同时启动 MySQL 与应用，且不希望本机安装 JDK/Maven/Tomcat。

前提：安装 Docker Desktop（含 Compose 插件）。

```bash
copy .env.example .env
docker compose up -d --build
```

说明：

- 应用镜像基于 `tomcat:9.0-jdk11-temurin`，保持 `javax.*` 兼容，**不能改成 tomcat:10**。
- MySQL 首次启动会自动执行 `sql/init.sql` 完成建库与测试数据导入。
- 应用通过 `MILKTEA_JDBC_*` 环境变量连接 `db` 服务，端口默认映射为宿主机 8090。
- 验证：`curl http://localhost:8090/Struts2Demo2/health`，或运行 `scripts/verify-deploy.ps1`。

```bash
docker compose logs -f app
docker compose down
```

> 当前开发机未安装 Docker，本节命令未在本机执行，Docker 工件作为备选部署方式提供；已验证的部署路径为第 7、8 节的独立 Tomcat 9。

## 13. 部署工件清单

| 工件 | 仓库路径 |
| --- | --- |
| Dockerfile（Maven 构建 + Tomcat 9 运行） | `Dockerfile` |
| Compose 编排（MySQL 8 + 应用） | `docker-compose.yml` |
| 环境变量模板 | `.env.example` |
| 部署文档 | `DEPLOY.md` |
| 数据库初始化脚本 | `sql/init.sql` |
| 数据库配置模板 | `src/main/resources/jdbc.properties.example` |
| 部署验证脚本 | `scripts/verify-deploy.ps1` |
| 部署加固记录 | `docs/HARDENING.md` |
