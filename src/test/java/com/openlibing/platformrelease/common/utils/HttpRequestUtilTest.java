/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import okhttp3.*;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HttpRequestUtilTest {

    @Mock
    private OkHttpClient mockOkHttpClient;

    @Mock
    private Call mockCall;

    @Mock
    private Response mockResponse;

    @Mock
    private CloseableHttpClient mockCloseableHttpClient;

    @Mock
    private CloseableHttpResponse mockCloseableHttpResponse;

    @Mock
    private HttpEntity mockHttpEntity;

    @Mock
    private File mockFile;

    @Test
    void testDoGetWithException() throws Exception {
        // 模拟请求URL
        String url = "https://example.com/api";

        // 使用Mockito.mockStatic模拟HttpClients的行为
        try (MockedStatic<HttpClients> mockedHttpClients = mockStatic(HttpClients.class)) {
            mockedHttpClients.when(HttpClients::createDefault).thenReturn(mockCloseableHttpClient);
            when(mockCloseableHttpClient.execute(any(HttpGet.class))).thenThrow(IOException.class);

            // 执行测试
            String result = HttpRequestUtil.doGet(url);

            // 验证结果 - 发生异常时应返回null
            assertNull(result);
        }
    }

    @Test
    void testDoPostWithException() throws Exception {
        // 模拟请求URL和请求体
        String url = "https://example.com/api";
        String jsonBody = "{\"name\":\"test\",\"age\":18}";

        // 使用Mockito.mockStatic模拟HttpClients的行为
        try (MockedStatic<HttpClients> mockedHttpClients = mockStatic(HttpClients.class)) {
            mockedHttpClients.when(HttpClients::createDefault).thenReturn(mockCloseableHttpClient);
            when(mockCloseableHttpClient.execute(any(HttpPost.class))).thenThrow(IOException.class);

            // 执行测试
            String result = HttpRequestUtil.doPost(url, jsonBody);

            // 验证结果 - 发生异常时应返回null
            assertNull(result);
        }
    }

    @Test
    void testDoPutWithException() throws Exception {
        // 模拟请求URL和请求体
        String url = "https://example.com/api/1";
        String jsonBody = "{\"name\":\"updated\",\"age\":19}";

        // 使用Mockito.mockStatic模拟HttpClients的行为
        try (MockedStatic<HttpClients> mockedHttpClients = mockStatic(HttpClients.class)) {
            mockedHttpClients.when(HttpClients::createDefault).thenReturn(mockCloseableHttpClient);
            when(mockCloseableHttpClient.execute(any(HttpPut.class))).thenThrow(IOException.class);

            // 执行测试
            String result = HttpRequestUtil.doPut(url, jsonBody);

            // 验证结果 - 发生异常时应返回null
            assertNull(result);
        }
    }
}
