package com.zoo.controller.admin;

import com.zoo.model.dto.KnowledgeDocDTO;
import com.zoo.model.dto.KnowledgeDocQueryDTO;
import com.zoo.model.vo.KnowledgeDocVO;
import com.zoo.result.PageResult;
import com.zoo.result.Result;
import com.zoo.service.KnowledgeDocService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "知识库文档管理")
@RestController
@RequestMapping("/admin/knowledge/doc")
@Slf4j
public class KnowledgeDocController {

    @Autowired
    private KnowledgeDocService knowledgeDocService;

    @Operation(summary = "新增知识库文档")
    @PostMapping
    public Result add(@RequestBody KnowledgeDocDTO knowledgeDocDTO) {
        log.info("新增知识库文档：{}", knowledgeDocDTO);
        knowledgeDocService.add(knowledgeDocDTO);
        return Result.success();
    }

    @Operation(summary = "根据 ID 逻辑删除知识库文档")
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        log.info("删除知识库文档：{}", id);
        knowledgeDocService.deleteById(id);
        return Result.success();
    }

    @Operation(summary = "根据 ID 查询知识库文档详情")
    @GetMapping("/{id}")
    public Result<KnowledgeDocVO> getById(@PathVariable Long id) {
        log.info("查询知识库文档详情：{}", id);
        KnowledgeDocVO vo = knowledgeDocService.getById(id);
        return Result.success(vo);
    }

    @Operation(summary = "修改知识库文档")
    @PutMapping
    public Result update(@RequestBody KnowledgeDocDTO knowledgeDocDTO) {
        log.info("修改知识库文档：{}", knowledgeDocDTO);
        knowledgeDocService.update(knowledgeDocDTO);
        return Result.success();
    }

    @Operation(summary = "分页查询知识库文档")
    @GetMapping("/page")
    public Result<PageResult> pageQuery(KnowledgeDocQueryDTO queryDTO) {
        log.info("知识库文档分页查询参数：{}", queryDTO);
        PageResult result = knowledgeDocService.pageQuery(queryDTO);
        return Result.success(result);
    }
}

