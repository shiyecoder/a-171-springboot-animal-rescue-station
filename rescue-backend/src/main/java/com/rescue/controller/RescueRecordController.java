package com.rescue.controller;

import com.rescue.common.PageResult;
import com.rescue.common.Result;
import com.rescue.entity.RescueRecord;
import com.rescue.service.RescueRecordService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 救助记录控制器
 * 提供救助记录的增删改查接口
 *
 * @author rescue
 */
@RestController
@RequestMapping("/api/rescue")
public class RescueRecordController {

    @Resource
    private RescueRecordService rescueRecordService;

    /**
     * 分页查询救助记录列表
     */
    @GetMapping("/list")
    public Result<PageResult<RescueRecord>> list(
            @RequestParam(required = false) String rescuer,
            @RequestParam(required = false) String rescueLocation,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<RescueRecord> pageResult = rescueRecordService.findList(rescuer, rescueLocation, status, startTime, endTime,
                pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询救助记录
     */
    @GetMapping("/{id}")
    public Result<RescueRecord> findById(@PathVariable Long id) {
        RescueRecord record = rescueRecordService.findById(id);
        return Result.success(record);
    }

    /**
     * 新增救助记录
     */
    @PostMapping("")
    public Result<?> save(@RequestBody RescueRecord record) {
        rescueRecordService.save(record);
        return Result.success();
    }

    /**
     * 更新救助记录
     */
    @PutMapping("")
    public Result<?> update(@RequestBody RescueRecord record) {
        rescueRecordService.save(record);
        return Result.success();
    }

    /**
     * 删除救助记录
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        rescueRecordService.delete(id);
        return Result.success();
    }
}
