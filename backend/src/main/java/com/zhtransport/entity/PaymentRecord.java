package com.zhtransport.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("payment_record")
public class PaymentRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long detailId;

    private LocalDate paymentDate;

    private String paymentType;

    private BigDecimal amount;

    private String driverName;

    private String licensePlate;

    private String summary;

    private String category;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
