package com.animal.mapper;

import com.animal.entity.HelpPost;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 求助帖子Mapper接口
 */
@Mapper
public interface HelpPostMapper {

    /**
     * 分页查询求助帖子列表
     */
    List<HelpPost> selectPage(@Param("title") String title, @Param("status") Integer status, @Param("userId") Long userId);

    /**
     * 根据ID查询求助帖子
     */
    HelpPost selectById(@Param("id") Long id);

    /**
     * 新增求助帖子
     */
    int insert(HelpPost post);

    /**
     * 更新求助帖子
     */
    int update(HelpPost post);

    /**
     * 根据ID删除求助帖子
     */
    int deleteById(@Param("id") Long id);
}
