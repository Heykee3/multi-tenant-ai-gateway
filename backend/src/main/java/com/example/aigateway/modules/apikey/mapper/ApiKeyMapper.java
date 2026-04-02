package com.example.aigateway.modules.apikey.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.aigateway.modules.apikey.entity.ApiKey;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ApiKeyMapper extends BaseMapper<ApiKey> {
}
