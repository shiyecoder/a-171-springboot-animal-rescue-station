package com.animal.service;

import com.animal.common.PageResult;
import com.animal.entity.AnimalInfo;

import java.util.List;
import java.util.Map;

/**
 * 动物信息服务接口
 */
public interface AnimalInfoService {

    /**
     * 分页查询动物信息列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param name 动物名称（模糊查询）
     * @param categoryId 分类ID
     * @param status 状态
     * @return 分页结果
     */
    PageResult<AnimalInfo> findPage(Integer pageNum, Integer pageSize, String name, Long categoryId, Integer status);

    /**
     * 根据ID查询动物信息
     * @param id 动物ID
     * @return 动物信息
     */
    AnimalInfo findById(Long id);

    /**
     * 新增或更新动物信息
     * @param animalInfo 动物信息
     */
    void save(AnimalInfo animalInfo);

    /**
     * 根据ID删除动物信息
     * @param id 动物ID
     */
    void deleteById(Long id);

    /**
     * 按状态统计动物数量
     * @return 统计结果
     */
    List<Map<String, Object>> countByStatus();

    /**
     * 统计动物总数
     * @return 总数
     */
    int countTotal();

    /**
     * 按分类统计动物数量
     * @return 统计结果
     */
    List<Map<String, Object>> countByCategory();

    /**
     * 按月份统计动物数量
     * @return 统计结果
     */
    List<Map<String, Object>> countByMonth();
}
