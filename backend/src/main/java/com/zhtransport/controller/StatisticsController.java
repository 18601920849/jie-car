package com.zhtransport.controller;

import com.zhtransport.dto.*;
import com.zhtransport.service.StatisticsService;
import com.zhtransport.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/summary")
    public Result<List<SummaryDTO>> getSummary(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.success(statisticsService.getSummary(startDate, endDate));
    }

    @GetMapping("/daily-income-expense")
    public Result<DailyIncomeExpenseDTO> getDailyIncomeExpense(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        return Result.success(statisticsService.getDailyIncomeExpense(date));
    }

    @GetMapping("/reconciliation/driver")
    public Result<ReconciliationDTO> getReconciliationByDriver(
            @RequestParam String driverName,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.success(statisticsService.getReconciliationByDriver(driverName, startDate, endDate));
    }

    @GetMapping("/reconciliation/plate")
    public Result<ReconciliationDTO> getReconciliationByPlate(
            @RequestParam String plateNumber,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.success(statisticsService.getReconciliationByPlate(plateNumber, startDate, endDate));
    }

    @GetMapping("/reconciliation/station")
    public Result<ReconciliationDTO> getReconciliationByStation(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.success(statisticsService.getReconciliationByStation(origin, destination, startDate, endDate));
    }

    @GetMapping("/reconciliation/date")
    public Result<ReconciliationDTO> getReconciliationByDate(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        return Result.success(statisticsService.getReconciliationByDate(date));
    }

    @GetMapping("/drivers")
    public Result<List<String>> getAllDriverNames() {
        return Result.success(statisticsService.getAllDriverNames());
    }

    @GetMapping("/plates")
    public Result<List<String>> getAllPlateNumbers() {
        return Result.success(statisticsService.getAllPlateNumbers());
    }

    @GetMapping("/routes")
    public Result<List<Map<String, String>>> getAllRoutes() {
        return Result.success(statisticsService.getAllRoutes());
    }
}
