package com.company.airsales.common.model;

import lombok.Data;

@Data
public class PageQuery {

    private Integer pageNum = 1;

    private Integer pageSize = 20;

    private String sortField;

    private String sortOrder;
}
