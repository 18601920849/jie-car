package com.zhtransport.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class SummaryDTO {

    @ExcelProperty("日期")
    @ColumnWidth(12)
    private LocalDate detailDate;

    @ExcelProperty("姓名")
    @ColumnWidth(10)
    private String driverName;

    @ExcelProperty("车数")
    @ColumnWidth(8)
    private Integer totalTrips;

    @ExcelProperty("运费")
    @ColumnWidth(10)
    private BigDecimal unitPrice;

    @ExcelProperty("金额")
    @ColumnWidth(12)
    private BigDecimal totalFreight;

    @ExcelProperty("总金额")
    @ColumnWidth(12)
    private BigDecimal totalAmount;
}
