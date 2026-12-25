DROP DATABASE IF EXISTS milktea;
CREATE DATABASE milktea DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE milktea;

-- ----------------------------------------------------
-- 1. 会员表
-- ----------------------------------------------------
CREATE TABLE t_member (
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '会员ID',
    phone       VARCHAR(20)  NOT NULL UNIQUE   COMMENT '手机号（登录账号）',
    password    VARCHAR(255) NOT NULL          COMMENT '密码（PBKDF2-SHA256 加盐哈希）',
    nickname    VARCHAR(50)                    COMMENT '昵称',
    points      INT DEFAULT 0                  COMMENT '积分余额',
    role        VARCHAR(10) DEFAULT 'member'   COMMENT '角色：member会员 / admin管理员',
    status      TINYINT DEFAULT 1              COMMENT '状态：1正常 0禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间'
) COMMENT '会员表';

-- ----------------------------------------------------
-- 2. 饮品分类表
-- ----------------------------------------------------
CREATE TABLE t_category (
    id   INT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    name VARCHAR(50) NOT NULL           COMMENT '分类名称',
    sort INT DEFAULT 0                  COMMENT '排序（越小越靠前）'
) COMMENT '饮品分类表';

-- ----------------------------------------------------
-- 3. 饮品表
-- ----------------------------------------------------
CREATE TABLE t_drink (
    id            INT PRIMARY KEY AUTO_INCREMENT COMMENT '饮品ID',
    category_id   INT NOT NULL                   COMMENT '所属分类',
    name          VARCHAR(100) NOT NULL          COMMENT '饮品名称',
    price         DECIMAL(8,2) NOT NULL          COMMENT '单价（元）',
    image         VARCHAR(200)                   COMMENT '图片路径',
    stock         INT DEFAULT 100                COMMENT '库存（杯）',
    discount_rate DECIMAL(3,2) DEFAULT 1.00      COMMENT '折扣率（1=原价，0.8=8折）',
    status        TINYINT DEFAULT 1              COMMENT '状态：1上架 0下架',
    FOREIGN KEY (category_id) REFERENCES t_category(id)
) COMMENT '饮品表';

-- ----------------------------------------------------
-- 4. 订单主表
-- ----------------------------------------------------
CREATE TABLE t_order (
    id            INT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    member_id     INT NOT NULL                   COMMENT '下单会员',
    total         DECIMAL(8,2) NOT NULL          COMMENT '订单总额',
    deduct_points INT DEFAULT 0                  COMMENT '抵扣使用的积分',
    pay_amount    DECIMAL(8,2) NOT NULL          COMMENT '实付金额',
    earn_points   INT DEFAULT 0                  COMMENT '本单获得积分',
    status        VARCHAR(20) DEFAULT 'PAID'     COMMENT '状态：PAID已支付 / MAKING制作中 / DONE已完成',
    create_time   DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    FOREIGN KEY (member_id) REFERENCES t_member(id)
) COMMENT '订单主表';

-- ----------------------------------------------------
-- 5. 订单明细表
-- ----------------------------------------------------
CREATE TABLE t_order_item (
    id       INT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
    order_id INT NOT NULL                   COMMENT '所属订单',
    drink_id INT NOT NULL                   COMMENT '饮品',
    spec     VARCHAR(100)                   COMMENT '规格（杯型/甜度/冰量；团购项为团购信息）',
    quantity INT NOT NULL DEFAULT 1         COMMENT '数量（杯数）',
    subtotal DECIMAL(8,2) NOT NULL          COMMENT '小计金额',
    deal_id  INT                            COMMENT '团购活动ID，为空表示普通点单',
    KEY idx_order_item_deal (deal_id),
    FOREIGN KEY (order_id) REFERENCES t_order(id),
    FOREIGN KEY (drink_id) REFERENCES t_drink(id)
) COMMENT '订单明细表';

-- ----------------------------------------------------
-- 6. 积分流水表
-- ----------------------------------------------------
CREATE TABLE t_points_log (
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '流水ID',
    member_id   INT NOT NULL                   COMMENT '会员',
    order_id    INT                            COMMENT '关联订单（注册赠送等场景为空）',
    `change`    INT NOT NULL                   COMMENT '变动值（+获得 / -消费）',
    balance     INT NOT NULL                   COMMENT '变动后余额',
    remark      VARCHAR(200)                   COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '时间',
    FOREIGN KEY (member_id) REFERENCES t_member(id)
) COMMENT '积分流水表';

-- =====================================================
-- 测试数据
-- =====================================================

-- 会员（密码均为 123456，PBKDF2-SHA256 加盐哈希存储）
INSERT INTO t_member (phone, password, nickname, points, role) VALUES
('admin',       'pbkdf2_sha256$120000$NIwQzJ3ZlXWnYZgVP38PUQ==$RSh7q/OJjHUpDLyHFwZ6XHpt1PrP7FqVFWXq28ji480=', '管理员',   0, 'admin'),
('13800138000', 'pbkdf2_sha256$120000$eH4hj07LWxThpCY0Lgjq6A==$x2zePHCxIx/R37MirzpAOTzgPguGxCKZFj5cQnehlaM=', '小明',   200, 'member'),
('13900139000', 'pbkdf2_sha256$120000$zUcTfjnRj428VGbnKYErdg==$OpaFdO0bKgr7ZCjIawc8pD3e4S328bfua6H0yPEt0LA=', '小红',    50, 'member');

-- 饮品分类（4 类）
INSERT INTO t_category (name, sort) VALUES
('经典奶茶', 1),
('鲜果茶',   2),
('奶盖茶',   3),
('咖啡特调', 4);

-- 饮品（16 款，每类 4 款，部分设折扣）
INSERT INTO t_drink (category_id, name, price, image, stock, discount_rate) VALUES
(1, '珍珠奶茶',     12.00, 'img/pearl.jpg',     100, 1.00),
(1, '黑糖波波奶茶', 15.00, 'img/brown.jpg',      80,  0.85),
(1, '芋泥啵啵奶茶', 16.00, 'img/taro.jpg',       60,  1.00),
(1, '燕麦可可奶茶', 14.00, 'img/oat.jpg',        90,  1.00),

(2, '满杯百香果',   13.00, 'img/passion.jpg',    90,  0.90),
(2, '金桔柠檬茶',   12.00, 'img/lemon.jpg',      90,  1.00),
(2, '多肉葡萄',     18.00, 'img/grape.jpg',      50,  0.80),
(2, '蜜桃四季春',   14.00, 'img/peach.jpg',      70,  1.00),

(3, '芝士奶盖绿茶', 16.00, 'img/cheese.jpg',     80,  1.00),
(3, '海盐奶盖红茶', 16.00, 'img/cheese_red.jpg', 60,  0.90),
(3, '抹茶奶盖拿铁', 17.00, 'img/matcha.jpg',     70,  1.00),
(3, '芒果奶盖冰沙', 19.00, 'img/mango.jpg',      40,  0.85),

(4, '生椰拿铁',     17.00, 'img/latte.jpg',      70,  0.95),
(4, '美式咖啡',     10.00, 'img/americano.jpg', 100, 1.00),
(4, '焦糖玛奇朵',   18.00, 'img/macchiato.jpg',  60,  1.00),
(4, '卡布奇诺',     16.00, 'img/cappuccino.jpg', 50,  0.88);

-- 积分流水（小明注册赠送 200 分）
INSERT INTO t_points_log (member_id, order_id, `change`, balance, remark) VALUES
(2, NULL, 200, 200, '新会员注册赠送');

-- ----------------------------------------------------
-- 7. 管理员操作日志表
-- ----------------------------------------------------
CREATE TABLE t_admin_log (
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    member_id   INT NOT NULL                  COMMENT '操作人ID',
    operator    VARCHAR(50)                   COMMENT '操作人昵称（冗余）',
    module      VARCHAR(30) NOT NULL          COMMENT '操作模块',
    action      VARCHAR(30) NOT NULL          COMMENT '操作动作',
    target      VARCHAR(100)                 COMMENT '操作对象简要描述',
    detail      VARCHAR(200)                 COMMENT '操作详情',
    ip          VARCHAR(30)                  COMMENT '客户端IP',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间'
) COMMENT '管理员操作日志表';

-- ----------------------------------------------------
-- 8. 团购活动表
-- ----------------------------------------------------
CREATE TABLE t_group_deal (
    id            INT PRIMARY KEY AUTO_INCREMENT COMMENT '团购ID',
    name          VARCHAR(100) NOT NULL          COMMENT '团购名称',
    drink_id      INT NOT NULL                   COMMENT '关联饮品',
    cup_type      VARCHAR(10) DEFAULT 'M'       COMMENT '杯型 M/L',
    original_qty  INT NOT NULL                   COMMENT '原价按 N 杯计算',
    group_price   DECIMAL(8,2) NOT NULL          COMMENT '团购价（元）',
    save_amount   DECIMAL(8,2)                  COMMENT '已省金额（自动计算）',
    stock         INT DEFAULT 100                COMMENT '团购券数量',
    status        TINYINT DEFAULT 1              COMMENT '状态：1上架 0下架',
    image         VARCHAR(200)                   COMMENT '配图',
    create_time   DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (drink_id) REFERENCES t_drink(id)
) COMMENT '团购活动表';

-- 团购测试数据（4 个热门团购）
INSERT INTO t_group_deal (name, drink_id, cup_type, original_qty, group_price, save_amount, stock, image) VALUES
('黑糖波波奶茶 5 杯团购', 2, 'L', 5, 55.00, 20.00, 50, 'img/brown.jpg'),
('多肉葡萄 3 杯团购',     7, 'L', 3, 40.00, 14.00, 40, 'img/grape.jpg'),
('芝士奶盖绿茶 4 杯团购', 9, 'L', 4, 50.00, 14.00, 30, 'img/cheese.jpg'),
('生椰拿铁 3 杯团购',     13, 'L', 3, 42.00,  9.00, 60, 'img/latte.jpg');

-- ----------------------------------------------------
-- 订单明细的团购标记外键（t_group_deal 建表后才能加）
-- ----------------------------------------------------
ALTER TABLE t_order_item
    ADD CONSTRAINT fk_order_item_deal FOREIGN KEY (deal_id)
    REFERENCES t_group_deal(id) ON DELETE SET NULL;
