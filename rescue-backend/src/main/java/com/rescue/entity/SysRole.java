package com.rescue.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 角色实体类
 *
 * @author rescue
 */
@Data
public class SysRole {
    /** 角色ID */
    private Long id;
    /** 角色名称 */
    private String roleName;
    /** 角色标识 */
    private String roleKey;
    /** 描述 */
    private String description;
    /** 状态（0禁用 1启用） */
    private Integer status;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    // ===== 非数据库字段 =====
    /** 菜单ID列表（用于分配菜单） */
    private java.util.List<Long> menuIds;
}
