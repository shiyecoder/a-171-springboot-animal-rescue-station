package com.animal.service.impl;

import com.animal.common.PageResult;
import com.animal.entity.VolunteerApply;
import com.animal.mapper.SysUserRoleMapper;
import com.animal.mapper.VolunteerApplyMapper;
import com.animal.service.VolunteerApplyService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 志愿者申请服务实现类
 */
@Service
public class VolunteerApplyServiceImpl implements VolunteerApplyService {

    @Autowired
    private VolunteerApplyMapper volunteerApplyMapper;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    /**
     * 分页查询志愿者申请列表
     */
    @Override
    public PageResult<VolunteerApply> findPage(Integer pageNum, Integer pageSize, Integer status, Long userId) {
        PageHelper.startPage(pageNum, pageSize);
        List<VolunteerApply> list = volunteerApplyMapper.selectPage(status, userId);
        PageInfo<VolunteerApply> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal());
    }

    /**
     * 根据ID查询志愿者申请
     */
    @Override
    public VolunteerApply findById(Long id) {
        return volunteerApplyMapper.selectById(id);
    }

    /**
     * 新增或更新志愿者申请
     */
    @Override
    public void save(VolunteerApply apply) {
        if (apply.getId() == null || apply.getId() == 0) {
            apply.setStatus(0);
            volunteerApplyMapper.insert(apply);
        } else {
            volunteerApplyMapper.update(apply);
        }
    }

    /**
     * 审核志愿者申请：更新状态和审核意见，审核通过则将用户角色更新为志愿者（roleId=2）
     */
    @Override
    public void audit(Long id, Integer status, String auditOpinion) {
        VolunteerApply apply = volunteerApplyMapper.selectById(id);
        if (apply == null) {
            throw new RuntimeException("志愿者申请不存在");
        }
        apply.setStatus(status);
        apply.setAuditOpinion(auditOpinion);
        apply.setAuditTime(new Date());
        volunteerApplyMapper.update(apply);

        // 审核通过：将用户角色更新为志愿者（roleId=2）
        if (status == 1) {
            sysUserRoleMapper.deleteByUserId(apply.getUserId());
            sysUserRoleMapper.insertUserRole(apply.getUserId(), 2L);
        }
    }

    /**
     * 根据ID删除志愿者申请
     */
    @Override
    public void deleteById(Long id) {
        volunteerApplyMapper.deleteById(id);
    }
}
