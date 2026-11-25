package com.animal.service.impl;

import com.animal.common.PageResult;
import com.animal.entity.RescueRecord;
import com.animal.mapper.RescueRecordMapper;
import com.animal.service.RescueRecordService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 救助记录服务实现类
 */
@Service
public class RescueRecordServiceImpl implements RescueRecordService {

    @Autowired
    private RescueRecordMapper rescueRecordMapper;

    /**
     * 分页查询救助记录列表
     */
    @Override
    public PageResult<RescueRecord> findPage(Integer pageNum, Integer pageSize, String rescuer, Long animalId) {
        PageHelper.startPage(pageNum, pageSize);
        List<RescueRecord> list = rescueRecordMapper.selectPage(rescuer, animalId);
        PageInfo<RescueRecord> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal());
    }

    /**
     * 根据ID查询救助记录
     */
    @Override
    public RescueRecord findById(Long id) {
        return rescueRecordMapper.selectById(id);
    }

    /**
     * 新增或更新救助记录
     */
    @Override
    public void save(RescueRecord record) {
        if (record.getId() == null || record.getId() == 0) {
            rescueRecordMapper.insert(record);
        } else {
            rescueRecordMapper.update(record);
        }
    }

    /**
     * 根据ID删除救助记录
     */
    @Override
    public void deleteById(Long id) {
        rescueRecordMapper.deleteById(id);
    }

    /**
     * 统计救助记录总数
     */
    @Override
    public int countTotal() {
        return rescueRecordMapper.countTotal();
    }

    /**
     * 按月份统计救助记录数量
     */
    @Override
    public List<Map<String, Object>> countByMonth() {
        return rescueRecordMapper.countByMonth();
    }
}
