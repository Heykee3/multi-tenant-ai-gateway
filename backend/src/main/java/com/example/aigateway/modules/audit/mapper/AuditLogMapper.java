package com.example.aigateway.modules.audit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.aigateway.modules.audit.entity.AuditLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AuditLogMapper extends BaseMapper<AuditLog> {
}
