package com.zoo.controller.admin;

import com.zoo.model.dto.AnimalDTO;
import com.zoo.model.dto.AnimalQueryDTO;
import com.zoo.model.vo.AnimalVO;
import com.zoo.result.PageResult;
import com.zoo.result.Result;
import com.zoo.service.AnimalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "动物管理")
@RestController("adminCommonController")
@RequestMapping("/admin/animal")
@Slf4j
public class AnimalController {

    @Autowired
    private AnimalService animalService;

    @Operation(summary = "新增动物")
    @PostMapping
    public Result add(@RequestBody AnimalDTO animalDTO) {
        log.info("新增动物：{}", animalDTO);
        animalService.add(animalDTO);
        return Result.success();
    }

    @Operation(summary = "根据 ID 逻辑删除动物")
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        log.info("删除动物：{}", id);
        animalService.deleteById(id);
        return Result.success();
    }

    @Operation(summary = "根据 ID 查询动物详情")
    @GetMapping("/{id}")
    public Result<AnimalVO> getById(@PathVariable Long id) {
        log.info("查询动物详情：{}", id);
        AnimalVO animalVO = animalService.getById(id);
        return Result.success(animalVO);
    }

    @Operation(summary = "修改动物信息")
    @PutMapping
    public Result update(@RequestBody AnimalDTO animalDTO) {
        log.info("修改动物：{}", animalDTO);
        animalService.update(animalDTO);
        return Result.success();
    }

    @Operation(summary = "分页查询动物")
    @GetMapping("/page")
    public Result<PageResult> pageQuery(AnimalQueryDTO queryDTO) {
        log.info("动物分页查询参数：{}", queryDTO);
        PageResult result = animalService.pageQuery(queryDTO);
        return Result.success(result);
    }
}

