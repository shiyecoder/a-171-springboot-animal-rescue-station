package com.animal.common;

import lombok.Data;
import java.util.List;

/**
 * 分页查询结果封装
 * 包含分页数据列表和总记录数
 */
@Data
public class PageResult<T> {

    /** 数据列表 */
    private List<T> records;
    /** 总记录数 */
    private long total;

    public PageResult() {}

    public PageResult(List<T> records, long total) {
        this.records = records;
        this.total = total;
    }
}
