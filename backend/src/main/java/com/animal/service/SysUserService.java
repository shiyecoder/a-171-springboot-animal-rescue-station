package com.animal.service;

import com.animal.common.PageResult;
import com.animal.entity.SysUser;

/**
 * 系统用户服务接口
 */
public interface SysUserService {

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 用户信息（含角色）
     */
    SysUser login(String username, String password);

    /**
     * 用户注册
     * @param user 用户信息
     * @return 注册后的用户信息
     */
    SysUser register(SysUser user);

    /**
     * 分页查询用户列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param username 用户名（模糊查询）
     * @param status 状态
     * @return 分页结果
     */
    PageResult<SysUser> findPage(Integer pageNum, Integer pageSize, String username, Integer status);

    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户信息
     */
    SysUser findById(Long id);

    /**
     * 新增或更新用户
     * @param user 用户信息
     */
    void save(SysUser user);

    /**
     * 根据ID删除用户
     * @param id 用户ID
     */
    void deleteById(Long id);

    /**
     * 修改密码
     * @param id 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    void updatePassword(Long id, String oldPassword, String newPassword);

    /**
     * 统计用户总数
     * @return 总数
     */
    int countTotal();
}
