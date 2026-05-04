package com.zq.asset.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zq.asset.entity.Asset;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Mapper
public interface AssetMapper extends BaseMapper<Asset> {

    @Select("SELECT MAX(CAST(SUBSTRING_INDEX(asset_code, '-', -1) AS UNSIGNED)) FROM asset " +
            "WHERE SUBSTRING_INDEX(SUBSTRING_INDEX(asset_code, '-', 2), '-', -1) = #{year} " +
            "AND SUBSTRING_INDEX(asset_code, '-', 1) = #{categoryCode}")
    Optional<Integer> findMaxSequenceByCategoryAndYear(@Param("categoryCode") String categoryCode, @Param("year") int year);

    @Select("SELECT * FROM asset WHERE warranty_expiry BETWEEN #{startDate} AND #{endDate} AND status = 'IN_USE'")
    List<Asset> findByWarrantyExpiryBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
