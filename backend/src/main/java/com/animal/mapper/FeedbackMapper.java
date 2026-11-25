package com.animal.mapper;

import com.animal.entity.Feedback;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 意见反馈Mapper接口
 */
@Mapper
public interface FeedbackMapper {

    /**
     * 分页查询意见反馈列表
     */
    List<Feedback> selectPage(@Param("status") Integer status, @Param("userId") Long userId);

    /**
     * 根据ID查询意见反馈
     */
    Feedback selectById(@Param("id") Long id);

    /**
     * 新增意见反馈
     */
    int insert(Feedback feedback);

    /**
     * 更新意见反馈
     */
    int update(Feedback feedback);

    /**
     * 根据ID删除意见反馈
     */
    int deleteById(@Param("id") Long id);
}
