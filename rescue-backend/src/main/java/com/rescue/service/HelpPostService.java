package com.rescue.service;

import com.rescue.common.PageResult;
import com.rescue.entity.HelpPost;

import java.util.List;

/**
 * 求助帖子服务接口
 * 提供求助帖子的增删改查及前台展示功能
 *
 * @author rescue
 */
public interface HelpPostService {

    /**
     * 分页查询求助帖子列表
     *
     * @param title    标题（模糊查询）
     * @param status   状态
     * @param userId   发布人ID
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<HelpPost> findList(String title, Integer status, Long userId, int pageNum, int pageSize);

    /**
     * 根据ID查询帖子详情
     *
     * @param id 帖子ID
     * @return 帖子信息
     */
    HelpPost findById(Long id);

    /**
     * 保存帖子（新增或更新）
     *
     * @param post 帖子信息
     */
    void save(HelpPost post);

    /**
     * 删除帖子
     *
     * @param id 帖子ID
     */
    void delete(Long id);

    /**
     * 查询最新求助帖子（前台首页展示）
     *
     * @param limit 返回数量
     * @return 帖子列表
     */
    List<HelpPost> findLatest(int limit);
}
