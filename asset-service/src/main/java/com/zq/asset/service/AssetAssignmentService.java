package com.zq.asset.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zq.asset.entity.Asset;
import com.zq.asset.entity.AssetAssignment;
import com.zq.asset.enums.AssetStatus;
import com.zq.asset.enums.AssignmentStatus;
import com.zq.asset.mapper.AssetAssignmentMapper;
import com.zq.asset.mapper.AssetMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssetAssignmentService {

    private final AssetAssignmentMapper assignmentMapper;
    private final AssetMapper assetMapper;

    public List<AssetAssignment> getMyAssignments(Long userId) {
        return assignmentMapper.selectList(
                new LambdaQueryWrapper<AssetAssignment>()
                        .eq(AssetAssignment::getUserId, userId)
                        .eq(AssetAssignment::getStatus, AssignmentStatus.ACTIVE)
                        .orderByDesc(AssetAssignment::getAssignedAt)
        );
    }

    public AssetAssignment getAssignmentById(Long id) {
        return assignmentMapper.selectById(id);
    }

    @Transactional
    public void checkOverdueAssignments() {
        LocalDate today = LocalDate.now();
        List<AssetAssignment> overdueAssignments = assignmentMapper.findOverdueAssignments(today);

        for (AssetAssignment assignment : overdueAssignments) {
            assignment.setStatus(AssignmentStatus.OVERDUE);
            assignment.setUpdatedAt(LocalDateTime.now());
            assignmentMapper.updateById(assignment);

            log.warn("Assignment {} is overdue, user: {}, asset: {}",
                    assignment.getId(), assignment.getUserId(), assignment.getAssetId());
        }

        if (!overdueAssignments.isEmpty()) {
            log.info("Marked {} overdue assignments", overdueAssignments.size());
        }
    }

    public long countActiveByUser(Long userId) {
        return assignmentMapper.selectCount(
                new LambdaQueryWrapper<AssetAssignment>()
                        .eq(AssetAssignment::getUserId, userId)
                        .eq(AssetAssignment::getStatus, AssignmentStatus.ACTIVE)
        );
    }

    public List<AssetAssignment> getOverdueAssignments() {
        return assignmentMapper.selectList(
                new LambdaQueryWrapper<AssetAssignment>()
                        .eq(AssetAssignment::getStatus, AssignmentStatus.OVERDUE)
                        .orderByAsc(AssetAssignment::getExpectedReturnAt)
        );
    }
}
