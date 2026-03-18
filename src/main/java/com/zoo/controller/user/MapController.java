package com.zoo.controller.user;

import com.zoo.model.entity.ZooZone;
import com.zoo.model.vo.ZooZoneVO;
import com.zoo.result.Result;
import com.zoo.service.ZooZoneService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "游客端地图")
@RestController
@RequestMapping("/user/map")
@Slf4j
public class MapController {

    @Autowired
    private ZooZoneService zooZoneService;

    @Operation(summary = "获取园区区域列表（用于地图标点）")
    @GetMapping("/zones")
    public Result<List<ZooZoneVO>> listZones() {
        log.info("查询园区区域列表（地图）");
        List<ZooZone> list = zooZoneService.list();
        List<ZooZoneVO> result = list.stream().map(this::toVO).collect(Collectors.toList());
        return Result.success(result);
    }

    private ZooZoneVO toVO(ZooZone z) {
        ZooZoneVO vo = new ZooZoneVO();
        vo.setId(z.getId());
        vo.setZoneName(z.getZoneName());
        vo.setLongitude(z.getLongitude());
        vo.setLatitude(z.getLatitude());
        return vo;
    }
}
