package com.animal.controller;

import com.animal.common.PageResult;
import com.animal.common.Result;
import com.animal.entity.HelpPost;
import com.animal.service.HelpPostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 求助帖子控制器
 * 处理求助帖子的分页查询、发布、修改、删除等操作
 */
@RestController
@RequestMapping("/api/help")
public class HelpPostController {

    @Autowired
    private HelpPostService helpPostService;

    /**
     * 分页查询求助帖子列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param title 标题（模糊查询）
     * @param status 状态
     * @param userId 用户ID
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<PageResult<HelpPost>> findPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long userId) {
        try {
            PageResult<HelpPost> pageResult = helpPostService.findPage(pageNum, pageSize, title, status, userId);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询求助帖子
     * @param id 帖子ID
     * @return 求助帖子
     */
    @GetMapping("/{id}")
    public Result<HelpPost> findById(@PathVariable Long id) {
        try {
            HelpPost post = helpPostService.findById(id);
            return Result.success(post);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 发布或更新求助帖子
     * @param post 帖子信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody HelpPost post) {
        try {
            helpPostService.save(post);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除求助帖子
     * @param id 帖子ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteById(@PathVariable Long id) {
        try {
            helpPostService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
