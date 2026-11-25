package com.rescue.mapper;

import com.rescue.entity.HelpPost;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 求助帖子Mapper接口
 *
 * @author rescue
 */
public interface HelpPostMapper {

    /** 分页查询帖子列表 */
    List<HelpPost> findList(@Param("title") String title, @Param("status") Integer status,
                            @Param("userId") Long userId,
                            @Param("offset") int offset, @Param("limit") int limit);

    /** 查询帖子总数 */
    long countList(@Param("title") String title, @Param("status") Integer status, @Param("userId") Long userId);

    /** 根据ID查询 */
    HelpPost findById(@Param("id") Long id);

    /** 新增帖子 */
    int insert(HelpPost post);

    /** 更新帖子 */
    int update(HelpPost post);

    /** 删除帖子 */
    int deleteById(@Param("id") Long id);

    /** 统计处理率（已解决/总数） */
    Map<String, Object> countProcessRate();

    /** 查询最新求助帖 */
    List<HelpPost> findLatest(@Param("limit") int limit);
}
