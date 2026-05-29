package com.zhtransport.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("transport_detail")
public class TransportDetail {

    @TableId(type = IdType.AUTO)
    private Long id;

    private LocalDate detailDate;

    private String type;

    private String origin;

    private String destination;

    private Integer quantity;

    private String unit;

    private BigDecimal unitPrice;

    private BigDecimal freight;

    private String driverName;

    private String remark;

    private String licensePlate;

    private BigDecimal costUnitPrice;

    private BigDecimal cost;

    private BigDecimal grossProfit;

    private String remark2;

    private String counterparty;

    private BigDecimal amount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
