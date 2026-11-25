package com.animal.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 动物分类实体类
 */
@Data
public class AnimalCategory {
    /** 分类ID */
    private Long id;
    /** 分类名称 */
    private String name;
    /** 分类描述 */
    private String description;
    /** 排序 */
    private Integer sortOrder;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}
