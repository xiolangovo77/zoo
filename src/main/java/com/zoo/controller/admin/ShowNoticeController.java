package com.zoo.controller.admin;

import com.zoo.model.dto.ShowNoticeDTO;
import com.zoo.model.dto.ShowNoticeQueryDTO;
import com.zoo.model.vo.ShowNoticeVO;
import com.zoo.result.PageResult;
import com.zoo.result.Result;
import com.zoo.service.ShowNoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "演出及园区通知管理")
@RestController
@RequestMapping("/admin/show/notice")
@Slf4j
public class ShowNoticeController {

    @Autowired
    private ShowNoticeService showNoticeService;

    @Operation(summary = "新增通知")
    @PostMapping
    public Result add(@RequestBody ShowNoticeDTO dto) {
        log.info("新增通知：{}", dto);
        showNoticeService.add(dto);
        return Result.success();
    }

    @Operation(summary = "根据 ID 逻辑删除通知")
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        log.info("删除通知：{}", id);
        showNoticeService.deleteById(id);
        return Result.success();
    }

    @Operation(summary = "根据 ID 查询通知详情")
    @GetMapping("/{id}")
    public Result<ShowNoticeVO> getById(@PathVariable Long id) {
        log.info("查询通知详情：{}", id);
        ShowNoticeVO vo = showNoticeService.getById(id);
        return Result.success(vo);
    }

    @Operation(summary = "修改通知")
    @PutMapping
    public Result update(@RequestBody ShowNoticeDTO dto) {
        log.info("修改通知：{}", dto);
        showNoticeService.update(dto);
        return Result.success();
    }

    @Operation(summary = "分页查询通知")
    @GetMapping("/page")
    public Result<PageResult> pageQuery(ShowNoticeQueryDTO queryDTO) {
        log.info("通知分页查询参数：{}", queryDTO);
        PageResult result = showNoticeService.pageQuery(queryDTO);
        return Result.success(result);
    }
}

