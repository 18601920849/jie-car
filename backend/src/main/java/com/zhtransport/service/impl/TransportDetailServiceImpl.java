package com.zhtransport.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhtransport.entity.TransportDetail;
import com.zhtransport.mapper.TransportDetailMapper;
import com.zhtransport.service.TransportDetailService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class TransportDetailServiceImpl extends ServiceImpl<TransportDetailMapper, TransportDetail>
        implements TransportDetailService {

    @Override
    public IPage<TransportDetail> getDetailPage(int page, int size, LocalDate startDate, LocalDate endDate,
                                                 String driverName, String licensePlate, String type,
                                                 String origin, String destination) {
        LambdaQueryWrapper<TransportDetail> wrapper = new LambdaQueryWrapper<>();
        if (startDate != null) {
            wrapper.ge(TransportDetail::getDetailDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(TransportDetail::getDetailDate, endDate);
        }
        if (driverName != null && !driverName.isEmpty()) {
            wrapper.eq(TransportDetail::getDriverName, driverName);
        }
        if (licensePlate != null && !licensePlate.isEmpty()) {
            wrapper.eq(TransportDetail::getLicensePlate, licensePlate);
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq(TransportDetail::getType, type);
        }
        if (origin != null && !origin.isEmpty()) {
            wrapper.eq(TransportDetail::getOrigin, origin);
        }
        if (destination != null && !destination.isEmpty()) {
            wrapper.eq(TransportDetail::getDestination, destination);
        }
        wrapper.orderByDesc(TransportDetail::getDetailDate)
               .orderByAsc(TransportDetail::getId);
        return page(new Page<>(page, size), wrapper);
    }

    @Override
    public List<TransportDetail> getByDateRange(LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<TransportDetail> wrapper = new LambdaQueryWrapper<>();
        if (startDate != null) {
            wrapper.ge(TransportDetail::getDetailDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(TransportDetail::getDetailDate, endDate);
        }
        wrapper.orderByAsc(TransportDetail::getDetailDate)
               .orderByAsc(TransportDetail::getId);
        return list(wrapper);
    }

    @Override
    public List<TransportDetail> getByDriverAndDateRange(String driverName, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<TransportDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TransportDetail::getDriverName, driverName);
        if (startDate != null) {
            wrapper.ge(TransportDetail::getDetailDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(TransportDetail::getDetailDate, endDate);
        }
        wrapper.orderByAsc(TransportDetail::getDetailDate);
        return list(wrapper);
    }
}
