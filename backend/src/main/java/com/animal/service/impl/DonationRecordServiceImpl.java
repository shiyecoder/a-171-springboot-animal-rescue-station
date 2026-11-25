package com.animal.service.impl;

import com.animal.common.PageResult;
import com.animal.entity.DonationRecord;
import com.animal.mapper.DonationRecordMapper;
import com.animal.service.DonationRecordService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 捐赠记录服务实现类
 */
@Service
public class DonationRecordServiceImpl implements DonationRecordService {

    @Autowired
    private DonationRecordMapper donationRecordMapper;

    /**
     * 分页查询捐赠记录列表
     */
    @Override
    public PageResult<DonationRecord> findPage(Integer pageNum, Integer pageSize, String donorName, Long userId) {
        PageHelper.startPage(pageNum, pageSize);
        List<DonationRecord> list = donationRecordMapper.selectPage(donorName, userId);
        PageInfo<DonationRecord> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal());
    }

    /**
     * 根据ID查询捐赠记录
     */
    @Override
    public DonationRecord findById(Long id) {
        return donationRecordMapper.selectById(id);
    }

    /**
     * 新增或更新捐赠记录
     */
    @Override
    public void save(DonationRecord record) {
        if (record.getId() == null || record.getId() == 0) {
            donationRecordMapper.insert(record);
        } else {
            donationRecordMapper.update(record);
        }
    }

    /**
     * 根据ID删除捐赠记录
     */
    @Override
    public void deleteById(Long id) {
        donationRecordMapper.deleteById(id);
    }

    /**
     * 统计捐赠总金额
     */
    @Override
    public BigDecimal sumTotal() {
        return donationRecordMapper.sumTotal();
    }

    /**
     * 按月份统计捐赠记录数量
     */
    @Override
    public List<Map<String, Object>> countByMonth() {
        return donationRecordMapper.countByMonth();
    }
}
