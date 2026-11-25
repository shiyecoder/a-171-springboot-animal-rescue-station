package com.rescue.controller;

import com.rescue.common.PageResult;
import com.rescue.common.Result;
import com.rescue.entity.AdoptionApply;
import com.rescue.service.AdoptionApplyService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 领养申请控制器
 * 提供领养申请的提交、审核及查询接口
 *
 * @author rescue
 */
@RestController
@RequestMapping("/api/adoption/apply")
public class AdoptionApplyController {

    @Resource
    private AdoptionApplyService adoptionApplyService;

    @Resource
    private HttpServletRequest request;

    /**
     * 分页查询领养申请列表
     */
    @GetMapping("/list")
    public Result<PageResult<AdoptionApply>> list(
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) Integer auditStatus,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<AdoptionApply> pageResult = adoptionApplyService.findList(realName, auditStatus, startTime, endTime,
                userId, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询申请详情
     */
    @GetMapping("/{id}")
    public Result<AdoptionApply> findById(@PathVariable Long id) {
        AdoptionApply apply = adoptionApplyService.findById(id);
        return Result.success(apply);
    }

    /**
     * 提交领养申请
     */
    @PostMapping("")
    public Result<?> apply(@RequestBody AdoptionApply apply) {
        Long userId = (Long) request.getAttribute("userId");
        apply.setUserId(userId);
        adoptionApplyService.apply(apply);
        return Result.success();
    }

    /**
     * 审核领养申请
     */
    @PutMapping("/audit")
    public Result<?> audit(@RequestBody AdoptionApply apply) {
        Long auditBy = (Long) request.getAttribute("userId");
        adoptionApplyService.audit(apply.getId(), apply.getAuditStatus(), apply.getAuditRemark(), auditBy);
        return Result.success();
    }

    /**
     * 查询当前用户的领养申请
     */
    @GetMapping("/my")
    public Result<PageResult<AdoptionApply>> my(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Long userId = (Long) request.getAttribute("userId");
        PageResult<AdoptionApply> pageResult = adoptionApplyService.findList(null, null, null, null,
                userId, pageNum, pageSize);
        return Result.success(pageResult);
    }
}
