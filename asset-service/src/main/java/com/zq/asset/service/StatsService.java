package com.zq.asset.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zq.asset.dto.StatsOverviewDTO;
import com.zq.asset.entity.Asset;
import com.zq.asset.enums.AssetStatus;
import com.zq.asset.mapper.AssetMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatsService {

    private final AssetMapper assetMapper;

    public StatsOverviewDTO getOverview() {
        StatsOverviewDTO overview = new StatsOverviewDTO();

        List<Asset> allAssets = assetMapper.selectList(new LambdaQueryWrapper<>());

        overview.setTotalAssets((long) allAssets.size());
        overview.setTotalValue(allAssets.stream()
                .filter(a -> a.getCurrentValue() != null)
                .map(Asset::getCurrentValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        overview.setInStockCount(allAssets.stream()
                .filter(a -> a.getStatus() == AssetStatus.IN_STOCK).count());
        overview.setInUseCount(allAssets.stream()
                .filter(a -> a.getStatus() == AssetStatus.IN_USE).count());
        overview.setRepairingCount(allAssets.stream()
                .filter(a -> a.getStatus() == AssetStatus.REPAIRING).count());
        overview.setScrappedCount(allAssets.stream()
                .filter(a -> a.getStatus() == AssetStatus.SCRAPPED).count());

        LocalDate today = LocalDate.now();
        LocalDate in30Days = today.plusDays(30);
        List<Asset> upcomingWarranty = assetMapper.findByWarrantyExpiryBetween(today, in30Days);
        List<Map<String, Object>> upcomingList = new ArrayList<>();
        for (Asset asset : upcomingWarranty) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", asset.getId());
            map.put("assetCode", asset.getAssetCode());
            map.put("name", asset.getName());
            map.put("warrantyExpiry", asset.getWarrantyExpiry());
            upcomingList.add(map);
        }
        overview.setUpcomingWarrantyAssets(upcomingList);

        overview.setDepartmentAssetCount(new ArrayList<>());
        overview.setCategoryAssetCount(new ArrayList<>());
        overview.setDepreciationTrend(new ArrayList<>());

        return overview;
    }
}
