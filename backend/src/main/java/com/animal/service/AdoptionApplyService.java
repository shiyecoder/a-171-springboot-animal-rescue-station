package com.animal.service;

import com.animal.common.PageResult;
import com.animal.entity.AdoptionApply;

/**
 * 领养申请服务接口
 */
public interface AdoptionApplyService {

    /**
     * 分页查询领养申请列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param status 审核状态
     * @param userId 用户ID
     * @return 分页结果
     */
    PageResult<AdoptionApply> findPage(Integer pageNum, Integer pageSize, Integer status, Long userId);

    /**
     * 根据ID查询领养申请
     * @param id 申请ID
     * @return 领养申请
     */
    AdoptionApply findById(Long id);

    /**
     * 新增或更新领养申请
     * @param apply 领养申请
     */
    void save(AdoptionApply apply);

    /**
     * 审核领养申请
     * @param id 申请ID
     * @param status 审核状态（1-通过 2-驳回）
     * @param auditOpinion 审核意见
     */
    void audit(Long id, Integer status, String auditOpinion);

    /**
     * 根据ID删除领养申请
     * @param id 申请ID
     */
    void deleteById(Long id);
}
