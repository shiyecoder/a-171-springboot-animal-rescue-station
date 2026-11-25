package com.animal.service.impl;

import com.animal.common.PageResult;
import com.animal.entity.Feedback;
import com.animal.mapper.FeedbackMapper;
import com.animal.service.FeedbackService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 意见反馈服务实现类
 */
@Service
public class FeedbackServiceImpl implements FeedbackService {

    @Autowired
    private FeedbackMapper feedbackMapper;

    /**
     * 分页查询意见反馈列表
     */
    @Override
    public PageResult<Feedback> findPage(Integer pageNum, Integer pageSize, Integer status, Long userId) {
        PageHelper.startPage(pageNum, pageSize);
        List<Feedback> list = feedbackMapper.selectPage(status, userId);
        PageInfo<Feedback> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal());
    }

    /**
     * 根据ID查询意见反馈
     */
    @Override
    public Feedback findById(Long id) {
        return feedbackMapper.selectById(id);
    }

    /**
     * 新增或更新意见反馈
     */
    @Override
    public void save(Feedback feedback) {
        if (feedback.getId() == null || feedback.getId() == 0) {
            feedback.setStatus(0);
            feedbackMapper.insert(feedback);
        } else {
            feedbackMapper.update(feedback);
        }
    }

    /**
     * 回复意见反馈：设置回复内容、回复时间及状态为已回复
     */
    @Override
    public void reply(Long id, String reply) {
        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback == null) {
            throw new RuntimeException("反馈信息不存在");
        }
        feedback.setReply(reply);
        feedback.setReplyTime(new Date());
        feedback.setStatus(1);
        feedbackMapper.update(feedback);
    }

    /**
     * 根据ID删除意见反馈
     */
    @Override
    public void deleteById(Long id) {
        feedbackMapper.deleteById(id);
    }
}
