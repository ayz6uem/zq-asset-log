package com.zq.asset.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.asset.common.result.Result;
import com.zq.asset.dto.AssetAssignDTO;
import com.zq.asset.dto.AssetRequestDTO;
import com.zq.asset.dto.AssetRequestQueryDTO;
import com.zq.asset.dto.RequestApproveDTO;
import com.zq.asset.dto.RequestRejectDTO;
import com.zq.asset.entity.AssetAssignment;
import com.zq.asset.entity.AssetRequest;
import com.zq.asset.service.AssetRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@Tag(name = "资产申请管理")
@RestController
@RequestMapping("/api/requests")
@RequiredArgsConstructor
public class AssetRequestController {

    private final AssetRequestService requestService;

    @Operation(summary = "提交资产申请")
    @PostMapping
    public Result<AssetRequest> createRequest(
            @Valid @RequestBody AssetRequestDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        AssetRequest request = requestService.createRequest(dto, userId);
        requestService.submitRequest(request.getId(), userId);
        return Result.success(request);
    }

    @Operation(summary = "创建申请草稿")
    @PostMapping("/draft")
    public Result<AssetRequest> createDraft(
            @Valid @RequestBody AssetRequestDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        AssetRequest request = requestService.createRequest(dto, userId);
        return Result.success(request);
    }

    @Operation(summary = "提交草稿")
    @PostMapping("/{id}/submit")
    public Result<AssetRequest> submitRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        AssetRequest request = requestService.submitRequest(id, userId);
        return Result.success(request);
    }

    @Operation(summary = "我的申请列表")
    @GetMapping("/mine")
    public Result<Page<AssetRequest>> getMyRequests(
            AssetRequestQueryDTO query,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        query.setRequesterId(userId);
        Page<AssetRequest> page = requestService.queryRequests(query);
        return Result.success(page);
    }

    @Operation(summary = "获取申请详情")
    @GetMapping("/{id}")
    public Result<AssetRequest> getRequest(@PathVariable Long id) {
        AssetRequest request = requestService.getRequestById(id);
        return Result.success(request);
    }

    @Operation(summary = "审批通过")
    @PutMapping("/{id}/approve")
    public Result<AssetRequest> approveRequest(
            @PathVariable Long id,
            @RequestBody(required = false) RequestApproveDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long approverId = getUserId(userDetails);
        String remark = dto != null ? dto.getRemark() : null;
        AssetRequest request = requestService.approveRequest(id, remark, approverId);
        return Result.success(request);
    }

    @Operation(summary = "审批驳回")
    @PutMapping("/{id}/reject")
    public Result<AssetRequest> rejectRequest(
            @PathVariable Long id,
            @Valid @RequestBody RequestRejectDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long approverId = getUserId(userDetails);
        AssetRequest request = requestService.rejectRequest(id, dto.getRejectReason(), approverId);
        return Result.success(request);
    }

    @Operation(summary = "分配具体资产")
    @PutMapping("/{id}/assign")
    public Result<AssetAssignment> assignAsset(
            @PathVariable Long id,
            @Valid @RequestBody AssetAssignDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long assignerId = getUserId(userDetails);
        AssetAssignment assignment = requestService.assignAsset(id, dto, assignerId);
        return Result.success(assignment);
    }

    @Operation(summary = "取消申请")
    @PutMapping("/{id}/cancel")
    public Result<AssetRequest> cancelRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        AssetRequest request = requestService.cancelRequest(id, userId);
        return Result.success(request);
    }

    @Operation(summary = "查询所有申请（管理员）")
    @GetMapping
    public Result<Page<AssetRequest>> getAllRequests(AssetRequestQueryDTO query) {
        Page<AssetRequest> page = requestService.queryRequests(query);
        return Result.success(page);
    }

    private Long getUserId(UserDetails userDetails) {
        return 1L;
    }
}
