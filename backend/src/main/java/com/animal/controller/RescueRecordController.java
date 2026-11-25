package com.animal.controller;

import com.animal.common.PageResult;
import com.animal.common.Result;
import com.animal.entity.RescueRecord;
import com.animal.service.RescueRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 救助记录控制器
 * 处理救助记录的分页查询、新增、修改、删除及统计操作
 */
@RestController
@RequestMapping("/api/rescue")
public class RescueRecordController {

    @Autowired
    private RescueRecordService rescueRecordService;

    /**
     * 分页查询救助记录列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param rescuer 救助人（模糊查询）
     * @param animalId 动物ID
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<PageResult<RescueRecord>> findPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String rescuer,
            @RequestParam(required = false) Long animalId) {
        try {
            PageResult<RescueRecord> pageResult = rescueRecordService.findPage(pageNum, pageSize, rescuer, animalId);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询救助记录
     * @param id 记录ID
     * @return 救助记录
     */
    @GetMapping("/{id}")
    public Result<RescueRecord> findById(@PathVariable Long id) {
        try {
            RescueRecord record = rescueRecordService.findById(id);
            return Result.success(record);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 新增或更新救助记录
     * @param record 救助记录
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody RescueRecord record) {
        try {
            rescueRecordService.save(record);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除救助记录
     * @param id 记录ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteById(@PathVariable Long id) {
        try {
            rescueRecordService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 统计救助记录总数
     * @return 总数
     */
    @GetMapping("/countTotal")
    public Result<Integer> countTotal() {
        try {
            int total = rescueRecordService.countTotal();
            return Result.success(total);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 按月份统计救助记录数量
     * @return 统计结果
     */
    @GetMapping("/countByMonth")
    public Result<List<Map<String, Object>>> countByMonth() {
        try {
            List<Map<String, Object>> list = rescueRecordService.countByMonth();
            return Result.success(list);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
