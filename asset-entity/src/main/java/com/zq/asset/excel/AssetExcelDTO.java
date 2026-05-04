package com.zq.asset.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@ColumnWidth(20)
public class AssetExcelDTO {

    @ExcelProperty("资产编码")
    private String assetCode;

    @ExcelProperty("资产名称")
    private String name;

    @ExcelProperty("资产类别")
    private String categoryName;

    @ExcelProperty("品牌")
    private String brand;

    @ExcelProperty("型号")
    private String model;

    @ExcelProperty("序列号")
    private String serialNumber;

    @ExcelProperty("规格")
    private String specification;

    @ExcelProperty("购入日期")
    private LocalDate purchaseDate;

    @ExcelProperty("购入价格")
    private BigDecimal purchasePrice;

    @ExcelProperty("当前净值")
    private BigDecimal currentValue;

    @ExcelProperty("保修到期日")
    private LocalDate warrantyExpiry;

    @ExcelProperty("状态")
    private String status;

    @ExcelProperty("存放位置")
    private String location;
}
