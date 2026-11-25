package com.rescue.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 公告通知实体类
 *
 * @author rescue
 */
@Data
public class Notice {
    /** 公告ID */
    private Long id;
    /** 公告标题 */
    private String title;
    /** 公告内容 */
    private String content;
    /** 类型（0通知 1公告 2活动） */
    private Integer type;
    /** 是否置顶（0否 1是） */
    private Integer isTop;
    /** 状态（0草稿 1发布） */
    private Integer status;
    /** 创建人ID */
    private Long createBy;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;

    // ===== 非数据库字段 =====
    /** 创建人名称 */
    private String createByName;
}
