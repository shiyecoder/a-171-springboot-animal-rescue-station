package com.rescue.service.impl;

import com.rescue.common.PageResult;
import com.rescue.entity.Feedback;
import com.rescue.mapper.FeedbackMapper;
import com.rescue.service.FeedbackService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 用户反馈服务实现类
 * 实现用户反馈的增删改查及回复业务逻辑
 *
 * @author rescue
 */
@Service
public class FeedbackServiceImpl implements FeedbackService {

    @Resource
    private FeedbackMapper feedbackMapper;

    /**
     * 分页查询反馈列表
     */
    @Override
    public PageResult<Feedback> findList(String title, Integer status, Long userId, int pageNum, int pageSize) {
        // 计算分页偏移量
        int offset = (pageNum - 1) * pageSize;
        // 查询数据列表
        List<Feedback> list = feedbackMapper.findList(title, status, userId, offset, pageSize);
        // 查询总记录数
        long total = feedbackMapper.countList(title, status, userId);
        return PageResult.of(list, total, pageNum, pageSize);
    }

    /**
     * 根据ID查询反馈详情
     */
    @Override
    public Feedback findById(Long id) {
        return feedbackMapper.findById(id);
    }

    /**
     * 保存反馈（新增或更新）
     * 如果ID为空则新增，否则更新
     */
    @Override
    public void save(Feedback feedback) {
        if (feedback.getId() == null) {
            // 新增反馈
            feedback.setCreateTime(new Date());
            feedback.setStatus(0); // 默认待回复
            feedbackMapper.insert(feedback);
        } else {
            // 更新反馈
            feedbackMapper.update(feedback);
        }
    }

    /**
     * 删除反馈
     */
    @Override
    public void delete(Long id) {
        feedbackMapper.deleteById(id);
    }

    /**
     * 回复反馈
     * 设置回复内容、回复人、回复时间，并将状态改为已回复（status=1）
     */
    @Override
    public void reply(Long id, String reply, Long replyBy) {
        Feedback feedback = feedbackMapper.findById(id);
        if (feedback == null) {
            throw new RuntimeException("反馈记录不存在");
        }
        feedback.setReply(reply);
        feedback.setReplyBy(replyBy);
        feedback.setReplyTime(new Date());
        feedback.setStatus(1); // 已回复
        feedbackMapper.update(feedback);
    }
}
