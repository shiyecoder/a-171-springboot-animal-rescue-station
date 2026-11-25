package com.rescue.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.rescue.common.PageResult;
import com.rescue.entity.SysMenu;
import com.rescue.entity.SysRole;
import com.rescue.entity.SysUser;
import com.rescue.mapper.SysMenuMapper;
import com.rescue.mapper.SysRoleMapper;
import com.rescue.mapper.SysUserMapper;
import com.rescue.mapper.SysUserRoleMapper;
import com.rescue.service.SysMenuService;
import com.rescue.service.SysUserService;
import com.rescue.util.JwtUtil;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 系统用户服务实现类
 * 实现用户登录、注册、增删改查、密码修改等核心业务逻辑
 *
 * @author rescue
 */
@Service
public class SysUserServiceImpl implements SysUserService {

    @Resource
    private SysUserMapper sysUserMapper;

    @Resource
    private SysRoleMapper sysRoleMapper;

    @Resource
    private SysMenuMapper sysMenuMapper;

    @Resource
    private SysMenuService sysMenuService;

    @Resource
    private SysUserRoleMapper sysUserRoleMapper;

    @Resource
    private JwtUtil jwtUtil;

    /**
     * 用户登录
     * 1. 根据用户名查询用户
     * 2. 校验密码（MD5加密后比对）
     * 3. 校验用户状态
     * 4. 生成JWT Token
     * 5. 查询角色和菜单信息
     */
    @Override
    public SysUser login(String username, String password) {
        // 根据用户名查询用户
        SysUser user = sysUserMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户名不存在");
        }
        // 校验密码（MD5加密后比对）
        if (!user.getPassword().equals(DigestUtil.md5Hex(password))) {
            throw new RuntimeException("密码错误");
        }
        // 校验用户状态
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用，请联系管理员");
        }
        // 生成JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        user.setToken(token);
        // 查询用户角色信息
        SysRole role = sysRoleMapper.findByUserId(user.getId());
        if (role != null) {
            user.setRoleId(role.getId());
            user.setRoleName(role.getRoleName());
            user.setRoleKey(role.getRoleKey());
            // 查询角色对应的菜单列表（构建为树形结构）
            List<SysMenu> menus = sysMenuService.findMenusByRoleId(role.getId());
            user.setMenus(menus);
        }
        // 清除密码，不返回给前端
        user.setPassword(null);
        return user;
    }

    /**
     * 用户注册
     * 1. 检查用户名是否已存在
     * 2. MD5加密密码
     * 3. 插入用户记录
     * 4. 分配默认角色（普通用户，roleId=3）
     */
    @Override
    public void register(SysUser user) {
        // 检查用户名是否已存在
        SysUser existUser = sysUserMapper.findByUsername(user.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        // MD5加密密码
        user.setPassword(DigestUtil.md5Hex(user.getPassword()));
        // 设置默认状态为启用
        user.setStatus(1);
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        // 插入用户
        sysUserMapper.insert(user);
        // 分配默认角色（普通用户，roleId=3）
        sysUserRoleMapper.insert(user.getId(), 3L);
    }

    /**
     * 分页查询用户列表
     * 计算偏移量后调用Mapper查询，返回分页结果
     */
    @Override
    public PageResult<SysUser> findList(String username, String nickname, Integer status, Long roleId, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<SysUser> list = sysUserMapper.findList(username, nickname, status, roleId, offset, pageSize);
        long total = sysUserMapper.countList(username, nickname, status, roleId);
        return PageResult.of(list, total, pageNum, pageSize);
    }

    /**
     * 根据ID查询用户（含角色信息）
     */
    @Override
    public SysUser findById(Long id) {
        SysUser user = sysUserMapper.findById(id);
        if (user != null) {
            // 查询用户的角色信息
            SysRole role = sysRoleMapper.findByUserId(id);
            if (role != null) {
                user.setRoleId(role.getId());
                user.setRoleName(role.getRoleName());
                user.setRoleKey(role.getRoleKey());
            }
        }
        return user;
    }

    /**
     * 保存用户（新增或更新）
     * 如果ID为空则新增（加密密码），否则更新
     * 如果传了roleId，则同步更新用户角色关联
     */
    @Override
    public void save(SysUser user) {
        if (user.getId() == null) {
            // 新增用户
            // 检查用户名唯一性
            SysUser existUser = sysUserMapper.findByUsername(user.getUsername());
            if (existUser != null) {
                throw new RuntimeException("用户名已存在");
            }
            // MD5加密密码
            user.setPassword(DigestUtil.md5Hex(user.getPassword()));
            user.setCreateTime(new Date());
            user.setUpdateTime(new Date());
            sysUserMapper.insert(user);
            // 如果指定了角色，则分配角色
            if (user.getRoleId() != null) {
                sysUserRoleMapper.insert(user.getId(), user.getRoleId());
            }
        } else {
            // 更新用户
            user.setUpdateTime(new Date());
            sysUserMapper.update(user);
            // 如果指定了角色，则更新角色关联
            if (user.getRoleId() != null) {
                sysUserRoleMapper.deleteByUserId(user.getId());
                sysUserRoleMapper.insert(user.getId(), user.getRoleId());
            }
        }
    }

    /**
     * 删除用户
     * 同时删除用户角色关联关系
     */
    @Override
    public void delete(Long id) {
        // 删除用户角色关联
        sysUserRoleMapper.deleteByUserId(id);
        // 删除用户
        sysUserMapper.deleteById(id);
    }

    /**
     * 修改密码
     * 1. 验证旧密码是否正确
     * 2. 将新密码MD5加密后更新
     */
    @Override
    public void updatePassword(Long id, String oldPassword, String newPassword) {
        // 查询用户信息
        SysUser user = sysUserMapper.findById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        // 验证旧密码
        if (!user.getPassword().equals(DigestUtil.md5Hex(oldPassword))) {
            throw new RuntimeException("旧密码错误");
        }
        // 更新新密码
        SysUser updateUser = new SysUser();
        updateUser.setId(id);
        updateUser.setPassword(DigestUtil.md5Hex(newPassword));
        updateUser.setUpdateTime(new Date());
        sysUserMapper.update(updateUser);
    }
}
