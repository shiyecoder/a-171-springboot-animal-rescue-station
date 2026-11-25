package com.animal.controller;

import com.animal.common.PageResult;
import com.animal.common.Result;
import com.animal.entity.AdoptionRecord;
import com.animal.service.AdoptionRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 领养记录控制器
 * 处理领养记录的分页查询、删除及统计操作
 */
@RestController
@RequestMapping("/api/adoption/record")
public class AdoptionRecordController {

    @Autowired
    private AdoptionRecordService adoptionRecordService;

    /**
     * 分页查询领养记录列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param userId 用户ID
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<PageResult<AdoptionRecord>> findPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long userId) {
        try {
            PageResult<AdoptionRecord> pageResult = adoptionRecordService.findPage(pageNum, pageSize, userId);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除领养记录
     * @param id 记录ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteById(@PathVariable Long id) {
        try {
            adoptionRecordService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 统计领养记录总数
     * @return 总数
     */
    @GetMapping("/countTotal")
    public Result<Integer> countTotal() {
        try {
            int total = adoptionRecordService.countTotal();
            return Result.success(total);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 按月份统计领养记录数量
     * @return 统计结果
     */
    @GetMapping("/countByMonth")
    public Result<List<Map<String, Object>>> countByMonth() {
        try {
            List<Map<String, Object>> list = adoptionRecordService.countByMonth();
            return Result.success(list);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
