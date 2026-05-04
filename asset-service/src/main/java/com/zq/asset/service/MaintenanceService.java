package com.zq.asset.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zq.asset.common.exception.BusinessException;
import com.zq.asset.common.exception.ErrorCode;
import com.zq.asset.dto.MaintenanceCreateDTO;
import com.zq.asset.entity.Asset;
import com.zq.asset.entity.AssetMaintenance;
import com.zq.asset.enums.AssetStatus;
import com.zq.asset.enums.MaintenanceStatus;
import com.zq.asset.mapper.AssetMaintenanceMapper;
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
public class MaintenanceService {

    private final AssetMaintenanceMapper maintenanceMapper;
    private final AssetMapper assetMapper;

    @Transactional
    public AssetMaintenance createMaintenance(MaintenanceCreateDTO dto, Long creatorId) {
        Asset asset = assetMapper.selectById(dto.getAssetId());
        if (asset == null) {
            throw new BusinessException(ErrorCode.ASSET_NOT_FOUND);
        }

        AssetMaintenance maintenance = new AssetMaintenance();
        maintenance.setAssetId(dto.getAssetId());
        maintenance.setType(dto.getType());
        maintenance.setDescription(dto.getDescription());
        maintenance.setVendor(dto.getVendor());
        maintenance.setCost(dto.getCost());
        maintenance.setStartDate(dto.getStartDate() != null ? dto.getStartDate() : LocalDate.now());
        maintenance.setEndDate(dto.getEndDate());
        maintenance.setStatus(MaintenanceStatus.PLANNING);
        maintenance.setCreatedAt(LocalDateTime.now());
        maintenance.setUpdatedAt(LocalDateTime.now());

        maintenanceMapper.insert(maintenance);

        asset.setStatus(AssetStatus.REPAIRING);
        asset.setUpdatedAt(LocalDateTime.now());
        assetMapper.updateById(asset);

        log.info("Maintenance created for asset: {}, type: {}", dto.getAssetId(), dto.getType());
        return maintenance;
    }

    @Transactional
    public AssetMaintenance startMaintenance(Long id, Long operatorId) {
        AssetMaintenance maintenance = maintenanceMapper.selectById(id);
        if (maintenance == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        if (maintenance.getStatus() != MaintenanceStatus.PLANNING) {
            throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "维保任务不在计划状态");
        }

        maintenance.setStatus(MaintenanceStatus.IN_PROGRESS);
        maintenance.setUpdatedAt(LocalDateTime.now());

        maintenanceMapper.updateById(maintenance);
        log.info("Maintenance started: {}", id);
        return maintenance;
    }

    @Transactional
    public AssetMaintenance completeMaintenance(Long id, Long operatorId) {
        AssetMaintenance maintenance = maintenanceMapper.selectById(id);
        if (maintenance == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        if (maintenance.getStatus() != MaintenanceStatus.IN_PROGRESS) {
            throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "维保任务不在进行中");
        }

        maintenance.setStatus(MaintenanceStatus.COMPLETED);
        maintenance.setEndDate(LocalDate.now());
        maintenance.setUpdatedAt(LocalDateTime.now());

        maintenanceMapper.updateById(maintenance);

        Asset asset = assetMapper.selectById(maintenance.getAssetId());
        if (asset != null) {
            asset.setStatus(AssetStatus.IN_STOCK);
            asset.setUpdatedAt(LocalDateTime.now());
            assetMapper.updateById(asset);
        }

        log.info("Maintenance completed: {}", id);
        return maintenance;
    }

    public List<AssetMaintenance> getMaintenanceByAsset(Long assetId) {
        return maintenanceMapper.selectList(
                new LambdaQueryWrapper<AssetMaintenance>()
                        .eq(AssetMaintenance::getAssetId, assetId)
                        .orderByDesc(AssetMaintenance::getCreatedAt)
        );
    }

    public AssetMaintenance getMaintenanceById(Long id) {
        return maintenanceMapper.selectById(id);
    }
}
