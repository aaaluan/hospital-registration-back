package com.neuedu.hospital.mapper;

import com.mybatisflex.core.BaseMapper;
import com.neuedu.hospital.entity.SysSlot;

/**
 * 号源数据访问接口。
 *
 * <p>只有基础 CRUD 能力，业务方法（如批量锁号、释放过期号）后续可按需在此扩展，
 * 或直接在 Service 层用 QueryWrapper 组合实现。</p>
 */
public interface SysSlotMapper extends BaseMapper<SysSlot> {
}
