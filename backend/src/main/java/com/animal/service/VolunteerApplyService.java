package com.animal.service;

import com.animal.common.PageResult;
import com.animal.entity.VolunteerApply;

/**
 * 志愿者申请服务接口
 */
public interface VolunteerApplyService {

    /**
     * 分页查询志愿者申请列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param status 审核状态
     * @param userId 用户ID
     * @return 分页结果
     */
    PageResult<VolunteerApply> findPage(Integer pageNum, Integer pageSize, Integer status, Long userId);

    /**
     * 根据ID查询志愿者申请
     * @param id 申请ID
     * @return 志愿者申请
     */
    VolunteerApply findById(Long id);

    /**
     * 新增或更新志愿者申请
     * @param apply 志愿者申请
     */
    void save(VolunteerApply apply);

    /**
     * 审核志愿者申请
     * @param id 申请ID
     * @param status 审核状态（1-通过 2-驳回）
     * @param auditOpinion 审核意见
     */
    void audit(Long id, Integer status, String auditOpinion);

    /**
     * 根据ID删除志愿者申请
     * @param id 申请ID
     */
    void deleteById(Long id);
}
