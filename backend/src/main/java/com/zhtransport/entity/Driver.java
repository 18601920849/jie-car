package com.zhtransport.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("driver")
public class Driver {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String phone;

    private String address;

    @TableLogic(value = "1", delval = "0")
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
