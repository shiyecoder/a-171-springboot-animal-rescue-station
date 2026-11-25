package com.animal.controller;

import com.animal.common.PageResult;
import com.animal.common.Result;
import com.animal.entity.Notice;
import com.animal.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 公告通知控制器
 * 处理公告的分页查询、发布、修改、删除等操作
 */
@RestController
@RequestMapping("/api/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    /**
     * 分页查询公告列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param title 标题（模糊查询）
     * @param status 状态
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<PageResult<Notice>> findPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status) {
        try {
            PageResult<Notice> pageResult = noticeService.findPage(pageNum, pageSize, title, status);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询公告
     * @param id 公告ID
     * @return 公告信息
     */
    @GetMapping("/{id}")
    public Result<Notice> findById(@PathVariable Long id) {
        try {
            Notice notice = noticeService.findById(id);
            return Result.success(notice);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 发布或更新公告
     * @param notice 公告信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody Notice notice) {
        try {
            noticeService.save(notice);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除公告
     * @param id 公告ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteById(@PathVariable Long id) {
        try {
            noticeService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
