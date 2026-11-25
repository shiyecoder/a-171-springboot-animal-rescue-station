package com.animal.service.impl;

import com.animal.common.PageResult;
import com.animal.entity.AdoptionApply;
import com.animal.entity.AdoptionRecord;
import com.animal.entity.AnimalInfo;
import com.animal.mapper.AdoptionApplyMapper;
import com.animal.mapper.AdoptionRecordMapper;
import com.animal.mapper.AnimalInfoMapper;
import com.animal.service.AdoptionApplyService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 领养申请服务实现类
 */
@Service
public class AdoptionApplyServiceImpl implements AdoptionApplyService {

    @Autowired
    private AdoptionApplyMapper adoptionApplyMapper;

    @Autowired
    private AdoptionRecordMapper adoptionRecordMapper;

    @Autowired
    private AnimalInfoMapper animalInfoMapper;

    /**
     * 分页查询领养申请列表
     */
    @Override
    public PageResult<AdoptionApply> findPage(Integer pageNum, Integer pageSize, Integer status, Long userId) {
        PageHelper.startPage(pageNum, pageSize);
        List<AdoptionApply> list = adoptionApplyMapper.selectPage(status, userId);
        PageInfo<AdoptionApply> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal());
    }

    /**
     * 根据ID查询领养申请
     */
    @Override
    public AdoptionApply findById(Long id) {
        return adoptionApplyMapper.selectById(id);
    }

    /**
     * 新增或更新领养申请
     */
    @Override
    public void save(AdoptionApply apply) {
        if (apply.getId() == null || apply.getId() == 0) {
            apply.setStatus(0);
            adoptionApplyMapper.insert(apply);
        } else {
            adoptionApplyMapper.update(apply);
        }
    }

    /**
     * 审核领养申请：更新状态和审核意见，审核通过则创建领养记录并更新动物状态为已领养
     */
    @Override
    public void audit(Long id, Integer status, String auditOpinion) {
        AdoptionApply apply = adoptionApplyMapper.selectById(id);
        if (apply == null) {
            throw new RuntimeException("领养申请不存在");
        }
        apply.setStatus(status);
        apply.setAuditOpinion(auditOpinion);
        apply.setAuditTime(new Date());
        adoptionApplyMapper.update(apply);

        // 审核通过：创建领养记录，更新动物状态为已领养（status=4）
        if (status == 1) {
            AdoptionRecord record = new AdoptionRecord();
            record.setApplyId(apply.getId());
            record.setUserId(apply.getUserId());
            record.setAnimalId(apply.getAnimalId());
            record.setAdoptionTime(new Date());
            adoptionRecordMapper.insert(record);

            AnimalInfo animalInfo = animalInfoMapper.selectById(apply.getAnimalId());
            if (animalInfo != null) {
                animalInfo.setStatus(4);
                animalInfoMapper.update(animalInfo);
            }
        }
    }

    /**
     * 根据ID删除领养申请
     */
    @Override
    public void deleteById(Long id) {
        adoptionApplyMapper.deleteById(id);
    }
}
