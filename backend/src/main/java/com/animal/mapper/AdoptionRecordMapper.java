package com.animal.mapper;

import com.animal.entity.AdoptionRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 领养记录Mapper接口
 */
@Mapper
public interface AdoptionRecordMapper {

    /**
     * 分页查询领养记录列表
     */
    List<AdoptionRecord> selectPage(@Param("userId") Long userId);

    /**
     * 新增领养记录
     */
    int insert(AdoptionRecord record);

    /**
     * 根据ID删除领养记录
     */
    int deleteById(@Param("id") Long id);

    /**
     * 统计领养记录总数
     */
    int countTotal();

    /**
     * 按月份统计领养记录数量
     */
    List<Map<String, Object>> countByMonth();
}
