CREATE TABLE show_notice (
                             id           BIGINT        NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '通知 ID',
                             title        VARCHAR(128)  NOT NULL COMMENT '通知标题',
                             content      TEXT          NOT NULL COMMENT '通知正文',
                             level        TINYINT       NOT NULL DEFAULT 1 COMMENT '1-普通，2-重要，3-紧急',
                             show_code    VARCHAR(64)            NULL COMMENT '关联节目编码，逻辑外键，可为空',
                             start_time   DATETIME      NOT NULL COMMENT '生效时间',
                             end_time     DATETIME               NULL COMMENT '失效时间，为空表示长期有效',
                             status       TINYINT       NOT NULL DEFAULT 1 COMMENT '0-禁用，1-启用',
                             is_deleted   TINYINT       NOT NULL DEFAULT 0 COMMENT '0-未删除，1-已删除',
                             create_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                             update_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                             KEY idx_notice_time (start_time, end_time),
                             KEY idx_notice_show_code (show_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='演出及园区通知表';