package com.rescue.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 用户反馈实体类
 *
 * @author rescue
 */
@Data
public class Feedback {
    /** 反馈ID */
    private Long id;
    /** 反馈人ID */
    private Long userId;
    /** 反馈标题 */
    private String title;
    /** 反馈内容 */
    private String content;
    /** 截图/图片 */
    private String image;
    /** 回复内容 */
    private String reply;
    /** 回复人ID */
    private Long replyBy;
    /** 回复时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date replyTime;
    /** 状态（0待回复 1已回复） */
    private Integer status;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    // ===== 非数据库字段 =====
    /** 反馈人用户名 */
    private String username;
    /** 反馈人昵称 */
    private String nickname;
}
