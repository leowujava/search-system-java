package com.search.api.log.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.search.api.log.entity.OperLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OperLogMapper extends BaseMapper<OperLog> {
}