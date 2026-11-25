package com.rescue.mapper;

import com.rescue.entity.AnimalCategory;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 动物分类Mapper接口
 *
 * @author rescue
 */
public interface AnimalCategoryMapper {

    /** 查询所有启用的分类 */
    List<AnimalCategory> findAll();

    /** 分页查询分类列表 */
    List<AnimalCategory> findList(@Param("categoryName") String categoryName, @Param("status") Integer status,
                                  @Param("offset") int offset, @Param("limit") int limit);

    /** 查询分类总数 */
    long countList(@Param("categoryName") String categoryName, @Param("status") Integer status);

    /** 根据ID查询 */
    AnimalCategory findById(@Param("id") Long id);

    /** 新增分类 */
    int insert(AnimalCategory category);

    /** 更新分类 */
    int update(AnimalCategory category);

    /** 删除分类 */
    int deleteById(@Param("id") Long id);
}
