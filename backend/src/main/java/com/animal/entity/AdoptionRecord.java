package com.animal.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 领养记录实体类
 */
@Data
public class AdoptionRecord {
    /** 记录ID */
    private Long id;
    /** 申请ID */
    private Long applyId;
    /** 领养人ID */
    private Long userId;
    /** 动物ID */
    private Long animalId;
    /** 领养时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date adoptionTime;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 领养人用户名（关联查询） */
    private String username;
    /** 领养人昵称 */
    private String nickname;
    /** 动物名称（关联查询） */
    private String animalName;
}
