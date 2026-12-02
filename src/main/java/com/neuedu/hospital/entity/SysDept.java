package com.neuedu.hospital.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 科室表 sys_dept。
 *
 * <p>科室是挂号业务的最上层基础数据，医生、排班都通过 deptId 间接关联到这里。</p>
 */
@Data
@Table("sys_dept")
public class SysDept {

    /** 主键，数据库自增 */
    @Id(keyType = KeyType.Auto)
    private Long id;

    /** 科室名称，如内科 */
    private String deptName;

    /** 科室编码，业务上唯一，如 NK001 */
    private String deptCode;

    /** 科室位置，如门诊楼3层 */
    private String location;

    /** 是否启用：true=可挂号，false=停用 */
    private Boolean enabled;

    /** 排序号，数字越小越靠前；前端拖拽排序只改这个字段 */
    private Integer sortNo;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 逻辑删除标记：0=未删除，查询时框架自动追加 deleted=0 */
    @Column(isLogicDelete = true)
    private Integer deleted;

}
