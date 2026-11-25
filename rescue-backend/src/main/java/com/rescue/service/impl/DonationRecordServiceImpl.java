package com.rescue.service.impl;

import com.rescue.common.PageResult;
import com.rescue.entity.DonationRecord;
import com.rescue.mapper.DonationRecordMapper;
import com.rescue.service.DonationRecordService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 捐赠记录服务实现类
 * 实现捐赠记录的增删改查及确认业务逻辑
 *
 * @author rescue
 */
@Service
public class DonationRecordServiceImpl implements DonationRecordService {

    @Resource
    private DonationRecordMapper donationRecordMapper;

    /**
     * 分页查询捐赠记录
     */
    @Override
    public PageResult<DonationRecord> findList(String donorName, Integer donationType, Integer status,
                                                Long userId, int pageNum, int pageSize) {
        // 计算分页偏移量
        int offset = (pageNum - 1) * pageSize;
        // 查询数据列表
        List<DonationRecord> list = donationRecordMapper.findList(donorName, donationType, status, userId,
                offset, pageSize);
        // 查询总记录数
        long total = donationRecordMapper.countList(donorName, donationType, status, userId);
        return PageResult.of(list, total, pageNum, pageSize);
    }

    /**
     * 根据ID查询捐赠记录
     */
    @Override
    public DonationRecord findById(Long id) {
        return donationRecordMapper.findById(id);
    }

    /**
     * 保存捐赠记录（新增或更新）
     * 如果ID为空则新增，否则更新
     */
    @Override
    public void save(DonationRecord record) {
        if (record.getId() == null) {
            // 新增捐赠记录
            record.setCreateTime(new Date());
            record.setStatus(0); // 默认待确认
            donationRecordMapper.insert(record);
        } else {
            // 更新捐赠记录
            donationRecordMapper.update(record);
        }
    }

    /**
     * 删除捐赠记录
     */
    @Override
    public void delete(Long id) {
        donationRecordMapper.deleteById(id);
    }

    /**
     * 确认捐赠记录
     * 将捐赠状态设为已确认（status=1）
     */
    @Override
    public void confirm(Long id) {
        DonationRecord record = donationRecordMapper.findById(id);
        if (record == null) {
            throw new RuntimeException("捐赠记录不存在");
        }
        record.setStatus(1);
        donationRecordMapper.update(record);
    }
}
