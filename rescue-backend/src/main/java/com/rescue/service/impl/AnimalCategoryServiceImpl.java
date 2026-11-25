package com.rescue.service.impl;

import com.rescue.common.PageResult;
import com.rescue.entity.AnimalCategory;
import com.rescue.mapper.AnimalCategoryMapper;
import com.rescue.service.AnimalCategoryService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 动物分类服务实现类
 * 实现动物分类的增删改查业务逻辑
 *
 * @author rescue
 */
@Service
public class AnimalCategoryServiceImpl implements AnimalCategoryService {

    @Resource
    private AnimalCategoryMapper animalCategoryMapper;

    /**
     * 查询所有启用的动物分类
     */
    @Override
    public List<AnimalCategory> findAll() {
        return animalCategoryMapper.findAll();
    }

    /**
     * 分页查询动物分类列表
     */
    @Override
    public PageResult<AnimalCategory> findList(String categoryName, Integer status, int pageNum, int pageSize) {
        // 计算分页偏移量
        int offset = (pageNum - 1) * pageSize;
        // 查询数据列表
        List<AnimalCategory> list = animalCategoryMapper.findList(categoryName, status, offset, pageSize);
        // 查询总记录数
        long total = animalCategoryMapper.countList(categoryName, status);
        return PageResult.of(list, total, pageNum, pageSize);
    }

    /**
     * 根据ID查询分类
     */
    @Override
    public AnimalCategory findById(Long id) {
        return animalCategoryMapper.findById(id);
    }

    /**
     * 保存分类（新增或更新）
     * 如果ID为空则新增，否则更新
     */
    @Override
    public void save(AnimalCategory category) {
        if (category.getId() == null) {
            // 新增分类
            category.setCreateTime(new Date());
            // 默认启用状态，避免新增分类后下拉框查询不到
            if (category.getStatus() == null) {
                category.setStatus(1);
            }
            // 默认排序值
            if (category.getSortOrder() == null) {
                category.setSortOrder(0);
            }
            animalCategoryMapper.insert(category);
        } else {
            // 更新分类
            animalCategoryMapper.update(category);
        }
    }

    /**
     * 删除分类
     */
    @Override
    public void delete(Long id) {
        animalCategoryMapper.deleteById(id);
    }
}
