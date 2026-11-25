package com.animal.controller;

import com.animal.common.PageResult;
import com.animal.common.Result;
import com.animal.entity.DonationRecord;
import com.animal.service.DonationRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 捐赠记录控制器
 * 处理捐赠记录的分页查询、新增、删除及统计操作
 */
@RestController
@RequestMapping("/api/donation")
public class DonationRecordController {

    @Autowired
    private DonationRecordService donationRecordService;

    /**
     * 分页查询捐赠记录列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param donorName 捐赠人姓名（模糊查询）
     * @param userId 用户ID
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<PageResult<DonationRecord>> findPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String donorName,
            @RequestParam(required = false) Long userId) {
        try {
            PageResult<DonationRecord> pageResult = donationRecordService.findPage(pageNum, pageSize, donorName, userId);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询捐赠记录
     * @param id 记录ID
     * @return 捐赠记录
     */
    @GetMapping("/{id}")
    public Result<DonationRecord> findById(@PathVariable Long id) {
        try {
            DonationRecord record = donationRecordService.findById(id);
            return Result.success(record);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 新增或更新捐赠记录
     * @param record 捐赠记录
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody DonationRecord record) {
        try {
            donationRecordService.save(record);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除捐赠记录
     * @param id 记录ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteById(@PathVariable Long id) {
        try {
            donationRecordService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 统计捐赠总金额
     * @return 总金额
     */
    @GetMapping("/sumTotal")
    public Result<BigDecimal> sumTotal() {
        try {
            BigDecimal total = donationRecordService.sumTotal();
            return Result.success(total);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 按月份统计捐赠记录数量
     * @return 统计结果
     */
    @GetMapping("/countByMonth")
    public Result<List<Map<String, Object>>> countByMonth() {
        try {
            List<Map<String, Object>> list = donationRecordService.countByMonth();
            return Result.success(list);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
