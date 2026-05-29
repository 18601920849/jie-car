package com.zhtransport.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class DailyIncomeExpenseDTO {

    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal balance;
    private List<IncomeItem> incomeList;
    private List<ExpenseItem> expenseList;
    private List<ExpenseItem> expenseKaiZhiList;
    private List<ExpenseItem> expenseOtherList;

    @Data
    public static class IncomeItem {
        @ExcelProperty("日期")
        @ColumnWidth(12)
        private String detailDate;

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

        @ExcelProperty("运费")
        @ColumnWidth(10)
        private BigDecimal freight;

        @ExcelProperty("备注")
        @ColumnWidth(15)
        private String remark;
    }

    @Data
    public static class ExpenseItem {
        @ExcelProperty("收付款日期")
        @ColumnWidth(12)
        private String paymentDate;

        @ExcelProperty("款项类型")
        @ColumnWidth(12)
        private String paymentType;

        @ExcelProperty("金额")
        @ColumnWidth(10)
        private BigDecimal amount;

        @ExcelProperty("摘要")
        @ColumnWidth(15)
        private String summary;
    }
}
