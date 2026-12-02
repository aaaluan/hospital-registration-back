package com.neuedu.hospital.service;

import com.mybatisflex.core.service.IService;
import com.neuedu.hospital.entity.SysSlot;

/**
 * 号源业务接口。
 *
 * <p>目前只依赖 IService 提供的通用能力（保存、批量保存、按条件查询等），
 * 挂号、锁号、释放号源等业务方法在实现挂号模块时再扩展到这里。</p>
 */
public interface SysSlotService extends IService<SysSlot> {
}
