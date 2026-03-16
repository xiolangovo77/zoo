CREATE TABLE show_schedule (
                               id           BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '日程 ID',
                               show_code    VARCHAR(64)  NOT NULL COMMENT '节目编码，逻辑外键，如 DOLPHIN_SHOW',
                               show_name    VARCHAR(128) NOT NULL COMMENT '节目名称，如：海豚馆',
                               show_date    DATE         NOT NULL COMMENT '演出日期',
                               start_time   TIME         NOT NULL COMMENT '开始时间',
                               end_time     TIME                  NULL COMMENT '结束时间，可为空',
                               status       TINYINT      NOT NULL DEFAULT 0 COMMENT '0-正常，1-取消，2-调整',
                               is_deleted   TINYINT      NOT NULL DEFAULT 0 COMMENT '0-未删除，1-已删除',
                               create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                               update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                               KEY idx_show_date (show_date),
                               KEY idx_show_code_date (show_code, show_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='演出日程表';