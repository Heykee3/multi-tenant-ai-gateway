package com.example.aigateway.modules.billing.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("recharge_record")
public class RechargeRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private String rechargeNo;
    private BigDecimal amount;
    private String currency;
    private String channel;
    private Integer status;
    private String remark;
    private Long createdBy;
    private LocalDateTime createdAt;
}
