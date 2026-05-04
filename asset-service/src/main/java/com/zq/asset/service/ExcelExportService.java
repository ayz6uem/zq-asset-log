package com.zq.asset.service;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zq.asset.common.exception.BusinessException;
import com.zq.asset.common.exception.ErrorCode;
import com.zq.asset.dto.AssetQueryDTO;
import com.zq.asset.entity.Asset;
import com.zq.asset.entity.AssetCategory;
import com.zq.asset.excel.AssetExcelDTO;
import com.zq.asset.mapper.AssetCategoryMapper;
import com.zq.asset.mapper.AssetMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExcelExportService {

    private final AssetMapper assetMapper;
    private final AssetCategoryMapper categoryMapper;

    public byte[] exportAssets(AssetQueryDTO query) {
        List<Asset> assets = queryAssetsForExport(query);
        List<AssetCategory> categories = categoryMapper.selectList(null);
        Map<Long, AssetCategory> categoryMap = categories.stream()
                .collect(Collectors.toMap(AssetCategory::getId, Function.identity()));

        List<AssetExcelDTO> excelData = new ArrayList<>();
        for (Asset asset : assets) {
            AssetExcelDTO dto = new AssetExcelDTO();
            dto.setAssetCode(asset.getAssetCode());
            dto.setName(asset.getName());

            AssetCategory category = categoryMap.get(asset.getCategoryId());
            dto.setCategoryName(category != null ? category.getName() : "");

            dto.setBrand(asset.getBrand());
            dto.setModel(asset.getModel());
            dto.setSerialNumber(asset.getSerialNumber());
            dto.setSpecification(asset.getSpecification());
            dto.setPurchaseDate(asset.getPurchaseDate());
            dto.setPurchasePrice(asset.getPurchasePrice());
            dto.setCurrentValue(asset.getCurrentValue());
            dto.setWarrantyExpiry(asset.getWarrantyExpiry());
            dto.setStatus(asset.getStatus() != null ? asset.getStatus().getDescription() : "");
            dto.setLocation(asset.getLocation());

            excelData.add(dto);
        }

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            EasyExcel.write(outputStream, AssetExcelDTO.class)
                    .sheet("资产台账")
                    .doWrite(excelData);

            log.info("Exported {} assets to Excel", excelData.size());
            return outputStream.toByteArray();
        } catch (IOException e) {
            log.error("Failed to export Excel: {}", e.getMessage());
            throw new BusinessException(ErrorCode.EXCEL_EXPORT_FAILED);
        }
    }

    private List<Asset> queryAssetsForExport(AssetQueryDTO query) {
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

        return assetMapper.selectList(wrapper);
    }
}
