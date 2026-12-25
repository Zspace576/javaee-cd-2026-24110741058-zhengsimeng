# AI_LOG.md —— AI 协作记录

记录人：郑思梦（24110741058）
项目：奶茶店点单与团购管理系统（`javaee-cd-2025` 个人项目）
记录口径：时间 / 工具 / 目的 / 提示要点 / 产出摘要 / 采纳与修改情况。只记录实质性协作（方案、设计、核心代码、文档骨架、调试），语法补全类不逐条记录。

---

## 2026-12-23 01 · 考核要求核对与差距清单

- **工具**：Trae（AI 编程助手）
- **目的**：对照《Java EE及高级开发课程设计》考核大纲、评分要点、设计方案，检查项目完成度并列出差距。
- **提示要点**：读取三份课程文档；对照 `src/main/java`、`struts.xml`、`web.xml`、`sql/init.sql`、JSP；输出“已满足 / 部分满足 / 缺失”清单，禁止修改代码。
- **产出摘要**：按“功能模块 + 技术考核点”组织的差距清单，指出团购仅展示不可购买、无 Service 层、MD5 无盐、无防重复提交、无连接池、文档缺失等问题。
- **采纳与修改**：清单整体采纳，作为后续整改与文档编写的依据；本人逐条核对代码位置确认无误。
- **未采纳**：AI 建议的“引入 Service 层重构”当时未做（改动面大，排在团购闭环之后），记入架构文档的已知欠债。

## 2026-12-23 02 · `sql/init.sql` 团购扩展与建库脚本修订

- **工具**：Trae
- **目的**：让订单明细能标记团购来源，并保证脚本一键建库可用。
- **提示要点**：在现有 8 张表基础上给 `t_order_item` 加 `deal_id`，需索引与外键；外键必须等 `t_group_deal` 建表后再加；不得破坏原有演示数据与管理账号。
- **产出摘要**：`t_order_item` 新增 `deal_id INT NULL`、`idx_order_item_deal`，脚本末尾追加 `ALTER TABLE ... ADD CONSTRAINT fk_order_item_deal ... ON DELETE SET NULL`。
- **采纳与修改**：采纳。本人改用临时库 `milktea_verify` 全量执行脚本验证（8 表、7 外键、16 款饮品、4 个团购、`admin` 管理员），验证后删除临时库。
- **说明**：AI 未改动原有表结构与演示数据，仅增量扩展。

## 2026-12-23 03 · 团购购买闭环实现

- **工具**：Trae
- **目的**：让菜单“限时团购”真正可购买，而不是只展示。
- **提示要点**：`dealId` 从菜单进入详情页与购物车；一张券 = `original_qty` 杯；下单事务内先按券数扣 `t_group_deal.stock`、再按杯数扣 `t_drink.stock`；任一不足整单回滚；明细写入 `deal_id`；页面显示团购标记。
- **产出摘要**（文件路径相对仓库根；类内方法按 v0.4 引入 Service 层后的现状标注）：
  - `src/main/java/com/example/action/CartAction.java`：字段 `dealId`，方法 `detail()`（带 `dealId` 时装载团购并交给 `CartService.loadDetail`）、`add()`（把 `dealId` 透传给 `CartService.addItem`）。
  - `src/main/java/com/example/service/CartService.java`：`loadDetail()`（校验团购存在、上架、属于该饮品、券库存 > 0）、`addItem()`、`dealItem()`（一张券 = `original_qty` 杯，`quantity` 存杯数、金额按券计价）。
  - `src/main/java/com/example/service/OrderService.java`：`checkout()`、`placeOrder()`（同一 Connection、同一事务：先按券数扣 `t_group_deal.stock`，再按杯数扣 `t_drink.stock`），`FAIL_DEAL` 常量与文案定义在此。
  - `src/main/java/com/example/dao/OrderDao.java`：`findDealCups(Connection, int)`、`deductDealStock(Connection, int, int)`、`insertItems(Connection, int, List)`（写 `deal_id`）、`findItems(int)`（回填 `dealId`）。
  - `src/main/java/com/example/entity/OrderItem.java`：新增 `dealId` 字段（`Integer`，为空表示普通点单）。
  - `src/main/webapp/drink_detail.jsp`、`cart.jsp`、`order_confirm.jsp`、`order_detail.jsp`、`order_success.jsp`：团购购买视图与“团购”标记。
- **采纳与修改**：整体采纳。本人复核了事务边界（团购券扣减与饮品扣减在同一 Connection、同一事务内），并确认 `quantity` 字段语义改为“杯数”与库存扣减一致。后续 v0.4 引入 Service 层时，上述规则从 `CartAction`/`OrderDao` 迁入 `CartService`/`OrderService`，本条目已按迁移后的位置标注。
- **未采纳**：AI 曾建议为 `OrderItem` 增加 `dealCount` 持久化字段，改为在 DAO 内按 `original_qty` 换算，避免多一列冗余。
- **验证**：见 `docs/测试/测试用例与测试报告.md` 的 TC-05 ~ TC-11（团购闭环与券不足回滚）。

## 2026-12-23 04 · 端到端验证脚本（临时，未入库）

- **工具**：Trae
- **目的**：用脚本代替手工点击，验证团购链路与回滚分支。
- **提示要点**：登录 → 菜单 → 团购详情 → 入车 → 下单 → 订单详情；另造“入车后券被抢空”场景验证回滚；输出 PASS/FAIL 与数据库前后值。
- **产出摘要**：两个 PowerShell 临时脚本（存于系统临时目录，未进仓库）。
- **结果**：主链路 9 项全 PASS；回滚场景订单未落库、饮品库存不变。
- **说明**：脚本仅用于本次验证，不作为交付物；验证结论已固化到测试报告中。

## 2026-12-23 05 · 交付文档编写（本批）

- **工具**：Trae
- **目的**：补齐 `README` 与 `docs/` 下需求、设计、接口、测试文档及本 `AI_LOG.md`。
- **提示要点**：内容必须以现有代码与真实执行结果为准，不得写未实现功能或虚构测试；已知欠债如实记录。
- **产出摘要**：`docs/需求/需求规格说明书.md`、`docs/设计/架构设计说明书.md`、`docs/设计/接口清单.md`、`docs/测试/测试用例与测试报告.md`、本文件，并更新 `README.md`。
- **采纳与修改**：AI 产出骨架与初稿，本人按实际代码校正了 Action 清单、权限规则与测试结论；删除 AI 初稿中“已实现评价/收藏功能”等与代码不符的表述。
- **未采纳**：AI 建议把“测试结论”写成“全部通过”，改为区分“已执行通过 / 历史截图留痕 / 未覆盖”三类。

---

## AI 使用分级（对应设计方案表 9）

| 级别 | 本次涉及内容 |
| --- | --- |
| L1 自由使用 | 语法查询、报错解释、注释与文档措辞润色 |
| L2 须声明（已逐条记录在本文件） | 差距分析、`deal_id` 表结构方案、团购闭环代码、验证脚本、文档骨架 |
| L3 禁止（未发生） | 未整包提交 AI 生成项目；未伪造运行结果或测试数据；未照读 AI 生成的答辩稿 |

## 声明

本项目所有提交内容均可由本人解释：团购券与饮品库存的双重扣减、下单事务的原子性、登录过滤器与 `/admin` 角色校验、订单归属校验，均在本人复核范围内；AI 参与范围以上述 5 条为准。
