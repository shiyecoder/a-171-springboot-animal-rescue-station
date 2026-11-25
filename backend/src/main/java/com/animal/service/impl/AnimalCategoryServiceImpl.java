package com.animal.service.impl;

import com.animal.common.PageResult;
import com.animal.entity.AnimalCategory;
import com.animal.mapper.AnimalCategoryMapper;
import com.animal.service.AnimalCategoryService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 动物分类服务实现类
 */
@Service
public class AnimalCategoryServiceImpl implements AnimalCategoryService {

    @Autowired
    private AnimalCategoryMapper animalCategoryMapper;

    /**
     * 查询所有动物分类
     */
    @Override
    public List<AnimalCategory> findAll() {
        return animalCategoryMapper.selectAll();
    }

    /**
     * 分页查询动物分类列表
     */
    @Override
    public PageResult<AnimalCategory> findPage(Integer pageNum, Integer pageSize, String name) {
        PageHelper.startPage(pageNum, pageSize);
        List<AnimalCategory> list = animalCategoryMapper.selectPage(name);
        PageInfo<AnimalCategory> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal());
    }

    /**
     * 根据ID查询动物分类
     */
    @Override
    public AnimalCategory findById(Long id) {
        return animalCategoryMapper.selectById(id);
    }

    /**
     * 新增或更新动物分类
     */
    @Override
    public void save(AnimalCategory category) {
        if (category.getId() == null || category.getId() == 0) {
            animalCategoryMapper.insert(category);
        } else {
            animalCategoryMapper.update(category);
        }
    }

    /**
     * 根据ID删除动物分类
     */
    @Override
    public void deleteById(Long id) {
        animalCategoryMapper.deleteById(id);
    }
}
