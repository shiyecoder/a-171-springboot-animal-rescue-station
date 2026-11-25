package com.rescue.service;

import com.rescue.common.PageResult;
import com.rescue.entity.AdoptionApply;

/**
 * 领养申请服务接口
 * 提供领养申请的提交、审核及查询功能
 *
 * @author rescue
 */
public interface AdoptionApplyService {

    /**
     * 分页查询领养申请列表
     *
     * @param realName    真实姓名（模糊查询）
     * @param auditStatus 审核状态
     * @param startTime   开始时间
     * @param endTime     结束时间
     * @param userId      申请人ID（用户查看自己的申请）
     * @param pageNum     页码
     * @param pageSize    每页条数
     * @return 分页结果
     */
    PageResult<AdoptionApply> findList(String realName, Integer auditStatus, String startTime, String endTime,
                                       Long userId, int pageNum, int pageSize);

    /**
     * 根据ID查询申请详情
     *
     * @param id 申请ID
     * @return 申请信息
     */
    AdoptionApply findById(Long id);

    /**
     * 提交领养申请
     *
     * @param apply 申请信息
     */
    void apply(AdoptionApply apply);

    /**
     * 审核领养申请
     *
     * @param id          申请ID
     * @param auditStatus 审核状态（1通过 2拒绝）
     * @param auditRemark 审核备注
     * @param auditBy     审核人ID
     */
    void audit(Long id, Integer auditStatus, String auditRemark, Long auditBy);
}
