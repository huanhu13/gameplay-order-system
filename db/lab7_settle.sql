-- 个人项目：结算字段（MySQL 8）
-- 结算口径：只结算 status=2（已完成）的订单；settled=1 表示已结算，不重复计入
USE gameplayorder;

ALTER TABLE orders
    ADD COLUMN settled      TINYINT  NOT NULL DEFAULT 0 COMMENT '0未结算 1已结算',
    ADD COLUMN settled_time DATETIME NULL COMMENT '结算时间';
