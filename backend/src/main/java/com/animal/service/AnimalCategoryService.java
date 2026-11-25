package com.animal.service;

import com.animal.common.PageResult;
import com.animal.entity.AnimalCategory;

import java.util.List;

/**
 * 动物分类服务接口
 */
public interface AnimalCategoryService {

    /**
     * 查询所有动物分类
     * @return 分类列表
     */
    List<AnimalCategory> findAll();

    /**
     * 分页查询动物分类列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param name 分类名称（模糊查询）
     * @return 分页结果
     */
    PageResult<AnimalCategory> findPage(Integer pageNum, Integer pageSize, String name);

    /**
     * 根据ID查询动物分类
     * @param id 分类ID
     * @return 分类信息
     */
    AnimalCategory findById(Long id);

    /**
     * 新增或更新动物分类
     * @param category 分类信息
     */
    void save(AnimalCategory category);

    /**
     * 根据ID删除动物分类
     * @param id 分类ID
     */
    void deleteById(Long id);
}
