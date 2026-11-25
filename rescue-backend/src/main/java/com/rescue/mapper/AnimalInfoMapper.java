package com.rescue.mapper;

import com.rescue.entity.AnimalInfo;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 动物信息Mapper接口
 *
 * @author rescue
 */
public interface AnimalInfoMapper {

    /** 分页查询动物列表 */
    List<AnimalInfo> findList(@Param("animalName") String animalName, @Param("categoryId") Long categoryId,
                              @Param("gender") Integer gender, @Param("healthStatus") Integer healthStatus,
                              @Param("adoptStatus") Integer adoptStatus, @Param("status") Integer status,
                              @Param("offset") int offset, @Param("limit") int limit);

    /** 查询动物总数 */
    long countList(@Param("animalName") String animalName, @Param("categoryId") Long categoryId,
                   @Param("gender") Integer gender, @Param("healthStatus") Integer healthStatus,
                   @Param("adoptStatus") Integer adoptStatus, @Param("status") Integer status);

    /** 根据ID查询 */
    AnimalInfo findById(@Param("id") Long id);

    /** 新增动物 */
    int insert(AnimalInfo animal);

    /** 更新动物 */
    int update(AnimalInfo animal);

    /** 删除动物 */
    int deleteById(@Param("id") Long id);

    /** 查询在站动物总数 */
    long countTotal();

    /** 按分类统计动物数量 */
    List<Map<String, Object>> countByCategory();

    /** 按健康状态统计 */
    List<Map<String, Object>> countByHealthStatus();

    /** 按月统计救助数量（近12个月） */
    List<Map<String, Object>> countRescueByMonth();

    /** 查询最新的待领养动物 */
    List<AnimalInfo> findLatest(@Param("limit") int limit);
}
