package com.eightmall.common.model;

import java.util.List;

/**
 * 通用分页响应模型。
 *
 * 列表型接口可直接复用该结构返回分页结果。
 */
public class PageResponse<T> {

    private List<T> list;
    private long total;
    private int page;
    private int pageSize;

    public PageResponse() {
    }

    public PageResponse(List<T> list, long total, int page, int pageSize) {
        this.list = list;
        this.total = total;
        this.page = page;
        this.pageSize = pageSize;
    }

    public static <T> PageResponse<T> of(List<T> list, long total, int page, int pageSize) {
        return new PageResponse<>(list, total, page, pageSize);
    }

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }
}
