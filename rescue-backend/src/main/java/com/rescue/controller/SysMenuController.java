package com.rescue.controller;

import com.rescue.common.Result;
import com.rescue.entity.SysMenu;
import com.rescue.service.SysMenuService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 菜单管理控制器
 * 提供菜单的增删改查及树形结构接口
 *
 * @author rescue
 */
@RestController
@RequestMapping("/api/menu")
public class SysMenuController {

    @Resource
    private SysMenuService sysMenuService;

    /**
     * 查询所有菜单（树形结构）
     */
    @GetMapping("/list")
    public Result<List<SysMenu>> list() {
        List<SysMenu> list = sysMenuService.findAll();
        return Result.success(list);
    }

    /**
     * 获取菜单树（用于角色分配菜单时展示）
     */
    @GetMapping("/tree")
    public Result<List<SysMenu>> tree() {
        List<SysMenu> tree = sysMenuService.findMenuTree();
        return Result.success(tree);
    }

    /**
     * 根据ID查询菜单
     */
    @GetMapping("/{id}")
    public Result<SysMenu> findById(@PathVariable Long id) {
        SysMenu menu = sysMenuService.findById(id);
        return Result.success(menu);
    }

    /**
     * 新增菜单
     */
    @PostMapping("")
    public Result<?> save(@RequestBody SysMenu menu) {
        sysMenuService.save(menu);
        return Result.success();
    }

    /**
     * 更新菜单
     */
    @PutMapping("")
    public Result<?> update(@RequestBody SysMenu menu) {
        sysMenuService.save(menu);
        return Result.success();
    }

    /**
     * 删除菜单
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        sysMenuService.delete(id);
        return Result.success();
    }
}
