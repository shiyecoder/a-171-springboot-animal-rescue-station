package com.animal.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.animal.common.PageResult;
import com.animal.entity.SysUser;
import com.animal.mapper.SysRoleMapper;
import com.animal.mapper.SysUserMapper;
import com.animal.mapper.SysUserRoleMapper;
import com.animal.service.SysUserService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统用户服务实现类
 */
@Service
public class SysUserServiceImpl implements SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    /**
     * 用户登录：验证用户名和密码，返回用户信息及角色
     */
    @Override
    public SysUser login(String username, String password) {
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户名不存在");
        }
        String md5Password = DigestUtil.md5Hex(password);
        if (!md5Password.equals(user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }
        // 查询用户角色信息
        Long roleId = sysUserRoleMapper.selectRoleIdByUserId(user.getId());
        if (roleId != null) {
            user.setRoleId(roleId);
            com.animal.entity.SysRole role = sysRoleMapper.selectById(roleId);
            if (role != null) {
                user.setRoleName(role.getRoleName());
            }
        }
        return user;
    }

    /**
     * 用户注册：默认角色为普通用户（roleId=3），密码MD5加密
     */
    @Override
    public SysUser register(SysUser user) {
        SysUser existUser = sysUserMapper.selectByUsername(user.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        user.setPassword(DigestUtil.md5Hex(user.getPassword()));
        user.setStatus(1);
        sysUserMapper.insert(user);
        // 分配默认角色：普通用户
        sysUserRoleMapper.insertUserRole(user.getId(), 3L);
        user.setRoleId(3L);
        user.setRoleName("普通用户");
        return user;
    }

    /**
     * 分页查询用户列表
     */
    @Override
    public PageResult<SysUser> findPage(Integer pageNum, Integer pageSize, String username, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysUser> list = sysUserMapper.selectPage(username, status);
        PageInfo<SysUser> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal());
    }

    /**
     * 根据ID查询用户
     */
    @Override
    public SysUser findById(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user != null) {
            Long roleId = sysUserRoleMapper.selectRoleIdByUserId(id);
            user.setRoleId(roleId);
        }
        return user;
    }

    /**
     * 新增或更新用户，同时管理用户角色关联
     */
    @Override
    public void save(SysUser user) {
        if (user.getId() == null || user.getId() == 0) {
            // 新增用户，密码MD5加密
            user.setPassword(DigestUtil.md5Hex(user.getPassword()));
            sysUserMapper.insert(user);
            // 新增用户角色关联
            if (user.getRoleId() != null) {
                sysUserRoleMapper.insertUserRole(user.getId(), user.getRoleId());
            }
        } else {
            sysUserMapper.update(user);
            // 更新用户角色关联：先删除再新增
            sysUserRoleMapper.deleteByUserId(user.getId());
            if (user.getRoleId() != null) {
                sysUserRoleMapper.insertUserRole(user.getId(), user.getRoleId());
            }
        }
    }

    /**
     * 根据ID删除用户及其角色关联
     */
    @Override
    public void deleteById(Long id) {
        sysUserMapper.deleteById(id);
        sysUserRoleMapper.deleteByUserId(id);
    }

    /**
     * 修改密码：验证旧密码后更新为新密码
     */
    @Override
    public void updatePassword(Long id, String oldPassword, String newPassword) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        String md5OldPassword = DigestUtil.md5Hex(oldPassword);
        if (!md5OldPassword.equals(user.getPassword())) {
            throw new RuntimeException("旧密码错误");
        }
        user.setPassword(DigestUtil.md5Hex(newPassword));
        sysUserMapper.update(user);
    }

    /**
     * 统计用户总数
     */
    @Override
    public int countTotal() {
        return sysUserMapper.countTotal();
    }
}
