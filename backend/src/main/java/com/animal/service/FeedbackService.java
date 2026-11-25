package com.animal.service;

import com.animal.common.PageResult;
import com.animal.entity.Feedback;

/**
 * 意见反馈服务接口
 */
public interface FeedbackService {

    /**
     * 分页查询意见反馈列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param status 状态
     * @param userId 用户ID
     * @return 分页结果
     */
    PageResult<Feedback> findPage(Integer pageNum, Integer pageSize, Integer status, Long userId);

    /**
     * 根据ID查询意见反馈
     * @param id 反馈ID
     * @return 反馈信息
     */
    Feedback findById(Long id);

    /**
     * 新增或更新意见反馈
     * @param feedback 反馈信息
     */
    void save(Feedback feedback);

    /**
     * 回复意见反馈
     * @param id 反馈ID
     * @param reply 回复内容
     */
    void reply(Long id, String reply);

    /**
     * 根据ID删除意见反馈
     * @param id 反馈ID
     */
    void deleteById(Long id);
}
