package com.animal.controller;

import com.animal.common.Result;
import com.animal.entity.SysRole;
import com.animal.entity.SysUser;
import com.animal.mapper.SysRoleMapper;
import com.animal.service.SysUserService;
import com.animal.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 认证控制器
 * 处理用户登录、注册和获取当前用户信息
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private SysUserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private SysRoleMapper sysRoleMapper;

    /**
     * 用户登录
     * @param user 包含用户名和密码的用户对象
     * @return 登录成功的用户信息（含JWT令牌）
     */
    @PostMapping("/login")
    public Result<SysUser> login(@RequestBody SysUser user) {
        try {
            SysUser loginUser = userService.login(user.getUsername(), user.getPassword());
            if (loginUser == null) {
                return Result.error("用户名或密码错误");
            }
            SysRole role = sysRoleMapper.selectByUserId(loginUser.getId());
            String roleKey = role != null ? role.getRoleKey() : "";
            String token = jwtUtils.generateToken(loginUser.getId(), loginUser.getUsername(), roleKey);
            loginUser.setToken(token);
            if (role != null) {
                loginUser.setRoleId(role.getId());
                loginUser.setRoleName(role.getRoleName());
            }
            return Result.success(loginUser);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户注册
     * @param user 注册的用户信息
     * @return 注册成功的用户信息
     */
    @PostMapping("/register")
    public Result<SysUser> register(@RequestBody SysUser user) {
        try {
            SysUser registeredUser = userService.register(user);
            return Result.success(registeredUser);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取当前登录用户信息
     * @param request HTTP请求（从中提取JWT令牌）
     * @return 当前用户信息（含角色）
     */
    @GetMapping("/info")
    public Result<SysUser> getUserInfo(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization").replace("Bearer ", "");
            Long userId = jwtUtils.getUserId(token);
            SysUser user = userService.findById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }
            SysRole role = sysRoleMapper.selectByUserId(userId);
            if (role != null) {
                user.setRoleId(role.getId());
                user.setRoleName(role.getRoleName());
            }
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
