package com.search.common.search.service;

import com.search.search.entity.SearchSource;
import com.search.search.mapper.SearchSourceMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.concurrent.TimeoutException;

@Slf4j
@Service
@RequiredArgsConstructor
public class SourceTestService {

    private final SearchSourceMapper sourceMapper;

    private static final int TEST_TIMEOUT_MS = 5000;

    public String testSourceConnection(SearchSource source) throws Exception {
        String sourceType = source.getSourceType();
        switch (sourceType) {
            case "MYSQL":
                return testMySql(source);
            case "ELASTICSEARCH":
                return testElasticsearch(source);
            case "HTTP_API":
                return testHttpApi(source);
            default:
                throw new Exception("不支持的数据源类型: " + sourceType);
        }
    }

    private String testMySql(SearchSource source) throws Exception {
        if (!isNotEmpty(source.getHost())) {
            throw new Exception("主机地址不能为空");
        }
        int port = source.getPort() != null ? source.getPort() : 3306;
        String url = String.format("jdbc:mysql://%s:%d/%s?useSSL=false&serverTimezone=Asia/Shanghai&connectTimeout=5000",
                source.getHost(), port, source.getDatabaseName());

        String username = isNotEmpty(source.getUsername()) ? source.getUsername() : "";
        String password = isNotEmpty(source.getPassword()) ? source.getPassword() : "";

        try (Connection conn = DriverManager.getConnection(url, username, password)) {
            return "连接成功";
        }
    }

    private String testElasticsearch(SearchSource source) throws Exception {
        if (!isNotEmpty(source.getHost())) {
            throw new Exception("主机地址不能为空");
        }
        int port = source.getPort() != null ? source.getPort() : 9200;
        String url = String.format("http://%s:%d", source.getHost(), port);

        java.net.HttpURLConnection conn = (java.net.HttpURLConnection)
                new java.net.URL(url).openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(TEST_TIMEOUT_MS);
        conn.setReadTimeout(TEST_TIMEOUT_MS);

        if (isNotEmpty(source.getUsername())) {
            String auth = source.getUsername() + ":" +
                    (isNotEmpty(source.getPassword()) ? source.getPassword() : "");
            String encodedAuth = java.util.Base64.getEncoder()
                    .encodeToString(auth.getBytes());
            conn.setRequestProperty("Authorization", "Basic " + encodedAuth);
        }

        int responseCode = conn.getResponseCode();
        if (responseCode == 200) {
            return "连接成功";
        } else {
            throw new Exception("HTTP响应码: " + responseCode);
        }
    }

    private String testHttpApi(SearchSource source) throws Exception {
        if (!isNotEmpty(source.getHost())) {
            throw new Exception("主机地址不能为空");
        }
        int port = source.getPort() != null ? source.getPort() : 80;
        String path = isNotEmpty(source.getDatabaseName()) ? source.getDatabaseName() : "/";
        String url = String.format("http://%s:%d%s", source.getHost(), port, path);

        java.net.HttpURLConnection conn = (java.net.HttpURLConnection)
                new java.net.URL(url).openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(TEST_TIMEOUT_MS);
        conn.setReadTimeout(TEST_TIMEOUT_MS);

        int responseCode = conn.getResponseCode();
        if (responseCode >= 200 && responseCode < 400) {
            return "连接成功";
        } else {
            throw new Exception("HTTP响应码: " + responseCode);
        }
    }

    private boolean isNotEmpty(String str) {
        return str != null && !str.trim().isEmpty();
    }
}