package com.rescue.mapper;

import com.rescue.entity.Feedback;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 用户反馈Mapper接口
 *
 * @author rescue
 */
public interface FeedbackMapper {

    /** 分页查询反馈列表 */
    List<Feedback> findList(@Param("title") String title, @Param("status") Integer status,
                            @Param("userId") Long userId,
                            @Param("offset") int offset, @Param("limit") int limit);

    /** 查询反馈总数 */
    long countList(@Param("title") String title, @Param("status") Integer status, @Param("userId") Long userId);

    /** 根据ID查询 */
    Feedback findById(@Param("id") Long id);

    /** 新增反馈 */
    int insert(Feedback feedback);

    /** 更新（回复） */
    int update(Feedback feedback);

    /** 删除 */
    int deleteById(@Param("id") Long id);
}
