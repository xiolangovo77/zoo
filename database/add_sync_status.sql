-- show_notice：向量库同步状态（0-未同步，1-已同步）
ALTER TABLE show_notice
    ADD COLUMN sync_status TINYINT NOT NULL DEFAULT 0
    COMMENT '向量库同步状态：0-未同步, 1-已同步'
AFTER status;

-- show_schedule：向量库同步状态（0-未同步，1-已同步）
ALTER TABLE show_schedule
    ADD COLUMN sync_status TINYINT NOT NULL DEFAULT 0
    COMMENT '向量库同步状态：0-未同步, 1-已同步'
AFTER status;