package com.zq.asset.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.asset.common.exception.BusinessException;
import com.zq.asset.common.exception.ErrorCode;
import com.zq.asset.common.util.RequestNoGenerator;
import com.zq.asset.dto.AssetAssignDTO;
import com.zq.asset.dto.AssetRequestDTO;
import com.zq.asset.dto.AssetRequestQueryDTO;
import com.zq.asset.entity.Asset;
import com.zq.asset.entity.AssetAssignment;
import com.zq.asset.entity.AssetRequest;
import com.zq.asset.entity.User;
import com.zq.asset.enums.AssetCondition;
import com.zq.asset.enums.AssetStatus;
import com.zq.asset.enums.AssignmentStatus;
import com.zq.asset.enums.RequestStatus;
import com.zq.asset.mapper.AssetAssignmentMapper;
import com.zq.asset.mapper.AssetMapper;
import com.zq.asset.mapper.AssetRequestMapper;
import com.zq.asset.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssetRequestService {

    private final AssetRequestMapper requestMapper;
    private final AssetMapper assetMapper;
    private final AssetAssignmentMapper assignmentMapper;
    private final UserMapper userMapper;

    @Transactional
    public AssetRequest createRequest(AssetRequestDTO dto, Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        AssetRequest request = new AssetRequest();
        request.setRequestNo(RequestNoGenerator.generate());
        request.setRequesterId(userId);
        request.setDepartmentId(user.getDepartmentId());
        request.setCategory(dto.getCategory());
        request.setPurpose(dto.getPurpose());
        request.setSpecification(dto.getSpecification());
        request.setStatus(RequestStatus.DRAFT);
        request.setCreatedAt(LocalDateTime.now());
        request.setUpdatedAt(LocalDateTime.now());

        requestMapper.insert(request);
        log.info("Asset request created: {}", request.getRequestNo());
        return request;
    }

    @Transactional
    public AssetRequest submitRequest(Long id, Long userId) {
        AssetRequest request = requestMapper.selectById(id);
        if (request == null) {
            throw new BusinessException(ErrorCode.REQUEST_NOT_FOUND);
        }

        if (!request.getRequesterId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "只能提交自己的申请");
        }

        if (request.getStatus() != RequestStatus.DRAFT) {
            throw new BusinessException(ErrorCode.REQUEST_INVALID_STATUS);
        }

        request.setStatus(RequestStatus.SUBMITTED);
        request.setSubmittedAt(LocalDateTime.now());
        request.setUpdatedAt(LocalDateTime.now());

        requestMapper.updateById(request);
        log.info("Asset request submitted: {}", request.getRequestNo());
        return request;
    }

    @Transactional
    public AssetRequest approveRequest(Long id, String remark, Long approverId) {
        AssetRequest request = requestMapper.selectById(id);
        if (request == null) {
            throw new BusinessException(ErrorCode.REQUEST_NOT_FOUND);
        }

        if (request.getStatus() != RequestStatus.SUBMITTED) {
            throw new BusinessException(ErrorCode.REQUEST_INVALID_STATUS);
        }

        request.setStatus(RequestStatus.APPROVED);
        request.setApproverId(approverId);
        request.setApprovedAt(LocalDateTime.now());
        request.setUpdatedAt(LocalDateTime.now());

        requestMapper.updateById(request);
        log.info("Asset request approved: {}, by approver: {}", request.getRequestNo(), approverId);
        return request;
    }

    @Transactional
    public AssetRequest rejectRequest(Long id, String rejectReason, Long approverId) {
        AssetRequest request = requestMapper.selectById(id);
        if (request == null) {
            throw new BusinessException(ErrorCode.REQUEST_NOT_FOUND);
        }

        if (request.getStatus() != RequestStatus.SUBMITTED) {
            throw new BusinessException(ErrorCode.REQUEST_INVALID_STATUS);
        }

        request.setStatus(RequestStatus.REJECTED);
        request.setApproverId(approverId);
        request.setRejectReason(rejectReason);
        request.setApprovedAt(LocalDateTime.now());
        request.setUpdatedAt(LocalDateTime.now());

        requestMapper.updateById(request);
        log.info("Asset request rejected: {}, by approver: {}, reason: {}",
                request.getRequestNo(), approverId, rejectReason);
        return request;
    }

    @Transactional
    public AssetAssignment assignAsset(Long requestId, AssetAssignDTO dto, Long assignerId) {
        AssetRequest request = requestMapper.selectById(requestId);
        if (request == null) {
            throw new BusinessException(ErrorCode.REQUEST_NOT_FOUND);
        }

        if (request.getStatus() != RequestStatus.APPROVED) {
            throw new BusinessException(ErrorCode.REQUEST_INVALID_STATUS.getCode(), "只能分配已通过的申请");
        }

        Asset asset = assetMapper.selectById(dto.getAssetId());
        if (asset == null) {
            throw new BusinessException(ErrorCode.ASSET_NOT_FOUND);
        }

        if (asset.getStatus() != AssetStatus.IN_STOCK) {
            throw new BusinessException(ErrorCode.ASSET_NOT_AVAILABLE.getCode(), "资产不在库中，无法分配");
        }

        if (asset.getStatus() == AssetStatus.SCRAPPED) {
            throw new BusinessException(ErrorCode.ASSET_SCRAPPED);
        }

        AssetAssignment assignment = new AssetAssignment();
        assignment.setAssetId(dto.getAssetId());
        assignment.setRequestId(requestId);
        assignment.setUserId(request.getRequesterId());
        assignment.setDepartmentId(request.getDepartmentId());
        assignment.setAssignedAt(LocalDateTime.now());
        assignment.setExpectedReturnAt(dto.getExpectedReturnAt());
        assignment.setStatus(AssignmentStatus.ACTIVE);
        assignment.setConditionOnAssign(dto.getConditionOnAssign() != null
                ? dto.getConditionOnAssign() : AssetCondition.GOOD);
        assignment.setCreatedAt(LocalDateTime.now());
        assignment.setUpdatedAt(LocalDateTime.now());

        assignmentMapper.insert(assignment);

        asset.setStatus(AssetStatus.IN_USE);
        asset.setUpdatedAt(LocalDateTime.now());
        assetMapper.updateById(asset);

        request.setStatus(RequestStatus.FULFILLED);
        request.setFulfilledAt(LocalDateTime.now());
        request.setUpdatedAt(LocalDateTime.now());
        requestMapper.updateById(request);

        log.info("Asset {} assigned to user {} for request {}",
                dto.getAssetId(), request.getRequesterId(), requestId);
        return assignment;
    }

    @Transactional
    public AssetRequest cancelRequest(Long id, Long userId) {
        AssetRequest request = requestMapper.selectById(id);
        if (request == null) {
            throw new BusinessException(ErrorCode.REQUEST_NOT_FOUND);
        }

        if (!request.getRequesterId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "只能取消自己的申请");
        }

        if (request.getStatus() != RequestStatus.DRAFT && request.getStatus() != RequestStatus.SUBMITTED) {
            throw new BusinessException(ErrorCode.REQUEST_INVALID_STATUS);
        }

        request.setStatus(RequestStatus.CANCELLED);
        request.setUpdatedAt(LocalDateTime.now());

        requestMapper.updateById(request);
        log.info("Asset request cancelled: {}", request.getRequestNo());
        return request;
    }

    public Page<AssetRequest> queryRequests(AssetRequestQueryDTO query) {
        LambdaQueryWrapper<AssetRequest> wrapper = new LambdaQueryWrapper<>();

        if (query.getRequesterId() != null) {
            wrapper.eq(AssetRequest::getRequesterId, query.getRequesterId());
        }
        if (query.getStatus() != null) {
            wrapper.eq(AssetRequest::getStatus, query.getStatus());
        }

        wrapper.orderByDesc(AssetRequest::getCreatedAt);

        long current = query.getCurrent() != null ? query.getCurrent() : 1;
        long size = query.getSize() != null ? query.getSize() : 10;

        return requestMapper.selectPage(new Page<>(current, size), wrapper);
    }

    public AssetRequest getRequestById(Long id) {
        return requestMapper.selectById(id);
    }
}
