package com.neuedu.hospital.vo;

import lombok.Data;

/**
 * 号源展示对象。
 *
 * <p>为什么不直接返回实体 SysSlot？实体里有 createTime、updateTime、lockExpire 这些
 * 只对后端有意义的字段。直接返回会把内部实现暴露给前端，以后改表结构还会被动“改接口”。
 * 用 VO 只暴露前端真正需要的字段，接口更稳定。</p>
 */
@Data
public class SlotVO {

    /** 号源 id */
    private Long id;

    /** 号序：第几个号，从 1 开始 */
    private Integer seqNo;

    /** 状态：0=可挂号，1=已占用 */
    private Integer status;

}
