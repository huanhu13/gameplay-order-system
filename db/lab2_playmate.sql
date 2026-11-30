-- =============================================
-- 实验二：游戏陪玩订单评价系统 —— 核心实体 playmate（陪玩师）
-- 环境：MySQL 8.0.45 / utf8mb4
-- =============================================
DROP DATABASE IF EXISTS gameplayorder;
CREATE DATABASE gameplayorder DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE gameplayorder;

CREATE TABLE playmate (
    id          INT           NOT NULL AUTO_INCREMENT COMMENT '主键',
    nickname    VARCHAR(50)   NOT NULL                COMMENT '陪玩师昵称',
    game_name   VARCHAR(50)   NOT NULL                COMMENT '擅长游戏',
    price       DECIMAL(10,2) NOT NULL                COMMENT '每小时价格(元)',
    status      TINYINT       NOT NULL DEFAULT 0      COMMENT '状态 0待审核 1已通过 2已驳回',
    create_time DATETIME      NOT NULL                COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_game (game_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='陪玩师表';

INSERT INTO playmate (nickname, game_name, price, status, create_time) VALUES
('小明','王者荣耀', 30.00, 1, NOW()),
('阿轲','英雄联盟', 45.00, 1, NOW());

SELECT id, nickname, game_name, price, status, create_time FROM playmate;
