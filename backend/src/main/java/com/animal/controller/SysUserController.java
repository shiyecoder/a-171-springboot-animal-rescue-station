package com.animal.controller;

import com.animal.common.PageResult;
import com.animal.common.Result;
import com.animal.entity.SysUser;
import com.animal.service.SysUserService;
import com.animal.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 系统用户控制器
 * 处理用户管理相关操作：分页查询、新增、修改、删除、修改密码等
 */
@RestController
@RequestMapping("/api/user")
public class SysUserController {

    @Autowired
    private SysUserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 分页查询用户列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param username 用户名（模糊查询）
     * @param status 状态
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<PageResult<SysUser>> findPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer status) {
        try {
            PageResult<SysUser> pageResult = userService.findPage(pageNum, pageSize, username, status);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/{id}")
    public Result<SysUser> findById(@PathVariable Long id) {
        try {
            SysUser user = userService.findById(id);
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 新增或更新用户
     * @param user 用户信息
     * @return 操作结果
     */
    @PostMapping
    public Result<?> save(@RequestBody SysUser user) {
        try {
            userService.save(user);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除用户
     * @param id 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteById(@PathVariable Long id) {
        try {
            userService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 修改密码
     * @param request HTTP请求（从中提取当前用户ID）
     * @param params 包含oldPassword和newPassword的参数
     * @return 操作结果
     */
    @PutMapping("/password")
    public Result<?> updatePassword(HttpServletRequest request, @RequestBody Map<String, String> params) {
        try {
            String token = request.getHeader("Authorization").replace("Bearer ", "");
            Long userId = jwtUtils.getUserId(token);
            String oldPassword = params.get("oldPassword");
            String newPassword = params.get("newPassword");
            userService.updatePassword(userId, oldPassword, newPassword);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新个人资料
     * @param request HTTP请求（从中提取当前用户ID）
     * @param user 用户信息
     * @return 操作结果
     */
    @PutMapping("/profile")
    public Result<?> updateProfile(HttpServletRequest request, @RequestBody SysUser user) {
        try {
            String token = request.getHeader("Authorization").replace("Bearer ", "");
            Long userId = jwtUtils.getUserId(token);
            user.setId(userId);
            userService.save(user);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
