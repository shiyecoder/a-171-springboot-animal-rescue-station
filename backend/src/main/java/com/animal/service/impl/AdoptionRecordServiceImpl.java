package com.animal.service.impl;

import com.animal.common.PageResult;
import com.animal.entity.AdoptionRecord;
import com.animal.mapper.AdoptionRecordMapper;
import com.animal.service.AdoptionRecordService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 领养记录服务实现类
 */
@Service
public class AdoptionRecordServiceImpl implements AdoptionRecordService {

    @Autowired
    private AdoptionRecordMapper adoptionRecordMapper;

    /**
     * 分页查询领养记录列表
     */
    @Override
    public PageResult<AdoptionRecord> findPage(Integer pageNum, Integer pageSize, Long userId) {
        PageHelper.startPage(pageNum, pageSize);
        List<AdoptionRecord> list = adoptionRecordMapper.selectPage(userId);
        PageInfo<AdoptionRecord> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal());
    }

    /**
     * 根据ID删除领养记录
     */
    @Override
    public void deleteById(Long id) {
        adoptionRecordMapper.deleteById(id);
    }

    /**
     * 统计领养记录总数
     */
    @Override
    public int countTotal() {
        return adoptionRecordMapper.countTotal();
    }

    /**
     * 按月份统计领养记录数量
     */
    @Override
    public List<Map<String, Object>> countByMonth() {
        return adoptionRecordMapper.countByMonth();
    }
}
