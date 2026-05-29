package com.zhtransport.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ReconciliationExportDTO {

    @ExcelProperty("日期")
    @ColumnWidth(12)
    private LocalDate incomeDate;

    @ExcelProperty("摘要")
    @ColumnWidth(8)
    private String incomeType;

    @ExcelProperty("发货地点")
    @ColumnWidth(12)
    private String origin;

    @ExcelProperty("收货地点")
    @ColumnWidth(12)
    private String destination;

    @ExcelProperty("数量")
    @ColumnWidth(8)
    private Integer quantity;

    @ExcelProperty("单位")
    @ColumnWidth(8)
    private String unit;

    @ExcelProperty("单价")
    @ColumnWidth(10)
    private BigDecimal unitPrice;

    @ExcelProperty("金额")
    @ColumnWidth(10)
    private BigDecimal freight;

    @ExcelProperty("备注")
    @ColumnWidth(15)
    private String remark;

    @ExcelProperty("司机")
    @ColumnWidth(10)
    private String driverName;

    @ExcelProperty("车牌")
    @ColumnWidth(12)
    private String licensePlate;

    @ExcelProperty("成本单价")
    @ColumnWidth(10)
    private BigDecimal costUnitPrice;

    @ExcelProperty("成本")
    @ColumnWidth(10)
    private BigDecimal cost;

    @ExcelProperty("收付款日期")
    @ColumnWidth(12)
    private LocalDate expenseDate;

    @ExcelProperty("款项类型")
    @ColumnWidth(12)
    private String paymentType;

    @ExcelProperty("支出金额")
    @ColumnWidth(10)
    private BigDecimal expenseAmount;

    @ExcelProperty("支出摘要")
    @ColumnWidth(15)
    private String expenseSummary;
}
