package com.rescue.service;

import com.rescue.common.PageResult;
import com.rescue.entity.VolunteerApply;

/**
 * 志愿者申请服务接口
 * 提供志愿者申请的提交、审核及查询功能
 *
 * @author rescue
 */
public interface VolunteerApplyService {

    /**
     * 分页查询志愿者申请列表
     *
     * @param realName    真实姓名（模糊查询）
     * @param auditStatus 审核状态
     * @param userId      申请人ID
     * @param pageNum     页码
     * @param pageSize    每页条数
     * @return 分页结果
     */
    PageResult<VolunteerApply> findList(String realName, Integer auditStatus, Long userId,
                                        int pageNum, int pageSize);

    /**
     * 根据ID查询申请详情
     *
     * @param id 申请ID
     * @return 申请信息
     */
    VolunteerApply findById(Long id);

    /**
     * 提交志愿者申请
     *
     * @param apply 申请信息
     */
    void apply(VolunteerApply apply);

    /**
     * 审核志愿者申请
     *
     * @param id          申请ID
     * @param auditStatus 审核状态（1通过 2拒绝）
     * @param auditRemark 审核备注
     */
    void audit(Long id, Integer auditStatus, String auditRemark);

    /**
     * 删除志愿者申请
     *
     * @param id 申请ID
     */
    void delete(Long id);
}
