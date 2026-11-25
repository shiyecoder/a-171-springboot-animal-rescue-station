package com.rescue.service;

import com.rescue.common.PageResult;
import com.rescue.entity.AnimalCategory;

import java.util.List;

/**
 * 动物分类服务接口
 * 提供动物分类的增删改查功能
 *
 * @author rescue
 */
public interface AnimalCategoryService {

    /**
     * 查询所有启用的动物分类
     *
     * @return 分类列表
     */
    List<AnimalCategory> findAll();

    /**
     * 分页查询动物分类列表
     *
     * @param categoryName 分类名称（模糊查询）
     * @param status       状态
     * @param pageNum      页码
     * @param pageSize     每页条数
     * @return 分页结果
     */
    PageResult<AnimalCategory> findList(String categoryName, Integer status, int pageNum, int pageSize);

    /**
     * 根据ID查询分类
     *
     * @param id 分类ID
     * @return 分类信息
     */
    AnimalCategory findById(Long id);

    /**
     * 保存分类（新增或更新）
     *
     * @param category 分类信息
     */
    void save(AnimalCategory category);

    /**
     * 删除分类
     *
     * @param id 分类ID
     */
    void delete(Long id);
}
