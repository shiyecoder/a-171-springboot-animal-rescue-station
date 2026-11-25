package com.rescue.service;

import com.rescue.common.PageResult;
import com.rescue.entity.Feedback;

/**
 * 用户反馈服务接口
 * 提供用户反馈的增删改查及回复功能
 *
 * @author rescue
 */
public interface FeedbackService {

    /**
     * 分页查询反馈列表
     *
     * @param title    标题（模糊查询）
     * @param status   状态
     * @param userId   反馈人ID
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<Feedback> findList(String title, Integer status, Long userId, int pageNum, int pageSize);

    /**
     * 根据ID查询反馈详情
     *
     * @param id 反馈ID
     * @return 反馈信息
     */
    Feedback findById(Long id);

    /**
     * 保存反馈（新增或更新）
     *
     * @param feedback 反馈信息
     */
    void save(Feedback feedback);

    /**
     * 删除反馈
     *
     * @param id 反馈ID
     */
    void delete(Long id);

    /**
     * 回复反馈
     *
     * @param id      反馈ID
     * @param reply   回复内容
     * @param replyBy 回复人ID
     */
    void reply(Long id, String reply, Long replyBy);
}
