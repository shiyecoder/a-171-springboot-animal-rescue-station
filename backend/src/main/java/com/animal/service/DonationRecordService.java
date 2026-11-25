package com.animal.service;

import com.animal.common.PageResult;
import com.animal.entity.DonationRecord;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 捐赠记录服务接口
 */
public interface DonationRecordService {

    /**
     * 分页查询捐赠记录列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param donorName 捐赠人姓名（模糊查询）
     * @param userId 用户ID
     * @return 分页结果
     */
    PageResult<DonationRecord> findPage(Integer pageNum, Integer pageSize, String donorName, Long userId);

    /**
     * 根据ID查询捐赠记录
     * @param id 记录ID
     * @return 捐赠记录
     */
    DonationRecord findById(Long id);

    /**
     * 新增或更新捐赠记录
     * @param record 捐赠记录
     */
    void save(DonationRecord record);

    /**
     * 根据ID删除捐赠记录
     * @param id 记录ID
     */
    void deleteById(Long id);

    /**
     * 统计捐赠总金额
     * @return 总金额
     */
    BigDecimal sumTotal();

    /**
     * 按月份统计捐赠记录数量
     * @return 统计结果
     */
    List<Map<String, Object>> countByMonth();
}
