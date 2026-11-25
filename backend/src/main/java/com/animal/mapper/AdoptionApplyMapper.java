package com.animal.mapper;

import com.animal.entity.AdoptionApply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 领养申请Mapper接口
 */
@Mapper
public interface AdoptionApplyMapper {

    /**
     * 分页查询领养申请列表
     */
    List<AdoptionApply> selectPage(@Param("status") Integer status, @Param("userId") Long userId);

    /**
     * 根据ID查询领养申请
     */
    AdoptionApply selectById(@Param("id") Long id);

    /**
     * 新增领养申请
     */
    int insert(AdoptionApply apply);

    /**
     * 更新领养申请
     */
    int update(AdoptionApply apply);

    /**
     * 根据ID删除领养申请
     */
    int deleteById(@Param("id") Long id);
}
