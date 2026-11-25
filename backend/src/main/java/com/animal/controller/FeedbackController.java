package com.animal.controller;

import com.animal.common.PageResult;
import com.animal.common.Result;
import com.animal.entity.Feedback;
import com.animal.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 意见反馈控制器
 * 处理意见反馈的分页查询、提交、回复、删除等操作
 */
@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    /**
     * 分页查询意见反馈列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param status 状态
     * @param userId 用户ID
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<PageResult<Feedback>> findPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long userId) {
        try {
            PageResult<Feedback> pageResult = feedbackService.findPage(pageNum, pageSize, status, userId);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询意见反馈
     * @param id 反馈ID
     * @return 反馈信息
     */
    @GetMapping("/{id}")
    public Result<Feedback> findById(@PathVariable Long id) {
        try {
            Feedback feedback = feedbackService.findById(id);
            return Result.success(feedback);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 提交意见反馈
     * @param feedback 反馈信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody Feedback feedback) {
        try {
            feedbackService.save(feedback);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 回复意见反馈
     * @param params 包含id和reply的参数
     * @return 操作结果
     */
    @PutMapping("/reply")
    public Result<?> reply(@RequestBody Map<String, Object> params) {
        try {
            Long id = Long.valueOf(params.get("id").toString());
            String reply = params.get("reply") != null ? params.get("reply").toString() : "";
            feedbackService.reply(id, reply);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除意见反馈
     * @param id 反馈ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteById(@PathVariable Long id) {
        try {
            feedbackService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
