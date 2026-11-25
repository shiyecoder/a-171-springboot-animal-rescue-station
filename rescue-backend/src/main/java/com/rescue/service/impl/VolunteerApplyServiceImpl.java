package com.rescue.service.impl;

import com.rescue.common.PageResult;
import com.rescue.entity.VolunteerApply;
import com.rescue.mapper.VolunteerApplyMapper;
import com.rescue.service.VolunteerApplyService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 志愿者申请服务实现类
 * 实现志愿者申请的提交、审核及查询业务逻辑
 *
 * @author rescue
 */
@Service
public class VolunteerApplyServiceImpl implements VolunteerApplyService {

    @Resource
    private VolunteerApplyMapper volunteerApplyMapper;

    /**
     * 分页查询志愿者申请列表
     */
    @Override
    public PageResult<VolunteerApply> findList(String realName, Integer auditStatus, Long userId,
                                                int pageNum, int pageSize) {
        // 计算分页偏移量
        int offset = (pageNum - 1) * pageSize;
        // 查询数据列表
        List<VolunteerApply> list = volunteerApplyMapper.findList(realName, auditStatus, userId, offset, pageSize);
        // 查询总记录数
        long total = volunteerApplyMapper.countList(realName, auditStatus, userId);
        return PageResult.of(list, total, pageNum, pageSize);
    }

    /**
     * 根据ID查询申请详情
     */
    @Override
    public VolunteerApply findById(Long id) {
        return volunteerApplyMapper.findById(id);
    }

    /**
     * 提交志愿者申请
     * 设置申请时间和初始审核状态为待审核
     */
    @Override
    public void apply(VolunteerApply apply) {
        apply.setCreateTime(new Date());
        apply.setAuditStatus(0); // 待审核
        volunteerApplyMapper.insert(apply);
    }

    /**
     * 审核志愿者申请
     * 更新审核状态和审核备注
     */
    @Override
    public void audit(Long id, Integer auditStatus, String auditRemark) {
        VolunteerApply apply = volunteerApplyMapper.findById(id);
        if (apply == null) {
            throw new RuntimeException("申请记录不存在");
        }
        apply.setAuditStatus(auditStatus);
        apply.setAuditRemark(auditRemark);
        volunteerApplyMapper.update(apply);
    }

    /**
     * 删除志愿者申请
     */
    @Override
    public void delete(Long id) {
        volunteerApplyMapper.deleteById(id);
    }
}
