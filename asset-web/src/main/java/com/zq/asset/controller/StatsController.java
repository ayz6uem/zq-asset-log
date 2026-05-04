package com.zq.asset.controller;

import com.zq.asset.common.result.Result;
import com.zq.asset.dto.StatsOverviewDTO;
import com.zq.asset.service.StatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "统计仪表盘")
@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    @Operation(summary = "统计概览")
    @GetMapping("/overview")
    public Result<StatsOverviewDTO> getOverview() {
        StatsOverviewDTO overview = statsService.getOverview();
        return Result.success(overview);
    }
}
