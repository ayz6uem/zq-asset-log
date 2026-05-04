package com.zq.asset.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zq.asset.common.exception.BusinessException;
import com.zq.asset.common.exception.ErrorCode;
import com.zq.asset.common.util.RequestNoGenerator;
import com.zq.asset.dto.InventoryCreateDTO;
import com.zq.asset.dto.InventoryRecordDTO;
import com.zq.asset.dto.InventoryReportDTO;
import com.zq.asset.entity.Asset;
import com.zq.asset.entity.AssetInventory;
import com.zq.asset.entity.AssetInventoryRecord;
import com.zq.asset.enums.InventoryRecordStatus;
import com.zq.asset.enums.InventoryStatus;
import com.zq.asset.mapper.AssetInventoryMapper;
import com.zq.asset.mapper.AssetInventoryRecordMapper;
import com.zq.asset.mapper.AssetMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final AssetInventoryMapper inventoryMapper;
    private final AssetInventoryRecordMapper recordMapper;
    private final AssetMapper assetMapper;

    @Transactional
    public AssetInventory createInventory(InventoryCreateDTO dto, Long creatorId) {
        AssetInventory inventory = new AssetInventory();
        inventory.setInventoryNo(RequestNoGenerator.generateInventoryNo());
        inventory.setName(dto.getName());
        inventory.setStatus(InventoryStatus.PLANNING);
        inventory.setPlannedDate(dto.getPlannedDate());
        inventory.setCreatorId(creatorId);
        inventory.setRemark(dto.getRemark());
        inventory.setCreatedAt(LocalDateTime.now());
        inventory.setUpdatedAt(LocalDateTime.now());

        inventoryMapper.insert(inventory);
        log.info("Inventory created: {}", inventory.getInventoryNo());
        return inventory;
    }

    @Transactional
    public AssetInventory startInventory(Long id, Long operatorId) {
        AssetInventory inventory = inventoryMapper.selectById(id);
        if (inventory == null) {
            throw new BusinessException(ErrorCode.INVENTORY_NOT_FOUND);
        }

        if (inventory.getStatus() != InventoryStatus.PLANNING) {
            throw new BusinessException(ErrorCode.INVENTORY_NOT_IN_PROGRESS.getCode(), "盘点任务不在计划状态");
        }

        inventory.setStatus(InventoryStatus.IN_PROGRESS);
        inventory.setActualStartDate(java.time.LocalDate.now());
        inventory.setUpdatedAt(LocalDateTime.now());

        inventoryMapper.updateById(inventory);
        log.info("Inventory started: {}", inventory.getInventoryNo());
        return inventory;
    }

    @Transactional
    public AssetInventory completeInventory(Long id, Long operatorId) {
        AssetInventory inventory = inventoryMapper.selectById(id);
        if (inventory == null) {
            throw new BusinessException(ErrorCode.INVENTORY_NOT_FOUND);
        }

        if (inventory.getStatus() != InventoryStatus.IN_PROGRESS) {
            throw new BusinessException(ErrorCode.INVENTORY_NOT_IN_PROGRESS);
        }

        inventory.setStatus(InventoryStatus.COMPLETED);
        inventory.setActualEndDate(java.time.LocalDate.now());
        inventory.setUpdatedAt(LocalDateTime.now());

        inventoryMapper.updateById(inventory);
        log.info("Inventory completed: {}", inventory.getInventoryNo());
        return inventory;
    }

    @Transactional
    public AssetInventoryRecord addInventoryRecord(Long inventoryId, InventoryRecordDTO dto, Long checkerId) {
        AssetInventory inventory = inventoryMapper.selectById(inventoryId);
        if (inventory == null) {
            throw new BusinessException(ErrorCode.INVENTORY_NOT_FOUND);
        }

        if (inventory.getStatus() != InventoryStatus.IN_PROGRESS) {
            throw new BusinessException(ErrorCode.INVENTORY_NOT_IN_PROGRESS);
        }

        Asset asset = assetMapper.selectById(dto.getAssetId());
        if (asset == null) {
            throw new BusinessException(ErrorCode.ASSET_NOT_FOUND);
        }

        AssetInventoryRecord existing = recordMapper.selectOne(
                new LambdaQueryWrapper<AssetInventoryRecord>()
                        .eq(AssetInventoryRecord::getInventoryId, inventoryId)
                        .eq(AssetInventoryRecord::getAssetId, dto.getAssetId())
        );

        if (existing != null) {
            existing.setActualLocation(dto.getActualLocation());
            existing.setStatus(dto.getStatus());
            existing.setRemark(dto.getRemark());
            existing.setCheckerId(checkerId);
            existing.setCheckedAt(LocalDateTime.now());
            existing.setUpdatedAt(LocalDateTime.now());
            recordMapper.updateById(existing);
            return existing;
        }

        AssetInventoryRecord record = new AssetInventoryRecord();
        record.setInventoryId(inventoryId);
        record.setAssetId(dto.getAssetId());
        record.setExpectedLocation(asset.getLocation());
        record.setActualLocation(dto.getActualLocation());
        record.setStatus(dto.getStatus());
        record.setRemark(dto.getRemark());
        record.setCheckerId(checkerId);
        record.setCheckedAt(LocalDateTime.now());
        record.setCreatedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());

        recordMapper.insert(record);
        return record;
    }

    public InventoryReportDTO generateReport(Long inventoryId) {
        AssetInventory inventory = inventoryMapper.selectById(inventoryId);
        if (inventory == null) {
            throw new BusinessException(ErrorCode.INVENTORY_NOT_FOUND);
        }

        List<AssetInventoryRecord> records = recordMapper.selectList(
                new LambdaQueryWrapper<AssetInventoryRecord>()
                        .eq(AssetInventoryRecord::getInventoryId, inventoryId)
        );

        InventoryReportDTO report = new InventoryReportDTO();
        report.setInventoryId(inventoryId);
        report.setInventoryNo(inventory.getInventoryNo());
        report.setInventoryName(inventory.getName());

        long total = records.size();
        long matchCount = records.stream().filter(r -> r.getStatus() == InventoryRecordStatus.MATCH).count();
        long mismatchCount = records.stream().filter(r -> r.getStatus() == InventoryRecordStatus.MISMATCH).count();
        long missingCount = records.stream().filter(r -> r.getStatus() == InventoryRecordStatus.MISSING).count();
        long foundCount = records.stream().filter(r -> r.getStatus() == InventoryRecordStatus.FOUND).count();

        report.setTotalAssets(total);
        report.setMatchCount(matchCount);
        report.setMismatchCount(mismatchCount);
        report.setMissingCount(missingCount);
        report.setFoundCount(foundCount);

        report.setMismatchList(buildRecordDetailList(records, InventoryRecordStatus.MISMATCH));
        report.setMissingList(buildRecordDetailList(records, InventoryRecordStatus.MISSING));
        report.setFoundList(buildRecordDetailList(records, InventoryRecordStatus.FOUND));

        return report;
    }

    private List<Map<String, Object>> buildRecordDetailList(List<AssetInventoryRecord> records, InventoryRecordStatus status) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (AssetInventoryRecord record : records) {
            if (record.getStatus() == status) {
                Map<String, Object> map = new HashMap<>();
                map.put("recordId", record.getId());
                map.put("assetId", record.getAssetId());
                map.put("expectedLocation", record.getExpectedLocation());
                map.put("actualLocation", record.getActualLocation());
                map.put("status", record.getStatus());
                map.put("remark", record.getRemark());
                map.put("checkedAt", record.getCheckedAt());
                list.add(map);
            }
        }
        return list;
    }

    public AssetInventory getInventoryById(Long id) {
        return inventoryMapper.selectById(id);
    }

    public List<AssetInventoryRecord> getInventoryRecords(Long inventoryId) {
        return recordMapper.selectList(
                new LambdaQueryWrapper<AssetInventoryRecord>()
                        .eq(AssetInventoryRecord::getInventoryId, inventoryId)
                        .orderByAsc(AssetInventoryRecord::getId)
        );
    }
}
