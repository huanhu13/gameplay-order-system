-- 个人项目：订单模块表结构（MySQL 8）
USE gameplayorder;

CREATE TABLE IF NOT EXISTS orders (
    id            INT           NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_no      VARCHAR(32)   NOT NULL COMMENT '订单号',
    playmate_id   INT           NOT NULL COMMENT '陪玩师id',
    customer_name VARCHAR(50)   NOT NULL COMMENT '下单人',
    appoint_time  DATETIME      NOT NULL COMMENT '预约时间',
    hours         INT           NOT NULL COMMENT '陪玩时长(小时)',
    total_money   DECIMAL(10,2) NOT NULL COMMENT '总金额',
    status        TINYINT       NOT NULL DEFAULT 0 COMMENT '0待接单 1进行中 2已完成 3已取消',
    create_time   DATETIME      NOT NULL COMMENT '下单时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_playmate_time (playmate_id, appoint_time),
    CONSTRAINT fk_order_playmate FOREIGN KEY (playmate_id) REFERENCES playmate (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='陪玩订单表';
