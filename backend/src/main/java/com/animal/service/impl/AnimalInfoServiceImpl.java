package com.animal.service.impl;

import com.animal.common.PageResult;
import com.animal.entity.AnimalInfo;
import com.animal.mapper.AnimalInfoMapper;
import com.animal.service.AnimalInfoService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 动物信息服务实现类
 */
@Service
public class AnimalInfoServiceImpl implements AnimalInfoService {

    @Autowired
    private AnimalInfoMapper animalInfoMapper;

    /**
     * 分页查询动物信息列表
     */
    @Override
    public PageResult<AnimalInfo> findPage(Integer pageNum, Integer pageSize, String name, Long categoryId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<AnimalInfo> list = animalInfoMapper.selectPage(name, categoryId, status);
        PageInfo<AnimalInfo> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal());
    }

    /**
     * 根据ID查询动物信息
     */
    @Override
    public AnimalInfo findById(Long id) {
        return animalInfoMapper.selectById(id);
    }

    /**
     * 新增或更新动物信息
     */
    @Override
    public void save(AnimalInfo animalInfo) {
        if (animalInfo.getId() == null || animalInfo.getId() == 0) {
            animalInfoMapper.insert(animalInfo);
        } else {
            animalInfoMapper.update(animalInfo);
        }
    }

    /**
     * 根据ID删除动物信息
     */
    @Override
    public void deleteById(Long id) {
        animalInfoMapper.deleteById(id);
    }

    /**
     * 按状态统计动物数量
     */
    @Override
    public List<Map<String, Object>> countByStatus() {
        return animalInfoMapper.countByStatus();
    }

    /**
     * 统计动物总数
     */
    @Override
    public int countTotal() {
        return animalInfoMapper.countTotal();
    }

    /**
     * 按分类统计动物数量
     */
    @Override
    public List<Map<String, Object>> countByCategory() {
        return animalInfoMapper.countByCategory();
    }

    /**
     * 按月份统计动物数量
     */
    @Override
    public List<Map<String, Object>> countByMonth() {
        return animalInfoMapper.countByMonth();
    }
}
