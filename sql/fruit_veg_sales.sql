-- ============================================================
-- 水果蔬菜销售管理系统 数据库脚本
-- 数据库名: fruit_veg_sales
-- 字符集: utf8mb4
-- ============================================================

DROP DATABASE IF EXISTS fruit_veg_sales;
CREATE DATABASE fruit_veg_sales DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE fruit_veg_sales;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- -----------------------------------------------------------
-- 1. 角色表 (sys_role)
-- -----------------------------------------------------------
CREATE TABLE sys_role (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    role_name   VARCHAR(50)  NOT NULL COMMENT '角色名称',
    role_code   VARCHAR(50)  NOT NULL COMMENT '角色编码',
    description VARCHAR(255) DEFAULT NULL COMMENT '角色描述',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态(0禁用 1启用)',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- -----------------------------------------------------------
-- 2. 用户表 (sys_user)
-- -----------------------------------------------------------
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    username    VARCHAR(50)  NOT NULL COMMENT '用户名',
    password    VARCHAR(100) NOT NULL COMMENT '密码(MD5加密)',
    real_name   VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    email       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    avatar       VARCHAR(255)  DEFAULT NULL COMMENT '头像地址',
    balance      DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '账户余额(元)',
    pay_password VARCHAR(100)  DEFAULT NULL COMMENT '支付密码(MD5加密)',
    role_id      BIGINT        NOT NULL COMMENT '角色ID',
    status       TINYINT       NOT NULL DEFAULT 1 COMMENT '状态(0禁用 1启用)',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    KEY idx_role_id (role_id),
    CONSTRAINT fk_user_role FOREIGN KEY (role_id) REFERENCES sys_role (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- -----------------------------------------------------------
-- 3. 菜单表 (sys_menu)
-- -----------------------------------------------------------
CREATE TABLE sys_menu (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    menu_name   VARCHAR(50)  NOT NULL COMMENT '菜单名称',
    parent_id   BIGINT       NOT NULL DEFAULT 0 COMMENT '父菜单ID(0为顶级)',
    path        VARCHAR(200) DEFAULT NULL COMMENT '路由路径',
    component   VARCHAR(200) DEFAULT NULL COMMENT '组件路径',
    icon        VARCHAR(100) DEFAULT NULL COMMENT '菜单图标',
    sort_order  INT          NOT NULL DEFAULT 0 COMMENT '排序号',
    menu_type   TINYINT      NOT NULL DEFAULT 1 COMMENT '菜单类型(0目录 1菜单 2按钮)',
    visible     TINYINT      NOT NULL DEFAULT 1 COMMENT '是否可见(0隐藏 1显示)',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态(0禁用 1启用)',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- -----------------------------------------------------------
-- 4. 角色菜单关联表 (sys_role_menu)
-- -----------------------------------------------------------
CREATE TABLE sys_role_menu (
    id      BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_menu (role_id, menu_id),
    KEY idx_role_id (role_id),
    KEY idx_menu_id (menu_id),
    CONSTRAINT fk_rm_role FOREIGN KEY (role_id) REFERENCES sys_role (id),
    CONSTRAINT fk_rm_menu FOREIGN KEY (menu_id) REFERENCES sys_menu (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- -----------------------------------------------------------
-- 5. 产品分类表 (product_category)
-- -----------------------------------------------------------
CREATE TABLE product_category (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    category_name VARCHAR(100) NOT NULL COMMENT '分类名称',
    description   VARCHAR(255) DEFAULT NULL COMMENT '分类描述',
    sort_order    INT          NOT NULL DEFAULT 0 COMMENT '排序号',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态(0禁用 1启用)',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产品分类表';

-- -----------------------------------------------------------
-- 6. 产品表 (product)
-- -----------------------------------------------------------
CREATE TABLE product (
    id           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    product_name VARCHAR(100)  NOT NULL COMMENT '产品名称',
    category_id  BIGINT        NOT NULL COMMENT '分类ID',
    supplier_id  BIGINT        NOT NULL COMMENT '供应商ID(关联sys_user)',
    price        DECIMAL(10,2) NOT NULL COMMENT '单价(元)',
    unit         VARCHAR(20)   NOT NULL DEFAULT '斤' COMMENT '单位',
    description  VARCHAR(500)  DEFAULT NULL COMMENT '产品描述',
    image        VARCHAR(255)  DEFAULT NULL COMMENT '产品图片',
    status       TINYINT       NOT NULL DEFAULT 1 COMMENT '状态(0下架 1上架)',
    create_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_category_id (category_id),
    KEY idx_supplier_id (supplier_id),
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES product_category (id),
    CONSTRAINT fk_product_supplier FOREIGN KEY (supplier_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产品表';

-- -----------------------------------------------------------
-- 7. 库存表 (stock)
-- -----------------------------------------------------------
CREATE TABLE stock (
    id                BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    product_id        BIGINT NOT NULL COMMENT '产品ID',
    quantity          INT    NOT NULL DEFAULT 0 COMMENT '库存数量',
    warning_threshold INT    NOT NULL DEFAULT 10 COMMENT '预警阈值',
    create_time       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_product_id (product_id),
    CONSTRAINT fk_stock_product FOREIGN KEY (product_id) REFERENCES product (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

-- -----------------------------------------------------------
-- 8. 采购单表 (purchase_order)
-- -----------------------------------------------------------
CREATE TABLE purchase_order (
    id           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    order_no     VARCHAR(50)   NOT NULL COMMENT '采购单号',
    merchant_id  BIGINT        NOT NULL COMMENT '商家ID(关联sys_user)',
    supplier_id  BIGINT        NOT NULL COMMENT '供应商ID(关联sys_user)',
    product_id   BIGINT        NOT NULL COMMENT '产品ID',
    quantity     INT           NOT NULL COMMENT '采购数量',
    unit_price   DECIMAL(10,2) NOT NULL COMMENT '采购单价(元)',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '总金额(元)',
    status       TINYINT       NOT NULL DEFAULT 0 COMMENT '状态(0待确认 1已确认 2发货中 3已入库 4已取消)',
    remark       VARCHAR(255)  DEFAULT NULL COMMENT '备注',
    create_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_merchant_id (merchant_id),
    KEY idx_supplier_id (supplier_id),
    KEY idx_product_id (product_id),
    CONSTRAINT fk_po_merchant FOREIGN KEY (merchant_id) REFERENCES sys_user (id),
    CONSTRAINT fk_po_supplier FOREIGN KEY (supplier_id) REFERENCES sys_user (id),
    CONSTRAINT fk_po_product  FOREIGN KEY (product_id)  REFERENCES product (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购单表';

-- -----------------------------------------------------------
-- 9. 销售订单表 (sales_order)
-- -----------------------------------------------------------
CREATE TABLE sales_order (
    id           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    order_no     VARCHAR(50)   NOT NULL COMMENT '订单号',
    user_id      BIGINT        NOT NULL COMMENT '用户ID(关联sys_user)',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '订单总金额(元)',
    status       TINYINT       NOT NULL DEFAULT 0 COMMENT '状态(0待支付 1已支付 2发货中 3已完成 4已取消 5已退款 6退款中)',
    is_reviewed  TINYINT       NOT NULL DEFAULT 0 COMMENT '是否已评价(0否 1是)',
    address      VARCHAR(255)  DEFAULT NULL COMMENT '收货地址',
    phone        VARCHAR(20)   DEFAULT NULL COMMENT '联系电话',
    remark       VARCHAR(255)  DEFAULT NULL COMMENT '备注',
    create_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user_id (user_id),
    CONSTRAINT fk_so_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售订单表';

-- -----------------------------------------------------------
-- 10. 订单明细表 (sales_order_item)
-- -----------------------------------------------------------
CREATE TABLE sales_order_item (
    id           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    order_id     BIGINT        NOT NULL COMMENT '订单ID',
    product_id   BIGINT        NOT NULL COMMENT '产品ID',
    product_name VARCHAR(100)  NOT NULL COMMENT '产品名称(冗余存储)',
    price        DECIMAL(10,2) NOT NULL COMMENT '购买单价(元)',
    quantity     INT           NOT NULL COMMENT '购买数量',
    subtotal     DECIMAL(10,2) NOT NULL COMMENT '小计金额(元)',
    PRIMARY KEY (id),
    KEY idx_order_id (order_id),
    KEY idx_product_id (product_id),
    CONSTRAINT fk_soi_order   FOREIGN KEY (order_id)   REFERENCES sales_order (id),
    CONSTRAINT fk_soi_product FOREIGN KEY (product_id) REFERENCES product (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';


-- -----------------------------------------------------------
-- 11. 退款申请表 (refund_order)
-- -----------------------------------------------------------
CREATE TABLE refund_order (
    id             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    refund_no      VARCHAR(50)   NOT NULL COMMENT '退款单号',
    order_id       BIGINT        NOT NULL COMMENT '关联销售订单ID',
    user_id        BIGINT        NOT NULL COMMENT '申请人ID',
    type           TINYINT       NOT NULL COMMENT '类型(1仅退款 2退货退款)',
    reason         VARCHAR(500)  NOT NULL COMMENT '退款原因',
    description    VARCHAR(1000) DEFAULT NULL COMMENT '详细说明',
    amount         DECIMAL(10,2) NOT NULL COMMENT '退款金额',
    status         TINYINT       NOT NULL DEFAULT 0 COMMENT '状态(0待审批 1商家同意 2商家拒绝 3退款完成 4管理员介入 5已关闭)',
    reject_reason  VARCHAR(500)  DEFAULT NULL COMMENT '拒绝原因',
    handler_id     BIGINT        DEFAULT NULL COMMENT '处理人ID',
    create_time    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_refund_no (refund_no),
    KEY idx_order_id (order_id),
    KEY idx_user_id (user_id),
    CONSTRAINT fk_refund_order FOREIGN KEY (order_id) REFERENCES sales_order (id),
    CONSTRAINT fk_refund_user  FOREIGN KEY (user_id)  REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退款申请表';

-- -----------------------------------------------------------
-- 12. 用户地址表 (user_address)
-- -----------------------------------------------------------
CREATE TABLE user_address (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id        BIGINT       NOT NULL COMMENT '用户ID',
    contact_name   VARCHAR(50)  NOT NULL COMMENT '联系人姓名',
    phone          VARCHAR(20)  NOT NULL COMMENT '联系电话',
    province       VARCHAR(50)  DEFAULT NULL COMMENT '省',
    city           VARCHAR(50)  DEFAULT NULL COMMENT '市',
    district       VARCHAR(50)  DEFAULT NULL COMMENT '区',
    detail_address VARCHAR(255) NOT NULL COMMENT '详细地址',
    is_default     TINYINT      NOT NULL DEFAULT 0 COMMENT '是否默认(0否 1是)',
    create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    CONSTRAINT fk_addr_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户地址表';

-- -----------------------------------------------------------
-- 13. 购物车表 (cart)
-- -----------------------------------------------------------
CREATE TABLE cart (
    id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id     BIGINT   NOT NULL COMMENT '用户ID',
    product_id  BIGINT   NOT NULL COMMENT '产品ID',
    quantity    INT      NOT NULL DEFAULT 1 COMMENT '数量',
    checked     TINYINT  NOT NULL DEFAULT 1 COMMENT '是否选中(0否 1是)',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_product (user_id, product_id),
    KEY idx_user_id (user_id),
    CONSTRAINT fk_cart_user    FOREIGN KEY (user_id)    REFERENCES sys_user (id),
    CONSTRAINT fk_cart_product FOREIGN KEY (product_id) REFERENCES product (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- -----------------------------------------------------------
-- 14. 商品评价表 (product_review)
-- -----------------------------------------------------------
CREATE TABLE product_review (
    id           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    product_id   BIGINT        NOT NULL COMMENT '产品ID',
    user_id      BIGINT        NOT NULL COMMENT '用户ID',
    order_id     BIGINT        NOT NULL COMMENT '关联订单ID',
    rating       TINYINT       NOT NULL DEFAULT 5 COMMENT '评分(1-5星)',
    content      VARCHAR(1000) DEFAULT NULL COMMENT '评价内容',
    images       VARCHAR(1000) DEFAULT NULL COMMENT '评价图片(逗号分隔)',
    is_anonymous TINYINT       NOT NULL DEFAULT 0 COMMENT '是否匿名(0否 1是)',
    create_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_product_id (product_id),
    KEY idx_user_id (user_id),
    KEY idx_order_id (order_id),
    CONSTRAINT fk_review_product FOREIGN KEY (product_id) REFERENCES product (id),
    CONSTRAINT fk_review_user    FOREIGN KEY (user_id)    REFERENCES sys_user (id),
    CONSTRAINT fk_review_order   FOREIGN KEY (order_id)   REFERENCES sales_order (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品评价表';

-- -----------------------------------------------------------
-- 15. 商品咨询表 (product_question)
-- -----------------------------------------------------------
CREATE TABLE product_question (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    product_id     BIGINT       NOT NULL COMMENT '产品ID',
    user_id        BIGINT       NOT NULL COMMENT '提问用户ID',
    content        VARCHAR(500) NOT NULL COMMENT '提问内容',
    reply_content  VARCHAR(500) DEFAULT NULL COMMENT '回复内容',
    reply_user_id  BIGINT       DEFAULT NULL COMMENT '回复人ID',
    reply_time     DATETIME     DEFAULT NULL COMMENT '回复时间',
    status         TINYINT      NOT NULL DEFAULT 0 COMMENT '状态(0待回复 1已回复)',
    create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_product_id (product_id),
    KEY idx_user_id (user_id),
    CONSTRAINT fk_question_product FOREIGN KEY (product_id) REFERENCES product (id),
    CONSTRAINT fk_question_user    FOREIGN KEY (user_id)    REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品咨询表';

-- -----------------------------------------------------------
-- 16. 余额流水表 (balance_log)
-- -----------------------------------------------------------
CREATE TABLE balance_log (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id     BIGINT        NOT NULL COMMENT '用户ID',
    type        TINYINT       NOT NULL COMMENT '类型(1充值 2消费 3退款)',
    amount      DECIMAL(10,2) NOT NULL COMMENT '变动金额',
    balance     DECIMAL(10,2) NOT NULL COMMENT '变动后余额',
    order_no    VARCHAR(50)   DEFAULT NULL COMMENT '关联订单号',
    remark      VARCHAR(255)  DEFAULT NULL COMMENT '备注',
    create_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    CONSTRAINT fk_bl_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='余额流水表';


-- ============================================================
-- ======================== 测试数据 ==========================
-- ============================================================

-- -----------------------------------------------------------
-- 角色数据
-- -----------------------------------------------------------
INSERT INTO sys_role (id, role_name, role_code, description, status, create_time) VALUES
(1, '管理员', 'admin',    '系统管理员，拥有全部权限', 1, '2025-10-01 09:00:00'),
(2, '商家',   'merchant', '商家用户，可管理采购和销售', 1, '2025-10-01 09:00:00'),
(3, '供应商', 'supplier', '供应商用户，提供产品供应', 1, '2025-10-01 09:00:00'),
(4, '普通用户','user',     '普通用户，可浏览和购买产品', 1, '2025-10-01 09:00:00');

-- -----------------------------------------------------------
-- 用户数据 (密码均为 123456 的 MD5 值)
-- -----------------------------------------------------------
INSERT INTO sys_user (id, username, password, real_name, phone, email, avatar, balance, pay_password, role_id, status, create_time) VALUES
-- 管理员
(1,  'admin',    MD5('123456'), '系统管理员', '13800000001', 'admin@fruitveg.com',    NULL, 0.00,    NULL,            1, 1, '2025-10-01 10:00:00'),
-- 商家
(2,  'merchant1', MD5('123456'), '李明辉',   '13800000002', 'limh@fruitveg.com',     NULL, 0.00,    NULL,            2, 1, '2025-10-05 14:30:00'),
(3,  'merchant2', MD5('123456'), '王建国',   '13800000003', 'wangjg@fruitveg.com',   NULL, 0.00,    NULL,            2, 1, '2025-10-12 09:15:00'),
-- 供应商
(4,  'supplier1', MD5('123456'), '张大山',   '13800000004', 'zhangds@fruitveg.com',  NULL, 0.00,    NULL,            3, 1, '2025-10-08 11:20:00'),
(5,  'supplier2', MD5('123456'), '陈丽华',   '13800000005', 'chenlh@fruitveg.com',   NULL, 0.00,    NULL,            3, 1, '2025-10-15 16:45:00'),
-- 普通用户（初始余额1000元，支付密码123456）
(6,  'user1',    MD5('123456'), '赵小明',   '13800000006', 'zhaoxm@163.com',        NULL, 1000.00, MD5('123456'),   4, 1, '2025-10-20 08:30:00'),
(7,  'user2',    MD5('123456'), '孙婷婷',   '13800000007', 'suntt@163.com',         NULL, 1000.00, MD5('123456'),   4, 1, '2025-11-02 10:00:00'),
(8,  'user3',    MD5('123456'), '周杰',     '13800000008', 'zhouj@qq.com',          NULL, 1000.00, MD5('123456'),   4, 1, '2025-11-10 15:20:00'),
(9,  'user4',    MD5('123456'), '吴芳芳',   '13800000009', 'wuff@qq.com',           NULL, 1000.00, MD5('123456'),   4, 1, '2025-11-18 12:10:00'),
(10, 'user5',    MD5('123456'), '郑伟',     '13800000010', 'zhengw@126.com',        NULL, 1000.00, MD5('123456'),   4, 1, '2025-12-01 09:45:00'),
(11, 'user6',    MD5('123456'), '刘雅琴',   '13800000011', 'liuyq@126.com',         NULL, 1000.00, MD5('123456'),   4, 1, '2025-12-10 14:30:00'),
(12, 'user7',    MD5('123456'), '黄志强',   '13800000012', 'huangzq@gmail.com',     NULL, 1000.00, MD5('123456'),   4, 1, '2026-01-05 11:00:00');

-- -----------------------------------------------------------
-- 菜单数据（树形结构）
-- -----------------------------------------------------------
INSERT INTO sys_menu (id, menu_name, parent_id, path, component, icon, sort_order, menu_type, visible, status, create_time) VALUES
-- 首页
(1,  '首页',     0, '/dashboard',        'Dashboard',            'House',        1,  1, 1, 1, '2025-10-01 09:00:00'),
-- 系统管理（目录）
(2,  '系统管理', 0, NULL,                NULL,                   'Setting',      2,  0, 1, 1, '2025-10-01 09:00:00'),
(3,  '用户管理', 2, '/system/user',      'system/User',          'User',         1,  1, 1, 1, '2025-10-01 09:00:00'),
(4,  '角色管理', 2, '/system/role',      'system/Role',          'UserFilled',   2,  1, 1, 1, '2025-10-01 09:00:00'),
(5,  '菜单管理', 2, '/system/menu',      'system/Menu',          'Menu',         3,  1, 0, 1, '2025-10-01 09:00:00'),
-- 产品管理（目录）
(6,  '产品管理', 0, NULL,                NULL,                   'ShoppingBag',  3,  0, 1, 1, '2025-10-01 09:00:00'),
(7,  '产品分类', 6, '/product/category', 'product/Category',     'Files',        1,  1, 1, 1, '2025-10-01 09:00:00'),
(8,  '产品列表', 6, '/product/list',     'product/ProductList',  'Goods',        2,  1, 1, 1, '2025-10-01 09:00:00'),
-- 采购管理（目录）
(9,  '采购管理', 0, NULL,                NULL,                   'TakeawayBox',  4,  0, 1, 1, '2025-10-01 09:00:00'),
(10, '采购单管理', 9, '/purchase/list',  'purchase/PurchaseList', 'ShoppingCart', 1,  1, 1, 1, '2025-10-01 09:00:00'),
-- 订单管理（目录）
(11, '订单管理', 0, NULL,                NULL,                   'Document',     5,  0, 1, 1, '2025-10-01 09:00:00'),
(12, '订单列表', 11, '/order/list',      'order/OrderList',      'List',         1,  1, 1, 1, '2025-10-01 09:00:00'),
-- 库存管理（目录）
(13, '库存管理', 0, NULL,                NULL,                   'Collection',   6,  0, 1, 1, '2025-10-01 09:00:00'),
(14, '库存列表', 13, '/stock/list',      'stock/StockList',      'Box',          1,  1, 1, 1, '2025-10-01 09:00:00'),
-- 退款管理（目录）
(15, '退款管理', 0, NULL,                NULL,                   'RefreshLeft',  7,  0, 1, 1, '2025-10-01 09:00:00'),
(16, '退款列表', 15, '/refund/list',     'refund/RefundList',    'DocumentChecked', 1, 1, 1, 1, '2025-10-01 09:00:00'),
-- 个人信息
(17, '个人信息', 0, '/profile',          'Profile',              'Setting',      99, 1, 0, 1, '2025-10-01 09:00:00');

-- -----------------------------------------------------------
-- 角色菜单关联数据
-- -----------------------------------------------------------
-- 管理员: 所有菜单
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5),
(1, 6), (1, 7), (1, 8), (1, 9), (1, 10),
(1, 11), (1, 12), (1, 13), (1, 14), (1, 15), (1, 16), (1, 17);

-- 商家: 首页、产品列表、采购单管理、订单列表、库存列表、退款管理、个人信息
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2, 1), (2, 6), (2, 8), (2, 9), (2, 10),
(2, 11), (2, 12), (2, 13), (2, 14), (2, 15), (2, 16), (2, 17);

-- 供应商: 首页、产品列表、采购单管理、个人信息
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(3, 1), (3, 6), (3, 8), (3, 9), (3, 10), (3, 17);

-- 普通用户: 首页、产品列表、订单列表、退款管理、个人信息
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(4, 1), (4, 6), (4, 8), (4, 11), (4, 12), (4, 15), (4, 16), (4, 17);

-- -----------------------------------------------------------
-- 产品分类数据
-- -----------------------------------------------------------
INSERT INTO product_category (id, category_name, description, sort_order, status, create_time) VALUES
(1, '热带水果', '芒果、香蕉、菠萝等热带地区水果',        1, 1, '2025-10-02 10:00:00'),
(2, '温带水果', '苹果、梨、桃子等温带地区水果',          2, 1, '2025-10-02 10:00:00'),
(3, '浆果类',   '草莓、蓝莓、葡萄等浆果类水果',          3, 1, '2025-10-02 10:05:00'),
(4, '叶菜类',   '白菜、菠菜、生菜等叶菜类蔬菜',          4, 1, '2025-10-02 10:10:00'),
(5, '根茎类',   '土豆、胡萝卜、红薯等根茎类蔬菜',        5, 1, '2025-10-02 10:15:00'),
(6, '瓜果类',   '黄瓜、西红柿、南瓜等瓜果类蔬菜',        6, 1, '2025-10-02 10:20:00'),
(7, '柑橘类',   '橙子、柠檬、柚子等柑橘类水果',          7, 1, '2025-10-05 09:30:00'),
(8, '菌菇类',   '香菇、平菇、金针菇等菌菇类蔬菜',        8, 1, '2025-10-05 09:35:00');

-- -----------------------------------------------------------
-- 产品数据 (20+ 产品)
-- supplier_id: 4=张大山, 5=陈丽华
-- -----------------------------------------------------------
INSERT INTO product (id, product_name, category_id, supplier_id, price, unit, description, image, status, create_time) VALUES
-- 热带水果
(1,  '海南芒果',     1, 4, 12.80, '斤', '海南三亚新鲜大芒果，果肉饱满香甜',     NULL, 1, '2025-10-10 09:00:00'),
(2,  '进口香蕉',     1, 4, 5.50,  '斤', '菲律宾进口香蕉，口感软糯',             NULL, 1, '2025-10-10 09:10:00'),
(3,  '海南菠萝',     1, 5, 8.00,  '个', '海南金钻菠萝，甜度高无需泡盐水',       NULL, 1, '2025-10-12 10:00:00'),
(4,  '泰国榴莲',     1, 5, 35.00, '斤', '泰国金枕头榴莲，果肉厚实',             NULL, 1, '2025-10-15 14:00:00'),
-- 温带水果
(5,  '红富士苹果',   2, 4, 6.80,  '斤', '山东烟台红富士，脆甜多汁',             NULL, 1, '2025-10-10 09:20:00'),
(6,  '新疆香梨',     2, 4, 7.50,  '斤', '新疆库尔勒香梨，皮薄肉细',             NULL, 1, '2025-10-11 11:00:00'),
(7,  '水蜜桃',       2, 5, 9.90,  '斤', '无锡阳山水蜜桃，入口即化',             NULL, 1, '2025-10-18 15:30:00'),
-- 浆果类
(8,  '丹东草莓',     3, 5, 25.00, '斤', '辽宁丹东99草莓，个大味甜',             NULL, 1, '2025-11-01 08:30:00'),
(9,  '进口蓝莓',     3, 4, 30.00, '盒', '智利进口蓝莓，125g/盒',                NULL, 1, '2025-11-05 10:00:00'),
(10, '巨峰葡萄',     3, 5, 8.80,  '斤', '云南巨峰葡萄，颗颗饱满',               NULL, 1, '2025-11-08 09:00:00'),
-- 柑橘类
(11, '赣南脐橙',     7, 4, 5.90,  '斤', '江西赣南脐橙，果汁丰富',               NULL, 1, '2025-11-10 10:30:00'),
(12, '四川柠檬',     7, 5, 3.50,  '个', '四川安岳黄柠檬，维C丰富',              NULL, 1, '2025-11-12 14:00:00'),
(13, '福建蜜柚',     7, 4, 4.20,  '斤', '福建平和琯溪蜜柚，果肉红润',           NULL, 1, '2025-11-15 09:20:00'),
-- 叶菜类
(14, '大白菜',       4, 5, 1.50,  '斤', '山东优质大白菜，叶嫩清甜',             NULL, 1, '2025-10-10 09:30:00'),
(15, '菠菜',         4, 4, 3.80,  '斤', '新鲜菠菜，铁含量丰富',                 NULL, 1, '2025-10-10 09:40:00'),
(16, '生菜',         4, 5, 4.00,  '斤', '罗马生菜，适合沙拉和火锅',             NULL, 1, '2025-10-20 11:00:00'),
-- 根茎类
(17, '荷兰土豆',     5, 4, 2.50,  '斤', '荷兰土豆，口感粉糯',                   NULL, 1, '2025-10-10 09:50:00'),
(18, '胡萝卜',       5, 5, 3.00,  '斤', '新鲜胡萝卜，富含胡萝卜素',             NULL, 1, '2025-10-10 10:00:00'),
(19, '红薯',         5, 4, 3.50,  '斤', '烟薯25号蜜薯，烤红薯首选',             NULL, 1, '2025-11-20 13:00:00'),
-- 瓜果类
(20, '西红柿',       6, 5, 4.50,  '斤', '普罗旺斯西红柿，酸甜可口',             NULL, 1, '2025-10-10 10:10:00'),
(21, '黄瓜',         6, 4, 3.20,  '斤', '旱黄瓜，清脆爽口',                     NULL, 1, '2025-10-10 10:20:00'),
(22, '南瓜',         6, 5, 2.80,  '斤', '贝贝南瓜，粉糯香甜可代餐',             NULL, 1, '2025-10-25 08:00:00'),
-- 菌菇类
(23, '香菇',         8, 4, 8.00,  '斤', '新鲜花菇，肉厚味鲜',                   NULL, 1, '2025-11-01 09:00:00'),
(24, '金针菇',       8, 5, 4.50,  '包', '新鲜金针菇，150g/包',                  NULL, 1, '2025-11-03 10:30:00'),
(25, '平菇',         8, 4, 5.50,  '斤', '秀珍菇，口感嫩滑',                     NULL, 0, '2025-12-01 09:00:00');

-- -----------------------------------------------------------
-- 库存数据（为每个产品创建库存记录）
-- -----------------------------------------------------------
INSERT INTO stock (product_id, quantity, warning_threshold, create_time) VALUES
(1,  200, 30, '2025-10-10 09:00:00'),
(2,  350, 50, '2025-10-10 09:10:00'),
(3,  150, 20, '2025-10-12 10:00:00'),
(4,  80,  15, '2025-10-15 14:00:00'),
(5,  500, 60, '2025-10-10 09:20:00'),
(6,  180, 25, '2025-10-11 11:00:00'),
(7,  120, 20, '2025-10-18 15:30:00'),
(8,  90,  15, '2025-11-01 08:30:00'),
(9,  60,  10, '2025-11-05 10:00:00'),
(10, 220, 30, '2025-11-08 09:00:00'),
(11, 400, 50, '2025-11-10 10:30:00'),
(12, 300, 40, '2025-11-12 14:00:00'),
(13, 250, 35, '2025-11-15 09:20:00'),
(14, 600, 80, '2025-10-10 09:30:00'),
(15, 280, 40, '2025-10-10 09:40:00'),
(16, 200, 30, '2025-10-20 11:00:00'),
(17, 450, 60, '2025-10-10 09:50:00'),
(18, 380, 50, '2025-10-10 10:00:00'),
(19, 320, 45, '2025-11-20 13:00:00'),
(20, 270, 35, '2025-10-10 10:10:00'),
(21, 310, 40, '2025-10-10 10:20:00'),
(22, 180, 25, '2025-10-25 08:00:00'),
(23, 150, 20, '2025-11-01 09:00:00'),
(24, 400, 50, '2025-11-03 10:30:00'),
(25, 8,   15, '2025-12-01 09:00:00');

-- -----------------------------------------------------------
-- 采购单数据 (15+ 条，不同状态，日期分散)
-- merchant_id: 2=李明辉, 3=王建国
-- supplier_id: 4=张大山, 5=陈丽华
-- -----------------------------------------------------------
INSERT INTO purchase_order (id, order_no, merchant_id, supplier_id, product_id, quantity, unit_price, total_amount, status, remark, create_time) VALUES
(1,  'PO202510001', 2, 4, 1,  100, 10.00, 1000.00, 3, '首批芒果采购',             '2025-10-10 10:00:00'),
(2,  'PO202510002', 2, 4, 5,  200, 5.50,  1100.00, 3, '红富士苹果大量采购',        '2025-10-12 14:30:00'),
(3,  'PO202510003', 3, 5, 14, 300, 1.00,  300.00,  3, '大白菜冬储采购',            '2025-10-18 09:00:00'),
(4,  'PO202510004', 3, 5, 20, 150, 3.50,  525.00,  3, '西红柿批量采购',            '2025-10-25 11:20:00'),
(5,  'PO202511001', 2, 4, 11, 250, 4.50,  1125.00, 3, '赣南脐橙产地直供',          '2025-11-05 08:45:00'),
(6,  'PO202511002', 2, 5, 8,  80,  20.00, 1600.00, 3, '丹东草莓第一批',            '2025-11-10 10:30:00'),
(7,  'PO202511003', 3, 4, 17, 200, 2.00,  400.00,  3, '土豆冬季备货',              '2025-11-15 15:00:00'),
(8,  'PO202511004', 3, 5, 3,  100, 6.50,  650.00,  2, '菠萝运输中',                '2025-11-22 09:30:00'),
(9,  'PO202512001', 2, 4, 23, 100, 6.00,  600.00,  3, '香菇节日备货',              '2025-12-01 10:00:00'),
(10, 'PO202512002', 2, 5, 4,  50,  28.00, 1400.00, 1, '榴莲确认中',                '2025-12-08 14:20:00'),
(11, 'PO202512003', 3, 4, 9,  40,  25.00, 1000.00, 2, '蓝莓发货中',                '2025-12-15 11:00:00'),
(12, 'PO202601001', 2, 5, 10, 120, 7.00,  840.00,  3, '葡萄补货',                  '2026-01-06 09:15:00'),
(13, 'PO202601002', 3, 4, 15, 180, 3.00,  540.00,  1, '菠菜采购已确认',            '2026-01-12 10:45:00'),
(14, 'PO202602001', 2, 5, 22, 100, 2.20,  220.00,  0, '南瓜采购待确认',            '2026-02-05 08:30:00'),
(15, 'PO202602002', 3, 4, 19, 150, 2.80,  420.00,  0, '红薯采购待确认',            '2026-02-10 13:00:00'),
(16, 'PO202603001', 2, 4, 2,  200, 4.50,  900.00,  4, '香蕉订单已取消',            '2026-03-01 09:00:00'),
(17, 'PO202603002', 3, 5, 24, 300, 3.50,  1050.00, 0, '金针菇大批采购待确认',      '2026-03-10 10:30:00'),
(18, 'PO202603003', 2, 4, 13, 200, 3.20,  640.00,  1, '蜜柚已确认待发货',          '2026-03-15 14:00:00');

-- -----------------------------------------------------------
-- 销售订单数据 (20+ 条，不同状态，日期分散)
-- user_id: 6~12 (普通用户)
-- -----------------------------------------------------------
INSERT INTO sales_order (id, order_no, user_id, total_amount, status, address, phone, remark, create_time) VALUES
(1,  'SO202510001', 6,  45.60,  3, '北京市朝阳区建国路88号',      '13800000006', NULL,                    '2025-10-20 10:30:00'),
(2,  'SO202510002', 7,  120.00, 3, '上海市浦东新区张江路100号',    '13800000007', '请尽快发货',             '2025-10-25 14:20:00'),
(3,  'SO202511001', 6,  68.80,  3, '北京市海淀区中关村大街1号',    '13800000006', NULL,                    '2025-11-02 09:00:00'),
(4,  'SO202511002', 8,  35.00,  3, '广州市天河区体育西路50号',      '13800000008', '周末送达',               '2025-11-08 16:45:00'),
(5,  'SO202511003', 9,  210.00, 3, '深圳市南山区科技园路22号',      '13800000009', NULL,                    '2025-11-12 11:30:00'),
(6,  'SO202511004', 7,  85.50,  3, '上海市徐汇区衡山路68号',       '13800000007', '不要辣椒',               '2025-11-18 13:15:00'),
(7,  'SO202511005', 10, 56.00,  3, '成都市武侯区天府大道999号',    '13800000010', NULL,                    '2025-11-25 10:00:00'),
(8,  'SO202512001', 6,  175.00, 3, '北京市西城区金融街7号',         '13800000006', '发票抬头：个人',         '2025-12-03 08:45:00'),
(9,  'SO202512002', 11, 92.40,  3, '杭州市西湖区文三路388号',      '13800000011', NULL,                    '2025-12-08 15:30:00'),
(10, 'SO202512003', 8,  42.00,  2, '广州市番禺区市桥街12号',        '13800000008', '发货中',                '2025-12-12 10:20:00'),
(11, 'SO202512004', 12, 138.00, 3, '武汉市洪山区珞瑜路152号',      '13800000012', NULL,                    '2025-12-18 14:00:00'),
(12, 'SO202601001', 9,  66.50,  3, '深圳市福田区深南大道1003号',    '13800000009', NULL,                    '2026-01-05 09:30:00'),
(13, 'SO202601002', 10, 230.00, 2, '成都市锦江区春熙路99号',       '13800000010', '加急配送',               '2026-01-12 11:00:00'),
(14, 'SO202601003', 7,  48.60,  3, '上海市静安区南京西路888号',     '13800000007', NULL,                    '2026-01-20 16:30:00'),
(15, 'SO202602001', 6,  310.00, 1, '北京市东城区王府井大街200号',   '13800000006', '已支付待发货',           '2026-02-03 10:00:00'),
(16, 'SO202602002', 11, 75.80,  1, '杭州市余杭区文一西路969号',     '13800000011', NULL,                    '2026-02-10 14:45:00'),
(17, 'SO202602003', 8,  155.00, 4, '广州市海珠区新港中路397号',     '13800000008', '订单已取消',             '2026-02-15 09:20:00'),
(18, 'SO202603001', 12, 88.00,  1, '武汉市江汉区解放大道688号',     '13800000012', '已支付',                '2026-03-01 11:30:00'),
(19, 'SO202603002', 9,  196.00, 0, '深圳市宝安区新安街道28号',      '13800000009', '待支付',                '2026-03-08 15:00:00'),
(20, 'SO202603003', 10, 62.40,  0, '成都市青羊区人民中路1号',       '13800000010', NULL,                    '2026-03-12 10:15:00'),
(21, 'SO202603004', 6,  420.00, 5, '北京市朝阳区望京街9号',         '13800000006', '已退款',                '2026-03-15 08:30:00'),
(22, 'SO202603005', 7,  135.50, 0, '上海市长宁区虹桥路1号',         '13800000007', '待支付',                '2026-03-18 13:00:00'),
(23, 'SO202603006', 11, 58.00,  1, '杭州市上城区延安路258号',       '13800000011', '已支付等待发货',         '2026-03-20 09:45:00');

-- -----------------------------------------------------------
-- 订单明细数据（每笔销售订单对应的明细）
-- -----------------------------------------------------------
INSERT INTO sales_order_item (order_id, product_id, product_name, price, quantity, subtotal) VALUES
-- SO202510001: 赵小明 ¥45.60
(1, 5,  '红富士苹果', 6.80, 4, 27.20),
(1, 18, '胡萝卜',     3.00, 2, 6.00),
(1, 21, '黄瓜',       3.20, 2, 6.40),
(1, 15, '菠菜',       3.80, 1, 3.80),
(1, 14, '大白菜',     1.50, 1, 1.50),
-- 小计: 27.20+6.00+6.40+3.80+1.50 = 44.90 ≈ 45.60 (含配送费)

-- SO202510002: 孙婷婷 ¥120.00
(2, 4,  '泰国榴莲',   35.00, 2, 70.00),
(2, 8,  '丹东草莓',   25.00, 2, 50.00),

-- SO202511001: 赵小明 ¥68.80
(3, 1,  '海南芒果',   12.80, 3, 38.40),
(3, 2,  '进口香蕉',   5.50,  4, 22.00),
(3, 24, '金针菇',     4.50,  1, 4.50),
(3, 15, '菠菜',       3.80,  1, 3.80),

-- SO202511002: 周杰 ¥35.00
(4, 4,  '泰国榴莲',   35.00, 1, 35.00),

-- SO202511003: 吴芳芳 ¥210.00
(5, 4,  '泰国榴莲',   35.00, 3, 105.00),
(5, 8,  '丹东草莓',   25.00, 2, 50.00),
(5, 9,  '进口蓝莓',   30.00, 1, 30.00),
(5, 1,  '海南芒果',   12.80, 1, 12.80),
(5, 12, '四川柠檬',   3.50,  2, 7.00),

-- SO202511004: 孙婷婷 ¥85.50
(6, 5,  '红富士苹果', 6.80,  5, 34.00),
(6, 11, '赣南脐橙',   5.90,  5, 29.50),
(6, 20, '西红柿',     4.50,  2, 9.00),
(6, 17, '荷兰土豆',   2.50,  3, 7.50),
(6, 14, '大白菜',     1.50,  2, 3.00),

-- SO202511005: 郑伟 ¥56.00
(7, 1,  '海南芒果',   12.80, 2, 25.60),
(7, 10, '巨峰葡萄',   8.80,  2, 17.60),
(7, 18, '胡萝卜',     3.00,  2, 6.00),
(7, 21, '黄瓜',       3.20,  1, 3.20),
(7, 15, '菠菜',       3.80,  1, 3.80),

-- SO202512001: 赵小明 ¥175.00
(8, 4,  '泰国榴莲',   35.00, 3, 105.00),
(8, 8,  '丹东草莓',   25.00, 2, 50.00),
(8, 6,  '新疆香梨',   7.50,  2, 15.00),
(8, 14, '大白菜',     1.50,  2, 3.00),

-- SO202512002: 刘雅琴 ¥92.40
(9, 1,  '海南芒果',   12.80, 3, 38.40),
(9, 11, '赣南脐橙',   5.90,  5, 29.50),
(9, 3,  '海南菠萝',   8.00,  2, 16.00),
(9, 24, '金针菇',     4.50,  1, 4.50),
(9, 16, '生菜',       4.00,  1, 4.00),

-- SO202512003: 周杰 ¥42.00
(10, 23, '香菇',      8.00,  2, 16.00),
(10, 20, '西红柿',    4.50,  2, 9.00),
(10, 17, '荷兰土豆',  2.50,  3, 7.50),
(10, 19, '红薯',      3.50,  2, 7.00),
(10, 14, '大白菜',    1.50,  1, 1.50),

-- SO202512004: 黄志强 ¥138.00
(11, 4,  '泰国榴莲',  35.00, 2, 70.00),
(11, 9,  '进口蓝莓',  30.00, 1, 30.00),
(11, 1,  '海南芒果',  12.80, 2, 25.60),
(11, 21, '黄瓜',      3.20,  2, 6.40),
(11, 15, '菠菜',      3.80,  1, 3.80),

-- SO202601001: 吴芳芳 ¥66.50
(12, 5,  '红富士苹果', 6.80,  3, 20.40),
(12, 10, '巨峰葡萄',   8.80,  3, 26.40),
(12, 22, '南瓜',       2.80,  3, 8.40),
(12, 18, '胡萝卜',     3.00,  2, 6.00),
(12, 14, '大白菜',     1.50,  2, 3.00),

-- SO202601002: 郑伟 ¥230.00
(13, 4,  '泰国榴莲',   35.00, 4, 140.00),
(13, 8,  '丹东草莓',   25.00, 2, 50.00),
(13, 9,  '进口蓝莓',   30.00, 1, 30.00),
(13, 2,  '进口香蕉',   5.50,  1, 5.50),
(13, 24, '金针菇',     4.50,  1, 4.50),

-- SO202601003: 孙婷婷 ¥48.60
(14, 11, '赣南脐橙',   5.90,  4, 23.60),
(14, 6,  '新疆香梨',   7.50,  2, 15.00),
(14, 17, '荷兰土豆',   2.50,  4, 10.00),

-- SO202602001: 赵小明 ¥310.00
(15, 4,  '泰国榴莲',   35.00, 5, 175.00),
(15, 8,  '丹东草莓',   25.00, 3, 75.00),
(15, 9,  '进口蓝莓',   30.00, 2, 60.00),

-- SO202602002: 刘雅琴 ¥75.80
(16, 1,  '海南芒果',   12.80, 3, 38.40),
(16, 5,  '红富士苹果', 6.80,  3, 20.40),
(16, 20, '西红柿',     4.50,  2, 9.00),
(16, 16, '生菜',       4.00,  2, 8.00),

-- SO202602003: 周杰 ¥155.00 (已取消)
(17, 4,  '泰国榴莲',   35.00, 3, 105.00),
(17, 8,  '丹东草莓',   25.00, 2, 50.00),

-- SO202603001: 黄志强 ¥88.00
(18, 1,  '海南芒果',   12.80, 3, 38.40),
(18, 10, '巨峰葡萄',   8.80,  3, 26.40),
(18, 3,  '海南菠萝',   8.00,  2, 16.00),
(18, 21, '黄瓜',       3.20,  1, 3.20),
(18, 16, '生菜',       4.00,  1, 4.00),

-- SO202603002: 吴芳芳 ¥196.00 (待支付)
(19, 4,  '泰国榴莲',   35.00, 4, 140.00),
(19, 8,  '丹东草莓',   25.00, 1, 25.00),
(19, 11, '赣南脐橙',   5.90,  3, 17.70),
(19, 2,  '进口香蕉',   5.50,  1, 5.50),
(19, 15, '菠菜',       3.80,  2, 7.60),

-- SO202603003: 郑伟 ¥62.40 (待支付)
(20, 5,  '红富士苹果', 6.80,  4, 27.20),
(20, 6,  '新疆香梨',   7.50,  2, 15.00),
(20, 22, '南瓜',       2.80,  3, 8.40),
(20, 18, '胡萝卜',     3.00,  2, 6.00),
(20, 15, '菠菜',       3.80,  1, 3.80),

-- SO202603004: 赵小明 ¥420.00 (已退款)
(21, 4,  '泰国榴莲',   35.00, 8, 280.00),
(21, 8,  '丹东草莓',   25.00, 4, 100.00),
(21, 9,  '进口蓝莓',   30.00, 1, 30.00),
(21, 2,  '进口香蕉',   5.50,  1, 5.50),
(21, 24, '金针菇',     4.50,  1, 4.50),

-- SO202603005: 孙婷婷 ¥135.50 (待支付)
(22, 4,  '泰国榴莲',   35.00, 2, 70.00),
(22, 1,  '海南芒果',   12.80, 3, 38.40),
(22, 13, '福建蜜柚',   4.20,  3, 12.60),
(22, 20, '西红柿',     4.50,  2, 9.00),
(22, 14, '大白菜',     1.50,  2, 3.00),

-- SO202603006: 刘雅琴 ¥58.00 (已支付)
(23, 11, '赣南脐橙',   5.90,  4, 23.60),
(23, 5,  '红富士苹果', 6.80,  3, 20.40),
(23, 17, '荷兰土豆',   2.50,  3, 7.50),
(23, 21, '黄瓜',       3.20,  2, 6.40);

-- -----------------------------------------------------------
-- 余额流水数据（用户初始充值记录）
-- -----------------------------------------------------------
INSERT INTO balance_log (user_id, type, amount, balance, order_no, remark, create_time) VALUES
(6,  1, 1000.00, 1000.00, NULL, '账户初始充值', '2025-10-20 08:30:00'),
(7,  1, 1000.00, 1000.00, NULL, '账户初始充值', '2025-11-02 10:00:00'),
(8,  1, 1000.00, 1000.00, NULL, '账户初始充值', '2025-11-10 15:20:00'),
(9,  1, 1000.00, 1000.00, NULL, '账户初始充值', '2025-11-18 12:10:00'),
(10, 1, 1000.00, 1000.00, NULL, '账户初始充值', '2025-12-01 09:45:00'),
(11, 1, 1000.00, 1000.00, NULL, '账户初始充值', '2025-12-10 14:30:00'),
(12, 1, 1000.00, 1000.00, NULL, '账户初始充值', '2026-01-05 11:00:00');

-- -----------------------------------------------------------
-- 用户地址数据
-- -----------------------------------------------------------
INSERT INTO user_address (user_id, contact_name, phone, province, city, district, detail_address, is_default) VALUES
(6,  '赵小明', '13800000006', '北京市', '北京市', '朝阳区', '三里屯街道工体北路8号院', 1),
(6,  '赵小明', '13800000006', '北京市', '北京市', '海淀区', '中关村大街1号', 0),
(7,  '孙婷婷', '13800000007', '上海市', '上海市', '浦东新区', '陆家嘴环路1000号', 1),
(8,  '周杰',   '13800000008', '广东省', '广州市', '天河区', '天河路385号太古汇', 1),
(9,  '吴芳芳', '13800000009', '浙江省', '杭州市', '西湖区', '文三路478号', 1),
(2,  '李明辉', '13800000002', '江苏省', '南京市', '鼓楼区', '中山北路30号', 1),
(3,  '王建国', '13800000003', '四川省', '成都市', '锦江区', '春熙路步行街', 1);

-- -----------------------------------------------------------
-- 商品评价数据（已完成订单的评价）
-- -----------------------------------------------------------
INSERT INTO product_review (product_id, user_id, order_id, rating, content, is_anonymous, create_time) VALUES
(1,  6,  4,  5, '芒果非常新鲜，果肉饱满，甜度很高，下次还会回购！', 0, '2026-01-20 10:00:00'),
(5,  6,  4,  4, '苹果很脆，但个头比想象中小一点，总体还不错。', 0, '2026-01-20 10:05:00'),
(14, 7,  7,  5, '白菜很新鲜，叶子嫩绿，煮汤很甜，好评！', 0, '2026-02-05 14:00:00'),
(2,  8,  10, 5, '香蕉口感很好，软糯香甜，包装也很仔细。', 0, '2026-02-20 09:30:00'),
(15, 8,  10, 4, '菠菜还行，就是量有点少。', 1, '2026-02-20 09:35:00'),
(11, 9,  13, 5, '脐橙汁多味甜，非常满意！', 0, '2026-03-01 16:00:00'),
(3,  10, 16, 4, '菠萝甜度不错，就是有点小。', 0, '2026-03-10 11:00:00');

-- -----------------------------------------------------------
-- 商品咨询数据
-- -----------------------------------------------------------
INSERT INTO product_question (product_id, user_id, content, reply_content, reply_user_id, reply_time, status, create_time) VALUES
(4,  6,  '请问榴莲是整个发货还是果肉发货？', '您好，是整个榴莲发货，带壳的哦。', 5, '2026-01-15 15:00:00', 1, '2026-01-15 10:00:00'),
(1,  7,  '芒果大概多大一个？', '一般单果300-500g左右。', 4, '2026-01-20 09:00:00', 1, '2026-01-19 16:00:00'),
(8,  8,  '草莓现在是当季的吗？', NULL, NULL, NULL, 0, '2026-03-15 10:00:00'),
(5,  9,  '苹果可以指定大果吗？', '可以备注要求大果，我们尽量挑选。', 4, '2026-02-10 14:00:00', 1, '2026-02-10 10:00:00'),
(11, 10, '脐橙有籽吗？', '赣南脐橙基本无籽，偶尔有1-2颗。', 4, '2026-03-05 11:00:00', 1, '2026-03-05 09:00:00');

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- 数据库初始化完成
-- ============================================================
