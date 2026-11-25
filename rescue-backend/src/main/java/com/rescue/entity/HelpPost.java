package com.rescue.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 求助帖子实体类
 *
 * @author rescue
 */
@Data
public class HelpPost {
    /** 帖子ID */
    private Long id;
    /** 发布人ID */
    private Long userId;
    /** 标题 */
    private String title;
    /** 内容 */
    private String content;
    /** 图片路径 */
    private String image;
    /** 位置信息 */
    private String location;
    /** 联系方式 */
    private String contact;
    /** 状态（0待处理 1处理中 2已解决 3已关闭） */
    private Integer status;
    /** 处理备注 */
    private String handleRemark;
    /** 发布时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;

    // ===== 非数据库字段 =====
    /** 发布人用户名 */
    private String username;
    /** 发布人昵称 */
    private String nickname;
}
