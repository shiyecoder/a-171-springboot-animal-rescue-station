package com.rescue.controller;

import com.rescue.common.PageResult;
import com.rescue.common.Result;
import com.rescue.entity.AnimalCategory;
import com.rescue.service.AnimalCategoryService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 动物分类控制器
 * 提供动物分类的增删改查接口
 *
 * @author rescue
 */
@RestController
@RequestMapping("/api/category")
public class AnimalCategoryController {

    @Resource
    private AnimalCategoryService animalCategoryService;

    /**
     * 分页查询动物分类列表
     */
    @GetMapping("/list")
    public Result<PageResult<AnimalCategory>> list(
            @RequestParam(required = false) String categoryName,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<AnimalCategory> pageResult = animalCategoryService.findList(categoryName, status, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 查询所有启用的分类（用于下拉选择）
     */
    @GetMapping("/all")
    public Result<List<AnimalCategory>> findAll() {
        List<AnimalCategory> list = animalCategoryService.findAll();
        return Result.success(list);
    }

    /**
     * 根据ID查询分类
     */
    @GetMapping("/{id}")
    public Result<AnimalCategory> findById(@PathVariable Long id) {
        AnimalCategory category = animalCategoryService.findById(id);
        return Result.success(category);
    }

    /**
     * 新增分类
     */
    @PostMapping("")
    public Result<?> save(@RequestBody AnimalCategory category) {
        animalCategoryService.save(category);
        return Result.success();
    }

    /**
     * 更新分类
     */
    @PutMapping("")
    public Result<?> update(@RequestBody AnimalCategory category) {
        animalCategoryService.save(category);
        return Result.success();
    }

    /**
     * 删除分类
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        animalCategoryService.delete(id);
        return Result.success();
    }
}
