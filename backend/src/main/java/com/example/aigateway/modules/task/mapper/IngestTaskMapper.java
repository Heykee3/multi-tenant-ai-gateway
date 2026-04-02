package com.example.aigateway.modules.task.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.aigateway.modules.task.entity.IngestTask;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IngestTaskMapper extends BaseMapper<IngestTask> {
}
