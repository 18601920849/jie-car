package com.zhtransport.controller;

import com.alibaba.excel.EasyExcel;
import com.zhtransport.config.ExcelHeaderStyleHandler;
import com.zhtransport.dto.*;
import com.zhtransport.entity.TransportDetail;
import com.zhtransport.service.StatisticsService;
import com.zhtransport.service.TransportDetailService;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/export")
public class ExportController {

    @Autowired
    private StatisticsService statisticsService;

    @Autowired
    private TransportDetailService transportDetailService;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @GetMapping("/summary")
    public void exportSummary(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            HttpServletResponse response) throws IOException {
        List<TransportDetail> details;
        if (startDate != null && endDate != null) {
            details = transportDetailService.getByDateRange(startDate, endDate);
        } else {
            details = transportDetailService.list();
        }

        String fileName = URLEncoder.encode("汇总表", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        setResponseHeader(response, fileName);

        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("明细表");
        CellStyle headerStyle = createHeaderStyle(wb);

        String[] headers = {"日期", "摘要", "发货地点", "收货地点", "数量", "单位", "单价",
                "运费", "司机", "备注", "车牌", "成本单价", "成本", "毛利", "备注2", "对方", "金额"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        CellStyle dateStyle = wb.createCellStyle();
        CreationHelper createHelper = wb.getCreationHelper();
        dateStyle.setDataFormat(createHelper.createDataFormat().getFormat("yyyy-MM-dd"));

        int rowIdx = 1;
        for (TransportDetail d : details) {
            Row row = sheet.createRow(rowIdx++);
            int col = 0;
            Cell dateCell = row.createCell(col++);
            if (d.getDetailDate() != null) {
                dateCell.setCellValue(java.sql.Date.valueOf(d.getDetailDate()));
                dateCell.setCellStyle(dateStyle);
            }
            row.createCell(col++).setCellValue(d.getType() != null ? d.getType() : "");
            row.createCell(col++).setCellValue(d.getOrigin() != null ? d.getOrigin() : "");
            row.createCell(col++).setCellValue(d.getDestination() != null ? d.getDestination() : "");
            if (d.getQuantity() != null) row.createCell(col++).setCellValue(d.getQuantity());
            else { row.createCell(col); col++; }
            row.createCell(col++).setCellValue(d.getUnit() != null ? d.getUnit() : "");
            if (d.getUnitPrice() != null) row.createCell(col++).setCellValue(d.getUnitPrice().doubleValue());
            else { row.createCell(col); col++; }
            if (d.getFreight() != null) row.createCell(col++).setCellValue(d.getFreight().doubleValue());
            else { row.createCell(col); col++; }
            row.createCell(col++).setCellValue(d.getDriverName() != null ? d.getDriverName() : "");
            row.createCell(col++).setCellValue(d.getRemark() != null ? d.getRemark() : "");
            row.createCell(col++).setCellValue(d.getLicensePlate() != null ? d.getLicensePlate() : "");
            if (d.getCostUnitPrice() != null) row.createCell(col++).setCellValue(d.getCostUnitPrice().doubleValue());
            else { row.createCell(col); col++; }
            if (d.getCost() != null) row.createCell(col++).setCellValue(d.getCost().doubleValue());
            else { row.createCell(col); col++; }
            if (d.getGrossProfit() != null) row.createCell(col++).setCellValue(d.getGrossProfit().doubleValue());
            else { row.createCell(col); col++; }
            row.createCell(col++).setCellValue(d.getRemark2() != null ? d.getRemark2() : "");
            row.createCell(col++).setCellValue(d.getCounterparty() != null ? d.getCounterparty() : "");
            if (d.getAmount() != null) row.createCell(col++).setCellValue(d.getAmount().doubleValue());
            else { row.createCell(col); col++; }
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        wb.write(response.getOutputStream());
        wb.close();
    }

    @GetMapping("/daily/{date}")
    public void exportDaily(@PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
                            HttpServletResponse response) throws IOException {
        DailyIncomeExpenseDTO data = statisticsService.getDailyIncomeExpense(date);
        String fileName = URLEncoder.encode(date + "每日收支", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        setResponseHeader(response, fileName);
        EasyExcel.write(response.getOutputStream())
                .registerWriteHandler(new ExcelHeaderStyleHandler())
                .head(DailyIncomeExpenseDTO.IncomeItem.class)
                .sheet("收入明细")
                .doWrite(data.getIncomeList());
    }

    @GetMapping("/daily/expense/{date}")
    public void exportDailyExpense(@PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
                                   HttpServletResponse response) throws IOException {
        DailyIncomeExpenseDTO data = statisticsService.getDailyIncomeExpense(date);
        String fileName = URLEncoder.encode(date + "支出明细", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        setResponseHeader(response, fileName);
        EasyExcel.write(response.getOutputStream())
                .registerWriteHandler(new ExcelHeaderStyleHandler())
                .head(DailyIncomeExpenseDTO.ExpenseItem.class)
                .sheet("支出明细")
                .doWrite(data.getExpenseList());
    }

    @GetMapping("/reconciliation/driver")
    public void exportByDriver(
            @RequestParam String driverName,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            HttpServletResponse response) throws IOException {
        ReconciliationDTO data = statisticsService.getReconciliationByDriver(driverName, startDate, endDate);
        String fileName = URLEncoder.encode(driverName + "对账单", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        setResponseHeader(response, fileName);
        writeReconciliationExcel(response, data);
    }

    @GetMapping("/reconciliation/plate")
    public void exportByPlate(
            @RequestParam String plateNumber,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            HttpServletResponse response) throws IOException {
        ReconciliationDTO data = statisticsService.getReconciliationByPlate(plateNumber, startDate, endDate);
        String fileName = URLEncoder.encode(plateNumber + "对账单", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        setResponseHeader(response, fileName);
        writePlateReconciliationExcel(response, data);
    }

    @GetMapping("/reconciliation/station")
    public void exportByStation(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            HttpServletResponse response) throws IOException {
        ReconciliationDTO data = statisticsService.getReconciliationByStation(origin, destination, startDate, endDate);
        String fileName = URLEncoder.encode(origin + "-" + destination + "对账单", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        setResponseHeader(response, fileName);
        writeReconciliationExcel(response, data);
    }

    @GetMapping("/reconciliation/date")
    public void exportByDate(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
            HttpServletResponse response) throws IOException {
        ReconciliationDTO data = statisticsService.getReconciliationByDate(date);
        String fileName = URLEncoder.encode(date + "对账单", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        setResponseHeader(response, fileName);
        writeDateReconciliationExcel(response, data);
    }

    @GetMapping("/template")
    public void exportTemplate(HttpServletResponse response) throws IOException {
        String fileName = URLEncoder.encode("导入模板", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        setResponseHeader(response, fileName);

        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("明细表");
        CellStyle headerStyle = createHeaderStyle(wb);

        String[] headers = {"日期", "摘要", "发货地点", "收货地点", "数量", "单位", "单价",
                "运费", "司机", "备注", "车牌", "成本单价", "成本", "毛利", "备注2", "对方", "金额"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 4000);
        }

        wb.write(response.getOutputStream());
        wb.close();
    }

    @GetMapping("/detail")
    public void exportDetail(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            HttpServletResponse response) throws IOException {
        List<TransportDetail> details;
        if (startDate != null && endDate != null) {
            details = transportDetailService.getByDateRange(startDate, endDate);
        } else {
            details = transportDetailService.list();
        }

        String fileName = URLEncoder.encode("明细数据", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        setResponseHeader(response, fileName);

        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("明细表");
        CellStyle headerStyle = createHeaderStyle(wb);

        String[] headers = {"日期", "摘要", "发货地点", "收货地点", "数量", "单位", "单价",
                "运费", "司机", "备注", "车牌", "成本单价", "成本", "毛利", "备注2", "对方", "金额"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        CellStyle dateStyle = wb.createCellStyle();
        CreationHelper createHelper = wb.getCreationHelper();
        dateStyle.setDataFormat(createHelper.createDataFormat().getFormat("yyyy-MM-dd"));

        int rowIdx = 1;
        for (TransportDetail d : details) {
            Row row = sheet.createRow(rowIdx++);
            int col = 0;
            // A: 日期
            Cell dateCell = row.createCell(col++);
            if (d.getDetailDate() != null) {
                dateCell.setCellValue(java.sql.Date.valueOf(d.getDetailDate()));
                dateCell.setCellStyle(dateStyle);
            }
            // B: 摘要
            row.createCell(col++).setCellValue(d.getType() != null ? d.getType() : "");
            // C: 发货地点
            row.createCell(col++).setCellValue(d.getOrigin() != null ? d.getOrigin() : "");
            // D: 收货地点
            row.createCell(col++).setCellValue(d.getDestination() != null ? d.getDestination() : "");
            // E: 数量
            if (d.getQuantity() != null) row.createCell(col++).setCellValue(d.getQuantity());
            else { row.createCell(col); col++; }
            // F: 单位
            row.createCell(col++).setCellValue(d.getUnit() != null ? d.getUnit() : "");
            // G: 单价
            if (d.getUnitPrice() != null) row.createCell(col++).setCellValue(d.getUnitPrice().doubleValue());
            else { row.createCell(col); col++; }
            // H: 运费
            if (d.getFreight() != null) row.createCell(col++).setCellValue(d.getFreight().doubleValue());
            else { row.createCell(col); col++; }
            // I: 司机
            row.createCell(col++).setCellValue(d.getDriverName() != null ? d.getDriverName() : "");
            // J: 备注
            row.createCell(col++).setCellValue(d.getRemark() != null ? d.getRemark() : "");
            // K: 车牌
            row.createCell(col++).setCellValue(d.getLicensePlate() != null ? d.getLicensePlate() : "");
            // L: 成本单价
            if (d.getCostUnitPrice() != null) row.createCell(col++).setCellValue(d.getCostUnitPrice().doubleValue());
            else { row.createCell(col); col++; }
            // M: 成本
            if (d.getCost() != null) row.createCell(col++).setCellValue(d.getCost().doubleValue());
            else { row.createCell(col); col++; }
            // N: 毛利
            if (d.getGrossProfit() != null) row.createCell(col++).setCellValue(d.getGrossProfit().doubleValue());
            else { row.createCell(col); col++; }
            // O: 备注2
            row.createCell(col++).setCellValue(d.getRemark2() != null ? d.getRemark2() : "");
            // P: 对方
            row.createCell(col++).setCellValue(d.getCounterparty() != null ? d.getCounterparty() : "");
            // Q: 金额
            if (d.getAmount() != null) row.createCell(col++).setCellValue(d.getAmount().doubleValue());
            else { row.createCell(col); col++; }
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        wb.write(response.getOutputStream());
        wb.close();
    }

    private void writeDateReconciliationExcel(HttpServletResponse response, ReconciliationDTO data) throws IOException {
        Workbook wb = new XSSFWorkbook();

        // Styles
        CellStyle titleStyle = wb.createCellStyle();
        Font titleFont = wb.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 14);
        titleStyle.setFont(titleFont);

        CellStyle labelStyle = wb.createCellStyle();
        Font labelFont = wb.createFont();
        labelFont.setFontHeightInPoints((short) 10);
        labelStyle.setFont(labelFont);

        CellStyle valueStyle = wb.createCellStyle();
        Font valueFont = wb.createFont();
        valueFont.setBold(true);
        valueFont.setFontHeightInPoints((short) 10);
        valueStyle.setFont(valueFont);

        CellStyle headerStyle = createHeaderStyle(wb);

        CellStyle yellowFill = wb.createCellStyle();
        yellowFill.setFillForegroundColor(IndexedColors.YELLOW.getIndex());
        yellowFill.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font yellowFont = wb.createFont();
        yellowFont.setBold(true);
        yellowFont.setFontHeightInPoints((short) 10);
        yellowFill.setFont(yellowFont);

        CellStyle pinkFill = wb.createCellStyle();
        pinkFill.setFillForegroundColor(IndexedColors.ROSE.getIndex());
        pinkFill.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font pinkFont = wb.createFont();
        pinkFont.setBold(true);
        pinkFont.setFontHeightInPoints((short) 10);
        pinkFill.setFont(pinkFont);

        Sheet sheet = wb.createSheet("对账单");

        // Calculate totals
        BigDecimal freightTotal = BigDecimal.ZERO;
        if (data.getIncomeDetails() != null) {
            for (ReconciliationDTO.IncomeDetail item : data.getIncomeDetails()) {
                freightTotal = freightTotal.add(item.getFreight() != null ? item.getFreight() : BigDecimal.ZERO);
            }
        }

        BigDecimal kaiZhiTotal = BigDecimal.ZERO;
        if (data.getExpenseKaiZhiList() != null) {
            for (ReconciliationDTO.ExpenseDetail e : data.getExpenseKaiZhiList()) {
                kaiZhiTotal = kaiZhiTotal.add(e.getAmount() != null ? e.getAmount() : BigDecimal.ZERO);
            }
        }

        BigDecimal maintenanceTotal = BigDecimal.ZERO;
        BigDecimal gasTotal = BigDecimal.ZERO;
        List<ReconciliationDTO.ExpenseDetail> maintenanceList = new java.util.ArrayList<>();
        List<ReconciliationDTO.ExpenseDetail> gasList = new java.util.ArrayList<>();
        if (data.getExpenseOtherList() != null) {
            for (ReconciliationDTO.ExpenseDetail e : data.getExpenseOtherList()) {
                BigDecimal amt = e.getAmount() != null ? e.getAmount() : BigDecimal.ZERO;
                if ("维修".equals(e.getPaymentType())) {
                    maintenanceTotal = maintenanceTotal.add(amt);
                    maintenanceList.add(e);
                } else if ("加气".equals(e.getPaymentType())) {
                    gasTotal = gasTotal.add(amt);
                    gasList.add(e);
                }
            }
        }

        BigDecimal otherExpTotal = maintenanceTotal.add(gasTotal);

        // Row 1: Title
        Row row1 = sheet.createRow(0);
        Cell titleCell = row1.createCell(0);
        titleCell.setCellValue(data.getTitle());
        titleCell.setCellStyle(titleStyle);

        // Row 3: 查询时间 / 账单期限
        Row row3 = sheet.createRow(2);
        row3.createCell(0).setCellValue("查询时间：");
        row3.getCell(0).setCellStyle(labelStyle);
        row3.createCell(2).setCellValue(data.getStartDate() != null ? data.getStartDate().format(DATE_FMT) : "");
        row3.getCell(2).setCellStyle(valueStyle);
        row3.createCell(15).setCellValue("账单期限：");
        row3.getCell(15).setCellStyle(labelStyle);
        String period = (data.getStartDate() != null ? data.getStartDate().format(DATE_FMT) : "")
                + "-" + (data.getEndDate() != null ? data.getEndDate().format(DATE_FMT) : "");
        row3.createCell(17).setCellValue(period);
        row3.getCell(17).setCellStyle(valueStyle);

        // Row 4: 发车数量总计 / 运费总额 / 维修总额 / 加气总额
        Row row4 = sheet.createRow(3);
        row4.createCell(0).setCellValue("发车数量总计：");
        row4.getCell(0).setCellStyle(labelStyle);
        row4.createCell(2).setCellValue(data.getTotalTrips() != null ? data.getTotalTrips() : 0);
        row4.getCell(2).setCellStyle(valueStyle);
        row4.createCell(15).setCellValue("运费总额：");
        row4.getCell(15).setCellStyle(labelStyle);
        row4.createCell(17).setCellValue(freightTotal.doubleValue());
        row4.getCell(17).setCellStyle(valueStyle);
        row4.createCell(20).setCellValue("维修总额：");
        row4.getCell(20).setCellStyle(labelStyle);
        row4.createCell(21).setCellValue(maintenanceTotal.doubleValue());
        row4.getCell(21).setCellStyle(valueStyle);
        row4.createCell(23).setCellValue("加气总额：");
        row4.getCell(23).setCellStyle(labelStyle);

        // Row 5: 开支总计 / 支付总额(empty)
        Row row5 = sheet.createRow(4);
        row5.createCell(0).setCellValue("开支总计：");
        row5.getCell(0).setCellStyle(labelStyle);
        row5.createCell(2).setCellValue(kaiZhiTotal.doubleValue());
        row5.getCell(2).setCellStyle(valueStyle);
        row5.createCell(15).setCellValue("支付总额：");
        row5.getCell(15).setCellStyle(labelStyle);

        // Row 6: 其他费用总计 / 欠款总额(empty)
        Row row6 = sheet.createRow(5);
        row6.createCell(0).setCellValue("其他费用总计：");
        row6.getCell(0).setCellStyle(labelStyle);
        row6.createCell(2).setCellValue(otherExpTotal.doubleValue());
        row6.getCell(2).setCellStyle(valueStyle);
        row6.createCell(15).setCellValue("欠款总额：");
        row6.getCell(15).setCellStyle(labelStyle);

        // Row 7: 毛利(empty)
        Row row7 = sheet.createRow(6);
        row7.createCell(15).setCellValue("毛利:");
        row7.getCell(15).setCellStyle(labelStyle);

        // Row 8: Section headers
        Row row8 = sheet.createRow(7);
        Cell incomeHeader = row8.createCell(0);
        incomeHeader.setCellValue("工资明细");
        incomeHeader.setCellStyle(yellowFill);
        Cell expenseHeader = row8.createCell(13);
        expenseHeader.setCellValue("支出明细");
        expenseHeader.setCellStyle(pinkFill);

        // Row 9: Column headers
        String[] incomeHeaders = {"日期", "摘要", "发货地点", "收货地点", "数量", "单位", "单价", "金额", "公司", "司机", "备注", "成本单价", "成本"};
        String[] kaiZhiHeaders = {"收付款日期", "款项类型", "公司", "金额", "摘要"};
        String[] maintenanceHeaders = {"收付款日期", "款项类型", "公司", "金额"};
        String[] gasHeaders = {"收付款日期", "款项类型"};
        Row row9 = sheet.createRow(8);
        for (int i = 0; i < incomeHeaders.length; i++) {
            Cell c = row9.createCell(i);
            c.setCellValue(incomeHeaders[i]);
            c.setCellStyle(headerStyle);
        }
        for (int i = 0; i < kaiZhiHeaders.length; i++) {
            Cell c = row9.createCell(13 + i);
            c.setCellValue(kaiZhiHeaders[i]);
            c.setCellStyle(headerStyle);
        }
        for (int i = 0; i < maintenanceHeaders.length; i++) {
            Cell c = row9.createCell(18 + i);
            c.setCellValue(maintenanceHeaders[i]);
            c.setCellStyle(headerStyle);
        }
        for (int i = 0; i < gasHeaders.length; i++) {
            Cell c = row9.createCell(22 + i);
            c.setCellValue(gasHeaders[i]);
            c.setCellStyle(headerStyle);
        }

        // Data rows
        List<ReconciliationDTO.IncomeDetail> incomes = data.getIncomeDetails();
        List<ReconciliationDTO.ExpenseDetail> kaiZhi = data.getExpenseKaiZhiList();

        int incomeSize = incomes != null ? incomes.size() : 0;
        int kaiZhiSize = kaiZhi != null ? kaiZhi.size() : 0;
        int maintenanceSize = maintenanceList.size();
        int gasSize = gasList.size();
        int maxRows = Math.max(incomeSize, Math.max(kaiZhiSize, Math.max(maintenanceSize, gasSize)));

        for (int i = 0; i < maxRows; i++) {
            Row dataRow = sheet.createRow(9 + i);

            // Income columns (A-M, 0-12)
            if (i < incomeSize) {
                ReconciliationDTO.IncomeDetail income = incomes.get(i);
                if (income.getDetailDate() != null) {
                    dataRow.createCell(0).setCellValue(income.getDetailDate().format(DATE_FMT));
                }
                dataRow.createCell(1).setCellValue("发货");
                dataRow.createCell(2).setCellValue(income.getOrigin() != null ? income.getOrigin() : "");
                dataRow.createCell(3).setCellValue(income.getDestination() != null ? income.getDestination() : "");
                dataRow.createCell(4).setCellValue(income.getQuantity() != null ? income.getQuantity() : 0);
                dataRow.createCell(5).setCellValue(income.getUnit() != null ? income.getUnit() : "");
                dataRow.createCell(6).setCellValue(income.getUnitPrice() != null ? income.getUnitPrice().doubleValue() : 0);
                dataRow.createCell(7).setCellValue(income.getFreight() != null ? income.getFreight().doubleValue() : 0);
                dataRow.createCell(8).setCellValue(income.getCompany() != null ? income.getCompany() : "");
                dataRow.createCell(9).setCellValue(income.getDriverName() != null ? income.getDriverName() : "");
                dataRow.createCell(10).setCellValue(income.getRemark() != null ? income.getRemark() : "");
                dataRow.createCell(11).setCellValue(income.getCostUnitPrice() != null ? income.getCostUnitPrice().doubleValue() : 0);
                dataRow.createCell(12).setCellValue(income.getCost() != null ? income.getCost().doubleValue() : 0);
            }

            // 开支 columns (N-R, 13-17)
            if (i < kaiZhiSize) {
                ReconciliationDTO.ExpenseDetail exp = kaiZhi.get(i);
                if (exp.getPaymentDate() != null) {
                    dataRow.createCell(13).setCellValue(exp.getPaymentDate().format(DATE_FMT));
                }
                dataRow.createCell(14).setCellValue(exp.getPaymentType() != null ? exp.getPaymentType() : "");
                dataRow.createCell(15).setCellValue(exp.getCompany() != null ? exp.getCompany() : "");
                dataRow.createCell(16).setCellValue(exp.getAmount() != null ? exp.getAmount().doubleValue() : 0);
                dataRow.createCell(17).setCellValue(exp.getSummary() != null ? exp.getSummary() : "");
            }

            // 维修 columns (S-V, 18-21)
            if (i < maintenanceSize) {
                ReconciliationDTO.ExpenseDetail exp = maintenanceList.get(i);
                if (exp.getPaymentDate() != null) {
                    dataRow.createCell(18).setCellValue(exp.getPaymentDate().format(DATE_FMT));
                }
                dataRow.createCell(19).setCellValue(exp.getPaymentType() != null ? exp.getPaymentType() : "");
                dataRow.createCell(20).setCellValue(exp.getCompany() != null ? exp.getCompany() : "");
                dataRow.createCell(21).setCellValue(exp.getAmount() != null ? exp.getAmount().doubleValue() : 0);
            }

            // 加气 columns (W-X, 22-23)
            if (i < gasSize) {
                ReconciliationDTO.ExpenseDetail exp = gasList.get(i);
                if (exp.getPaymentDate() != null) {
                    dataRow.createCell(22).setCellValue(exp.getPaymentDate().format(DATE_FMT));
                }
                dataRow.createCell(23).setCellValue(exp.getPaymentType() != null ? exp.getPaymentType() : "");
            }
        }

        // Merged regions
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 25));  // A1:Z1 title
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, 1));   // A3:B3 查询时间 label
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 2, 14));  // C3:O3 查询时间 value
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 15, 16)); // P3:Q3 账单期限 label
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 17, 25)); // R3:Z3 账单期限 value
        sheet.addMergedRegion(new CellRangeAddress(3, 3, 0, 1));   // A4:B4 发车数量总计 label
        sheet.addMergedRegion(new CellRangeAddress(3, 3, 2, 14));  // C4:O4 发车数量 value
        sheet.addMergedRegion(new CellRangeAddress(3, 3, 15, 16)); // P4:Q4 运费总额 label
        sheet.addMergedRegion(new CellRangeAddress(3, 3, 17, 19)); // R4:T4 运费 value
        sheet.addMergedRegion(new CellRangeAddress(3, 3, 21, 22)); // V4:W4 维修总额 label
        sheet.addMergedRegion(new CellRangeAddress(3, 3, 24, 25)); // Y4:Z4 加气总额 label
        sheet.addMergedRegion(new CellRangeAddress(4, 4, 0, 1));   // A5:B5 开支总计 label
        sheet.addMergedRegion(new CellRangeAddress(4, 4, 2, 14));  // C5:O5 开支 value
        sheet.addMergedRegion(new CellRangeAddress(4, 4, 15, 16)); // P5:Q5 支付总额 label
        sheet.addMergedRegion(new CellRangeAddress(4, 4, 17, 25)); // R5:Z5 支付 value
        sheet.addMergedRegion(new CellRangeAddress(5, 5, 0, 1));   // A6:B6 其他费用总计 label
        sheet.addMergedRegion(new CellRangeAddress(5, 5, 2, 14));  // C6:O6 其他费用 value
        sheet.addMergedRegion(new CellRangeAddress(5, 5, 15, 16)); // P6:Q6 欠款总额 label
        sheet.addMergedRegion(new CellRangeAddress(5, 5, 17, 25)); // R6:Z6 欠款 value
        sheet.addMergedRegion(new CellRangeAddress(6, 6, 17, 25)); // R7:Z7 毛利 value
        sheet.addMergedRegion(new CellRangeAddress(7, 7, 0, 12));  // A8:M8 工资明细
        sheet.addMergedRegion(new CellRangeAddress(7, 7, 13, 25)); // N8:Z8 支出明细

        // Auto-size columns
        for (int i = 0; i < 24; i++) {
            sheet.autoSizeColumn(i);
        }

        wb.write(response.getOutputStream());
        wb.close();
    }

    private void writeReconciliationExcel(HttpServletResponse response, ReconciliationDTO data) throws IOException {
        Workbook wb = new XSSFWorkbook();

        // Styles
        CellStyle titleStyle = wb.createCellStyle();
        Font titleFont = wb.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 14);
        titleStyle.setFont(titleFont);

        CellStyle labelStyle = wb.createCellStyle();
        Font labelFont = wb.createFont();
        labelFont.setFontHeightInPoints((short) 10);
        labelStyle.setFont(labelFont);

        CellStyle valueStyle = wb.createCellStyle();
        Font valueFont = wb.createFont();
        valueFont.setBold(true);
        valueFont.setFontHeightInPoints((short) 10);
        valueStyle.setFont(valueFont);

        CellStyle headerStyle = createHeaderStyle(wb);

        CellStyle yellowFill = wb.createCellStyle();
        yellowFill.setFillForegroundColor(IndexedColors.YELLOW.getIndex());
        yellowFill.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font yellowFont = wb.createFont();
        yellowFont.setBold(true);
        yellowFont.setFontHeightInPoints((short) 10);
        yellowFill.setFont(yellowFont);

        CellStyle pinkFill = wb.createCellStyle();
        pinkFill.setFillForegroundColor(IndexedColors.ROSE.getIndex());
        pinkFill.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font pinkFont = wb.createFont();
        pinkFont.setBold(true);
        pinkFont.setFontHeightInPoints((short) 10);
        pinkFill.setFont(pinkFont);

        Sheet sheet = wb.createSheet("对账单");

        // Row 1: Title
        Row row1 = sheet.createRow(0);
        Cell titleCell = row1.createCell(0);
        titleCell.setCellValue(data.getTitle());
        titleCell.setCellStyle(titleStyle);

        // Row 3: 对账单位 / 账单期限
        Row row3 = sheet.createRow(2);
        row3.createCell(0).setCellValue("对账单位：");
        row3.getCell(0).setCellStyle(labelStyle);
        row3.createCell(2).setCellValue(data.getCounterparty());
        row3.getCell(2).setCellStyle(valueStyle);
        row3.createCell(11).setCellValue("账单期限：");
        row3.getCell(11).setCellStyle(labelStyle);
        String period = (data.getStartDate() != null ? data.getStartDate().format(DATE_FMT) : "")
                + "-" + (data.getEndDate() != null ? data.getEndDate().format(DATE_FMT) : "");
        row3.createCell(12).setCellValue(period);
        row3.getCell(12).setCellStyle(valueStyle);

        // Calculate expense totals from lists
        BigDecimal kaiZhiTotal = BigDecimal.ZERO;
        if (data.getExpenseKaiZhiList() != null) {
            for (ReconciliationDTO.ExpenseDetail e : data.getExpenseKaiZhiList()) {
                kaiZhiTotal = kaiZhiTotal.add(e.getAmount() != null ? e.getAmount() : BigDecimal.ZERO);
            }
        }
        BigDecimal otherExpTotal = BigDecimal.ZERO;
        if (data.getExpenseOtherList() != null) {
            for (ReconciliationDTO.ExpenseDetail e : data.getExpenseOtherList()) {
                otherExpTotal = otherExpTotal.add(e.getAmount() != null ? e.getAmount() : BigDecimal.ZERO);
            }
        }

        // Row 4: 发车数量总计 / 运费总额
        Row row4 = sheet.createRow(3);
        row4.createCell(0).setCellValue("发车数量总计：");
        row4.getCell(0).setCellStyle(labelStyle);
        row4.createCell(2).setCellValue(data.getTotalTrips() != null ? data.getTotalTrips() : 0);
        row4.getCell(2).setCellStyle(valueStyle);
        row4.createCell(11).setCellValue("运费总额：");
        row4.getCell(11).setCellStyle(labelStyle);
        BigDecimal freightTotal = BigDecimal.ZERO;
        if (data.getIncomeDetails() != null) {
            for (ReconciliationDTO.IncomeDetail item : data.getIncomeDetails()) {
                freightTotal = freightTotal.add(item.getFreight() != null ? item.getFreight() : BigDecimal.ZERO);
            }
        }
        row4.createCell(12).setCellValue(freightTotal.doubleValue());
        row4.getCell(12).setCellStyle(valueStyle);

        // Row 5: 开支总计 / 支付总额(empty)
        Row row5 = sheet.createRow(4);
        row5.createCell(0).setCellValue("开支总计：");
        row5.getCell(0).setCellStyle(labelStyle);
        row5.createCell(2).setCellValue(kaiZhiTotal.doubleValue());
        row5.getCell(2).setCellStyle(valueStyle);
        row5.createCell(11).setCellValue("支付总额：");
        row5.getCell(11).setCellStyle(labelStyle);

        // Row 6: 其他费用总计 / 欠款总额(empty)
        Row row6 = sheet.createRow(5);
        row6.createCell(0).setCellValue("其他费用总计：");
        row6.getCell(0).setCellStyle(labelStyle);
        row6.createCell(2).setCellValue(otherExpTotal.doubleValue());
        row6.getCell(2).setCellStyle(valueStyle);
        row6.createCell(11).setCellValue("欠款总额：");
        row6.getCell(11).setCellStyle(labelStyle);

        // Row 8: Section headers
        Row row8 = sheet.createRow(7);
        Cell incomeHeader = row8.createCell(0);
        incomeHeader.setCellValue("工资明细");
        incomeHeader.setCellStyle(yellowFill);
        Cell expenseHeader = row8.createCell(9);
        expenseHeader.setCellValue("支付明细");
        expenseHeader.setCellStyle(pinkFill);

        // Row 9: Column headers
        String[] incomeHeaders = {"日期", "摘要", "发货地点", "收货地点", "数量", "单位", "单价", "金额", "备注"};
        String[] expenseHeaders = {"收付款日期", "款项类型", "金额", "摘要", "收付款日期", "款项类型", "金额", "摘要"};
        Row row9 = sheet.createRow(8);
        for (int i = 0; i < incomeHeaders.length; i++) {
            Cell c = row9.createCell(i);
            c.setCellValue(incomeHeaders[i]);
            c.setCellStyle(headerStyle);
        }
        for (int i = 0; i < expenseHeaders.length; i++) {
            Cell c = row9.createCell(9 + i);
            c.setCellValue(expenseHeaders[i]);
            c.setCellStyle(headerStyle);
        }

        // Data rows
        List<ReconciliationDTO.IncomeDetail> incomes = data.getIncomeDetails();
        List<ReconciliationDTO.ExpenseDetail> kaiZhi = data.getExpenseKaiZhiList();
        List<ReconciliationDTO.ExpenseDetail> otherExp = data.getExpenseOtherList();

        int incomeSize = incomes != null ? incomes.size() : 0;
        int kaiZhiSize = kaiZhi != null ? kaiZhi.size() : 0;
        int otherExpSize = otherExp != null ? otherExp.size() : 0;
        int maxRows = Math.max(incomeSize, Math.max(kaiZhiSize, otherExpSize));

        for (int i = 0; i < maxRows; i++) {
            Row dataRow = sheet.createRow(9 + i);

            // Income columns (1-9)
            if (i < incomeSize) {
                ReconciliationDTO.IncomeDetail income = incomes.get(i);
                if (income.getDetailDate() != null) {
                    dataRow.createCell(0).setCellValue(income.getDetailDate().format(DATE_FMT));
                }
                dataRow.createCell(1).setCellValue("发货");
                dataRow.createCell(2).setCellValue(income.getOrigin() != null ? income.getOrigin() : "");
                dataRow.createCell(3).setCellValue(income.getDestination() != null ? income.getDestination() : "");
                dataRow.createCell(4).setCellValue(income.getQuantity() != null ? income.getQuantity() : 0);
                dataRow.createCell(5).setCellValue(income.getUnit() != null ? income.getUnit() : "");
                dataRow.createCell(6).setCellValue(income.getUnitPrice() != null ? income.getUnitPrice().doubleValue() : 0);
                dataRow.createCell(7).setCellValue(income.getFreight() != null ? income.getFreight().doubleValue() : 0);
                dataRow.createCell(8).setCellValue(income.getRemark() != null ? income.getRemark() : "");
            }

            // 开支 columns (10-13)
            if (i < kaiZhiSize) {
                ReconciliationDTO.ExpenseDetail exp = kaiZhi.get(i);
                if (exp.getPaymentDate() != null) {
                    dataRow.createCell(9).setCellValue(exp.getPaymentDate().format(DATE_FMT));
                }
                dataRow.createCell(10).setCellValue(exp.getPaymentType() != null ? exp.getPaymentType() : "");
                dataRow.createCell(11).setCellValue(exp.getAmount() != null ? exp.getAmount().doubleValue() : 0);
                dataRow.createCell(12).setCellValue(exp.getSummary() != null ? exp.getSummary() : "");
            }

            // Other expense columns (14-17)
            if (i < otherExpSize) {
                ReconciliationDTO.ExpenseDetail exp = otherExp.get(i);
                if (exp.getPaymentDate() != null) {
                    dataRow.createCell(13).setCellValue(exp.getPaymentDate().format(DATE_FMT));
                }
                dataRow.createCell(14).setCellValue(exp.getPaymentType() != null ? exp.getPaymentType() : "");
                dataRow.createCell(15).setCellValue(exp.getAmount() != null ? exp.getAmount().doubleValue() : 0);
                dataRow.createCell(16).setCellValue(exp.getSummary() != null ? exp.getSummary() : "");
            }
        }

        // Merged regions
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 16));  // A1:Q1 title
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, 1));   // A3:B3 label
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 2, 10));  // C3:K3 value
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 12, 16)); // M3:Q3 value
        sheet.addMergedRegion(new CellRangeAddress(3, 3, 0, 1));   // A4:B4 label
        sheet.addMergedRegion(new CellRangeAddress(3, 3, 2, 10));  // C4:K4 value
        sheet.addMergedRegion(new CellRangeAddress(3, 3, 12, 16)); // M4:Q4 value
        sheet.addMergedRegion(new CellRangeAddress(4, 4, 0, 1));   // A5:B5 label
        sheet.addMergedRegion(new CellRangeAddress(4, 4, 2, 10));  // C5:K5 value
        sheet.addMergedRegion(new CellRangeAddress(5, 5, 0, 1));   // A6:B6 label
        sheet.addMergedRegion(new CellRangeAddress(5, 5, 2, 10));  // C6:K6 value
        sheet.addMergedRegion(new CellRangeAddress(5, 5, 12, 16)); // M6:Q6 value
        sheet.addMergedRegion(new CellRangeAddress(7, 7, 0, 8));   // A8:I8 工资明细
        sheet.addMergedRegion(new CellRangeAddress(7, 7, 9, 16));  // J8:Q8 支付明细

        // Auto-size columns
        for (int i = 0; i < 17; i++) {
            sheet.autoSizeColumn(i);
        }

        wb.write(response.getOutputStream());
        wb.close();
    }

    private void writePlateReconciliationExcel(HttpServletResponse response, ReconciliationDTO data) throws IOException {
        Workbook wb = new XSSFWorkbook();

        // Styles
        CellStyle titleStyle = wb.createCellStyle();
        Font titleFont = wb.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 14);
        titleStyle.setFont(titleFont);

        CellStyle labelStyle = wb.createCellStyle();
        Font labelFont = wb.createFont();
        labelFont.setFontHeightInPoints((short) 10);
        labelStyle.setFont(labelFont);

        CellStyle valueStyle = wb.createCellStyle();
        Font valueFont = wb.createFont();
        valueFont.setBold(true);
        valueFont.setFontHeightInPoints((short) 10);
        valueStyle.setFont(valueFont);

        CellStyle headerStyle = createHeaderStyle(wb);

        CellStyle yellowFill = wb.createCellStyle();
        yellowFill.setFillForegroundColor(IndexedColors.YELLOW.getIndex());
        yellowFill.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font yellowFont = wb.createFont();
        yellowFont.setBold(true);
        yellowFont.setFontHeightInPoints((short) 10);
        yellowFill.setFont(yellowFont);

        CellStyle pinkFill = wb.createCellStyle();
        pinkFill.setFillForegroundColor(IndexedColors.ROSE.getIndex());
        pinkFill.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font pinkFont = wb.createFont();
        pinkFont.setBold(true);
        pinkFont.setFontHeightInPoints((short) 10);
        pinkFill.setFont(pinkFont);

        Sheet sheet = wb.createSheet("对账单");

        // Calculate totals
        BigDecimal freightTotal = BigDecimal.ZERO;
        if (data.getIncomeDetails() != null) {
            for (ReconciliationDTO.IncomeDetail item : data.getIncomeDetails()) {
                freightTotal = freightTotal.add(item.getFreight() != null ? item.getFreight() : BigDecimal.ZERO);
            }
        }

        BigDecimal kaiZhiTotal = BigDecimal.ZERO;
        if (data.getExpenseKaiZhiList() != null) {
            for (ReconciliationDTO.ExpenseDetail e : data.getExpenseKaiZhiList()) {
                kaiZhiTotal = kaiZhiTotal.add(e.getAmount() != null ? e.getAmount() : BigDecimal.ZERO);
            }
        }

        BigDecimal maintenanceTotal = BigDecimal.ZERO;
        BigDecimal gasTotal = BigDecimal.ZERO;
        List<ReconciliationDTO.ExpenseDetail> maintenanceList = new java.util.ArrayList<>();
        List<ReconciliationDTO.ExpenseDetail> gasList = new java.util.ArrayList<>();
        if (data.getExpenseOtherList() != null) {
            for (ReconciliationDTO.ExpenseDetail e : data.getExpenseOtherList()) {
                BigDecimal amt = e.getAmount() != null ? e.getAmount() : BigDecimal.ZERO;
                if ("维修".equals(e.getPaymentType())) {
                    maintenanceTotal = maintenanceTotal.add(amt);
                    maintenanceList.add(e);
                } else if ("加气".equals(e.getPaymentType())) {
                    gasTotal = gasTotal.add(amt);
                    gasList.add(e);
                }
            }
        }

        // Row 1: Title
        Row row1 = sheet.createRow(0);
        Cell titleCell = row1.createCell(0);
        titleCell.setCellValue(data.getTitle());
        titleCell.setCellStyle(titleStyle);

        // Row 3: 对账单位 / 账单期限
        Row row3 = sheet.createRow(2);
        row3.createCell(0).setCellValue("对账单位：");
        row3.getCell(0).setCellStyle(labelStyle);
        row3.createCell(2).setCellValue(data.getCounterparty());
        row3.getCell(2).setCellStyle(valueStyle);
        row3.createCell(11).setCellValue("账单期限：");
        row3.getCell(11).setCellStyle(labelStyle);
        String period = (data.getStartDate() != null ? data.getStartDate().format(DATE_FMT) : "")
                + "-" + (data.getEndDate() != null ? data.getEndDate().format(DATE_FMT) : "");
        row3.createCell(12).setCellValue(period);
        row3.getCell(12).setCellStyle(valueStyle);

        // Row 4: 发车数量总计 / 运费总额 / 维修总额 / 加气总额 / 开支总额
        Row row4 = sheet.createRow(3);
        row4.createCell(0).setCellValue("发车数量总计：");
        row4.getCell(0).setCellStyle(labelStyle);
        row4.createCell(2).setCellValue(data.getTotalTrips() != null ? data.getTotalTrips() : 0);
        row4.getCell(2).setCellStyle(valueStyle);
        row4.createCell(11).setCellValue("运费总额：");
        row4.getCell(11).setCellStyle(labelStyle);
        row4.createCell(12).setCellValue(freightTotal.doubleValue());
        row4.getCell(12).setCellStyle(valueStyle);
        row4.createCell(13).setCellValue("维修总额：");
        row4.getCell(13).setCellStyle(labelStyle);
        row4.createCell(14).setCellValue(maintenanceTotal.doubleValue());
        row4.getCell(14).setCellStyle(valueStyle);
        row4.createCell(15).setCellValue("加气总额：");
        row4.getCell(15).setCellStyle(labelStyle);
        row4.createCell(16).setCellValue(gasTotal.doubleValue());
        row4.getCell(16).setCellStyle(valueStyle);
        row4.createCell(17).setCellValue("开支总额：");
        row4.getCell(17).setCellStyle(labelStyle);
        row4.createCell(18).setCellValue(kaiZhiTotal.doubleValue());
        row4.getCell(18).setCellStyle(valueStyle);

        // Row 5: 支付总额(empty) / 欠款总额(empty)
        Row row5 = sheet.createRow(4);
        row5.createCell(0).setCellValue("支付总额：");
        row5.getCell(0).setCellStyle(labelStyle);
        row5.createCell(11).setCellValue("欠款总额：");
        row5.getCell(11).setCellStyle(labelStyle);

        // Row 6: 毛利
        BigDecimal grossProfit = freightTotal.subtract(kaiZhiTotal).subtract(maintenanceTotal).subtract(gasTotal);
        Row row6 = sheet.createRow(5);
        row6.createCell(11).setCellValue("毛利");
        row6.getCell(11).setCellStyle(labelStyle);
        row6.createCell(12).setCellValue(grossProfit.doubleValue());
        row6.getCell(12).setCellStyle(valueStyle);

        // Row 8: Section headers
        Row row8 = sheet.createRow(7);
        Cell incomeHeader = row8.createCell(0);
        incomeHeader.setCellValue("工资明细");
        incomeHeader.setCellStyle(yellowFill);
        Cell expenseHeader = row8.createCell(9);
        expenseHeader.setCellValue("支出明细");
        expenseHeader.setCellStyle(pinkFill);

        // Row 9: Column headers
        String[] incomeHeaders = {"日期", "摘要", "发货地点", "收货地点", "数量", "单位", "单价", "金额", "备注"};
        String[] kaiZhiHeaders = {"收付款日期", "款项类型", "金额", "摘要"};
        String[] maintenanceHeaders = {"收付款日期", "款项类型", "金额", "摘要"};
        String[] gasHeaders = {"收付款日期", "款项类型", "金额", "摘要"};
        Row row9 = sheet.createRow(8);
        for (int i = 0; i < incomeHeaders.length; i++) {
            Cell c = row9.createCell(i);
            c.setCellValue(incomeHeaders[i]);
            c.setCellStyle(headerStyle);
        }
        for (int i = 0; i < kaiZhiHeaders.length; i++) {
            Cell c = row9.createCell(9 + i);
            c.setCellValue(kaiZhiHeaders[i]);
            c.setCellStyle(headerStyle);
        }
        for (int i = 0; i < maintenanceHeaders.length; i++) {
            Cell c = row9.createCell(13 + i);
            c.setCellValue(maintenanceHeaders[i]);
            c.setCellStyle(headerStyle);
        }
        for (int i = 0; i < gasHeaders.length; i++) {
            Cell c = row9.createCell(17 + i);
            c.setCellValue(gasHeaders[i]);
            c.setCellStyle(headerStyle);
        }

        // Data rows
        List<ReconciliationDTO.IncomeDetail> incomes = data.getIncomeDetails();
        List<ReconciliationDTO.ExpenseDetail> kaiZhi = data.getExpenseKaiZhiList();

        int incomeSize = incomes != null ? incomes.size() : 0;
        int kaiZhiSize = kaiZhi != null ? kaiZhi.size() : 0;
        int maintenanceSize = maintenanceList.size();
        int gasSize = gasList.size();
        int maxRows = Math.max(incomeSize, Math.max(kaiZhiSize, Math.max(maintenanceSize, gasSize)));

        for (int i = 0; i < maxRows; i++) {
            Row dataRow = sheet.createRow(9 + i);

            // Income columns (A-I, 0-8)
            if (i < incomeSize) {
                ReconciliationDTO.IncomeDetail income = incomes.get(i);
                if (income.getDetailDate() != null) {
                    dataRow.createCell(0).setCellValue(income.getDetailDate().format(DATE_FMT));
                }
                dataRow.createCell(1).setCellValue("发货");
                dataRow.createCell(2).setCellValue(income.getOrigin() != null ? income.getOrigin() : "");
                dataRow.createCell(3).setCellValue(income.getDestination() != null ? income.getDestination() : "");
                dataRow.createCell(4).setCellValue(income.getQuantity() != null ? income.getQuantity() : 0);
                dataRow.createCell(5).setCellValue(income.getUnit() != null ? income.getUnit() : "");
                dataRow.createCell(6).setCellValue(income.getUnitPrice() != null ? income.getUnitPrice().doubleValue() : 0);
                dataRow.createCell(7).setCellValue(income.getFreight() != null ? income.getFreight().doubleValue() : 0);
                dataRow.createCell(8).setCellValue(income.getRemark() != null ? income.getRemark() : "");
            }

            // 开支 columns (J-M, 9-12)
            if (i < kaiZhiSize) {
                ReconciliationDTO.ExpenseDetail exp = kaiZhi.get(i);
                if (exp.getPaymentDate() != null) {
                    dataRow.createCell(9).setCellValue(exp.getPaymentDate().format(DATE_FMT));
                }
                dataRow.createCell(10).setCellValue(exp.getPaymentType() != null ? exp.getPaymentType() : "");
                dataRow.createCell(11).setCellValue(exp.getAmount() != null ? exp.getAmount().doubleValue() : 0);
                dataRow.createCell(12).setCellValue(exp.getSummary() != null ? exp.getSummary() : "");
            }

            // 维修 columns (N-Q, 13-16)
            if (i < maintenanceSize) {
                ReconciliationDTO.ExpenseDetail exp = maintenanceList.get(i);
                if (exp.getPaymentDate() != null) {
                    dataRow.createCell(13).setCellValue(exp.getPaymentDate().format(DATE_FMT));
                }
                dataRow.createCell(14).setCellValue(exp.getPaymentType() != null ? exp.getPaymentType() : "");
                dataRow.createCell(15).setCellValue(exp.getAmount() != null ? exp.getAmount().doubleValue() : 0);
                dataRow.createCell(16).setCellValue(exp.getSummary() != null ? exp.getSummary() : "");
            }

            // 加气 columns (R-U, 17-20)
            if (i < gasSize) {
                ReconciliationDTO.ExpenseDetail exp = gasList.get(i);
                if (exp.getPaymentDate() != null) {
                    dataRow.createCell(17).setCellValue(exp.getPaymentDate().format(DATE_FMT));
                }
                dataRow.createCell(18).setCellValue(exp.getPaymentType() != null ? exp.getPaymentType() : "");
                dataRow.createCell(19).setCellValue(exp.getAmount() != null ? exp.getAmount().doubleValue() : 0);
                dataRow.createCell(20).setCellValue(exp.getSummary() != null ? exp.getSummary() : "");
            }
        }

        // Merged regions
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 20));  // A1:T1 title
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, 1));   // A3:B3 label
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 2, 10));  // C3:K3 value
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 12, 20)); // M3:T3 value
        sheet.addMergedRegion(new CellRangeAddress(3, 3, 0, 1));   // A4:B4 label
        sheet.addMergedRegion(new CellRangeAddress(3, 3, 2, 10));  // C4:K4 value
        sheet.addMergedRegion(new CellRangeAddress(3, 3, 12, 20)); // M4:T4 value
        sheet.addMergedRegion(new CellRangeAddress(3, 3, 18, 20)); // S4:T4 开支总额
        sheet.addMergedRegion(new CellRangeAddress(4, 4, 12, 20)); // M5:T5 value
        sheet.addMergedRegion(new CellRangeAddress(5, 5, 12, 20)); // M6:T6 value
        sheet.addMergedRegion(new CellRangeAddress(6, 6, 12, 20)); // M7:T7 毛利
        sheet.addMergedRegion(new CellRangeAddress(7, 7, 0, 8));   // A8:I8 工资明细
        sheet.addMergedRegion(new CellRangeAddress(7, 7, 9, 20));  // J8:T8 支出明细

        // Auto-size columns
        for (int i = 0; i < 21; i++) {
            sheet.autoSizeColumn(i);
        }

        wb.write(response.getOutputStream());
        wb.close();
    }

    private CellStyle createHeaderStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        style.setFillForegroundColor(IndexedColors.GREEN.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        Font font = wb.createFont();
        font.setFontName("宋体");
        font.setFontHeightInPoints((short) 10);
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        return style;
    }

    private void setResponseHeader(HttpServletResponse response, String fileName) {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");
    }
}
