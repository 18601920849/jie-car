package com.zhtransport.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhtransport.entity.LicensePlate;
import com.zhtransport.mapper.LicensePlateMapper;
import com.zhtransport.service.LicensePlateService;
import org.springframework.stereotype.Service;

@Service
public class LicensePlateServiceImpl extends ServiceImpl<LicensePlateMapper, LicensePlate> implements LicensePlateService {
}
