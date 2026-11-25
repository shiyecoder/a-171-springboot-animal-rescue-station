package com.rescue.controller;

import com.rescue.common.PageResult;
import com.rescue.common.Result;
import com.rescue.entity.DonationRecord;
import com.rescue.service.DonationRecordService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 捐赠记录控制器
 * 提供捐赠记录的增删改查、确认及公开展示接口
 *
 * @author rescue
 */
@RestController
@RequestMapping("/api/donation")
public class DonationRecordController {

    @Resource
    private DonationRecordService donationRecordService;

    @Resource
    private HttpServletRequest request;

    /**
     * 分页查询捐赠记录列表
     */
    @GetMapping("/list")
    public Result<PageResult<DonationRecord>> list(
            @RequestParam(required = false) String donorName,
            @RequestParam(required = false) Integer donationType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<DonationRecord> pageResult = donationRecordService.findList(donorName, donationType, status,
                userId, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询捐赠记录
     */
    @GetMapping("/{id}")
    public Result<DonationRecord> findById(@PathVariable Long id) {
        DonationRecord record = donationRecordService.findById(id);
        return Result.success(record);
    }

    /**
     * 新增捐赠记录
     */
    @PostMapping("")
    public Result<?> save(@RequestBody DonationRecord record) {
        Long userId = (Long) request.getAttribute("userId");
        record.setUserId(userId);
        donationRecordService.save(record);
        return Result.success();
    }

    /**
     * 确认捐赠记录
     */
    @PutMapping("/confirm/{id}")
    public Result<?> confirm(@PathVariable Long id) {
        donationRecordService.confirm(id);
        return Result.success();
    }

    /**
     * 删除捐赠记录
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        donationRecordService.delete(id);
        return Result.success();
    }

    /**
     * 查询当前用户的捐赠记录
     */
    @GetMapping("/my")
    public Result<PageResult<DonationRecord>> my(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Long userId = (Long) request.getAttribute("userId");
        PageResult<DonationRecord> pageResult = donationRecordService.findList(null, null, null,
                userId, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 查询已确认的捐赠记录（公开展示）
     */
    @GetMapping("/public")
    public Result<PageResult<DonationRecord>> publicList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<DonationRecord> pageResult = donationRecordService.findList(null, null, 1,
                null, pageNum, pageSize);
        return Result.success(pageResult);
    }
}
