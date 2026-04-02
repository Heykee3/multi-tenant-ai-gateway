package com.example.aigateway.modules.usage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.aigateway.modules.usage.entity.UsageEvent;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UsageEventMapper extends BaseMapper<UsageEvent> {
}
