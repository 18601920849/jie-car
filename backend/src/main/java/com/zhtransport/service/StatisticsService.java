package com.zhtransport.service;

import com.zhtransport.dto.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StatisticsService {

    List<SummaryDTO> getSummary(LocalDate startDate, LocalDate endDate);

    DailyIncomeExpenseDTO getDailyIncomeExpense(LocalDate date);

    ReconciliationDTO getReconciliationByDriver(String driverName, LocalDate startDate, LocalDate endDate);

    ReconciliationDTO getReconciliationByPlate(String plateNumber, LocalDate startDate, LocalDate endDate);

    ReconciliationDTO getReconciliationByStation(String origin, String destination, LocalDate startDate, LocalDate endDate);

    ReconciliationDTO getReconciliationByDate(LocalDate date);

    List<String> getAllDriverNames();

    List<String> getAllPlateNumbers();

    List<Map<String, String>> getAllRoutes();
}
