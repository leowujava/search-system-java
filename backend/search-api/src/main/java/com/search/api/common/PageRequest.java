package com.search.api.common;

import lombok.Data;

import java.io.Serializable;

@Data
public class PageRequest implements Serializable {

    private int pageNum;

    private int pageSize;

    private String orderBy;

    private String sort;
}