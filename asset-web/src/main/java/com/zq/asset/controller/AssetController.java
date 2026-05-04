package com.zq.asset.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.asset.common.result.Result;
import com.zq.asset.dto.AssetDTO;
import com.zq.asset.dto.AssetQueryDTO;
import com.zq.asset.dto.AssetReturnDTO;
import com.zq.asset.entity.Asset;
import com.zq.asset.entity.AssetAssignment;
import com.zq.asset.service.AssetAssignmentService;
import com.zq.asset.service.AssetService;
import com.zq.asset.service.ExcelExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "资产管理")
@RestController
@RequestMapping("/api/assets")
@RequiredArgsConstructor
public class AssetController {

    private final AssetService assetService;
    private final AssetAssignmentService assignmentService;
    private final ExcelExportService excelExportService;

    @Operation(summary = "资产入库")
    @PostMapping
    public Result<Asset> createAsset(@Valid @RequestBody AssetDTO dto) {
        Asset asset = assetService.createAsset(dto);
        return Result.success(asset);
    }

    @Operation(summary = "更新资产信息")
    @PutMapping("/{id}")
    public Result<Asset> updateAsset(
            @PathVariable Long id,
            @Valid @RequestBody AssetDTO dto) {
        Asset asset = assetService.updateAsset(id, dto);
        return Result.success(asset);
    }

    @Operation(summary = "获取资产详情")
    @GetMapping("/{id}")
    public Result<Asset> getAsset(@PathVariable Long id) {
        Asset asset = assetService.getAssetById(id);
        return Result.success(asset);
    }

    @Operation(summary = "资产台账（多条件筛选）")
    @GetMapping
    public Result<Page<Asset>> queryAssets(AssetQueryDTO query) {
        Page<Asset> page = assetService.queryAssets(query);
        return Result.success(page);
    }

    @Operation(summary = "我的在用资产")
    @GetMapping("/mine")
    public Result<List<AssetAssignment>> getMyAssets(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        List<AssetAssignment> assignments = assignmentService.getMyAssignments(userId);
        return Result.success(assignments);
    }

    @Operation(summary = "归还资产")
    @PostMapping("/{id}/return")
    public Result<Void> returnAsset(
            @PathVariable Long id,
            @Valid @RequestBody AssetReturnDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        assetService.returnAsset(id, dto, userId);
        return Result.success();
    }

    @Operation(summary = "获取资产二维码")
    @GetMapping("/{id}/qrcode")
    public ResponseEntity<byte[]> getAssetQRCode(@PathVariable Long id) {
        byte[] qrCode = assetService.getAssetQRCode(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=qrcode-" + id + ".png")
                .contentType(MediaType.IMAGE_PNG)
                .body(qrCode);
    }

    @Operation(summary = "资产报废")
    @PutMapping("/{id}/scrap")
    public Result<Void> scrapAsset(
            @PathVariable Long id,
            @RequestBody(required = false) String reason,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        assetService.scrapAsset(id, reason != null ? reason : "", userId);
        return Result.success();
    }

    @Operation(summary = "导出台账 Excel")
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportAssets(AssetQueryDTO query) {
        byte[] excelData = excelExportService.exportAssets(query);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=assets.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(excelData);
    }

    private Long getUserId(UserDetails userDetails) {
        return 1L;
    }
}
