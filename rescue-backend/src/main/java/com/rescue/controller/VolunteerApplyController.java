package com.rescue.controller;

import com.rescue.common.PageResult;
import com.rescue.common.Result;
import com.rescue.entity.VolunteerApply;
import com.rescue.service.VolunteerApplyService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 志愿者申请控制器
 * 提供志愿者申请的提交、审核及查询接口
 *
 * @author rescue
 */
@RestController
@RequestMapping("/api/volunteer")
public class VolunteerApplyController {

    @Resource
    private VolunteerApplyService volunteerApplyService;

    @Resource
    private HttpServletRequest request;

    /**
     * 分页查询志愿者申请列表
     */
    @GetMapping("/list")
    public Result<PageResult<VolunteerApply>> list(
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) Integer auditStatus,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<VolunteerApply> pageResult = volunteerApplyService.findList(realName, auditStatus, userId,
                pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询申请详情
     */
    @GetMapping("/{id}")
    public Result<VolunteerApply> findById(@PathVariable Long id) {
        VolunteerApply apply = volunteerApplyService.findById(id);
        return Result.success(apply);
    }

    /**
     * 提交志愿者申请
     */
    @PostMapping("")
    public Result<?> apply(@RequestBody VolunteerApply apply) {
        Long userId = (Long) request.getAttribute("userId");
        apply.setUserId(userId);
        volunteerApplyService.apply(apply);
        return Result.success();
    }

    /**
     * 审核志愿者申请
     */
    @PutMapping("/audit")
    public Result<?> audit(@RequestBody VolunteerApply apply) {
        volunteerApplyService.audit(apply.getId(), apply.getAuditStatus(), apply.getAuditRemark());
        return Result.success();
    }

    /**
     * 删除志愿者申请
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        volunteerApplyService.delete(id);
        return Result.success();
    }

    /**
     * 查询当前用户的志愿者申请
     */
    @GetMapping("/my")
    public Result<PageResult<VolunteerApply>> my(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Long userId = (Long) request.getAttribute("userId");
        PageResult<VolunteerApply> pageResult = volunteerApplyService.findList(null, null, userId, pageNum, pageSize);
        return Result.success(pageResult);
    }
}
