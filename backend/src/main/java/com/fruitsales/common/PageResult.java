package com.fruitsales.common;

import lombok.Data;

import java.util.List;

/**
 * 分页结果封装类
 * 用于封装分页查询的返回结果
 *
 * @param <T> 列表数据的类型
 */
@Data
public class PageResult<T> {

    /** 总记录数 */
    private long total;

    /** 当前页数据列表 */
    private List<T> list;

    /** 当前页码 */
    private int pageNum;

    /** 每页大小 */
    private int pageSize;

    /**
     * 构造分页结果
     *
     * @param total    总记录数
     * @param list     当前页数据
     * @param pageNum  当前页码
     * @param pageSize 每页大小
     */
    public PageResult(long total, List<T> list, int pageNum, int pageSize) {
        this.total = total;
        this.list = list;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
    }
}
