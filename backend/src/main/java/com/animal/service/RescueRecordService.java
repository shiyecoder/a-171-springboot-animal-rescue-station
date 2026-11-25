package com.animal.service;

import com.animal.common.PageResult;
import com.animal.entity.RescueRecord;

import java.util.List;
import java.util.Map;

/**
 * 救助记录服务接口
 */
public interface RescueRecordService {

    /**
     * 分页查询救助记录列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param rescuer 救助人（模糊查询）
     * @param animalId 动物ID
     * @return 分页结果
     */
    PageResult<RescueRecord> findPage(Integer pageNum, Integer pageSize, String rescuer, Long animalId);

    /**
     * 根据ID查询救助记录
     * @param id 记录ID
     * @return 救助记录
     */
    RescueRecord findById(Long id);

    /**
     * 新增或更新救助记录
     * @param record 救助记录
     */
    void save(RescueRecord record);

    /**
     * 根据ID删除救助记录
     * @param id 记录ID
     */
    void deleteById(Long id);

    /**
     * 统计救助记录总数
     * @return 总数
     */
    int countTotal();

    /**
     * 按月份统计救助记录数量
     * @return 统计结果
     */
    List<Map<String, Object>> countByMonth();
}
