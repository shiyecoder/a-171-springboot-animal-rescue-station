package com.animal.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 用户反馈实体类
 */
@Data
public class Feedback {
    /** 反馈ID */
    private Long id;
    /** 用户ID */
    private Long userId;
    /** 反馈标题 */
    private String title;
    /** 反馈内容 */
    private String content;
    /** 管理员回复 */
    private String reply;
    /** 回复时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date replyTime;
    /** 状态: 0-未回复 1-已回复 */
    private Integer status;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 用户名（关联查询） */
    private String username;
    /** 用户昵称 */
    private String nickname;
}
