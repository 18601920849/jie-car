package com.zhtransport.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhtransport.entity.TransportDetail;

import java.time.LocalDate;
import java.util.List;

public interface TransportDetailService extends IService<TransportDetail> {

    IPage<TransportDetail> getDetailPage(int page, int size, LocalDate startDate, LocalDate endDate,
                                         String driverName, String licensePlate, String type,
                                         String origin, String destination);

    List<TransportDetail> getByDateRange(LocalDate startDate, LocalDate endDate);

    List<TransportDetail> getByDriverAndDateRange(String driverName, LocalDate startDate, LocalDate endDate);
}
