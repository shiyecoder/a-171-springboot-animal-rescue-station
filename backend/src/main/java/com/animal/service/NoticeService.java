package com.animal.service;

import com.animal.common.PageResult;
import com.animal.entity.Notice;

/**
 * 公告通知服务接口
 */
public interface NoticeService {

    /**
     * 分页查询公告列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param title 标题（模糊查询）
     * @param status 状态
     * @return 分页结果
     */
    PageResult<Notice> findPage(Integer pageNum, Integer pageSize, String title, Integer status);

    /**
     * 根据ID查询公告
     * @param id 公告ID
     * @return 公告信息
     */
    Notice findById(Long id);

    /**
     * 新增或更新公告
     * @param notice 公告信息
     */
    void save(Notice notice);

    /**
     * 根据ID删除公告
     * @param id 公告ID
     */
    void deleteById(Long id);
}
