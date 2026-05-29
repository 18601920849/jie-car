package com.zhtransport.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhtransport.entity.PaymentRecord;
import com.zhtransport.mapper.PaymentRecordMapper;
import com.zhtransport.service.PaymentRecordService;
import org.springframework.stereotype.Service;

@Service
public class PaymentRecordServiceImpl extends ServiceImpl<PaymentRecordMapper, PaymentRecord> implements PaymentRecordService {
}
