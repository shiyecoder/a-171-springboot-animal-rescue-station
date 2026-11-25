package com.rescue.service.impl;

import com.rescue.common.PageResult;
import com.rescue.entity.AnimalInfo;
import com.rescue.mapper.AnimalInfoMapper;
import com.rescue.service.AnimalInfoService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 动物信息服务实现类
 * 实现动物信息的增删改查及前台展示业务逻辑
 *
 * @author rescue
 */
@Service
public class AnimalInfoServiceImpl implements AnimalInfoService {

    @Resource
    private AnimalInfoMapper animalInfoMapper;

    /**
     * 分页查询动物列表
     */
    @Override
    public PageResult<AnimalInfo> findList(String animalName, Long categoryId, Integer gender, Integer healthStatus,
                                           Integer adoptStatus, Integer status, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<AnimalInfo> list = animalInfoMapper.findList(animalName, categoryId, gender, healthStatus, adoptStatus,
                status, offset, pageSize);
        long total = animalInfoMapper.countList(animalName, categoryId, gender, healthStatus, adoptStatus, status);
        return PageResult.of(list, total, pageNum, pageSize);
    }

    /**
     * 根据ID查询动物详情
     */
    @Override
    public AnimalInfo findById(Long id) {
        return animalInfoMapper.findById(id);
    }

    /**
     * 保存动物信息（新增或更新）
     * 如果ID为空则新增，否则更新
     */
    @Override
    public void save(AnimalInfo animal) {
        if (animal.getId() == null) {
            // 新增动物信息
            animal.setCreateTime(new Date());
            animal.setUpdateTime(new Date());
            animalInfoMapper.insert(animal);
        } else {
            // 更新动物信息
            animal.setUpdateTime(new Date());
            animalInfoMapper.update(animal);
        }
    }

    /**
     * 删除动物信息
     */
    @Override
    public void delete(Long id) {
        animalInfoMapper.deleteById(id);
    }

    /**
     * 查询最新待领养动物（前台首页展示）
     */
    @Override
    public List<AnimalInfo> findLatest(int limit) {
        return animalInfoMapper.findLatest(limit);
    }
}
