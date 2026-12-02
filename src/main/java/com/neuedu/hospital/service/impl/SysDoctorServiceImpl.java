package com.neuedu.hospital.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.neuedu.hospital.common.exception.BusinessException;
import com.neuedu.hospital.entity.SysDept;
import com.neuedu.hospital.entity.SysDoctor;
import com.neuedu.hospital.entity.SysTitle;
import com.neuedu.hospital.mapper.SysDoctorMapper;
import com.neuedu.hospital.service.SysDeptService;
import com.neuedu.hospital.service.SysDoctorService;
import com.neuedu.hospital.service.SysTitleService;
import com.neuedu.hospital.vo.DoctorForm;
import com.neuedu.hospital.vo.DoctorVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 医生业务实现。
 *
 * <p>职责：医生分页查询时把 deptId / titleId 翻译成科室名、职称名、挂号费；
 * 新增医生时校验科室和职称是否真实存在。</p>
 */
@Service
public class SysDoctorServiceImpl extends ServiceImpl<SysDoctorMapper, SysDoctor> implements SysDoctorService {

    private final SysDeptService deptService;
    private final SysTitleService titleService;

    /**
     * 构造器注入：deptService、titleService 都是 Spring 管理的 Bean，
     * 用 final 保证注入后不会被意外替换。
     */
    public SysDoctorServiceImpl(SysDeptService deptService, SysTitleService titleService) {
        this.deptService = deptService;
        this.titleService = titleService;
    }

    /**
     * 分页查询医生，并组装科室名、职称名、挂号费。
     *
     * @param pageNo     页码
     * @param pageSize   每页条数
     * @param deptId     科室过滤，null 表示不过滤
     * @param doctorName 姓名模糊匹配，null/空白表示不过滤
     * @return 分页结果（records 为 DoctorVO）
     */
    @Override
    public Page<DoctorVO> pageDoctor(int pageNo, int pageSize, Long deptId, String doctorName) {
        // 第三个参数是“条件是否生效”：为 false 时该 where 片段不会拼进 SQL，
        // 这样就避免了写 if 判断来动态拼 SQL
        QueryWrapper wrapper = QueryWrapper.create()
                .eq("dept_id", deptId, deptId != null)
                .like("doctor_name", doctorName, doctorName != null && !doctorName.isBlank())
                .orderBy("id", true);

        Page<SysDoctor> page = page(Page.of(pageNo, pageSize), wrapper);

        List<SysDoctor> rows = page.getRecords();

        // 本页医生涉及的科室 id 去重后一次查出来，避免循环里逐条查库（N+1 问题）
        Map<Long, String> deptNames = rows.isEmpty() ? Map.of()
                : deptService.listByIds(rows.stream().map(SysDoctor::getDeptId).distinct().toList())
                .stream().collect(Collectors.toMap(SysDept::getId, SysDept::getDeptName));

        // 同理，职称一次查出并按 id 建索引，供下面 O(1) 取用
        Map<Long, SysTitle> titles = rows.isEmpty() ? Map.of()
                : titleService.listByIds(rows.stream().map(SysDoctor::getTitleId).distinct().toList())
                .stream().collect(Collectors.toMap(SysTitle::getId, t -> t));

        List<DoctorVO> vos = rows.stream().map(d -> {
            DoctorVO vo = new DoctorVO();
            vo.setId(d.getId());
            vo.setDoctorName(d.getDoctorName());
            vo.setGender(d.getGender());
            vo.setDeptId(d.getDeptId());
            // 科室/职称数据可能已被删除导致查不到，get 返回 null，前端显示为空即可
            vo.setDeptName(deptNames.get(d.getDeptId()));
            vo.setTitleId(d.getTitleId());
            SysTitle title = titles.get(d.getTitleId());
            if (title != null) {
                vo.setTitleName(title.getTitleName());
                vo.setRegFee(title.getRegFee());
            }
            vo.setSpecialty(d.getSpecialty());
            vo.setEnabled(d.getEnabled());
            return vo;
        }).toList();

        // 分页元数据（页码/每页条数/总条数）沿用原 Page，只把 records 换成 VO
        Page<DoctorVO> result = Page.of(page.getPageNumber(), page.getPageSize(), page.getTotalRow());
        result.setRecords(vos);
        return result;
    }

    /**
     * 新增医生。
     *
     * <p>事务边界：先查科室、再查职称、最后 insert，中间任何一步抛异常都应整体回滚，
     * 所以整方法加 @Transactional。当前只有一次写库，但保留事务可以让以后扩展为
     * “同时创建账号/医生科室关联”时不用再改结构。</p>
     *
     * @param form 医生表单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createDoctor(DoctorForm form) {
        // 校验科室存在：库里的 dept_id 没有外键约束，只能应用层兜底，否则会插入一条“孤儿”医生
        if (deptService.getById(form.getDeptId()) == null) {
            throw new BusinessException("科室不存在");
        }
        // 校验职称存在：职称决定挂号费，无效的 title_id 会导致列表里挂号费为空
        if (titleService.getById(form.getTitleId()) == null) {
            throw new BusinessException("职称不存在");
        }
        SysDoctor doctor = new SysDoctor();
        doctor.setDeptId(form.getDeptId());
        doctor.setTitleId(form.getTitleId());
        doctor.setDoctorName(form.getDoctorName());
        doctor.setGender(form.getGender());
        doctor.setSpecialty(form.getSpecialty());
        doctor.setIntro(form.getIntro());
        // 新医生默认启用，可接诊
        doctor.setEnabled(true);
        save(doctor);
    }

}
