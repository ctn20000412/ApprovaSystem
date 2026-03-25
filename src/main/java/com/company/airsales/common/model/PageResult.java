package com.company.airsales.common.model;

import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PageResult<T> {

    private long total;

    private long pages;

    private long pageNum;

    private long pageSize;

    private List<T> list;
}
