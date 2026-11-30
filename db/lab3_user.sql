-- 实验三：登录用户表（密码存 MD5，仅课程实验用）
USE gameplayorder;

CREATE TABLE IF NOT EXISTS sys_user (
    id          INT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  NOT NULL                COMMENT '登录名',
    password    CHAR(32)     NOT NULL                COMMENT '密码 MD5',
    nickname    VARCHAR(50)  NOT NULL                COMMENT '显示名',
    role        TINYINT      NOT NULL DEFAULT 0      COMMENT '0普通用户 1管理员',
    create_time DATETIME     NOT NULL                COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

INSERT INTO sys_user (username, password, nickname, role, create_time) VALUES
('admin', MD5('123456'), '管理员', 1, NOW()),
('liubinyi', MD5('123456'), '刘斌毅', 0, NOW())
ON DUPLICATE KEY UPDATE nickname = VALUES(nickname);

SELECT id, username, nickname, role, create_time FROM sys_user;
