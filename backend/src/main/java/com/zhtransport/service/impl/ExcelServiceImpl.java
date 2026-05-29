package com.zhtransport.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhtransport.entity.Driver;
import com.zhtransport.entity.LicensePlate;
import com.zhtransport.entity.Station;
import com.zhtransport.entity.TransportDetail;
import com.zhtransport.service.*;
import com.zhtransport.util.DateUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExcelServiceImpl implements ExcelService {

    private static final Logger log = LoggerFactory.getLogger(ExcelServiceImpl.class);

    @Autowired
    private TransportDetailService transportDetailService;

    @Autowired
    private DriverService driverService;

    @Autowired
    private LicensePlateService licensePlateService;

    @Autowired
    private StationService stationService;

    @Override
    public int importDetails(MultipartFile file) throws Exception {
        List<TransportDetail> allDetails = new ArrayList<>();
        int totalRows = 0;
        int skippedRows = 0;

        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(file.getBytes()))) {
            Sheet sheet = wb.getSheet("明细表");
            if (sheet == null) {
                log.error("未找到'明细表'工作表");
                return 0;
            }

            int lastRow = sheet.getLastRowNum();
            log.info("明细表共{}行(0-based)", lastRow);

            // 从第1行开始（跳过第0行表头）
            for (int r = 1; r <= lastRow; r++) {
                totalRows++;
                Row row = sheet.getRow(r);
                if (row == null) {
                    skippedRows++;
                    continue;
                }

                try {
                    TransportDetail detail = new TransportDetail();

                    // A(0): 日期
                    Object dateVal = getCellVal(row, 0);
                    if (dateVal != null) {
                        detail.setDetailDate(parseDate(dateVal));
                    }

                    // B(1): 摘要(类型)
                    Object typeVal = getCellVal(row, 1);
                    if (typeVal != null) {
                        detail.setType(typeVal.toString().trim());
                    }

                    if (detail.getDetailDate() == null || detail.getType() == null || detail.getType().isEmpty()) {
                        skippedRows++;
                        continue;
                    }

                    // C(2): 发货地点
                    Object originVal = getCellVal(row, 2);
                    if (originVal != null) detail.setOrigin(originVal.toString().trim());

                    // D(3): 收货地点
                    Object destVal = getCellVal(row, 3);
                    if (destVal != null) detail.setDestination(destVal.toString().trim());

                    // E(4): 数量
                    Object qtyVal = getCellVal(row, 4);
                    if (qtyVal != null) detail.setQuantity(toInt(qtyVal));

                    // F(5): 单位
                    Object unitVal = getCellVal(row, 5);
                    if (unitVal != null) detail.setUnit(unitVal.toString().trim());

                    // G(6): 单价
                    Object upVal = getCellVal(row, 6);
                    if (upVal != null) detail.setUnitPrice(toBigDecimal(upVal));

                    // H(7): 运费
                    Object freightVal = getCellVal(row, 7);
                    if (freightVal != null) detail.setFreight(toBigDecimal(freightVal));

                    // I(8): 司机
                    Object driverVal = getCellVal(row, 8);
                    if (driverVal != null) detail.setDriverName(driverVal.toString().trim());

                    // J(9): 备注
                    Object remarkVal = getCellVal(row, 9);
                    if (remarkVal != null) detail.setRemark(remarkVal.toString().trim());

                    // K(10): 车牌
                    Object plateVal = getCellVal(row, 10);
                    if (plateVal != null) detail.setLicensePlate(plateVal.toString().trim());

                    // L(11): 成本单价
                    Object costUpVal = getCellVal(row, 11);
                    if (costUpVal != null) detail.setCostUnitPrice(toBigDecimal(costUpVal));

                    // M(12): 成本
                    Object costVal = getCellVal(row, 12);
                    if (costVal != null) detail.setCost(toBigDecimal(costVal));

                    // N(13): 毛利
                    Object gpVal = getCellVal(row, 13);
                    if (gpVal != null) detail.setGrossProfit(toBigDecimal(gpVal));

                    // O(14): 备注2
                    Object remark2Val = getCellVal(row, 14);
                    if (remark2Val != null) detail.setRemark2(remark2Val.toString().trim());

                    // P(15): 对方
                    Object cpVal = getCellVal(row, 15);
                    if (cpVal != null) detail.setCounterparty(cpVal.toString().trim());

                    // Q(16): 金额
                    Object amtVal = getCellVal(row, 16);
                    if (amtVal != null) detail.setAmount(toBigDecimal(amtVal));

                    allDetails.add(detail);

                    // 调试：打印前几条加气记录的原始单元格值
                    if ("加气".equals(detail.getType()) && allDetails.size() <= 5) {
                        log.info("加气POI读取[{}]: row={}, A={}, B={}, H={}, I={}, J={}, O={}",
                                allDetails.size(), r,
                                getCellVal(row, 0), getCellVal(row, 1), getCellVal(row, 7),
                                getCellVal(row, 8), getCellVal(row, 9), getCellVal(row, 14));
                    }

                    if (allDetails.size() <= 3) {
                        log.info("样本记录[{}]: 日期={}, 类型={}, 运费={}, 司机={}",
                                allDetails.size(), detail.getDetailDate(), detail.getType(),
                                detail.getFreight(), detail.getDriverName());
                    }

                } catch (Exception e) {
                    skippedRows++;
                    log.warn("解析第{}行失败: {}", r, e.getMessage());
                }
            }
        }

        log.info("Excel解析完成: 总行数={}, 有效记录={}, 跳过={}", totalRows, allDetails.size(), skippedRows);

        if (!allDetails.isEmpty()) {
            transportDetailService.saveBatch(allDetails, 500);
            log.info("成功保存{}条记录到数据库", allDetails.size());
            importBasicData(allDetails);
        }

        return allDetails.size();
    }

    private Object getCellVal(Row row, int colIdx) {
        Cell cell = row.getCell(colIdx, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue();
            case NUMERIC: return cell.getNumericCellValue();
            case BOOLEAN: return cell.getBooleanCellValue();
            case FORMULA:
                try {
                    return cell.getNumericCellValue();
                } catch (Exception e) {
                    try {
                        return cell.getStringCellValue();
                    } catch (Exception e2) {
                        return null;
                    }
                }
            default: return null;
        }
    }

    private LocalDate parseDate(Object dateVal) {
        if (dateVal == null) return null;

        // Excel 日期序列号 (数字)
        if (dateVal instanceof Number) {
            return DateUtil.fromExcelSerialNumber(((Number) dateVal).doubleValue());
        }

        String dateStr = dateVal.toString().trim();

        // yyyy-MM-dd 格式
        if (dateStr.matches("\\d{4}-\\d{1,2}-\\d{1,2}")) {
            try {
                return LocalDate.parse(dateStr);
            } catch (Exception e) {
                // continue
            }
        }

        // yyyy/MM/dd 格式
        if (dateStr.matches("\\d{4}/\\d{1,2}/\\d{1,2}")) {
            try {
                String[] parts = dateStr.split("/");
                return LocalDate.of(
                        Integer.parseInt(parts[0]),
                        Integer.parseInt(parts[1]),
                        Integer.parseInt(parts[2]));
            } catch (Exception e) {
                // continue
            }
        }

        // yyyyMMdd 格式
        if (dateStr.matches("\\d{8}")) {
            try {
                return LocalDate.of(
                        Integer.parseInt(dateStr.substring(0, 4)),
                        Integer.parseInt(dateStr.substring(4, 6)),
                        Integer.parseInt(dateStr.substring(6, 8)));
            } catch (Exception e) {
                // continue
            }
        }

        // 中文格式: M月D日 (如 "5月19日", "4月21日")
        if (dateStr.contains("月") && dateStr.contains("日")) {
            try {
                String cleaned = dateStr.replace("月", ",").replace("日", "");
                String[] parts = cleaned.split(",");
                int month = Integer.parseInt(parts[0].trim());
                int day = Integer.parseInt(parts[1].trim());
                // 默认使用2026年（根据数据文件命名推断）
                return LocalDate.of(2026, month, day);
            } catch (Exception e) {
                // continue
            }
        }

        // 纯数字日期: 如 "421" 表示4月21日
        if (dateStr.matches("\\d{3,4}")) {
            try {
                int val = Integer.parseInt(dateStr);
                int month, day;
                if (val >= 1000) {
                    month = val / 100;
                    day = val % 100;
                } else {
                    month = val / 10;
                    day = val % 10;
                }
                if (month >= 1 && month <= 12 && day >= 1 && day <= 31) {
                    return LocalDate.of(2026, month, day);
                }
            } catch (Exception e) {
                // continue
            }
        }

        log.warn("无法解析日期: {}", dateVal);
        return null;
    }

    private Integer toInt(Object val) {
        if (val == null) return null;
        if (val instanceof Number) return ((Number) val).intValue();
        try {
            return Integer.parseInt(val.toString().trim());
        } catch (Exception e) {
            return null;
        }
    }

    private BigDecimal toBigDecimal(Object val) {
        if (val == null) return null;
        if (val instanceof Number) return new BigDecimal(val.toString());
        try {
            return new BigDecimal(val.toString().trim());
        } catch (Exception e) {
            return null;
        }
    }

    private void importBasicData(List<TransportDetail> details) {
        // 已有的基础数据
        Set<String> existingDrivers = driverService.list().stream()
                .map(Driver::getName).collect(Collectors.toSet());
        Set<String> existingPlates = licensePlateService.list().stream()
                .map(LicensePlate::getPlateNumber).collect(Collectors.toSet());
        Set<String> existingRoutes = stationService.list().stream()
                .map(s -> s.getOrigin() + "-" + s.getDestination()).collect(Collectors.toSet());

        // 从导入数据中提取
        Set<String> newDrivers = new LinkedHashSet<>();
        Set<String> newPlates = new LinkedHashSet<>();
        Set<String> newRoutes = new LinkedHashSet<>();

        for (TransportDetail d : details) {
            if (d.getDriverName() != null && !d.getDriverName().isEmpty()) {
                newDrivers.add(d.getDriverName());
            }
            if (d.getLicensePlate() != null && !d.getLicensePlate().isEmpty()) {
                newPlates.add(d.getLicensePlate());
            }
            if (d.getOrigin() != null && d.getDestination() != null
                    && !d.getOrigin().isEmpty() && !d.getDestination().isEmpty()) {
                newRoutes.add(d.getOrigin() + "-" + d.getDestination());
            }
        }

        // 保存新司机
        List<Driver> driversToSave = newDrivers.stream()
                .filter(name -> !existingDrivers.contains(name))
                .map(name -> {
                    Driver driver = new Driver();
                    driver.setName(name);
                    return driver;
                })
                .collect(Collectors.toList());
        if (!driversToSave.isEmpty()) {
            driverService.saveBatch(driversToSave);
            log.info("自动导入{}个司机: {}", driversToSave.size(),
                    driversToSave.stream().map(Driver::getName).collect(Collectors.joining(", ")));
        }

        // 保存新车牌
        List<LicensePlate> platesToSave = newPlates.stream()
                .filter(plate -> !existingPlates.contains(plate))
                .map(plate -> {
                    LicensePlate lp = new LicensePlate();
                    lp.setPlateNumber(plate);
                    // 查找对应的司机名称
                    details.stream()
                            .filter(d -> plate.equals(d.getLicensePlate()) && d.getDriverName() != null)
                            .findFirst()
                            .ifPresent(d -> lp.setDriverName(d.getDriverName()));
                    return lp;
                })
                .collect(Collectors.toList());
        if (!platesToSave.isEmpty()) {
            licensePlateService.saveBatch(platesToSave);
            log.info("自动导入{}个车牌: {}", platesToSave.size(),
                    platesToSave.stream().map(LicensePlate::getPlateNumber).collect(Collectors.joining(", ")));
        }

        // 保存新站点路线
        List<Station> stationsToSave = newRoutes.stream()
                .filter(route -> !existingRoutes.contains(route))
                .map(route -> {
                    String[] parts = route.split("-", 2);
                    Station station = new Station();
                    station.setOrigin(parts[0]);
                    station.setDestination(parts[1]);
                    station.setRouteName(route);
                    station.setName(route);
                    return station;
                })
                .collect(Collectors.toList());
        if (!stationsToSave.isEmpty()) {
            stationService.saveBatch(stationsToSave);
            log.info("自动导入{}条路线: {}", stationsToSave.size(),
                    stationsToSave.stream().map(Station::getRouteName).collect(Collectors.joining(", ")));
        }
    }
}
