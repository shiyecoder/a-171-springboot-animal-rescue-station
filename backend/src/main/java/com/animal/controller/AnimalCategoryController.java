package com.animal.controller;

import com.animal.common.PageResult;
import com.animal.common.Result;
import com.animal.entity.AnimalCategory;
import com.animal.service.AnimalCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 动物分类控制器
 * 处理动物分类的查询、新增、修改、删除等操作
 */
@RestController
@RequestMapping("/api/category")
public class AnimalCategoryController {

    @Autowired
    private AnimalCategoryService animalCategoryService;

    /**
     * 查询所有动物分类
     * @return 分类列表
     */
    @GetMapping("/all")
    public Result<List<AnimalCategory>> findAll() {
        try {
            List<AnimalCategory> list = animalCategoryService.findAll();
            return Result.success(list);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 分页查询动物分类列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param name 分类名称（模糊查询）
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<PageResult<AnimalCategory>> findPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name) {
        try {
            PageResult<AnimalCategory> pageResult = animalCategoryService.findPage(pageNum, pageSize, name);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询动物分类
     * @param id 分类ID
     * @return 分类信息
     */
    @GetMapping("/{id}")
    public Result<AnimalCategory> findById(@PathVariable Long id) {
        try {
            AnimalCategory category = animalCategoryService.findById(id);
            return Result.success(category);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 新增或更新动物分类
     * @param category 分类信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody AnimalCategory category) {
        try {
            animalCategoryService.save(category);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除动物分类
     * @param id 分类ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteById(@PathVariable Long id) {
        try {
            animalCategoryService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
