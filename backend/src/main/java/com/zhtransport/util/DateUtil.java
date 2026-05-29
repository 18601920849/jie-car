package com.zhtransport.util;

import java.time.LocalDate;

public class DateUtil {

    private static final LocalDate EXCEL_EPOCH = LocalDate.of(1899, 12, 30);

    /**
     * Excel日期序列号转LocalDate
     * @param serialNumber Excel日期序列号
     * @return LocalDate
     */
    public static LocalDate fromExcelSerialNumber(double serialNumber) {
        return EXCEL_EPOCH.plusDays((long) serialNumber);
    }

    /**
     * LocalDate转Excel日期序列号
     * @param date LocalDate
     * @return Excel日期序列号
     */
    public static double toExcelSerialNumber(LocalDate date) {
        return date.toEpochDay() - EXCEL_EPOCH.toEpochDay();
    }
}
