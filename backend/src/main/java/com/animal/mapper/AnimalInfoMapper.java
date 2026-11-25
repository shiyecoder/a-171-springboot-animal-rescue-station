package com.animal.mapper;

import com.animal.entity.AnimalInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 动物信息Mapper接口
 */
@Mapper
public interface AnimalInfoMapper {

    /**
     * 分页查询动物信息列表
     */
    List<AnimalInfo> selectPage(@Param("name") String name, @Param("categoryId") Long categoryId, @Param("status") Integer status);

    /**
     * 根据ID查询动物信息
     */
    AnimalInfo selectById(@Param("id") Long id);

    /**
     * 新增动物信息
     */
    int insert(AnimalInfo animalInfo);

    /**
     * 更新动物信息
     */
    int update(AnimalInfo animalInfo);

    /**
     * 根据ID删除动物信息
     */
    int deleteById(@Param("id") Long id);

    /**
     * 按状态统计动物数量
     */
    List<Map<String, Object>> countByStatus();

    /**
     * 统计动物总数
     */
    int countTotal();

    /**
     * 按分类统计动物数量
     */
    List<Map<String, Object>> countByCategory();

    /**
     * 按月份统计动物数量
     */
    List<Map<String, Object>> countByMonth();
}
