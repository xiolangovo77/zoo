-- ==========================================================
-- 1. 核心业务表：动物与区域管理
-- ==========================================================

DROP TABLE IF EXISTS `zoo_zone`;
CREATE TABLE `zoo_zone` (
                            `id` INT NOT NULL AUTO_INCREMENT COMMENT '区域 ID',
                            `zone_name` VARCHAR(64) NOT NULL COMMENT '区域名称 (如：猛兽区、极地馆)',
                            `longitude` DECIMAL(10,6) COMMENT '区域中心真实经度',
                            `latitude` DECIMAL(10,6) COMMENT '区域中心真实纬度',
                            `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志：0-未删除，1-已删除',
                            `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                            `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                            PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='园区区域配置表';

DROP TABLE IF EXISTS `animal`;
CREATE TABLE `animal` (
                          `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '动物唯一标识',
                          `name` VARCHAR(64) NOT NULL COMMENT '动物名称 (如：东北虎)',
                          `species` VARCHAR(64) NOT NULL COMMENT '科属分类 (如：哺乳纲 食肉目)',
                          `zone_id` INT NOT NULL COMMENT '所在区域 ID (逻辑关联 zoo_zone 表)',
                          `status` TINYINT DEFAULT 1 COMMENT '状态：1-正常展出, 0-休息/闭馆',
                          `feeding_time` VARCHAR(128) DEFAULT NULL COMMENT '喂食时间安排',
                          `description` TEXT COMMENT '科普简介 (AI 第一人称生成素材)',
                          `image_url` VARCHAR(255) DEFAULT NULL COMMENT '动物图鉴首图地址',
                          `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志：0-未删除，1-已删除',
                          `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                          `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                          PRIMARY KEY (`id`),
                          INDEX `idx_zone_id` (`zone_id`) COMMENT '经常需要根据区域查询动物'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='动物档案表';

-- ==========================================================
-- 2. 大模型与 AI 能力支持表
-- ==========================================================

DROP TABLE IF EXISTS `knowledge_doc`;
CREATE TABLE `knowledge_doc` (
                                 `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '文档 ID',
                                 `title` VARCHAR(128) NOT NULL COMMENT '文档标题 (如：10月1日海豚表演时间更改)',
                                 `content` TEXT NOT NULL COMMENT '具体的规则或通知文本',
                                 `doc_type` TINYINT NOT NULL COMMENT '类型：1-表演时间, 2-紧急通知, 3-常驻规定',
                                 `sync_status` TINYINT DEFAULT 0 COMMENT '向量库同步状态：0-未同步, 1-已同步',
                                 `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志：0-未删除，1-已删除',
                                 `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '录入时间',
                                 `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                 PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='RAG 知识库文档表';

DROP TABLE IF EXISTS `chat_memory`;
CREATE TABLE `chat_memory` (
                               `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录 ID',
                               `session_id` VARCHAR(128) NOT NULL COMMENT '对应 LangChain4j 的 @MemoryId (通常是游客 ID)',
                               `role` VARCHAR(32) NOT NULL COMMENT '角色：USER (游客) 或 ASSISTANT (AI)',
                               `content` TEXT NOT NULL COMMENT '对话内容',
                               `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志：0-未删除，1-已删除',
                               `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '交互时间',
                               `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                               PRIMARY KEY (`id`),
                               INDEX `idx_session_id` (`session_id`) COMMENT 'AI需要频繁通过 session_id 拉取历史聊天记录'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI 会话记忆持久化表';

-- ==========================================================
-- 3. 游客端基础业务表
-- ==========================================================

DROP TABLE IF EXISTS `tourist`;
CREATE TABLE `tourist` (
                           `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '游客 ID',
                           `openid` VARCHAR(128) NOT NULL COMMENT '微信小程序 OpenID',
                           `nickname` VARCHAR(64) DEFAULT NULL COMMENT '游客昵称',
                           `avatar_url` VARCHAR(255) DEFAULT NULL COMMENT '游客头像',
                           `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志：0-未删除，1-已删除',
                           `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
                           `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                           PRIMARY KEY (`id`),
                           UNIQUE KEY `uk_openid` (`openid`) COMMENT '保证一个微信用户只有一条记录'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='游客表';

DROP TABLE IF EXISTS `ticket_order`;
CREATE TABLE `ticket_order` (
                                `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单 ID',
                                `order_no` VARCHAR(64) NOT NULL COMMENT '业务订单号',
                                `tourist_id` BIGINT NOT NULL COMMENT '购买人 (逻辑关联 tourist 表)',
                                `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总支付金额',
                                `visit_date` DATE NOT NULL COMMENT '预约入园日期',
                                `status` TINYINT DEFAULT 0 COMMENT '状态：0-待支付, 1-已支付, 2-已部分入园, 3-已全部入园, 4-已退款',
                                `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志：0-未删除，1-已删除',
                                `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                PRIMARY KEY (`id`),
                                UNIQUE KEY `uk_order_no` (`order_no`) COMMENT '订单号必须全局唯一',
                                INDEX `idx_tourist_id` (`tourist_id`) COMMENT '游客查询自己的历史订单',
                                INDEX `idx_visit_date` (`visit_date`) COMMENT '后台经常按日期统计入园人数和财务报表'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门票订单主表';

DROP TABLE IF EXISTS `ticket_order_detail`;
CREATE TABLE `ticket_order_detail` (
                                       `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '明细 ID',
                                       `order_no` VARCHAR(64) NOT NULL COMMENT '归属的订单号 (逻辑关联 ticket_order 表)',
                                       `ticket_type` VARCHAR(64) NOT NULL COMMENT '票种 (如：成人票, 儿童票, 优待票)',
                                       `unit_price` DECIMAL(10,2) NOT NULL COMMENT '购买时的单价',
                                       `quantity` INT NOT NULL DEFAULT 1 COMMENT '购买数量',
                                       `sub_total` DECIMAL(10,2) NOT NULL COMMENT '该票种小计金额 (unit_price * quantity)',
                                       `used_quantity` INT NOT NULL DEFAULT 0 COMMENT '已核销/已入园的数量',
                                       `is_deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志：0-未删除，1-已删除',
                                       `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                       `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                       PRIMARY KEY (`id`),
                                       INDEX `idx_order_no` (`order_no`) COMMENT '根据订单号快速查询明细'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门票订单明细表';