package com.neuedu.hospital.service.impl;

import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.neuedu.hospital.entity.SysSlot;
import com.neuedu.hospital.mapper.SysSlotMapper;
import com.neuedu.hospital.service.SysSlotService;
import org.springframework.stereotype.Service;

/**
 * 号源业务实现。
 */
@Service
public class SysSlotServiceImpl extends ServiceImpl<SysSlotMapper, SysSlot> implements SysSlotService {
}
