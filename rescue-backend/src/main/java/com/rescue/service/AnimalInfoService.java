package com.rescue.service;

import com.rescue.common.PageResult;
import com.rescue.entity.AnimalInfo;

import java.util.List;

/**
 * 动物信息服务接口
 * 提供动物信息的增删改查及前台展示功能
 *
 * @author rescue
 */
public interface AnimalInfoService {

    /**
     * 分页查询动物列表
     *
     * @param animalName   动物名称（模糊查询）
     * @param categoryId   分类ID
     * @param healthStatus 健康状态
     * @param adoptStatus  领养状态
     * @param status       上下架状态
     * @param pageNum      页码
     * @param pageSize     每页条数
     * @return 分页结果
     */
    PageResult<AnimalInfo> findList(String animalName, Long categoryId, Integer gender, Integer healthStatus,
                                    Integer adoptStatus, Integer status, int pageNum, int pageSize);

    /**
     * 根据ID查询动物详情
     *
     * @param id 动物ID
     * @return 动物信息
     */
    AnimalInfo findById(Long id);

    /**
     * 保存动物信息（新增或更新）
     *
     * @param animal 动物信息
     */
    void save(AnimalInfo animal);

    /**
     * 删除动物信息
     *
     * @param id 动物ID
     */
    void delete(Long id);

    /**
     * 查询最新待领养动物（前台首页展示）
     *
     * @param limit 返回数量
     * @return 动物列表
     */
    List<AnimalInfo> findLatest(int limit);
}
