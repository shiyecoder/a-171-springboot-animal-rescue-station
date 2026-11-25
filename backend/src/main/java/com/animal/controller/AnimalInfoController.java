package com.animal.controller;

import com.animal.common.PageResult;
import com.animal.common.Result;
import com.animal.entity.AnimalInfo;
import com.animal.service.AnimalInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 动物信息控制器
 * 处理动物信息的分页查询、新增、修改、删除及各类统计操作
 */
@RestController
@RequestMapping("/api/animal")
public class AnimalInfoController {

    @Autowired
    private AnimalInfoService animalInfoService;

    /**
     * 分页查询动物信息列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param name 动物名称（模糊查询）
     * @param categoryId 分类ID
     * @param status 状态
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<PageResult<AnimalInfo>> findPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status) {
        try {
            PageResult<AnimalInfo> pageResult = animalInfoService.findPage(pageNum, pageSize, name, categoryId, status);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询动物信息
     * @param id 动物ID
     * @return 动物信息
     */
    @GetMapping("/{id}")
    public Result<AnimalInfo> findById(@PathVariable Long id) {
        try {
            AnimalInfo animalInfo = animalInfoService.findById(id);
            return Result.success(animalInfo);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 新增或更新动物信息
     * @param animalInfo 动物信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody AnimalInfo animalInfo) {
        try {
            animalInfoService.save(animalInfo);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除动物信息
     * @param id 动物ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteById(@PathVariable Long id) {
        try {
            animalInfoService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 按状态统计动物数量
     * @return 统计结果
     */
    @GetMapping("/countByStatus")
    public Result<List<Map<String, Object>>> countByStatus() {
        try {
            List<Map<String, Object>> list = animalInfoService.countByStatus();
            return Result.success(list);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 统计动物总数
     * @return 总数
     */
    @GetMapping("/countTotal")
    public Result<Integer> countTotal() {
        try {
            int total = animalInfoService.countTotal();
            return Result.success(total);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 按分类统计动物数量
     * @return 统计结果
     */
    @GetMapping("/countByCategory")
    public Result<List<Map<String, Object>>> countByCategory() {
        try {
            List<Map<String, Object>> list = animalInfoService.countByCategory();
            return Result.success(list);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 按月份统计动物数量
     * @return 统计结果
     */
    @GetMapping("/countByMonth")
    public Result<List<Map<String, Object>>> countByMonth() {
        try {
            List<Map<String, Object>> list = animalInfoService.countByMonth();
            return Result.success(list);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
