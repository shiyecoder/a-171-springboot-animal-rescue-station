package com.rescue.controller;

import com.rescue.common.PageResult;
import com.rescue.common.Result;
import com.rescue.entity.SysRole;
import com.rescue.service.SysRoleService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 角色管理控制器
 * 提供角色的增删改查及菜单分配接口
 *
 * @author rescue
 */
@RestController
@RequestMapping("/api/role")
public class SysRoleController {

    @Resource
    private SysRoleService sysRoleService;

    /**
     * 分页查询角色列表
     */
    @GetMapping("/list")
    public Result<PageResult<SysRole>> list(
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) String roleKey,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<SysRole> pageResult = sysRoleService.findList(roleName, roleKey, status, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 查询所有角色（用于下拉选择）
     */
    @GetMapping("/all")
    public Result<List<SysRole>> findAll() {
        List<SysRole> list = sysRoleService.findAll();
        return Result.success(list);
    }

    /**
     * 根据ID查询角色
     */
    @GetMapping("/{id}")
    public Result<SysRole> findById(@PathVariable Long id) {
        SysRole role = sysRoleService.findById(id);
        return Result.success(role);
    }

    /**
     * 新增角色
     */
    @PostMapping("")
    public Result<?> save(@RequestBody SysRole role) {
        sysRoleService.save(role);
        return Result.success();
    }

    /**
     * 更新角色
     */
    @PutMapping("")
    public Result<?> update(@RequestBody SysRole role) {
        sysRoleService.save(role);
        return Result.success();
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        sysRoleService.delete(id);
        return Result.success();
    }

    /**
     * 给角色分配菜单
     */
    @SuppressWarnings("unchecked")
    @PostMapping("/assignMenu")
    public Result<?> assignMenu(@RequestBody Map<String, Object> params) {
        Long roleId = Long.valueOf(params.get("roleId").toString());
        List<Long> menuIds = (List<Long>) params.get("menuIds");
        sysRoleService.assignMenu(roleId, menuIds);
        return Result.success();
    }
}
