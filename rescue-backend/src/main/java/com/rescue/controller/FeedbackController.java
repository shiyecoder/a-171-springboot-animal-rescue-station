package com.rescue.controller;

import com.rescue.common.PageResult;
import com.rescue.common.Result;
import com.rescue.entity.Feedback;
import com.rescue.service.FeedbackService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 用户反馈控制器
 * 提供用户反馈的增删改查及回复接口
 *
 * @author rescue
 */
@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    @Resource
    private FeedbackService feedbackService;

    @Resource
    private HttpServletRequest request;

    /**
     * 分页查询反馈列表
     */
    @GetMapping("/list")
    public Result<PageResult<Feedback>> list(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<Feedback> pageResult = feedbackService.findList(title, status, userId, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询反馈详情
     */
    @GetMapping("/{id}")
    public Result<Feedback> findById(@PathVariable Long id) {
        Feedback feedback = feedbackService.findById(id);
        return Result.success(feedback);
    }

    /**
     * 新增反馈
     */
    @PostMapping("")
    public Result<?> save(@RequestBody Feedback feedback) {
        Long userId = (Long) request.getAttribute("userId");
        feedback.setUserId(userId);
        feedbackService.save(feedback);
        return Result.success();
    }

    /**
     * 回复反馈
     */
    @PutMapping("/reply")
    public Result<?> reply(@RequestBody Feedback feedback) {
        Long replyBy = (Long) request.getAttribute("userId");
        feedbackService.reply(feedback.getId(), feedback.getReply(), replyBy);
        return Result.success();
    }

    /**
     * 删除反馈
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        feedbackService.delete(id);
        return Result.success();
    }

    /**
     * 查询当前用户的反馈
     */
    @GetMapping("/my")
    public Result<PageResult<Feedback>> my(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Long userId = (Long) request.getAttribute("userId");
        PageResult<Feedback> pageResult = feedbackService.findList(null, null, userId, pageNum, pageSize);
        return Result.success(pageResult);
    }
}
