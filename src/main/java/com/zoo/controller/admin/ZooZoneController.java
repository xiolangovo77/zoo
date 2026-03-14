package com.zoo.controller.admin;

import com.github.pagehelper.PageInfo;
import com.zoo.model.dto.ZooZoneDTO;
import com.zoo.model.dto.ZooZoneQueryDTO;
import com.zoo.model.entity.ZooZone;
import com.zoo.model.vo.ZooZoneVO;
import com.zoo.result.PageResult;
import com.zoo.result.Result;
import com.zoo.service.ZooZoneService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "园区区域管理")
@RestController
@RequestMapping("/admin/zoozone")
@Slf4j
public class ZooZoneController {

    @Autowired
    private ZooZoneService zooZoneService;

    @Operation(summary = "新增园区区域")
    @PostMapping
    public Result add(@RequestBody ZooZoneDTO zooZoneDTO) {
        log.info("新增区域：{}", zooZoneDTO);
        zooZoneService.add(zooZoneDTO);
        return Result.success();
    }

    @Operation(summary = "根据 ID 逻辑删除区域")
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        log.info("删除区域：{}", id);
        zooZoneService.deleteById(id);
        return Result.success();
    }

    @Operation(summary = "根据 ID 查询区域信息")
    @GetMapping("/{id}")
    public Result<ZooZoneVO> getById(@PathVariable Integer id) {
        log.info("查询区域：{}", id);
        ZooZoneVO zooZone = zooZoneService.getById(id);
        return Result.success(zooZone);
    }

    @Operation(summary = "修改区域信息")
    @PutMapping
    public Result update(@RequestBody ZooZoneDTO zooZoneDTO) {
        log.info("修改区域：{}", zooZoneDTO);
        zooZoneService.update(zooZoneDTO);
        return Result.success();
    }

    @Operation(summary = "分页查询园区区域")
    @GetMapping("/page")
    public Result<PageResult> pageQuery(ZooZoneQueryDTO zooZoneQueryDTO) {
        log.info("分页查询参数：{}", zooZoneQueryDTO);
        PageResult result=zooZoneService.pageQuery(zooZoneQueryDTO);
        return Result.success(result);
    }

    /**
     * 获取全部区域
     */
    @Operation(summary = "获取全部区域")
    @GetMapping("/list")
    public Result<List<ZooZone>> list() {
        log.info("获取全部区域");
        return Result.success(zooZoneService.list());
    }
}