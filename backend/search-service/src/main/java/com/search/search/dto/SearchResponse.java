package com.search.search.dto;

import lombok.Data;
import lombok.Builder;
import java.io.Serializable;
import java.util.List;

@Data
@Builder
public class SearchResponse implements Serializable {
    private long total;
    private int pageNum;
    private int pageSize;
    private List<SearchItem> items;
}