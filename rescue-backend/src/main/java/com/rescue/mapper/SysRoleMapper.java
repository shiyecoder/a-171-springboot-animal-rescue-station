package com.rescue.mapper;

import com.rescue.entity.SysRole;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 角色Mapper接口
 *
 * @author rescue
 */
public interface SysRoleMapper {

    /** 查询所有角色 */
    List<SysRole> findAll();

    /** 分页查询角色列表 */
    List<SysRole> findList(@Param("roleName") String roleName, @Param("roleKey") String roleKey,
                           @Param("status") Integer status, @Param("offset") int offset, @Param("limit") int limit);

    /** 查询角色总数 */
    long countList(@Param("roleName") String roleName, @Param("roleKey") String roleKey, @Param("status") Integer status);

    /** 根据ID查询 */
    SysRole findById(@Param("id") Long id);

    /** 新增角色 */
    int insert(SysRole role);

    /** 更新角色 */
    int update(SysRole role);

    /** 删除角色 */
    int deleteById(@Param("id") Long id);

    /** 根据用户ID查询角色 */
    SysRole findByUserId(@Param("userId") Long userId);
}
