package com.animal.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 角色实体类
 */
@Data
public class SysRole {
    /** 角色ID */
    private Long id;
    /** 角色名称 */
    private String roleName;
    /** 角色标识 */
    private String roleKey;
    /** 角色描述 */
    private String description;
    /** 状态: 0-禁用 1-正常 */
    private Integer status;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 角色关联的菜单ID列表（用于前端分配菜单） */
    private List<Long> menuIds;
}
