package com.neuedu.hospital.mapper;

import com.mybatisflex.core.BaseMapper;
import com.neuedu.hospital.entity.SysDoctor;

/**
 * 医生数据访问接口。
 *
 * <p>只声明继承 BaseMapper，单表增删改查、按 id 批量查询等能力由 MyBatis-Flex 直接提供，
 * 不需要写 XML。Mapper 的具体实现由框架在运行期动态生成。</p>
 */
public interface SysDoctorMapper extends BaseMapper<SysDoctor> {
}
