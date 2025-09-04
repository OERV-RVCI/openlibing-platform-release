package com.openlibing.platformrelease.common.utils;

import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 发出请求
 */
public class HttpRequestUtil {
    private static final Logger logger = LoggerFactory.getLogger(HttpRequestUtil.class);

    /**
     * 发出 https 请求(get)
     *
     * @param url url
     * @return Response
     */
    public static Response getResponse(String url) {
        Response response = null;
        try {
            Request request = new Request.Builder()
                .url(url)
                .method("GET", null)
                .build();
            OkHttpClient client = new OkHttpClient().newBuilder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .build();
            response = client.newCall(request).execute();
        } catch (IOException e) {
            logger.info(e.getMessage());
        }
        return response;
    }

    /**
     * post
     *
     * @param url  url
     * @param body body
     * @return Response
     */
    public static Response postResponse(String url, String body) {
        Response response = null;
        try {
            Request request = new Request.Builder()
                .url(url)
                .method("POST", RequestBody.create(MediaType.parse("application/json;charset=UTF-8"), body))
                .build();
            OkHttpClient client = new OkHttpClient().newBuilder()
                .readTimeout(60, TimeUnit.SECONDS)
                .callTimeout(60, TimeUnit.SECONDS)
                .connectTimeout(60, TimeUnit.SECONDS)
                .build();
            response = client.newCall(request).execute();
        } catch (IOException e) {
            logger.info(e.getMessage());
        }
        return response;
    }

    /**
     * PATCH
     *
     * @param url  url
     * @param body body
     * @return Response
     */
    public static Response patchResponse(String url, String body) {
        Response response = null;
        try {
            Request request = new Request.Builder()
                    .url(url)
                    .method("PATCH", RequestBody.create(MediaType.parse("application/json;charset=UTF-8"), body))
                    .build();
            OkHttpClient client = new OkHttpClient().newBuilder()
                    .readTimeout(60, TimeUnit.SECONDS)
                    .callTimeout(60, TimeUnit.SECONDS)
                    .connectTimeout(60, TimeUnit.SECONDS)
                    .build();
            response = client.newCall(request).execute();
        } catch (IOException e) {
            logger.info(e.getMessage());
        }
        return response;
    }

    /**
     * post form-data
     *
     * @param url url
     * @param map map
     * @return Response
     */
    public static Response postResponse(String url, Map<String, String> map) {
        Response response = null;
        try {
            MultipartBody.Builder builder = new MultipartBody.Builder();
            builder.setType(Objects.requireNonNull(MediaType.parse("multipart/form-data")));
            for (Map.Entry<String, String> entry : map.entrySet()) {
                builder.addFormDataPart(entry.getKey(), entry.getValue());
            }
            Request request = new Request.Builder()
                .url(url)
                .method("POST", builder.build())
                .build();
            OkHttpClient client = new OkHttpClient().newBuilder()
                .readTimeout(60, TimeUnit.SECONDS)
                .callTimeout(60, TimeUnit.SECONDS)
                .connectTimeout(60, TimeUnit.SECONDS)
                .build();
            response = client.newCall(request).execute();
        } catch (IOException e) {
            logger.info(e.getMessage());
        }
        return response;
    }

    /**
     * post form-data 文件上传
     *
     * @param url url
     * @param map map
     * @return Response
     */
    public static Response postResponse(String url, Map<String, String> map, Map<String, File> fileMap) {
        Response response = null;
        try {
            MultipartBody.Builder builder = new MultipartBody.Builder();
            builder.setType(Objects.requireNonNull(MediaType.parse("multipart/form-data")));

            // 添加普通键值对参数
            for (Map.Entry<String, String> entry : map.entrySet()) {
                builder.addFormDataPart(entry.getKey(), entry.getValue());
            }

            // 添加文件参数
            for (Map.Entry<String, File> entry : fileMap.entrySet()) {
                File file = entry.getValue();
                if (file != null && file.exists()) {
                    RequestBody fileBody = RequestBody.create(MediaType.parse("application/octet-stream"), file);
                    builder.addFormDataPart(entry.getKey(), file.getName(), fileBody);
                }
            }

            Request request = new Request.Builder()
                    .url(url)
                    .method("POST", builder.build())
                    .build();
            OkHttpClient client = new OkHttpClient().newBuilder()
                    .readTimeout(180, TimeUnit.SECONDS)
                    .callTimeout(180, TimeUnit.SECONDS)
                    .connectTimeout(180, TimeUnit.SECONDS)
                    .build();
            response = client.newCall(request).execute();
        } catch (IOException e) {
            logger.info(e.getMessage());
        }
        return response;
    }

    /**
     * 发出 https 请求(get)
     *
     * @param url url
     * @param headerMap 请求头
     * @return Response
     */
    public static Response sendGet(String url, Map<String, String> headerMap) {
        Response response = null;
        try {
            Request.Builder builder = new Request.Builder();
            // 请求头
            builder.addHeader("Content-Type", "application/json");
            if (Objects.nonNull(headerMap) && headerMap.size() > 0) {
                for (Map.Entry<String, String> entry : headerMap.entrySet()) {
                    builder.addHeader(entry.getKey(), entry.getValue());
                }
            }
            builder.url(url)
                .method("GET", null)
                .build();
            Request request = builder.build();
            OkHttpClient client = new OkHttpClient().newBuilder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .build();
            response = client.newCall(request).execute();
        } catch (IOException e) {
            logger.info(e.getMessage());
        }
        return response;
    }


    /**
     * 发出 https 请求(get)
     *
     * @param url url
     * @param headerMap 请求头
     * @return Response
     */
    public static Response sendPost(String url, Map<String, String> headerMap) {
        Response response = null;
        try {
            Request.Builder builder = new Request.Builder();
            // 请求头
            builder.addHeader("Content-Type", "application/json");
            if (Objects.nonNull(headerMap) && headerMap.size() > 0) {
                for (Map.Entry<String, String> entry : headerMap.entrySet()) {
                    builder.addHeader(entry.getKey(), entry.getValue());
                }
            }
            builder.url(url)
                    .method("POST", null)
                    .build();
            Request request = builder.build();
            OkHttpClient client = new OkHttpClient().newBuilder()
                    .connectTimeout(60, TimeUnit.SECONDS)
                    .readTimeout(60, TimeUnit.SECONDS)
                    .build();
            response = client.newCall(request).execute();
        } catch (IOException e) {
            logger.info(e.getMessage());
        }
        return response;
    }

    /**
     * post
     *
     * @param url  url
     * @param body body
     * @param headerMap 请求头
     * @return Response
     */
    public static Response sendPost(String url, String body, Map<String, String> headerMap) {
        Response response = null;
        try {
            Request.Builder builder = new Request.Builder();
            // 请求头
            builder.addHeader("Content-Type", "application/json");
            if (Objects.nonNull(headerMap) && headerMap.size() > 0) {
                for (Map.Entry<String, String> entry : headerMap.entrySet()) {
                    builder.addHeader(entry.getKey(), entry.getValue());
                }
            }
            builder.url(url)
                .method("POST", RequestBody.create(MediaType.parse("application/json;charset=UTF-8"), body))
                .build();
            OkHttpClient client = new OkHttpClient().newBuilder()
                .readTimeout(60, TimeUnit.SECONDS)
                .callTimeout(60, TimeUnit.SECONDS)
                .connectTimeout(60, TimeUnit.SECONDS)
                .build();
            Request request = builder.build();
            response = client.newCall(request).execute();
        } catch (IOException e) {
            logger.info(e.getMessage());
        }
        return response;
    }

    /**
     * 发出 https 请求(get or delete)
     *
     * @param url url
     * @param headerMap 请求头
     * @param requestMethod 请求方式
     * @return Response
     */
    public static Response sendGetOrDelete(String url, Map<String, String> headerMap, String requestMethod) {
        Response response = null;
        try {
            Request.Builder builder = new Request.Builder();
            // 请求头
            builder.addHeader("Content-Type", "application/json");
            if (Objects.nonNull(headerMap) && headerMap.size() > 0) {
                for (Map.Entry<String, String> entry : headerMap.entrySet()) {
                    builder.addHeader(entry.getKey(), entry.getValue());
                }
            }
            builder.url(url)
                    .method(requestMethod, null)
                    .build();
            Request request = builder.build();
            OkHttpClient client = new OkHttpClient().newBuilder()
                    .build();
            response = client.newCall(request).execute();
        } catch (IOException e) {
            logger.info(e.getMessage());
        }
        return response;
    }

    public static Response putResponse(String url, Map<String, String> headers, File file) {
        Response response = null;
        try {
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(180, TimeUnit.SECONDS)
                    .writeTimeout(180, TimeUnit.SECONDS)
                    .readTimeout(180, TimeUnit.SECONDS)
                    .build();
            RequestBody requestBody = RequestBody.create(MediaType.parse("application/octet-stream"), file);
            // 构建请求
            Request.Builder requestBuilder = new Request.Builder()
                    .url(url)
                    .put(requestBody);

            // 添加请求头
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                requestBuilder.addHeader(entry.getKey(), entry.getValue());
            }

            Request request = requestBuilder.build();
            response = client.newCall(request).execute();
        } catch (IOException e) {
            logger.info(e.getMessage());
        }
        return response;
    }

    /**
     * post vss 漏洞扫描 form-data
     *
     * @param url url
     * @param map map
     * @param iamToken iamToken
     * @param chunkFile 文件
     * @return Response
     */
    public static Response postVssResponse(String url, Map<String, String> map, String iamToken, File chunkFile) {
        Response response = null;
        try {
            MultipartBody.Builder builder = new MultipartBody.Builder();
            builder.setType(MultipartBody.FORM);
            for (Map.Entry<String, String> entry : map.entrySet()) {
                builder.addFormDataPart(entry.getKey(), entry.getValue());
            }
            // 添加文件
            builder.addFormDataPart("file", chunkFile.getName(), RequestBody.create(MediaType.parse("multipart/octet-stream"), chunkFile));
            Request request = new Request.Builder().addHeader("X-Auth-Token", iamToken)
                    .url(url)
                    .method("POST", builder.build())
                    .build();
            OkHttpClient client = new OkHttpClient().newBuilder()
                    .connectTimeout(1, TimeUnit.MINUTES)
                    .readTimeout(1, TimeUnit.MINUTES)
                    .writeTimeout(1, TimeUnit.MINUTES)
                    .build();
            response = client.newCall(request).execute();
        } catch (IOException e) {
            logger.info("漏扫文件上传异常被终止: {}", e.getMessage());
        }
        return response;
    }
}
