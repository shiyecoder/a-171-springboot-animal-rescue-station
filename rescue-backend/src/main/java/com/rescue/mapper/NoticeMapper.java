package com.rescue.mapper;

import com.rescue.entity.Notice;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 公告通知Mapper接口
 *
 * @author rescue
 */
public interface NoticeMapper {

    /** 分页查询公告列表 */
    List<Notice> findList(@Param("title") String title, @Param("type") Integer type, @Param("status") Integer status,
                          @Param("offset") int offset, @Param("limit") int limit);

    /** 查询公告总数 */
    long countList(@Param("title") String title, @Param("type") Integer type, @Param("status") Integer status);

    /** 根据ID查询 */
    Notice findById(@Param("id") Long id);

    /** 新增公告 */
    int insert(Notice notice);

    /** 更新公告 */
    int update(Notice notice);

    /** 删除公告 */
    int deleteById(@Param("id") Long id);

    /** 查询已发布的公告（前台用） */
    List<Notice> findPublished(@Param("limit") int limit);
}
