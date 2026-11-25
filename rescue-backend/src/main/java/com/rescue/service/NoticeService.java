package com.rescue.service;

import com.rescue.common.PageResult;
import com.rescue.entity.Notice;

import java.util.List;

/**
 * 公告通知服务接口
 * 提供公告通知的增删改查及前台展示功能
 *
 * @author rescue
 */
public interface NoticeService {

    /**
     * 分页查询公告列表
     *
     * @param title    标题（模糊查询）
     * @param type     类型
     * @param status   状态
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<Notice> findList(String title, Integer type, Integer status, int pageNum, int pageSize);

    /**
     * 根据ID查询公告
     *
     * @param id 公告ID
     * @return 公告信息
     */
    Notice findById(Long id);

    /**
     * 保存公告（新增或更新）
     *
     * @param notice 公告信息
     */
    void save(Notice notice);

    /**
     * 删除公告
     *
     * @param id 公告ID
     */
    void delete(Long id);

    /**
     * 查询已发布的公告（前台首页展示）
     *
     * @param limit 返回数量
     * @return 公告列表
     */
    List<Notice> findPublished(int limit);
}
