package com.rescue.mapper;

import org.apache.ibatis.annotations.Param;

/**
 * 用户角色关联Mapper接口
 *
 * @author rescue
 */
public interface SysUserRoleMapper {

    /** 新增用户角色关联 */
    int insert(@Param("userId") Long userId, @Param("roleId") Long roleId);

    /** 删除用户的所有角色关联 */
    int deleteByUserId(@Param("userId") Long userId);
}
