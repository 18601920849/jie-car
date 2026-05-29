package com.zhtransport.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhtransport.dto.*;
import com.zhtransport.entity.PaymentRecord;
import com.zhtransport.entity.TransportDetail;
import com.zhtransport.service.PaymentRecordService;
import com.zhtransport.service.StatisticsService;
import com.zhtransport.service.TransportDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private TransportDetailService transportDetailService;

    @Autowired
    private PaymentRecordService paymentRecordService;

    @Override
    public List<SummaryDTO> getSummary(LocalDate startDate, LocalDate endDate) {
        List<TransportDetail> details = transportDetailService.getByDateRange(startDate, endDate);

        Map<String, List<TransportDetail>> grouped = details.stream()
                .filter(d -> "发货".equals(d.getType()))
                .collect(Collectors.groupingBy(
                        d -> d.getDetailDate() + "|" + d.getDriverName() + "|" + d.getUnitPrice()));

        List<SummaryDTO> result = new ArrayList<>();
        for (Map.Entry<String, List<TransportDetail>> entry : grouped.entrySet()) {
            String[] keys = entry.getKey().split("\\|");
            List<TransportDetail> items = entry.getValue();

            SummaryDTO dto = new SummaryDTO();
            dto.setDetailDate(LocalDate.parse(keys[0]));
            dto.setDriverName(keys[1]);
            dto.setUnitPrice(keys.length > 2 && !keys[2].equals("null") ? new BigDecimal(keys[2]) : null);
            dto.setTotalTrips(items.stream().mapToInt(TransportDetail::getQuantity).sum());
            dto.setTotalFreight(items.stream().map(TransportDetail::getFreight).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add));
            dto.setTotalAmount(items.stream().map(TransportDetail::getAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add));
            result.add(dto);
        }

        result.sort(Comparator.comparing(SummaryDTO::getDetailDate)
                .thenComparing(SummaryDTO::getDriverName));
        return result;
    }

    @Override
    public DailyIncomeExpenseDTO getDailyIncomeExpense(LocalDate date) {
        List<TransportDetail> details = transportDetailService.getByDateRange(date, date);

        DailyIncomeExpenseDTO dto = new DailyIncomeExpenseDTO();

        List<DailyIncomeExpenseDTO.IncomeItem> incomeList = new ArrayList<>();
        BigDecimal totalIncome = BigDecimal.ZERO;
        for (TransportDetail d : details) {
            if ("发货".equals(d.getType())) {
                DailyIncomeExpenseDTO.IncomeItem item = new DailyIncomeExpenseDTO.IncomeItem();
                item.setDetailDate(d.getDetailDate() != null ? d.getDetailDate().toString() : "");
                item.setOrigin(d.getOrigin());
                item.setDestination(d.getDestination());
                item.setQuantity(d.getQuantity());
                item.setUnit(d.getUnit());
                item.setUnitPrice(d.getUnitPrice());
                item.setFreight(d.getFreight());
                item.setRemark(d.getRemark());
                incomeList.add(item);
                totalIncome = totalIncome.add(d.getFreight() != null ? d.getFreight() : BigDecimal.ZERO);
            }
        }

        List<DailyIncomeExpenseDTO.ExpenseItem> expenseKaiZhiList = new ArrayList<>();
        List<DailyIncomeExpenseDTO.ExpenseItem> expenseOtherList = new ArrayList<>();
        BigDecimal totalExpense = BigDecimal.ZERO;
        for (TransportDetail d : details) {
            if (!"发货".equals(d.getType())) {
                DailyIncomeExpenseDTO.ExpenseItem item = new DailyIncomeExpenseDTO.ExpenseItem();
                item.setPaymentDate(d.getDetailDate() != null ? d.getDetailDate().toString() : "");
                item.setPaymentType(d.getType());
                item.setAmount(d.getFreight());
                item.setSummary(d.getRemark());
                if ("开支".equals(d.getType())) {
                    expenseKaiZhiList.add(item);
                } else {
                    expenseOtherList.add(item);
                }
                totalExpense = totalExpense.add(d.getFreight() != null ? d.getFreight() : BigDecimal.ZERO);
            }
        }

        dto.setTotalIncome(totalIncome);
        dto.setTotalExpense(totalExpense);
        dto.setBalance(totalIncome.subtract(totalExpense));
        dto.setIncomeList(incomeList);
        dto.setExpenseList(expenseKaiZhiList);
        dto.setExpenseKaiZhiList(expenseKaiZhiList);
        dto.setExpenseOtherList(expenseOtherList);
        return dto;
    }

    @Override
    public ReconciliationDTO getReconciliationByDriver(String driverName, LocalDate startDate, LocalDate endDate) {
        List<TransportDetail> details = transportDetailService.getByDriverAndDateRange(driverName, startDate, endDate);

        ReconciliationDTO dto = new ReconciliationDTO();
        dto.setTitle(driverName + "对账单");
        dto.setCounterparty(driverName);
        dto.setStartDate(startDate);
        dto.setEndDate(endDate);

        List<ReconciliationDTO.IncomeDetail> incomeDetails = new ArrayList<>();
        BigDecimal totalFreight = BigDecimal.ZERO;
        int totalTrips = 0;

        for (TransportDetail d : details) {
            if ("发货".equals(d.getType())) {
                ReconciliationDTO.IncomeDetail item = new ReconciliationDTO.IncomeDetail();
                item.setDetailDate(d.getDetailDate());
                item.setOrigin(d.getOrigin());
                item.setDestination(d.getDestination());
                item.setQuantity(d.getQuantity());
                item.setUnit(d.getUnit());
                item.setUnitPrice(d.getUnitPrice());
                item.setFreight(d.getFreight());
                item.setRemark(d.getRemark());
                incomeDetails.add(item);
                totalFreight = totalFreight.add(d.getFreight() != null ? d.getFreight() : BigDecimal.ZERO);
                totalTrips += d.getQuantity() != null ? d.getQuantity() : 0;
            }
        }

        List<ReconciliationDTO.ExpenseDetail> expenseKaiZhiList = new ArrayList<>();
        List<ReconciliationDTO.ExpenseDetail> expenseOtherList = new ArrayList<>();
        BigDecimal totalExpense = BigDecimal.ZERO;

        for (TransportDetail d : details) {
            if (!"发货".equals(d.getType())) {
                ReconciliationDTO.ExpenseDetail item = new ReconciliationDTO.ExpenseDetail();
                item.setPaymentDate(d.getDetailDate());
                item.setPaymentType(d.getType());
                item.setAmount(d.getFreight());
                item.setSummary(d.getRemark());
                if ("开支".equals(d.getType())) {
                    expenseKaiZhiList.add(item);
                } else {
                    expenseOtherList.add(item);
                }
                totalExpense = totalExpense.add(d.getFreight() != null ? d.getFreight() : BigDecimal.ZERO);
            }
        }

        dto.setTotalTrips(totalTrips);
        dto.setTotalFreight(totalFreight);
        dto.setTotalExpense(totalExpense);
        dto.setOutstanding(totalFreight.subtract(totalExpense));
        dto.setIncomeDetails(incomeDetails);
        dto.setExpenseDetails(expenseKaiZhiList);
        dto.setExpenseKaiZhiList(expenseKaiZhiList);
        dto.setExpenseOtherList(expenseOtherList);
        return dto;
    }

    @Override
    public ReconciliationDTO getReconciliationByPlate(String plateNumber, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<TransportDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TransportDetail::getLicensePlate, plateNumber);
        if (startDate != null) {
            wrapper.ge(TransportDetail::getDetailDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(TransportDetail::getDetailDate, endDate);
        }
        wrapper.orderByAsc(TransportDetail::getDetailDate);
        List<TransportDetail> details = transportDetailService.list(wrapper);

        ReconciliationDTO dto = new ReconciliationDTO();
        dto.setTitle(plateNumber + "对账单");
        dto.setCounterparty(plateNumber);
        dto.setStartDate(startDate);
        dto.setEndDate(endDate);

        List<ReconciliationDTO.IncomeDetail> incomeDetails = new ArrayList<>();
        BigDecimal totalFreight = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;
        int totalTrips = 0;

        for (TransportDetail d : details) {
            if ("发货".equals(d.getType())) {
                ReconciliationDTO.IncomeDetail item = new ReconciliationDTO.IncomeDetail();
                item.setDetailDate(d.getDetailDate());
                item.setOrigin(d.getOrigin());
                item.setDestination(d.getDestination());
                item.setQuantity(d.getQuantity());
                item.setUnit(d.getUnit());
                item.setUnitPrice(d.getUnitPrice());
                item.setFreight(d.getFreight());
                item.setRemark(d.getRemark());
                incomeDetails.add(item);
                totalFreight = totalFreight.add(d.getFreight() != null ? d.getFreight() : BigDecimal.ZERO);
                totalCost = totalCost.add(d.getCost() != null ? d.getCost() : BigDecimal.ZERO);
                totalTrips += d.getQuantity() != null ? d.getQuantity() : 0;
            }
        }

        List<ReconciliationDTO.ExpenseDetail> expenseKaiZhiList = new ArrayList<>();
        List<ReconciliationDTO.ExpenseDetail> expenseOtherList = new ArrayList<>();
        BigDecimal totalExpense = BigDecimal.ZERO;

        for (TransportDetail d : details) {
            if (!"发货".equals(d.getType())) {
                ReconciliationDTO.ExpenseDetail item = new ReconciliationDTO.ExpenseDetail();
                item.setPaymentDate(d.getDetailDate());
                item.setPaymentType(d.getType());
                item.setAmount(d.getFreight());
                item.setSummary(d.getRemark());
                if ("开支".equals(d.getType())) {
                    expenseKaiZhiList.add(item);
                } else {
                    expenseOtherList.add(item);
                }
                totalExpense = totalExpense.add(d.getFreight() != null ? d.getFreight() : BigDecimal.ZERO);
            }
        }

        dto.setTotalTrips(totalTrips);
        dto.setTotalFreight(totalFreight);
        dto.setTotalOtherCost(totalCost);
        dto.setTotalExpense(totalExpense);
        dto.setOutstanding(totalFreight.subtract(totalCost).subtract(totalExpense));
        dto.setIncomeDetails(incomeDetails);
        dto.setExpenseDetails(expenseKaiZhiList);
        dto.setExpenseKaiZhiList(expenseKaiZhiList);
        dto.setExpenseOtherList(expenseOtherList);
        return dto;
    }

    @Override
    public ReconciliationDTO getReconciliationByStation(String origin, String destination, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<TransportDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TransportDetail::getOrigin, origin);
        wrapper.eq(TransportDetail::getDestination, destination);
        if (startDate != null) {
            wrapper.ge(TransportDetail::getDetailDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(TransportDetail::getDetailDate, endDate);
        }
        wrapper.orderByAsc(TransportDetail::getDetailDate);
        List<TransportDetail> details = transportDetailService.list(wrapper);

        ReconciliationDTO dto = new ReconciliationDTO();
        dto.setTitle(origin + "-" + destination + "对账单");
        dto.setCounterparty(origin + "-" + destination);
        dto.setStartDate(startDate);
        dto.setEndDate(endDate);

        List<ReconciliationDTO.IncomeDetail> incomeDetails = new ArrayList<>();
        BigDecimal totalFreight = BigDecimal.ZERO;
        int totalTrips = 0;

        for (TransportDetail d : details) {
            if ("发货".equals(d.getType())) {
                ReconciliationDTO.IncomeDetail item = new ReconciliationDTO.IncomeDetail();
                item.setDetailDate(d.getDetailDate());
                item.setOrigin(d.getOrigin());
                item.setDestination(d.getDestination());
                item.setQuantity(d.getQuantity());
                item.setUnit(d.getUnit());
                item.setUnitPrice(d.getUnitPrice());
                item.setFreight(d.getFreight());
                item.setRemark(d.getRemark());
                incomeDetails.add(item);
                totalFreight = totalFreight.add(d.getFreight() != null ? d.getFreight() : BigDecimal.ZERO);
                totalTrips += d.getQuantity() != null ? d.getQuantity() : 0;
            }
        }

        List<ReconciliationDTO.ExpenseDetail> expenseKaiZhiList = new ArrayList<>();
        List<ReconciliationDTO.ExpenseDetail> expenseOtherList = new ArrayList<>();
        BigDecimal totalExpense = BigDecimal.ZERO;

        for (TransportDetail d : details) {
            if (!"发货".equals(d.getType())) {
                ReconciliationDTO.ExpenseDetail item = new ReconciliationDTO.ExpenseDetail();
                item.setPaymentDate(d.getDetailDate());
                item.setPaymentType(d.getType());
                item.setAmount(d.getFreight());
                item.setSummary(d.getRemark());
                if ("开支".equals(d.getType())) {
                    expenseKaiZhiList.add(item);
                } else {
                    expenseOtherList.add(item);
                }
                totalExpense = totalExpense.add(d.getFreight() != null ? d.getFreight() : BigDecimal.ZERO);
            }
        }

        dto.setTotalTrips(totalTrips);
        dto.setTotalFreight(totalFreight);
        dto.setTotalExpense(totalExpense);
        dto.setOutstanding(totalFreight.subtract(totalExpense));
        dto.setIncomeDetails(incomeDetails);
        dto.setExpenseDetails(expenseKaiZhiList);
        dto.setExpenseKaiZhiList(expenseKaiZhiList);
        dto.setExpenseOtherList(expenseOtherList);
        return dto;
    }

    @Override
    public ReconciliationDTO getReconciliationByDate(LocalDate date) {
        List<TransportDetail> details = transportDetailService.getByDateRange(date, date);

        ReconciliationDTO dto = new ReconciliationDTO();
        dto.setTitle(date + "对账单");
        dto.setCounterparty(date.toString());
        dto.setStartDate(date);
        dto.setEndDate(date);

        List<ReconciliationDTO.IncomeDetail> incomeDetails = new ArrayList<>();
        BigDecimal totalFreight = BigDecimal.ZERO;
        int totalTrips = 0;

        for (TransportDetail d : details) {
            if ("发货".equals(d.getType())) {
                ReconciliationDTO.IncomeDetail item = new ReconciliationDTO.IncomeDetail();
                item.setDetailDate(d.getDetailDate());
                item.setOrigin(d.getOrigin());
                item.setDestination(d.getDestination());
                item.setQuantity(d.getQuantity());
                item.setUnit(d.getUnit());
                item.setUnitPrice(d.getUnitPrice());
                item.setFreight(d.getFreight());
                item.setRemark(d.getRemark());
                item.setCompany(d.getCounterparty());
                item.setDriverName(d.getDriverName());
                item.setCostUnitPrice(d.getCostUnitPrice());
                item.setCost(d.getCost());
                incomeDetails.add(item);
                totalFreight = totalFreight.add(d.getFreight() != null ? d.getFreight() : BigDecimal.ZERO);
                totalTrips += d.getQuantity() != null ? d.getQuantity() : 0;
            }
        }

        List<ReconciliationDTO.ExpenseDetail> expenseKaiZhiList = new ArrayList<>();
        List<ReconciliationDTO.ExpenseDetail> expenseOtherList = new ArrayList<>();
        BigDecimal totalExpense = BigDecimal.ZERO;

        for (TransportDetail d : details) {
            if (!"发货".equals(d.getType())) {
                ReconciliationDTO.ExpenseDetail item = new ReconciliationDTO.ExpenseDetail();
                item.setPaymentDate(d.getDetailDate());
                item.setPaymentType(d.getType());
                item.setAmount(d.getFreight());
                item.setSummary(d.getRemark());
                item.setCompany(d.getCounterparty());
                if ("开支".equals(d.getType())) {
                    expenseKaiZhiList.add(item);
                } else {
                    expenseOtherList.add(item);
                }
                totalExpense = totalExpense.add(d.getFreight() != null ? d.getFreight() : BigDecimal.ZERO);
            }
        }

        dto.setTotalTrips(totalTrips);
        dto.setTotalFreight(totalFreight);
        dto.setTotalExpense(totalExpense);
        dto.setOutstanding(totalFreight.subtract(totalExpense));
        dto.setIncomeDetails(incomeDetails);
        dto.setExpenseDetails(expenseKaiZhiList);
        dto.setExpenseKaiZhiList(expenseKaiZhiList);
        dto.setExpenseOtherList(expenseOtherList);
        return dto;
    }

    @Override
    public List<String> getAllDriverNames() {
        List<TransportDetail> details = transportDetailService.list(
                new LambdaQueryWrapper<TransportDetail>()
                        .select(TransportDetail::getDriverName)
                        .isNotNull(TransportDetail::getDriverName)
                        .groupBy(TransportDetail::getDriverName));
        return details.stream()
                .map(TransportDetail::getDriverName)
                .filter(Objects::nonNull)
                .sorted()
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getAllPlateNumbers() {
        List<TransportDetail> details = transportDetailService.list(
                new LambdaQueryWrapper<TransportDetail>()
                        .select(TransportDetail::getLicensePlate)
                        .isNotNull(TransportDetail::getLicensePlate)
                        .groupBy(TransportDetail::getLicensePlate));
        return details.stream()
                .map(TransportDetail::getLicensePlate)
                .filter(Objects::nonNull)
                .sorted()
                .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, String>> getAllRoutes() {
        List<TransportDetail> details = transportDetailService.list(
                new LambdaQueryWrapper<TransportDetail>()
                        .select(TransportDetail::getOrigin, TransportDetail::getDestination)
                        .isNotNull(TransportDetail::getOrigin)
                        .isNotNull(TransportDetail::getDestination)
                        .groupBy(TransportDetail::getOrigin, TransportDetail::getDestination));

        return details.stream()
                .map(d -> {
                    Map<String, String> route = new HashMap<>();
                    route.put("origin", d.getOrigin());
                    route.put("destination", d.getDestination());
                    route.put("routeName", d.getOrigin() + "-" + d.getDestination());
                    return route;
                })
                .sorted(Comparator.comparing(r -> r.get("routeName")))
                .collect(Collectors.toList());
    }
}
