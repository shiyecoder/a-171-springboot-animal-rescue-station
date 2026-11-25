package com.rescue.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 动物分类实体类
 *
 * @author rescue
 */
@Data
public class AnimalCategory {
    /** 分类ID */
    private Long id;
    /** 分类名称 */
    private String categoryName;
    /** 分类描述 */
    private String description;
    /** 排序 */
    private Integer sortOrder;
    /** 状态（0禁用 1启用） */
    private Integer status;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;
}
