package com.animal.mapper;

import com.animal.entity.VolunteerApply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 志愿者申请Mapper接口
 */
@Mapper
public interface VolunteerApplyMapper {

    /**
     * 分页查询志愿者申请列表
     */
    List<VolunteerApply> selectPage(@Param("status") Integer status, @Param("userId") Long userId);

    /**
     * 根据ID查询志愿者申请
     */
    VolunteerApply selectById(@Param("id") Long id);

    /**
     * 新增志愿者申请
     */
    int insert(VolunteerApply apply);

    /**
     * 更新志愿者申请
     */
    int update(VolunteerApply apply);

    /**
     * 根据ID删除志愿者申请
     */
    int deleteById(@Param("id") Long id);

    /**
     * 按状态统计志愿者申请数量
     */
    List<Map<String, Object>> countByStatus();
}
