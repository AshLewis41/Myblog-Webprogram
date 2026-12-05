package com.myblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.myblog.model.Experience;
import org.apache.ibatis.annotations.Mapper;

/** 经历传声筒:一行 SQL 不写,增删改查全由 BaseMapper 兜底 */
@Mapper
public interface ExperienceMapper extends BaseMapper<Experience> {
}