package com.animal.service;

import com.animal.common.PageResult;
import com.animal.entity.AdoptionRecord;

import java.util.List;
import java.util.Map;

/**
 * 领养记录服务接口
 */
public interface AdoptionRecordService {

    /**
     * 分页查询领养记录列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param userId 用户ID
     * @return 分页结果
     */
    PageResult<AdoptionRecord> findPage(Integer pageNum, Integer pageSize, Long userId);

    /**
     * 根据ID删除领养记录
     * @param id 记录ID
     */
    void deleteById(Long id);

    /**
     * 统计领养记录总数
     * @return 总数
     */
    int countTotal();

    /**
     * 按月份统计领养记录数量
     * @return 统计结果
     */
    List<Map<String, Object>> countByMonth();
}
