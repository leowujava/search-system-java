package com.search.search.service;

import com.search.search.dto.SearchItem;
import com.search.search.dto.SearchRequest;
import com.search.search.dto.SearchResponse;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.TotalHits;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class SearchService {

    @Resource
    private ElasticsearchClient elasticsearchClient;

    private static final String DEFAULT_INDEX = "search_items";

    static class QueryResult {
        long total;
        List<SearchItem> items;
        QueryResult(long total, List<SearchItem> items) {
            this.total = total;
            this.items = items;
        }
    }

    public SearchResponse query(SearchRequest request) {
        QueryResult queryResult = executeSearch(request);
        int pageNum = request.getPageNum() != null ? request.getPageNum() : 1;
        int pageSize = request.getPageSize() != null ? request.getPageSize() : 10;
        return SearchResponse.builder()
                .total(queryResult.total)
                .pageNum(pageNum)
                .pageSize(pageSize)
                .items(queryResult.items)
                .build();
    }

    private QueryResult executeSearch(SearchRequest request) {
        try {
            BoolQuery.Builder boolBuilder = new BoolQuery.Builder();

            if (request.getKeyword() != null && !request.getKeyword().isEmpty()) {
                String keyword = request.getKeyword();
                Query keywordQuery = Query.of(o -> o.multiMatch(m -> m
                        .query(keyword)
                        .fields(java.util.Arrays.asList("title^2", "description", "content^1.5", "url"))
                ));
                boolBuilder.must(keywordQuery);
            }

            if (request.getQueryType() != null && !request.getQueryType().isEmpty()) {
                Query typeQuery = Query.of(o -> o.term(t -> t
                        .field("sourceType")
                        .value(request.getQueryType())
                ));
                boolBuilder.filter(typeQuery);
            }

            if (request.getSourceId() != null) {
                Query sourceIdQuery = Query.of(o -> o.term(t -> t
                        .field("sourceId")
                        .value(request.getSourceId())
                ));
                boolBuilder.filter(sourceIdQuery);
            }

            int skip = (request.getPageNum() != null ? request.getPageNum() - 1 : 0)
                    * (request.getPageSize() != null ? request.getPageSize() : 10);
            int setSize = request.getPageSize() != null ? request.getPageSize() : 10;

            co.elastic.clients.elasticsearch.core.SearchRequest.Builder esReqBuilder = new co.elastic.clients.elasticsearch.core.SearchRequest.Builder();
            esReqBuilder.index(DEFAULT_INDEX);
esReqBuilder.query(q -> q.bool(boolBuilder.build()));
            if (request.getKeyword() != null && !request.getKeyword().isEmpty()) {
                java.util.Map<String, co.elastic.clients.elasticsearch.core.search.HighlightField> highlightFields = new java.util.HashMap<>();
                highlightFields.put("title", co.elastic.clients.elasticsearch.core.search.HighlightField.of(f -> f.preTags("<mark>").postTags("</mark>")));
                highlightFields.put("description", co.elastic.clients.elasticsearch.core.search.HighlightField.of(f -> f.preTags("<mark>").postTags("</mark>")));
                highlightFields.put("content", co.elastic.clients.elasticsearch.core.search.HighlightField.of(f -> f.preTags("<mark>").postTags("</mark>").fragmentSize(150)));
                esReqBuilder.highlight(h -> h.fields(highlightFields));
            }
            esReqBuilder.from(skip);
            esReqBuilder.size(setSize);

            if (request.getSortField() != null && !request.getSortField().isEmpty()) {
                String field = request.getSortField();
                String order = request.getSortOrder() != null ? request.getSortOrder() : "desc";
                esReqBuilder.sort(so -> so.field(f -> f.field(field).order(order.toLowerCase().startsWith("asc")
                        ? co.elastic.clients.elasticsearch._types.SortOrder.Asc
                        : co.elastic.clients.elasticsearch._types.SortOrder.Desc)));
            }

            co.elastic.clients.elasticsearch.core.SearchRequest esRequest = esReqBuilder.build();

            co.elastic.clients.elasticsearch.core.SearchResponse<Map> response = elasticsearchClient.search(esRequest, Map.class);

            long total = 0;
            TotalHits totalHits = response.hits().total();
            if (totalHits != null) {
                total = totalHits.value();
            }

            List<SearchItem> items = new ArrayList<>();

            for (Hit<Map> hit : response.hits().hits()) {
                Map<String, Object> sourceMap = hit.source();
                if (sourceMap == null) {
                    continue;
                }

                SearchItem item = SearchItem.builder()
                        .id(getStringValue(sourceMap, "id"))
                        .title(getStringValue(sourceMap, "title"))
                        .url(getStringValue(sourceMap, "url"))
                        .description(getStringValue(sourceMap, "description"))
                        .content(getStringValue(sourceMap, "content"))
                        .timestamp(getStringValue(sourceMap, "timestamp"))
                        .build();

                if (hit.highlight() != null && !hit.highlight().isEmpty()) {
                    List<String> highlightList = new ArrayList<>();
                    for (List<String> values : hit.highlight().values()) {
                        if (values != null) {
                            highlightList.addAll(values);
                        }
                    }
                    item.setHighlights(highlightList);
                    if (hit.highlight().containsKey("title")) {
                        List<String> titleHighlights = hit.highlight().get("title");
                        if (titleHighlights != null && !titleHighlights.isEmpty()) {
                            item.setTitle(titleHighlights.get(0));
                        }
                    }
                    if (hit.highlight().containsKey("description")) {
                        List<String> descHighlights = hit.highlight().get("description");
                        if (descHighlights != null && !descHighlights.isEmpty()) {
                            item.setDescription(descHighlights.get(0));
                        }
                    }
                    if (hit.highlight().containsKey("content")) {
                        List<String> contentHighlights = hit.highlight().get("content");
                        if (contentHighlights != null && !contentHighlights.isEmpty()) {
                            item.setContent(contentHighlights.get(0));
                        }
                    }
                }

                items.add(item);
            }

            return new QueryResult(total, items);
        } catch (Exception e) {
            log.error("ES query failed: {}", e.getMessage(), e);
            return new QueryResult(0, new ArrayList<>());
        }
    }

    private String getStringValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        return value.toString();
    }
}