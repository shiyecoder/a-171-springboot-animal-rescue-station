package com.rescue.service;

import com.rescue.common.PageResult;
import com.rescue.entity.DonationRecord;

/**
 * 捐赠记录服务接口
 * 提供捐赠记录的增删改查及确认功能
 *
 * @author rescue
 */
public interface DonationRecordService {

    /**
     * 分页查询捐赠记录
     *
     * @param donorName    捐赠人姓名（模糊查询）
     * @param donationType 捐赠类型
     * @param status       状态
     * @param userId       捐赠人ID
     * @param pageNum      页码
     * @param pageSize     每页条数
     * @return 分页结果
     */
    PageResult<DonationRecord> findList(String donorName, Integer donationType, Integer status,
                                        Long userId, int pageNum, int pageSize);

    /**
     * 根据ID查询捐赠记录
     *
     * @param id 记录ID
     * @return 捐赠记录
     */
    DonationRecord findById(Long id);

    /**
     * 保存捐赠记录（新增或更新）
     *
     * @param record 捐赠记录
     */
    void save(DonationRecord record);

    /**
     * 删除捐赠记录
     *
     * @param id 记录ID
     */
    void delete(Long id);

    /**
     * 确认捐赠记录
     *
     * @param id 记录ID
     */
    void confirm(Long id);
}
