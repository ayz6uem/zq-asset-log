package com.zq.asset.controller;

import com.zq.asset.common.result.Result;
import com.zq.asset.dto.MaintenanceCreateDTO;
import com.zq.asset.entity.AssetMaintenance;
import com.zq.asset.service.MaintenanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "维保管理")
@RestController
@RequestMapping("/api/assets/{assetId}/maintenance")
@RequiredArgsConstructor
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    @Operation(summary = "创建维保记录")
    @PostMapping
    public Result<AssetMaintenance> createMaintenance(
            @PathVariable Long assetId,
            @Valid @RequestBody MaintenanceCreateDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        dto.setAssetId(assetId);
        Long creatorId = getUserId(userDetails);
        AssetMaintenance maintenance = maintenanceService.createMaintenance(dto, creatorId);
        return Result.success(maintenance);
    }

    @Operation(summary = "开始维保")
    @PutMapping("/{id}/start")
    public Result<AssetMaintenance> startMaintenance(
            @PathVariable Long assetId,
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long operatorId = getUserId(userDetails);
        AssetMaintenance maintenance = maintenanceService.startMaintenance(id, operatorId);
        return Result.success(maintenance);
    }

    @Operation(summary = "完成维保")
    @PutMapping("/{id}/complete")
    public Result<AssetMaintenance> completeMaintenance(
            @PathVariable Long assetId,
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long operatorId = getUserId(userDetails);
        AssetMaintenance maintenance = maintenanceService.completeMaintenance(id, operatorId);
        return Result.success(maintenance);
    }

    @Operation(summary = "获取资产维保记录列表")
    @GetMapping
    public Result<List<AssetMaintenance>> getMaintenanceByAsset(@PathVariable Long assetId) {
        List<AssetMaintenance> maintenances = maintenanceService.getMaintenanceByAsset(assetId);
        return Result.success(maintenances);
    }

    @Operation(summary = "获取维保记录详情")
    @GetMapping("/{id}")
    public Result<AssetMaintenance> getMaintenance(
            @PathVariable Long assetId,
            @PathVariable Long id) {
        AssetMaintenance maintenance = maintenanceService.getMaintenanceById(id);
        return Result.success(maintenance);
    }

    private Long getUserId(UserDetails userDetails) {
        return 1L;
    }
}
