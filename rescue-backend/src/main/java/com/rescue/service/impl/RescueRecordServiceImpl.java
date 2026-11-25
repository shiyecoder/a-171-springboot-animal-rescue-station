package com.rescue.service.impl;

import com.rescue.common.PageResult;
import com.rescue.entity.RescueRecord;
import com.rescue.mapper.RescueRecordMapper;
import com.rescue.service.RescueRecordService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 救助记录服务实现类
 * 实现救助记录的增删改查业务逻辑
 *
 * @author rescue
 */
@Service
public class RescueRecordServiceImpl implements RescueRecordService {

    @Resource
    private RescueRecordMapper rescueRecordMapper;

    /**
     * 分页查询救助记录
     */
    @Override
    public PageResult<RescueRecord> findList(String rescuer, String rescueLocation, Integer status, String startTime, String endTime,
                                              int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<RescueRecord> list = rescueRecordMapper.findList(rescuer, rescueLocation, status, startTime, endTime, offset, pageSize);
        long total = rescueRecordMapper.countList(rescuer, rescueLocation, status, startTime, endTime);
        return PageResult.of(list, total, pageNum, pageSize);
    }

    /**
     * 根据ID查询救助记录
     */
    @Override
    public RescueRecord findById(Long id) {
        return rescueRecordMapper.findById(id);
    }

    /**
     * 保存救助记录（新增或更新）
     * 如果ID为空则新增，否则更新
     */
    @Override
    public void save(RescueRecord record) {
        if (record.getId() == null) {
            // 新增救助记录
            record.setCreateTime(new Date());
            record.setUpdateTime(new Date());
            rescueRecordMapper.insert(record);
        } else {
            // 更新救助记录
            record.setUpdateTime(new Date());
            rescueRecordMapper.update(record);
        }
    }

    /**
     * 删除救助记录
     */
    @Override
    public void delete(Long id) {
        rescueRecordMapper.deleteById(id);
    }
}
