-- ==========================================================
-- 4. 系统管理与权限表
-- ==========================================================

DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
                            `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '管理员 ID',
                            `username` VARCHAR(64) NOT NULL COMMENT '登录账号',
                            `password` VARCHAR(128) NOT NULL COMMENT '登录密码 (建议使用 BCrypt 加密存储)',
                            `real_name` VARCHAR(64) DEFAULT NULL COMMENT '真实姓名',
                            `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系手机号',
                            `avatar_url` VARCHAR(255) DEFAULT NULL COMMENT '管理员头像',
                            `status` TINYINT DEFAULT 1 COMMENT '账号状态：1-正常启用, 0-停用/锁定',
                            `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志：0-未删除，1-已删除',
                            `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                            `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                            PRIMARY KEY (`id`),
                            UNIQUE KEY `uk_username` (`username`) COMMENT '保证登录账号全局唯一'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统管理员/内部员工账号表';

-- 插入一条默认的超级管理员数据 (密码为明文 123456 的 BCrypt 哈希值示例，实际开发中请通过代码生成)
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `status`)
VALUES ('admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '超级管理员', 1);