package com.search.search.dto;

import lombok.Data;
import lombok.Builder;
import java.util.List;

@Data
@Builder
public class SearchItem {
    private String id;
    private String title;
    private String url;
    private String description;
    private String content;
    private String timestamp;
    private List<String> highlights;
}