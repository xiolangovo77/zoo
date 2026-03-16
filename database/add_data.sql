INSERT INTO knowledge_doc
(title, content, doc_type, sync_status, is_deleted, create_time, update_time)
VALUES
-- 1 园区规则
('园区开放时间及入园须知',
 '本园区每日开放时间为 09:00-18:00，请游客提前 30 分钟停止入园。入园请自觉接受安检，不得携带易燃易爆及管制刀具等危险物品入园。',
 1, 0, 0, NOW(), NOW());

INSERT INTO knowledge_doc
(title, content, doc_type, sync_status, is_deleted, create_time, update_time)
VALUES
-- 2 动物科普
('长颈鹿科普小知识',
 '长颈鹿是世界上最高的陆生动物，主要生活在非洲稀树草原，喜欢成群活动，主要以树叶和嫩枝为食。',
 2, 0, 0, NOW(), NOW());

INSERT INTO knowledge_doc
(title, content, doc_type, sync_status, is_deleted, create_time, update_time)
VALUES
-- 3 常驻规定
('动物互动区安全规定',
 '进入动物互动区请在饲养员指引范围内活动，不得自行投喂未标注可投喂的动物，不得追逐、惊吓动物。',
 3, 0, 0, NOW(), NOW());

INSERT INTO knowledge_doc
(title, content, doc_type, sync_status, is_deleted, create_time, update_time)
VALUES
-- 4 其他
('园区停车温馨提示',
 '园区停车场车位有限，节假日高峰时段请提前规划出行时间。离开前请确认车门锁好、贵重物品随身携带。',
 4, 0, 0, NOW(), NOW());

INSERT INTO animal
(name, species, zone_id, status, feeding_time, description, image_url, create_time, update_time)
VALUES
    ('东北虎', '哺乳纲 食肉目 猫科', 6, 1, '每日 10:30、15:30', NULL, NULL, NOW(), NOW());

INSERT INTO animal
(name, species, zone_id, status, feeding_time, description, image_url, create_time, update_time)
VALUES
    ('大熊猫', '哺乳纲 食肉目 熊科', 10, 1, '每日 11:00、16:00', NULL, NULL, NOW(), NOW());

INSERT INTO animal
(name, species, zone_id, status, feeding_time, description, image_url, create_time, update_time)
VALUES
    ('卡皮巴拉', '哺乳纲 啮齿目 豚鼠科', 28, 1, '每日 09:30、14:30', NULL, NULL, NOW(), NOW());

INSERT INTO animal
(name, species, zone_id, status, feeding_time, description, image_url, create_time, update_time)
VALUES
    ('缅甸蟒', '爬行纲 有鳞目 蟒科', 29, 1, '每日 14:00（科普讲解同步）', NULL, NULL, NOW(), NOW());

INSERT INTO animal
(name, species, zone_id, status, feeding_time, description, image_url, create_time, update_time)
VALUES
    ('亚洲象', '哺乳纲 长鼻目 象科', 30, 1, '每日 10:00、15:00', NULL, NULL, NOW(), NOW());

-- 1 海豚馆上午场（正常）
INSERT INTO show_schedule
(show_code, show_name, show_date, start_time, end_time, status, create_time, update_time)
VALUES
    ('DOLPHIN_SHOW', '海豚馆表演', '2026-04-01', '10:00:00', '10:30:00', 0, NOW(), NOW());

-- 2 海豚馆下午场（正常）
INSERT INTO show_schedule
(show_code, show_name, show_date, start_time, end_time, status, create_time, update_time)
VALUES
    ('DOLPHIN_SHOW', '海豚馆表演', '2026-04-01', '15:00:00', '15:30:00', 0, NOW(), NOW());

-- 3 海狮秀（正常）
INSERT INTO show_schedule
(show_code, show_name, show_date, start_time, end_time, status, create_time, update_time)
VALUES
    ('SEA_LION_SHOW', '海狮趣味秀', '2026-04-01', '11:00:00', '11:25:00', 0, NOW(), NOW());

-- 4 飞鸟表演（取消）
INSERT INTO show_schedule
(show_code, show_name, show_date, start_time, end_time, status, create_time, update_time)
VALUES
    ('BIRD_SHOW', '飞鸟天空剧场', '2026-04-01', '14:30:00', '15:00:00', 1, NOW(), NOW());

-- 5 夜场巡游（调整场次）
INSERT INTO show_schedule
(show_code, show_name, show_date, start_time, end_time, status, create_time, update_time)
VALUES
    ('NIGHT_SAFARI', '夜场巡游表演', '2026-04-01', '19:30:00', '20:10:00', 2, NOW(), NOW());

-- 1 海豚表演时间调整（重要，关联 DOLPHIN_SHOW）
INSERT INTO show_notice
(title, content, level, show_code, start_time, end_time, status, create_time, update_time)
VALUES
    ('海豚表演时间调整通知',
     '因设备维护，今日海豚馆表演时间调整为 10:00 和 15:00，敬请关注现场广播与电子大屏提示。',
     2, 'DOLPHIN_SHOW', '2026-04-01 08:00:00', '2026-04-02 00:00:00', 1, NOW(), NOW());

-- 2 海狮互动区临时关闭（紧急，关联 SEA_LION_SHOW）
INSERT INTO show_notice
(title, content, level, show_code, start_time, end_time, status, create_time, update_time)
VALUES
    ('海狮互动区临时关闭公告',
     '受天气影响，今日海狮互动区暂停开放，相关互动项目全部取消，请游客合理安排行程。',
     3, 'SEA_LION_SHOW', '2026-04-01 09:00:00', '2026-04-01 23:00:00', 1, NOW(), NOW());

-- 3 飞鸟表演看台检修（重要，关联 BIRD_SHOW）
INSERT INTO show_notice
(title, content, level, show_code, start_time, end_time, status, create_time, update_time)
VALUES
    ('飞鸟剧场看台检修提示',
     '飞鸟天空剧场部分看台区域正在检修，请游客按照现场工作人员指引有序入座。',
     2, 'BIRD_SHOW', '2026-04-01 08:30:00', '2026-04-07 22:00:00', 1, NOW(), NOW());

-- 4 园区高温防暑提醒（普通，园区级，无关联节目）
INSERT INTO show_notice
(title, content, level, show_code, start_time, end_time, status, create_time, update_time)
VALUES
    ('高温天气防暑提醒',
     '近期气温较高，请游客注意补充水分，尽量在阴凉处休息，留意儿童及老人身体状况。',
     1, NULL, '2026-04-01 00:00:00', '2026-04-10 23:59:59', 1, NOW(), NOW());

-- 5 夜场巡游烟花时间说明（普通，关联 NIGHT_SAFARI）
INSERT INTO show_notice
(title, content, level, show_code, start_time, end_time, status, create_time, update_time)
VALUES
    ('夜场巡游烟花时间说明',
     '夜场巡游结束后将于中央湖区进行约 5 分钟烟花表演，请注意安全并遵循现场引导。',
     1, 'NIGHT_SAFARI', '2026-04-01 18:00:00', NULL, 1, NOW(), NOW());