package com.rescue.controller;

import com.rescue.common.PageResult;
import com.rescue.common.Result;
import com.rescue.entity.Notice;
import com.rescue.service.NoticeService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 公告通知控制器
 * 提供公告通知的增删改查及前台展示接口
 *
 * @author rescue
 */
@RestController
@RequestMapping("/api/notice")
public class NoticeController {

    @Resource
    private NoticeService noticeService;

    @Resource
    private HttpServletRequest request;

    /**
     * 分页查询公告列表
     */
    @GetMapping("/list")
    public Result<PageResult<Notice>> list(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<Notice> pageResult = noticeService.findList(title, type, status, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询公告
     */
    @GetMapping("/{id}")
    public Result<Notice> findById(@PathVariable Long id) {
        Notice notice = noticeService.findById(id);
        return Result.success(notice);
    }

    /**
     * 新增公告
     */
    @PostMapping("")
    public Result<?> save(@RequestBody Notice notice) {
        Long userId = (Long) request.getAttribute("userId");
        notice.setCreateBy(userId);
        noticeService.save(notice);
        return Result.success();
    }

    /**
     * 更新公告
     */
    @PutMapping("")
    public Result<?> update(@RequestBody Notice notice) {
        noticeService.save(notice);
        return Result.success();
    }

    /**
     * 删除公告
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        noticeService.delete(id);
        return Result.success();
    }

    /**
     * 查询已发布的公告（前台首页展示）
     */
    @GetMapping("/published")
    public Result<List<Notice>> findPublished(@RequestParam(defaultValue = "10") int limit) {
        List<Notice> list = noticeService.findPublished(limit);
        return Result.success(list);
    }
}
