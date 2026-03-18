package com.eightmall.common.utils;

import com.eightmall.common.model.PageRequest;
import com.eightmall.common.model.PageResponse;
import java.util.Collections;
import java.util.List;

/**
 * 分页工具类。
 *
 * 当前用于内存列表的分页切片，后续接数据库后可继续保留给非数据库列表复用。
 */
public final class PageUtils {

    private PageUtils() {
    }

    /**
     * 对内存列表做简单分页。
     */
    public static <T> PageResponse<T> paginate(List<T> source, PageRequest pageRequest) {
        if (source == null || source.isEmpty()) {
            return PageResponse.of(Collections.emptyList(), 0, pageRequest.getPage(), pageRequest.getPageSize());
        }
        int fromIndex = Math.max((pageRequest.getPage() - 1) * pageRequest.getPageSize(), 0);
        if (fromIndex >= source.size()) {
            return PageResponse.of(Collections.emptyList(), source.size(), pageRequest.getPage(), pageRequest.getPageSize());
        }
        int toIndex = Math.min(fromIndex + pageRequest.getPageSize(), source.size());
        return PageResponse.of(source.subList(fromIndex, toIndex), source.size(), pageRequest.getPage(), pageRequest.getPageSize());
    }
}
