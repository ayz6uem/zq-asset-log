package com.zq.asset.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.asset.common.exception.BusinessException;
import com.zq.asset.common.exception.ErrorCode;
import com.zq.asset.common.util.AssetCodeGenerator;
import com.zq.asset.common.util.DepreciationCalculator;
import com.zq.asset.common.util.QRCodeUtil;
import com.zq.asset.dto.AssetDTO;
import com.zq.asset.dto.AssetQueryDTO;
import com.zq.asset.dto.AssetReturnDTO;
import com.zq.asset.entity.Asset;
import com.zq.asset.entity.AssetAssignment;
import com.zq.asset.entity.AssetCategory;
import com.zq.asset.entity.AssetMaintenance;
import com.zq.asset.enums.AssetCondition;
import com.zq.asset.enums.AssetStatus;
import com.zq.asset.enums.AssignmentStatus;
import com.zq.asset.enums.MaintenanceStatus;
import com.zq.asset.enums.MaintenanceType;
import com.zq.asset.mapper.AssetAssignmentMapper;
import com.zq.asset.mapper.AssetCategoryMapper;
import com.zq.asset.mapper.AssetMaintenanceMapper;
import com.zq.asset.mapper.AssetMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssetService {

    private final AssetMapper assetMapper;
    private final AssetCategoryMapper categoryMapper;
    private final AssetAssignmentMapper assignmentMapper;
    private final AssetMaintenanceMapper maintenanceMapper;

    @Transactional
    public Asset createAsset(AssetDTO dto) {
        AssetCategory category = categoryMapper.selectById(dto.getCategoryId());
        if (category == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "资产类别不存在");
        }

        int year = dto.getPurchaseDate().getYear();
        int sequence = assetMapper.findMaxSequenceByCategoryAndYear(category.getCategoryCode(), year)
                .map(s -> s + 1)
                .orElse(1);

        String assetCode = AssetCodeGenerator.generateFromDate(
                category.getCategoryCode(), dto.getPurchaseDate(), sequence);

        Asset asset = new Asset();
        asset.setAssetCode(assetCode);
        asset.setName(dto.getName());
        asset.setCategoryId(dto.getCategoryId());
        asset.setBrand(dto.getBrand());
        asset.setModel(dto.getModel());
        asset.setSerialNumber(dto.getSerialNumber());
        asset.setSpecification(dto.getSpecification());
        asset.setPurchaseDate(dto.getPurchaseDate());
        asset.setPurchasePrice(dto.getPurchasePrice());
        asset.setCurrentValue(dto.getPurchasePrice());
        asset.setWarrantyExpiry(dto.getWarrantyExpiry());
        asset.setStatus(AssetStatus.IN_STOCK);
        asset.setLocation(dto.getLocation());
        asset.setCreatedAt(LocalDateTime.now());
        asset.setUpdatedAt(LocalDateTime.now());

        assetMapper.insert(asset);

        byte[] qrCode = QRCodeUtil.generateAssetQRCode(assetCode, asset.getName(), asset.getId());
        asset.setQrCode(qrCode);
        assetMapper.updateById(asset);

        log.info("Asset created: {}", assetCode);
        return asset;
    }

    @Transactional
    public Asset updateAsset(Long id, AssetDTO dto) {
        Asset asset = assetMapper.selectById(id);
        if (asset == null) {
            throw new BusinessException(ErrorCode.ASSET_NOT_FOUND);
        }

        asset.setName(dto.getName());
        asset.setBrand(dto.getBrand());
        asset.setModel(dto.getModel());
        asset.setSerialNumber(dto.getSerialNumber());
        asset.setSpecification(dto.getSpecification());
        asset.setWarrantyExpiry(dto.getWarrantyExpiry());
        asset.setLocation(dto.getLocation());
        asset.setUpdatedAt(LocalDateTime.now());

        assetMapper.updateById(asset);
        return asset;
    }

    public Page<Asset> queryAssets(AssetQueryDTO query) {
        LambdaQueryWrapper<Asset> wrapper = new LambdaQueryWrapper<>();

        if (query.getAssetCode() != null && !query.getAssetCode().isEmpty()) {
            wrapper.like(Asset::getAssetCode, query.getAssetCode());
        }
        if (query.getName() != null && !query.getName().isEmpty()) {
            wrapper.like(Asset::getName, query.getName());
        }
        if (query.getCategoryId() != null) {
            wrapper.eq(Asset::getCategoryId, query.getCategoryId());
        }
        if (query.getStatus() != null) {
            wrapper.eq(Asset::getStatus, query.getStatus());
        }
        if (query.getPurchaseDateStart() != null) {
            wrapper.ge(Asset::getPurchaseDate, query.getPurchaseDateStart());
        }
        if (query.getPurchaseDateEnd() != null) {
            wrapper.le(Asset::getPurchaseDate, query.getPurchaseDateEnd());
        }

        wrapper.orderByDesc(Asset::getCreatedAt);

        long current = query.getCurrent() != null ? query.getCurrent() : 1;
        long size = query.getSize() != null ? query.getSize() : 10;

        return assetMapper.selectPage(new Page<>(current, size), wrapper);
    }

    public Asset getAssetById(Long id) {
        return assetMapper.selectById(id);
    }

    public byte[] getAssetQRCode(Long id) {
        Asset asset = assetMapper.selectById(id);
        if (asset == null) {
            throw new BusinessException(ErrorCode.ASSET_NOT_FOUND);
        }

        if (asset.getQrCode() != null) {
            return asset.getQrCode();
        }

        byte[] qrCode = QRCodeUtil.generateAssetQRCode(asset.getAssetCode(), asset.getName(), asset.getId());
        asset.setQrCode(qrCode);
        assetMapper.updateById(asset);
        return qrCode;
    }

    @Transactional
    public void returnAsset(Long id, AssetReturnDTO dto, Long userId) {
        Asset asset = assetMapper.selectById(id);
        if (asset == null) {
            throw new BusinessException(ErrorCode.ASSET_NOT_FOUND);
        }

        if (asset.getStatus() != AssetStatus.IN_USE) {
            throw new BusinessException(ErrorCode.ASSET_NOT_AVAILABLE.getCode(), "资产不在使用中");
        }

        AssetAssignment assignment = assignmentMapper.findActiveByAssetId(id);
        if (assignment == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "找不到有效的领用记录");
        }

        assignment.setStatus(AssignmentStatus.RETURNED);
        assignment.setConditionOnReturn(dto.getConditionOnReturn());
        assignment.setReturnRemark(dto.getReturnRemark());
        assignment.setActualReturnAt(LocalDateTime.now());
        assignment.setUpdatedAt(LocalDateTime.now());
        assignmentMapper.updateById(assignment);

        asset.setStatus(AssetStatus.IN_STOCK);
        asset.setUpdatedAt(LocalDateTime.now());
        assetMapper.updateById(asset);

        if (dto.getConditionOnReturn() != null && dto.getConditionOnReturn().needsMaintenance()) {
            AssetMaintenance maintenance = new AssetMaintenance();
            maintenance.setAssetId(id);
            maintenance.setType(MaintenanceType.REPAIR);
            maintenance.setDescription("归还时状态为：" + dto.getConditionOnReturn().getDescription() +
                    (dto.getReturnRemark() != null ? "，备注：" + dto.getReturnRemark() : ""));
            maintenance.setStatus(MaintenanceStatus.PLANNING);
            maintenance.setCreatedAt(LocalDateTime.now());
            maintenance.setUpdatedAt(LocalDateTime.now());
            maintenanceMapper.insert(maintenance);

            log.info("Asset {} needs maintenance, maintenance record created", id);
        }

        log.info("Asset {} returned by user {}", id, userId);
    }

    @Transactional
    public void scrapAsset(Long id, String reason, Long userId) {
        Asset asset = assetMapper.selectById(id);
        if (asset == null) {
            throw new BusinessException(ErrorCode.ASSET_NOT_FOUND);
        }

        if (asset.getStatus() == AssetStatus.SCRAPPED) {
            throw new BusinessException(ErrorCode.ASSET_SCRAPPED);
        }

        if (asset.getStatus() == AssetStatus.IN_USE) {
            AssetAssignment assignment = assignmentMapper.findActiveByAssetId(id);
            if (assignment != null) {
                assignment.setStatus(AssignmentStatus.RETURNED);
                assignment.setActualReturnAt(LocalDateTime.now());
                assignment.setUpdatedAt(LocalDateTime.now());
                assignmentMapper.updateById(assignment);
            }
        }

        asset.setStatus(AssetStatus.SCRAPPED);
        asset.setUpdatedAt(LocalDateTime.now());
        assetMapper.updateById(asset);

        log.info("Asset {} scrapped by user {}, reason: {}", id, userId, reason);
    }

    public BigDecimal calculateCurrentValue(Asset asset, LocalDate currentDate) {
        if (asset.getCategoryId() == null) {
            return asset.getCurrentValue();
        }

        AssetCategory category = categoryMapper.selectById(asset.getCategoryId());
        if (category == null || category.getDepreciationYears() == null || category.getDepreciationYears() <= 0) {
            return asset.getCurrentValue();
        }

        return DepreciationCalculator.calculateCurrentValue(
                asset.getPurchasePrice(),
                asset.getPurchaseDate(),
                category.getDepreciationYears(),
                currentDate
        );
    }

    @Transactional
    public void updateDepreciation() {
        LocalDate today = LocalDate.now();
        var assets = assetMapper.selectList(
                new LambdaQueryWrapper<Asset>()
                        .in(Asset::getStatus, AssetStatus.IN_STOCK, AssetStatus.IN_USE)
        );

        for (Asset asset : assets) {
            BigDecimal currentValue = calculateCurrentValue(asset, today);
            if (currentValue.compareTo(asset.getCurrentValue()) != 0) {
                asset.setCurrentValue(currentValue);
                asset.setUpdatedAt(LocalDateTime.now());
                assetMapper.updateById(asset);
            }
        }

        log.info("Depreciation updated for {} assets", assets.size());
    }
}
