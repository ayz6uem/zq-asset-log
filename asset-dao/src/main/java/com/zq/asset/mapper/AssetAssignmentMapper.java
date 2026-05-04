package com.zq.asset.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zq.asset.entity.AssetAssignment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface AssetAssignmentMapper extends BaseMapper<AssetAssignment> {

    @Select("SELECT * FROM asset_assignment WHERE status = 'ACTIVE' AND expected_return_at < #{date}")
    List<AssetAssignment> findOverdueAssignments(@Param("date") LocalDate date);

    @Select("SELECT * FROM asset_assignment WHERE asset_id = #{assetId} AND status = 'ACTIVE'")
    AssetAssignment findActiveByAssetId(@Param("assetId") Long assetId);
}
