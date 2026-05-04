package com.zq.asset.controller;

import com.zq.asset.common.result.Result;
import com.zq.asset.dto.InventoryCreateDTO;
import com.zq.asset.dto.InventoryRecordDTO;
import com.zq.asset.dto.InventoryReportDTO;
import com.zq.asset.entity.AssetInventory;
import com.zq.asset.entity.AssetInventoryRecord;
import com.zq.asset.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "资产盘点管理")
@RestController
@RequestMapping("/api/inventories")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @Operation(summary = "创建盘点任务")
    @PostMapping
    public Result<AssetInventory> createInventory(
            @Valid @RequestBody InventoryCreateDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long creatorId = getUserId(userDetails);
        AssetInventory inventory = inventoryService.createInventory(dto, creatorId);
        return Result.success(inventory);
    }

    @Operation(summary = "开始盘点")
    @PutMapping("/{id}/start")
    public Result<AssetInventory> startInventory(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long operatorId = getUserId(userDetails);
        AssetInventory inventory = inventoryService.startInventory(id, operatorId);
        return Result.success(inventory);
    }

    @Operation(summary = "完成盘点")
    @PutMapping("/{id}/complete")
    public Result<AssetInventory> completeInventory(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long operatorId = getUserId(userDetails);
        AssetInventory inventory = inventoryService.completeInventory(id, operatorId);
        return Result.success(inventory);
    }

    @Operation(summary = "录入盘点结果")
    @PostMapping("/{id}/records")
    public Result<AssetInventoryRecord> addInventoryRecord(
            @PathVariable Long id,
            @Valid @RequestBody InventoryRecordDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long checkerId = getUserId(userDetails);
        AssetInventoryRecord record = inventoryService.addInventoryRecord(id, dto, checkerId);
        return Result.success(record);
    }

    @Operation(summary = "获取盘点详情")
    @GetMapping("/{id}")
    public Result<AssetInventory> getInventory(@PathVariable Long id) {
        AssetInventory inventory = inventoryService.getInventoryById(id);
        return Result.success(inventory);
    }

    @Operation(summary = "获取盘点记录列表")
    @GetMapping("/{id}/records")
    public Result<List<AssetInventoryRecord>> getInventoryRecords(@PathVariable Long id) {
        List<AssetInventoryRecord> records = inventoryService.getInventoryRecords(id);
        return Result.success(records);
    }

    @Operation(summary = "生成盘点差异报告")
    @GetMapping("/{id}/report")
    public Result<InventoryReportDTO> getInventoryReport(@PathVariable Long id) {
        InventoryReportDTO report = inventoryService.generateReport(id);
        return Result.success(report);
    }

    private Long getUserId(UserDetails userDetails) {
        return 1L;
    }
}
