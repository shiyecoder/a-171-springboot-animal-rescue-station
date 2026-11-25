package com.animal.controller;

import com.animal.common.PageResult;
import com.animal.common.Result;
import com.animal.entity.SysRole;
import com.animal.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统角色控制器
 * 处理角色管理相关操作：查询、新增、修改、删除、分配菜单等
 */
@RestController
@RequestMapping("/api/role")
public class SysRoleController {

    @Autowired
    private SysRoleService roleService;

    /**
     * 查询所有角色
     * @return 角色列表
     */
    @GetMapping("/all")
    public Result<List<SysRole>> findAll() {
        try {
            List<SysRole> list = roleService.findAll();
            return Result.success(list);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 分页查询角色列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param roleName 角色名称（模糊查询）
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<PageResult<SysRole>> findPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String roleName) {
        try {
            PageResult<SysRole> pageResult = roleService.findPage(pageNum, pageSize, roleName);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询角色
     * @param id 角色ID
     * @return 角色信息
     */
    @GetMapping("/{id}")
    public Result<SysRole> findById(@PathVariable Long id) {
        try {
            SysRole role = roleService.findById(id);
            return Result.success(role);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 新增或更新角色
     * @param role 角色信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody SysRole role) {
        try {
            roleService.save(role);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除角色
     * @param id 角色ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteById(@PathVariable Long id) {
        try {
            roleService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询角色已分配的菜单ID列表
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    @GetMapping("/{roleId}/menus")
    public Result<List<Long>> getMenuIds(@PathVariable Long roleId) {
        try {
            List<Long> menuIds = roleService.findMenuIdsByRoleId(roleId);
            return Result.success(menuIds);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 为角色分配菜单
     * @param roleId 角色ID
     * @param menuIds 菜单ID列表
     * @return 操作结果
     */
    @PostMapping("/{roleId}/menus")
    public Result<?> assignMenus(@PathVariable Long roleId, @RequestBody List<Long> menuIds) {
        try {
            roleService.assignMenus(roleId, menuIds);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
