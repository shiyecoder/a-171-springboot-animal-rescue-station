package com.rescue.service.impl;

import com.rescue.common.PageResult;
import com.rescue.entity.AdoptionRecord;
import com.rescue.mapper.AdoptionRecordMapper;
import com.rescue.service.AdoptionRecordService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 领养记录服务实现类
 * 实现领养记录的查询及回访业务逻辑
 *
 * @author rescue
 */
@Service
public class AdoptionRecordServiceImpl implements AdoptionRecordService {

    @Resource
    private AdoptionRecordMapper adoptionRecordMapper;

    /**
     * 分页查询领养记录
     */
    @Override
    public PageResult<AdoptionRecord> findList(String username, String nickname, String animalName, Integer followStatus, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<AdoptionRecord> list = adoptionRecordMapper.findList(username, nickname, animalName, followStatus, offset, pageSize);
        long total = adoptionRecordMapper.countList(username, nickname, animalName, followStatus);
        return PageResult.of(list, total, pageNum, pageSize);
    }

    /**
     * 根据ID查询领养记录
     */
    @Override
    public AdoptionRecord findById(Long id) {
        return adoptionRecordMapper.findById(id);
    }

    /**
     * 回访领养记录
     * 设置回访状态为已回访（followStatus=1），记录回访备注和回访时间
     */
    @Override
    public void follow(Long id, String followRemark) {
        AdoptionRecord record = adoptionRecordMapper.findById(id);
        if (record == null) {
            throw new RuntimeException("领养记录不存在");
        }
        // 更新回访信息
        record.setFollowStatus(1);
        record.setFollowRemark(followRemark);
        record.setFollowTime(new Date());
        adoptionRecordMapper.update(record);
    }
}
