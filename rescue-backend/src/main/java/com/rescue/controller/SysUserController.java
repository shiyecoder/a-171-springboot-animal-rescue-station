package com.rescue.controller;

import com.rescue.common.PageResult;
import com.rescue.common.Result;
import com.rescue.entity.SysUser;
import com.rescue.service.SysUserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 系统用户控制器
 * 提供用户的增删改查、当前用户信息获取、密码修改等接口
 *
 * @author rescue
 */
@RestController
@RequestMapping("/api/user")
public class SysUserController {

    @Resource
    private SysUserService sysUserService;

    @Resource
    private HttpServletRequest request;

    /**
     * 分页查询用户列表
     */
    @GetMapping("/list")
    public Result<PageResult<SysUser>> list(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long roleId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<SysUser> pageResult = sysUserService.findList(username, nickname, status, roleId, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询用户
     */
    @GetMapping("/{id}")
    public Result<SysUser> findById(@PathVariable Long id) {
        SysUser user = sysUserService.findById(id);
        return Result.success(user);
    }

    /**
     * 新增用户
     */
    @PostMapping("")
    public Result<?> save(@RequestBody SysUser user) {
        sysUserService.save(user);
        return Result.success();
    }

    /**
     * 更新用户
     */
    @PutMapping("")
    public Result<?> update(@RequestBody SysUser user) {
        sysUserService.save(user);
        return Result.success();
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        sysUserService.delete(id);
        return Result.success();
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/info")
    public Result<SysUser> info() {
        Long userId = (Long) request.getAttribute("userId");
        SysUser user = sysUserService.findById(userId);
        return Result.success(user);
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result<?> updatePassword(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        String oldPassword = (String) params.get("oldPassword");
        String newPassword = (String) params.get("newPassword");
        sysUserService.updatePassword(id, oldPassword, newPassword);
        return Result.success();
    }
}
