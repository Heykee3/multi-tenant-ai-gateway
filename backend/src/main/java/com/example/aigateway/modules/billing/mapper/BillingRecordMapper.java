package com.example.aigateway.modules.billing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.aigateway.modules.billing.entity.BillingRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BillingRecordMapper extends BaseMapper<BillingRecord> {
}
