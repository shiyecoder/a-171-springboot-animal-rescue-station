package com.rescue.common;

import lombok.Data;
import java.util.List;

/**
 * 分页结果封装类
 * 所有列表查询接口统一使用此类返回分页数据
 *
 * @param <T> 数据类型
 * @author rescue
 */
@Data
public class PageResult<T> {

    /** 数据列表 */
    private List<T> list;
    /** 总记录数 */
    private long total;
    /** 当前页码 */
    private int pageNum;
    /** 每页条数 */
    private int pageSize;

    public PageResult() {}

    public PageResult(List<T> list, long total, int pageNum, int pageSize) {
        this.list = list;
        this.total = total;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
    }

    /**
     * 构建分页结果
     */
    public static <T> PageResult<T> of(List<T> list, long total, int pageNum, int pageSize) {
        return new PageResult<>(list, total, pageNum, pageSize);
    }
}
