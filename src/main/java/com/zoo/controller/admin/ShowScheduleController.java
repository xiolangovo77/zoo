package com.zoo.controller.admin;

import com.zoo.model.dto.ShowScheduleDTO;
import com.zoo.model.dto.ShowScheduleQueryDTO;
import com.zoo.model.vo.ShowScheduleVO;
import com.zoo.result.PageResult;
import com.zoo.result.Result;
import com.zoo.service.ShowScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "演出日程管理")
@RestController
@RequestMapping("/admin/show/schedule")
@Slf4j
public class ShowScheduleController {

    @Autowired
    private ShowScheduleService showScheduleService;

    @Operation(summary = "新增演出日程")
    @PostMapping
    public Result add(@RequestBody ShowScheduleDTO dto) {
        log.info("新增演出日程：{}", dto);
        showScheduleService.add(dto);
        return Result.success();
    }

    @Operation(summary = "根据 ID 逻辑删除演出日程")
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        log.info("删除演出日程：{}", id);
        showScheduleService.deleteById(id);
        return Result.success();
    }

    @Operation(summary = "根据 ID 查询演出日程详情")
    @GetMapping("/{id}")
    public Result<ShowScheduleVO> getById(@PathVariable Long id) {
        log.info("查询演出日程详情：{}", id);
        ShowScheduleVO vo = showScheduleService.getById(id);
        return Result.success(vo);
    }

    @Operation(summary = "修改演出日程")
    @PutMapping
    public Result update(@RequestBody ShowScheduleDTO dto) {
        log.info("修改演出日程：{}", dto);
        showScheduleService.update(dto);
        return Result.success();
    }

    @Operation(summary = "分页查询演出日程")
    @GetMapping("/page")
    public Result<PageResult> pageQuery(ShowScheduleQueryDTO queryDTO) {
        log.info("演出日程分页查询参数：{}", queryDTO);
        PageResult result = showScheduleService.pageQuery(queryDTO);
        return Result.success(result);
    }
}

