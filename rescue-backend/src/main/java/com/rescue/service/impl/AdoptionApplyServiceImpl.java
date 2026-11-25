package com.rescue.service.impl;

import com.rescue.common.PageResult;
import com.rescue.entity.AdoptionApply;
import com.rescue.entity.AdoptionRecord;
import com.rescue.entity.AnimalInfo;
import com.rescue.mapper.AdoptionApplyMapper;
import com.rescue.mapper.AdoptionRecordMapper;
import com.rescue.mapper.AnimalInfoMapper;
import com.rescue.service.AdoptionApplyService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 领养申请服务实现类
 * 实现领养申请的提交、审核及查询业务逻辑
 * 审核通过时自动创建领养记录并更新动物领养状态
 *
 * @author rescue
 */
@Service
public class AdoptionApplyServiceImpl implements AdoptionApplyService {

    @Resource
    private AdoptionApplyMapper adoptionApplyMapper;

    @Resource
    private AdoptionRecordMapper adoptionRecordMapper;

    @Resource
    private AnimalInfoMapper animalInfoMapper;

    /**
     * 分页查询领养申请列表
     */
    @Override
    public PageResult<AdoptionApply> findList(String realName, Integer auditStatus, String startTime,
                                              String endTime, Long userId, int pageNum, int pageSize) {
        // 计算分页偏移量
        int offset = (pageNum - 1) * pageSize;
        // 查询数据列表
        List<AdoptionApply> list = adoptionApplyMapper.findList(realName, auditStatus, startTime, endTime,
                userId, offset, pageSize);
        // 查询总记录数
        long total = adoptionApplyMapper.countList(realName, auditStatus, startTime, endTime, userId);
        return PageResult.of(list, total, pageNum, pageSize);
    }

    /**
     * 根据ID查询申请详情
     */
    @Override
    public AdoptionApply findById(Long id) {
        return adoptionApplyMapper.findById(id);
    }

    /**
     * 提交领养申请
     * 1. 设置申请时间和初始审核状态
     * 2. 将对应动物的领养状态设为"申请中"（adoptStatus=1）
     */
    @Override
    public void apply(AdoptionApply apply) {
        // 设置申请时间
        apply.setCreateTime(new Date());
        // 设置初始审核状态为待审核
        apply.setAuditStatus(0);
        // 插入申请记录
        adoptionApplyMapper.insert(apply);
        // 更新动物领养状态为"申请中"
        AnimalInfo animal = new AnimalInfo();
        animal.setId(apply.getAnimalId());
        animal.setAdoptStatus(1);
        animal.setUpdateTime(new Date());
        animalInfoMapper.update(animal);
    }

    /**
     * 审核领养申请
     * 1. 更新申请审核状态、备注、审核人和审核时间
     * 2. 审核通过：创建领养记录，设置动物领养状态为"已领养"（adoptStatus=2）
     * 3. 审核拒绝：将动物领养状态恢复为"待领养"（adoptStatus=0）
     */
    @Override
    public void audit(Long id, Integer auditStatus, String auditRemark, Long auditBy) {
        // 查询申请信息
        AdoptionApply apply = adoptionApplyMapper.findById(id);
        if (apply == null) {
            throw new RuntimeException("申请记录不存在");
        }
        // 更新审核信息
        apply.setAuditStatus(auditStatus);
        apply.setAuditRemark(auditRemark);
        apply.setAuditBy(auditBy);
        apply.setAuditTime(new Date());
        adoptionApplyMapper.update(apply);

        // 根据审核结果处理动物状态
        AnimalInfo animal = new AnimalInfo();
        animal.setId(apply.getAnimalId());
        animal.setUpdateTime(new Date());

        if (auditStatus == 1) {
            // 审核通过 -> 创建领养记录
            AdoptionRecord record = new AdoptionRecord();
            record.setApplyId(id);
            record.setUserId(apply.getUserId());
            record.setAnimalId(apply.getAnimalId());
            record.setAdoptTime(new Date());
            record.setFollowStatus(0); // 待回访
            record.setCreateTime(new Date());
            adoptionRecordMapper.insert(record);
            // 更新动物领养状态为"已领养"
            animal.setAdoptStatus(2);
        } else if (auditStatus == 2) {
            // 审核拒绝 -> 恢复动物领养状态为"待领养"
            animal.setAdoptStatus(0);
        }
        animalInfoMapper.update(animal);
    }
}
