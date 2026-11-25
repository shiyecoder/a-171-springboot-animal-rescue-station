package com.rescue.service;

import com.rescue.common.PageResult;
import com.rescue.entity.RescueRecord;

/**
 * 救助记录服务接口
 * 提供救助记录的增删改查功能
 *
 * @author rescue
 */
public interface RescueRecordService {

    /**
     * 分页查询救助记录
     *
     * @param rescuer   救助人（模糊查询）
     * @param status    处理状态
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param pageNum   页码
     * @param pageSize  每页条数
     * @return 分页结果
     */
    PageResult<RescueRecord> findList(String rescuer, String rescueLocation, Integer status, String startTime, String endTime,
                                      int pageNum, int pageSize);

    /**
     * 根据ID查询救助记录
     *
     * @param id 记录ID
     * @return 救助记录
     */
    RescueRecord findById(Long id);

    /**
     * 保存救助记录（新增或更新）
     *
     * @param record 救助记录
     */
    void save(RescueRecord record);

    /**
     * 删除救助记录
     *
     * @param id 记录ID
     */
    void delete(Long id);
}
