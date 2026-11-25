package com.animal.mapper;

import com.animal.entity.RescueRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 救助记录Mapper接口
 */
@Mapper
public interface RescueRecordMapper {

    /**
     * 分页查询救助记录列表
     */
    List<RescueRecord> selectPage(@Param("rescuer") String rescuer, @Param("animalId") Long animalId);

    /**
     * 根据ID查询救助记录
     */
    RescueRecord selectById(@Param("id") Long id);

    /**
     * 新增救助记录
     */
    int insert(RescueRecord record);

    /**
     * 更新救助记录
     */
    int update(RescueRecord record);

    /**
     * 根据ID删除救助记录
     */
    int deleteById(@Param("id") Long id);

    /**
     * 统计救助记录总数
     */
    int countTotal();

    /**
     * 按月份统计救助记录数量
     */
    List<Map<String, Object>> countByMonth();
}
