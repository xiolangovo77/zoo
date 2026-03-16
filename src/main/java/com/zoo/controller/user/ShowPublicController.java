package com.zoo.controller.user;

import com.zoo.model.vo.ShowNoticeVO;
import com.zoo.model.vo.ShowScheduleVO;
import com.zoo.result.Result;
import com.zoo.service.ShowNoticeService;
import com.zoo.service.ShowScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Tag(name = "游客端演出与通知")
@RestController
@RequestMapping("/user/show")
@Slf4j
public class ShowPublicController {

    @Autowired
    private ShowScheduleService showScheduleService;

    @Autowired
    private ShowNoticeService showNoticeService;

    @Operation(summary = "获取指定日期演出日程（默认今天）")
    @GetMapping("/schedule")
    public Result<List<ShowScheduleVO>> listSchedule(LocalDate date) {
        LocalDate target = date != null ? date : LocalDate.now();
        log.info("查询演出日程，date={}", target);
        List<ShowScheduleVO> list = showScheduleService.listByDate(target);
        return Result.success(list);
    }

    @Operation(summary = "获取当前有效通知列表")
    @GetMapping("/notice/active")
    public Result<List<ShowNoticeVO>> listActiveNotices() {
        LocalDateTime now = LocalDateTime.now();
        log.info("查询当前有效通知，now={}", now);
        List<ShowNoticeVO> list = showNoticeService.listActive(now);
        return Result.success(list);
    }
}

