package com.rescue.controller;

import com.rescue.common.Result;
import com.rescue.entity.SysUser;
import com.rescue.service.SysUserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 认证控制器
 * 提供用户登录、注册接口
 *
 * @author rescue
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Resource
    private SysUserService sysUserService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<SysUser> login(@RequestBody SysUser user) {
        SysUser loginUser = sysUserService.login(user.getUsername(), user.getPassword());
        return Result.success(loginUser);
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody SysUser user) {
        sysUserService.register(user);
        return Result.success();
    }
}
