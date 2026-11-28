package com.neuedu.hospital.mapper;

import com.mybatisflex.core.BaseMapper;
import com.neuedu.hospital.entity.SysDept;
import org.apache.ibatis.annotations.Mapper;

/**
 * 科室数据访问接口
 */
@Mapper
public interface SysDeptMapper extends BaseMapper<SysDept> {
}
