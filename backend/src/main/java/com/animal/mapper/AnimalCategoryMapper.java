package com.animal.mapper;

import com.animal.entity.AnimalCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 动物分类Mapper接口
 */
@Mapper
public interface AnimalCategoryMapper {

    /**
     * 查询所有动物分类
     */
    List<AnimalCategory> selectAll();

    /**
     * 分页查询动物分类列表
     */
    List<AnimalCategory> selectPage(@Param("name") String name);

    /**
     * 根据ID查询动物分类
     */
    AnimalCategory selectById(@Param("id") Long id);

    /**
     * 新增动物分类
     */
    int insert(AnimalCategory category);

    /**
     * 更新动物分类
     */
    int update(AnimalCategory category);

    /**
     * 根据ID删除动物分类
     */
    int deleteById(@Param("id") Long id);
}
