package com.zhtransport.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhtransport.entity.Driver;
import com.zhtransport.mapper.DriverMapper;
import com.zhtransport.service.DriverService;
import org.springframework.stereotype.Service;

@Service
public class DriverServiceImpl extends ServiceImpl<DriverMapper, Driver> implements DriverService {
}
