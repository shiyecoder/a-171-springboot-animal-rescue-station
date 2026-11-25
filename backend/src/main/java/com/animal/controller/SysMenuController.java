package com.animal.controller;

import com.animal.common.Result;
import com.animal.entity.SysMenu;
import com.animal.entity.SysRole;
import com.animal.mapper.SysRoleMapper;
import com.animal.service.SysMenuService;
import com.animal.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 系统菜单控制器
 * 处理菜单管理相关操作：查询菜单列表、菜单树、新增、修改、删除等
 */
@RestController
@RequestMapping("/api/menu")
public class SysMenuController {

    @Autowired
    private SysMenuService menuService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private SysRoleMapper sysRoleMapper;

    /**
     * 查询所有菜单（平铺列表）
     * @return 菜单列表
     */
    @GetMapping("/all")
    public Result<List<SysMenu>> findAll() {
        try {
            List<SysMenu> list = menuService.findAll();
            return Result.success(list);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询菜单树形结构
     * @return 树形菜单列表
     */
    @GetMapping("/tree")
    public Result<List<SysMenu>> findMenuTree() {
        try {
            List<SysMenu> tree = menuService.findMenuTree();
            return Result.success(tree);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据当前用户角色查询菜单树形结构
     * @param request HTTP请求（从中提取角色信息）
     * @return 该角色可见的树形菜单列表
     */
    @GetMapping("/tree/role")
    public Result<List<SysMenu>> findMenuTreeByRole(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization").replace("Bearer ", "");
            Long userId = jwtUtils.getUserId(token);
            SysRole role = sysRoleMapper.selectByUserId(userId);
            Long roleId = role != null ? role.getId() : null;
            List<SysMenu> tree = menuService.findMenuTreeByRoleId(roleId);
            return Result.success(tree);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询菜单
     * @param id 菜单ID
     * @return 菜单信息
     */
    @GetMapping("/{id}")
    public Result<SysMenu> findById(@PathVariable Long id) {
        try {
            SysMenu menu = menuService.findById(id);
            return Result.success(menu);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 新增或更新菜单
     * @param menu 菜单信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody SysMenu menu) {
        try {
            menuService.save(menu);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除菜单
     * @param id 菜单ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteById(@PathVariable Long id) {
        try {
            menuService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
