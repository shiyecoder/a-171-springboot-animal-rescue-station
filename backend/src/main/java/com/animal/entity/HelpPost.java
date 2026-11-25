package com.animal.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 求助帖实体类
 */
@Data
public class HelpPost {
    /** 帖子ID */
    private Long id;
    /** 发布者ID */
    private Long userId;
    /** 标题 */
    private String title;
    /** 内容 */
    private String content;
    /** 发现地点 */
    private String location;
    /** 图片路径 */
    private String image;
    /** 状态: 0-已关闭 1-进行中 */
    private Integer status;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 发布者用户名（关联查询） */
    private String username;
    /** 发布者昵称 */
    private String nickname;
}
