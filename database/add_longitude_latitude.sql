ALTER TABLE `zoo_zone`
    ADD COLUMN `longitude` DECIMAL(10,6) COMMENT '区域中心真实经度',
ADD COLUMN `latitude` DECIMAL(10,6) COMMENT '区域中心真实纬度';