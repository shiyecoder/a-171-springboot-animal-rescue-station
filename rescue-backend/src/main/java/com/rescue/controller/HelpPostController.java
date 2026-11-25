package com.rescue.controller;

import com.rescue.common.PageResult;
import com.rescue.common.Result;
import com.rescue.entity.HelpPost;
import com.rescue.service.HelpPostService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 求助帖子控制器
 * 提供求助帖子的增删改查及前台展示接口
 *
 * @author rescue
 */
@RestController
@RequestMapping("/api/help")
public class HelpPostController {

    @Resource
    private HelpPostService helpPostService;

    @Resource
    private HttpServletRequest request;

    /**
     * 分页查询求助帖子列表
     */
    @GetMapping("/list")
    public Result<PageResult<HelpPost>> list(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        String searchTitle = (title != null && !title.isEmpty()) ? title : keyword;
        PageResult<HelpPost> pageResult = helpPostService.findList(searchTitle, status, userId, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询帖子详情
     */
    @GetMapping("/{id}")
    public Result<HelpPost> findById(@PathVariable Long id) {
        HelpPost post = helpPostService.findById(id);
        return Result.success(post);
    }

    /**
     * 新增帖子
     */
    @PostMapping("")
    public Result<?> save(@RequestBody HelpPost post) {
        Long userId = (Long) request.getAttribute("userId");
        post.setUserId(userId);
        helpPostService.save(post);
        return Result.success();
    }

    /**
     * 更新帖子
     */
    @PutMapping("")
    public Result<?> update(@RequestBody HelpPost post) {
        helpPostService.save(post);
        return Result.success();
    }

    /**
     * 删除帖子
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        helpPostService.delete(id);
        return Result.success();
    }

    /**
     * 查询最新求助帖子（前台首页展示）
     */
    @GetMapping("/latest")
    public Result<List<HelpPost>> findLatest(@RequestParam(defaultValue = "5") int limit) {
        List<HelpPost> list = helpPostService.findLatest(limit);
        return Result.success(list);
    }

    /**
     * 查询当前用户的求助帖子
     */
    @GetMapping("/my")
    public Result<PageResult<HelpPost>> my(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Long userId = (Long) request.getAttribute("userId");
        PageResult<HelpPost> pageResult = helpPostService.findList(null, null, userId, pageNum, pageSize);
        return Result.success(pageResult);
    }
}
