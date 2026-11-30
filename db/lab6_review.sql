-- 个人项目：评价表结构（MySQL 8）
-- 规则：一笔订单只能评价一次（uk_order），且订单必须已完成（status=2），该规则在 ReviewService 中校验
USE gameplayorder;

CREATE TABLE IF NOT EXISTS review (
    id          INT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_id    INT          NOT NULL COMMENT '订单id',
    score       TINYINT      NOT NULL COMMENT '评分 1~5',
    content     VARCHAR(200) NULL COMMENT '评价内容',
    create_time DATETIME     NOT NULL COMMENT '评价时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order (order_id),
    CONSTRAINT fk_review_order FOREIGN KEY (order_id) REFERENCES orders (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单评价表';
