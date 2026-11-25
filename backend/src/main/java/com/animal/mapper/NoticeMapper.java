package com.animal.mapper;

import com.animal.entity.Notice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 公告通知Mapper接口
 */
@Mapper
public interface NoticeMapper {

    /**
     * 分页查询公告列表
     */
    List<Notice> selectPage(@Param("title") String title, @Param("status") Integer status);

    /**
     * 根据ID查询公告
     */
    Notice selectById(@Param("id") Long id);

    /**
     * 新增公告
     */
    int insert(Notice notice);

    /**
     * 更新公告
     */
    int update(Notice notice);

    /**
     * 根据ID删除公告
     */
    int deleteById(@Param("id") Long id);
}
