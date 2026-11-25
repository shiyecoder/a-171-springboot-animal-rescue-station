package com.animal.service;

import com.animal.common.PageResult;
import com.animal.entity.HelpPost;

/**
 * 求助帖子服务接口
 */
public interface HelpPostService {

    /**
     * 分页查询求助帖子列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param title 标题（模糊查询）
     * @param status 状态
     * @param userId 用户ID
     * @return 分页结果
     */
    PageResult<HelpPost> findPage(Integer pageNum, Integer pageSize, String title, Integer status, Long userId);

    /**
     * 根据ID查询求助帖子
     * @param id 帖子ID
     * @return 求助帖子
     */
    HelpPost findById(Long id);

    /**
     * 新增或更新求助帖子
     * @param post 求助帖子
     */
    void save(HelpPost post);

    /**
     * 根据ID删除求助帖子
     * @param id 帖子ID
     */
    void deleteById(Long id);
}
