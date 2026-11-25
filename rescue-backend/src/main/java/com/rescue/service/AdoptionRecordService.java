package com.rescue.service;

import com.rescue.common.PageResult;
import com.rescue.entity.AdoptionRecord;

/**
 * 领养记录服务接口
 * 提供领养记录的查询及回访功能
 *
 * @author rescue
 */
public interface AdoptionRecordService {

    /**
     * 分页查询领养记录
     *
     * @param username     领养人用户名（模糊查询）
     * @param followStatus 回访状态
     * @param pageNum      页码
     * @param pageSize     每页条数
     * @return 分页结果
     */
    PageResult<AdoptionRecord> findList(String username, String nickname, String animalName, Integer followStatus, int pageNum, int pageSize);

    /**
     * 根据ID查询领养记录
     *
     * @param id 记录ID
     * @return 领养记录
     */
    AdoptionRecord findById(Long id);

    /**
     * 回访领养记录
     *
     * @param id           记录ID
     * @param followRemark 回访备注
     */
    void follow(Long id, String followRemark);
}
