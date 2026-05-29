package com.zhtransport.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class ReconciliationDTO {

    private String title;
    private String counterparty;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer totalTrips;
    private BigDecimal totalFreight;
    private BigDecimal totalExpense;
    private BigDecimal totalOtherCost;
    private BigDecimal totalWages;
    private BigDecimal totalMaintenance;
    private BigDecimal totalGas;
    private BigDecimal outstanding;
    private List<IncomeDetail> incomeDetails;
    private List<ExpenseDetail> expenseDetails;
    private List<ExpenseDetail> expenseKaiZhiList;
    private List<ExpenseDetail> expenseOtherList;

    @Data
    public static class IncomeDetail {
        @ExcelProperty("日期")
        @ColumnWidth(12)
        private LocalDate detailDate;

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

        @ExcelProperty("公司")
        @ColumnWidth(12)
        private String company;

        @ExcelProperty("司机")
        @ColumnWidth(10)
        private String driverName;

        @ExcelProperty("成本单价")
        @ColumnWidth(10)
        private BigDecimal costUnitPrice;

        @ExcelProperty("成本")
        @ColumnWidth(10)
        private BigDecimal cost;
    }

    @Data
    public static class ExpenseDetail {
        @ExcelProperty("收付款日期")
        @ColumnWidth(12)
        private LocalDate paymentDate;

        @ExcelProperty("款项类型")
        @ColumnWidth(12)
        private String paymentType;

        @ExcelProperty("金额")
        @ColumnWidth(10)
        private BigDecimal amount;

        @ExcelProperty("摘要")
        @ColumnWidth(15)
        private String summary;

        @ExcelProperty("公司")
        @ColumnWidth(12)
        private String company;
    }
}
