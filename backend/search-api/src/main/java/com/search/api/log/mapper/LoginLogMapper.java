package com.search.api.log.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.search.api.log.entity.LoginLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LoginLogMapper extends BaseMapper<LoginLog> {
}