package com.rescue.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 菜单实体类
 *
 * @author rescue
 */
@Data
public class SysMenu {
    /** 菜单ID */
    private Long id;
    /** 父菜单ID（0为顶级） */
    private Long parentId;
    /** 菜单名称 */
    private String menuName;
    /** 路由路径 */
    private String path;
    /** 组件路径 */
    private String component;
    /** 菜单图标 */
    private String icon;
    /** 排序号 */
    private Integer sortOrder;
    /** 菜单类型（0目录 1菜单 2按钮） */
    private Integer menuType;
    /** 权限标识 */
    private String permission;
    /** 是否可见（0隐藏 1显示） */
    private Integer visible;
    /** 状态（0禁用 1启用） */
    private Integer status;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    // ===== 非数据库字段 =====
    /** 子菜单列表 */
    private List<SysMenu> children;
}
