package com.animal.mapper;

import com.animal.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统角色Mapper接口
 */
@Mapper
public interface SysRoleMapper {

    /**
     * 查询所有角色
     */
    List<SysRole> selectAll();

    /**
     * 分页查询角色列表
     */
    List<SysRole> selectPage(@Param("roleName") String roleName);

    /**
     * 根据ID查询角色
     */
    SysRole selectById(@Param("id") Long id);

    /**
     * 根据用户ID查询角色
     */
    SysRole selectByUserId(@Param("userId") Long userId);

    /**
     * 新增角色
     */
    int insert(SysRole role);

    /**
     * 更新角色
     */
    int update(SysRole role);

    /**
     * 根据ID删除角色
     */
    int deleteById(@Param("id") Long id);
}
