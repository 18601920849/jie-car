package com.zhtransport.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zhtransport.entity.TransportDetail;
import com.zhtransport.service.TransportDetailService;
import com.zhtransport.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/details")
public class TransportDetailController {

    @Autowired
    private TransportDetailService transportDetailService;

    @GetMapping
    public Result<IPage<TransportDetail>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) String driverName,
            @RequestParam(required = false) String licensePlate,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String origin,
            @RequestParam(required = false) String destination) {
        return Result.success(transportDetailService.getDetailPage(page, size, startDate, endDate, driverName, licensePlate, type, origin, destination));
    }

    @GetMapping("/count")
    public Result<Map<String, Object>> count() {
        long total = transportDetailService.count();
        long hasDate = transportDetailService.count(new LambdaQueryWrapper<TransportDetail>()
                .isNotNull(TransportDetail::getDetailDate));
        List<TransportDetail> samples = transportDetailService.list(
                new LambdaQueryWrapper<TransportDetail>().last("LIMIT 3"));
        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("hasDate", hasDate);
        result.put("samples", samples);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<TransportDetail> getById(@PathVariable Long id) {
        return Result.success(transportDetailService.getById(id));
    }

    @PostMapping
    public Result<Boolean> save(@RequestBody TransportDetail detail) {
        calculateFields(detail);
        return Result.success(transportDetailService.save(detail));
    }

    @PutMapping("/{id}")
    public Result<Boolean> update(@PathVariable Long id, @RequestBody TransportDetail detail) {
        detail.setId(id);
        calculateFields(detail);
        return Result.success(transportDetailService.updateById(detail));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(transportDetailService.removeById(id));
    }

    private void calculateFields(TransportDetail detail) {
        if (detail.getQuantity() != null && detail.getUnitPrice() != null) {
            detail.setFreight(detail.getUnitPrice().multiply(BigDecimal.valueOf(detail.getQuantity())));
        }
        if (detail.getQuantity() != null && detail.getCostUnitPrice() != null) {
            detail.setCost(detail.getCostUnitPrice().multiply(BigDecimal.valueOf(detail.getQuantity())));
        }
        if ("发货".equals(detail.getType())) {
            BigDecimal freight = detail.getFreight() != null ? detail.getFreight() : BigDecimal.ZERO;
            BigDecimal cost = detail.getCost() != null ? detail.getCost() : BigDecimal.ZERO;
            detail.setGrossProfit(freight.subtract(cost));
        } else {
            detail.setGrossProfit(detail.getFreight() != null ? detail.getFreight().negate() : BigDecimal.ZERO);
        }
    }
}
