package com.rescue.controller;

import com.rescue.common.PageResult;
import com.rescue.common.Result;
import com.rescue.entity.AnimalInfo;
import com.rescue.service.AnimalInfoService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 动物信息控制器
 * 提供动物信息的增删改查及前台展示接口
 *
 * @author rescue
 */
@RestController
@RequestMapping("/api/animal")
public class AnimalInfoController {

    @Resource
    private AnimalInfoService animalInfoService;

    /**
     * 分页查询动物列表
     */
    @GetMapping("/list")
    public Result<PageResult<AnimalInfo>> list(
            @RequestParam(required = false) String animalName,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer gender,
            @RequestParam(required = false) Integer healthStatus,
            @RequestParam(required = false) Integer adoptStatus,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        String searchName = (animalName != null && !animalName.isEmpty()) ? animalName : keyword;
        PageResult<AnimalInfo> pageResult = animalInfoService.findList(searchName, categoryId, gender, healthStatus,
                adoptStatus, status, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询动物详情
     */
    @GetMapping("/{id}")
    public Result<AnimalInfo> findById(@PathVariable Long id) {
        AnimalInfo animal = animalInfoService.findById(id);
        return Result.success(animal);
    }

    /**
     * 新增动物信息
     */
    @PostMapping("")
    public Result<?> save(@RequestBody AnimalInfo animal) {
        animalInfoService.save(animal);
        return Result.success();
    }

    /**
     * 更新动物信息
     */
    @PutMapping("")
    public Result<?> update(@RequestBody AnimalInfo animal) {
        animalInfoService.save(animal);
        return Result.success();
    }

    /**
     * 删除动物信息
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        animalInfoService.delete(id);
        return Result.success();
    }

    /**
     * 查询最新待领养动物（前台首页展示）
     */
    @GetMapping("/latest")
    public Result<List<AnimalInfo>> findLatest(@RequestParam(defaultValue = "8") int limit) {
        List<AnimalInfo> list = animalInfoService.findLatest(limit);
        return Result.success(list);
    }
}
