package com.rescue.controller;

import com.rescue.common.PageResult;
import com.rescue.common.Result;
import com.rescue.entity.AdoptionRecord;
import com.rescue.service.AdoptionRecordService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 领养记录控制器
 * 提供领养记录的查询及回访接口
 *
 * @author rescue
 */
@RestController
@RequestMapping("/api/adoption/record")
public class AdoptionRecordController {

    @Resource
    private AdoptionRecordService adoptionRecordService;

    /**
     * 分页查询领养记录列表
     */
    @GetMapping("/list")
    public Result<PageResult<AdoptionRecord>> list(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) String animalName,
            @RequestParam(required = false) Integer followStatus,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<AdoptionRecord> pageResult = adoptionRecordService.findList(username, nickname, animalName, followStatus, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询领养记录
     */
    @GetMapping("/{id}")
    public Result<AdoptionRecord> findById(@PathVariable Long id) {
        AdoptionRecord record = adoptionRecordService.findById(id);
        return Result.success(record);
    }

    /**
     * 回访领养记录
     */
    @PutMapping("/follow")
    public Result<?> follow(@RequestBody AdoptionRecord record) {
        adoptionRecordService.follow(record.getId(), record.getFollowRemark());
        return Result.success();
    }
}
