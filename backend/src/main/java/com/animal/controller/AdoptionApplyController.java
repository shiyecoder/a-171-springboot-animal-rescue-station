package com.animal.controller;

import com.animal.common.PageResult;
import com.animal.common.Result;
import com.animal.entity.AdoptionApply;
import com.animal.service.AdoptionApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 领养申请控制器
 * 处理领养申请的分页查询、提交、审核、删除等操作
 */
@RestController
@RequestMapping("/api/adoption/apply")
public class AdoptionApplyController {

    @Autowired
    private AdoptionApplyService adoptionApplyService;

    /**
     * 分页查询领养申请列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param status 审核状态
     * @param userId 用户ID
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<PageResult<AdoptionApply>> findPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long userId) {
        try {
            PageResult<AdoptionApply> pageResult = adoptionApplyService.findPage(pageNum, pageSize, status, userId);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询领养申请
     * @param id 申请ID
     * @return 领养申请
     */
    @GetMapping("/{id}")
    public Result<AdoptionApply> findById(@PathVariable Long id) {
        try {
            AdoptionApply apply = adoptionApplyService.findById(id);
            return Result.success(apply);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 提交领养申请
     * @param apply 领养申请信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody AdoptionApply apply) {
        try {
            adoptionApplyService.save(apply);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 审核领养申请
     * @param params 包含id、status、auditOpinion的参数
     * @return 操作结果
     */
    @PutMapping("/audit")
    public Result<?> audit(@RequestBody Map<String, Object> params) {
        try {
            Long id = Long.valueOf(params.get("id").toString());
            Integer status = Integer.valueOf(params.get("status").toString());
            String auditOpinion = params.get("auditOpinion") != null ? params.get("auditOpinion").toString() : "";
            adoptionApplyService.audit(id, status, auditOpinion);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除领养申请
     * @param id 申请ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteById(@PathVariable Long id) {
        try {
            adoptionApplyService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
