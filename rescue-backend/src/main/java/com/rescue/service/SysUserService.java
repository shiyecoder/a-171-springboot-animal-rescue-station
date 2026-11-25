package com.rescue.service;

import com.rescue.common.PageResult;
import com.rescue.entity.SysUser;

/**
 * 系统用户服务接口
 * 提供用户登录、注册、增删改查、密码修改等功能
 *
 * @author rescue
 */
public interface SysUserService {

    /**
     * 用户登录
     *
     * @param username 用户名
     * @param password 密码
     * @return 登录成功的用户信息（含token、角色、菜单）
     */
    SysUser login(String username, String password);

    /**
     * 用户注册
     *
     * @param user 用户信息
     */
    void register(SysUser user);

    /**
     * 分页查询用户列表
     *
     * @param username 用户名（模糊查询）
     * @param status   状态
     * @param roleId   角色ID
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<SysUser> findList(String username, String nickname, Integer status, Long roleId, int pageNum, int pageSize);

    /**
     * 根据ID查询用户（含角色信息）
     *
     * @param id 用户ID
     * @return 用户信息
     */
    SysUser findById(Long id);

    /**
     * 保存用户（新增或更新）
     *
     * @param user 用户信息
     */
    void save(SysUser user);

    /**
     * 删除用户
     *
     * @param id 用户ID
     */
    void delete(Long id);

    /**
     * 修改密码
     *
     * @param id          用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    void updatePassword(Long id, String oldPassword, String newPassword);
}
