/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import com.openlibing.platformrelease.openeuler.entity.model.FileFromRepoModel;
import com.openlibing.platformrelease.openeuler.entity.po.PublishConfig;
import com.openlibing.platformrelease.openeuler.entity.po.PublishFilePO;
import com.openlibing.platformrelease.openeuler.enums.PublishReviewCollectionName;
import com.openlibing.platformrelease.openeuler.enums.SundryConstantName;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.UnknownHostException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileFromRepoUtilTest {

    @Mock
    private MongoTemplate mockMongoTemplate;

    @Mock
    private Document mockDocument;

    @Mock
    private Element mockListElement;

    @Mock
    private Elements mockTableRows;

    @Mock
    private Element mockRow;

    @Mock
    private Element mockLinkElement;

    @Mock
    private Element mockSizeElement;

    @Mock
    private PublishConfig mockPublishConfig;

    @BeforeEach
    void setUp() throws NoSuchFieldException, IllegalAccessException {
        // 初始化静态实例
        FileFromRepoUtil fileFromRepoUtil = new FileFromRepoUtil();
        Field declaredField = FileFromRepoUtil.class.getDeclaredField("mongoTemplate");
        declaredField.setAccessible(true);
        declaredField.set(fileFromRepoUtil, mockMongoTemplate);
        fileFromRepoUtil.init();
    }

    @Test
    void testGetFilesWithValidUrl() throws Exception {
        String url = "http://example.com/repo/";
        
        try (MockedStatic<Jsoup> mockedJsoup = mockStatic(Jsoup.class)) {
            when(Jsoup.connect(url)).thenReturn(mock(Connection.class));
            when(Jsoup.connect(url).get()).thenReturn(mockDocument);
            
            when(mockDocument.getElementById("list")).thenReturn(mockListElement);
            when(mockListElement.select("tbody > tr")).thenReturn(mockTableRows);
            when(mockTableRows.isEmpty()).thenReturn(false);
            when(mockTableRows.size()).thenReturn(2);
            when(mockTableRows.get(1)).thenReturn(mockRow);
            
            when(mockRow.selectFirst("a[href]")).thenReturn(mockLinkElement);
            when(mockLinkElement.attr("href")).thenReturn("file1.zip");
            
            when(mockRow.selectFirst("td.size")).thenReturn(mockSizeElement);
            when(mockSizeElement.text()).thenReturn("10MB");
            
            List<PublishFilePO> result = FileFromRepoUtil.getFiles(url);
            
            assertNotNull(result);
            assertFalse(result.isEmpty());
            assertEquals(1, result.size());
            assertEquals("file1.zip", result.get(0).getName());
            assertEquals("http://example.com/repo/file1.zip", result.get(0).getUrl());
            assertEquals("10MB", result.get(0).getSize());
        }
    }

    @Test
    void testGetFilesWithNullListElement() throws Exception {
        String url = "http://example.com/repo/";
        
        try (MockedStatic<Jsoup> mockedJsoup = mockStatic(Jsoup.class)) {
            when(Jsoup.connect(url)).thenReturn(mock(Connection.class));
            when(Jsoup.connect(url).get()).thenReturn(mockDocument);
            
            when(mockDocument.getElementById("list")).thenReturn(null);
            
            List<PublishFilePO> result = FileFromRepoUtil.getFiles(url);
            
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    @Test
    void testGetFilesWithEmptyTableRows() throws Exception {
        String url = "http://example.com/repo/";
        
        try (MockedStatic<Jsoup> mockedJsoup = mockStatic(Jsoup.class)) {
            when(Jsoup.connect(url)).thenReturn(mock(Connection.class));
            when(Jsoup.connect(url).get()).thenReturn(mockDocument);
            
            when(mockDocument.getElementById("list")).thenReturn(mockListElement);
            when(mockListElement.select("tbody > tr")).thenReturn(mockTableRows);
            when(mockTableRows.isEmpty()).thenReturn(true);
            
            List<PublishFilePO> result = FileFromRepoUtil.getFiles(url);
            
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    @Test
    void testGetFilesWithGeneralException() throws Exception {
        String url = "http://example.com/repo/";
        
        try (MockedStatic<Jsoup> mockedJsoup = mockStatic(Jsoup.class)) {
            when(Jsoup.connect(url)).thenReturn(mock(Connection.class));
            when(Jsoup.connect(url).get()).thenThrow(RuntimeException.class);
            
            List<PublishFilePO> result = FileFromRepoUtil.getFiles(url);
            
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    @Test
    void testGetFilesWithNullDir() {
        String projectId = "project123";
        
        List<FileFromRepoModel> result = FileFromRepoUtil.getFiles(null, projectId);
        
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetFilesWithNonDirectorySize() {
        String projectId = "project123";
        
        FileFromRepoModel dir = new FileFromRepoModel();
        dir.setName("file.zip");
        dir.setSize("10MB");
        
        List<FileFromRepoModel> result = FileFromRepoUtil.getFiles(dir, projectId);
        
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetFilesWithUnknownHostException() throws Exception {
        String projectId = "project123";
        String baseUrl = "http://example.com/repo/";
        
        FileFromRepoModel dir = new FileFromRepoModel();
        dir.setName("dir1/");
        dir.setParentDir("");
        dir.setSize(SundryConstantName.MIDDLE_LINE_TAG);
        
        try (MockedStatic<Jsoup> mockedJsoup = mockStatic(Jsoup.class)) {
            when(mockMongoTemplate.findOne(any(Query.class), eq(PublishConfig.class), eq(PublishReviewCollectionName.PUBLISH_REVIEW_CONFIG)))
                .thenReturn(mockPublishConfig);
            when(mockPublishConfig.getRepoUrl()).thenReturn(baseUrl);
            
            when(Jsoup.connect(baseUrl + "dir1/")).thenReturn(mock(Connection.class));
            when(Jsoup.connect(baseUrl + "dir1/").get()).thenThrow(UnknownHostException.class);
            
            List<FileFromRepoModel> result = FileFromRepoUtil.getFiles(dir, projectId);
            
            assertNotNull(result);
            assertFalse(result.isEmpty());
            assertEquals(1, result.size());
            assertNotNull(result.get(0).getErrorLog());
            assertTrue(result.get(0).getErrorLog().contains("连接发布件仓库失败"));
        }
    }

    @Test
    void testGetFilesWithIOException() throws Exception {
        String projectId = "project123";
        String baseUrl = "http://example.com/repo/";
        
        FileFromRepoModel dir = new FileFromRepoModel();
        dir.setName("dir1/");
        dir.setParentDir("");
        dir.setSize(SundryConstantName.MIDDLE_LINE_TAG);
        
        try (MockedStatic<Jsoup> mockedJsoup = mockStatic(Jsoup.class)) {
            when(mockMongoTemplate.findOne(any(Query.class), eq(PublishConfig.class), eq(PublishReviewCollectionName.PUBLISH_REVIEW_CONFIG)))
                .thenReturn(mockPublishConfig);
            when(mockPublishConfig.getRepoUrl()).thenReturn(baseUrl);
            
            when(Jsoup.connect(baseUrl + "dir1/")).thenReturn(mock(Connection.class));
            when(Jsoup.connect(baseUrl + "dir1/").get()).thenThrow(IOException.class);
            
            List<FileFromRepoModel> result = FileFromRepoUtil.getFiles(dir, projectId);
            
            assertNotNull(result);
            assertFalse(result.isEmpty());
            assertEquals(1, result.size());
            assertNotNull(result.get(0).getErrorLog());
            assertTrue(result.get(0).getErrorLog().contains("连接发布件仓库发生异常"));
        }
    }

    @Test
    void testGetFilesByUrl() throws Exception {
        String url = "http://example.com/repo/";
        
        try (MockedStatic<Jsoup> mockedJsoup = mockStatic(Jsoup.class)) {
            when(Jsoup.connect(url)).thenReturn(mock(Connection.class));
            when(Jsoup.connect(url).get()).thenReturn(mockDocument);
            
            when(mockDocument.getElementById("list")).thenReturn(mockListElement);
            when(mockListElement.select("tbody > tr")).thenReturn(mockTableRows);
            when(mockTableRows.isEmpty()).thenReturn(false);
            when(mockTableRows.size()).thenReturn(2);
            when(mockTableRows.get(1)).thenReturn(mockRow);
            
            when(mockRow.selectFirst("a[href]")).thenReturn(mockLinkElement);
            when(mockLinkElement.attr("href")).thenReturn("file1.zip");
            
            List<String> result = FileFromRepoUtil.getFilesByUrl(url);
            
            assertNotNull(result);
            assertFalse(result.isEmpty());
            assertEquals(1, result.size());
            assertEquals("file1.zip", result.get(0));
        }
    }

    @Test
    void testGetFilesUrlByUrl() throws Exception {
        String url = "http://example.com/repo/";
        
        try (MockedStatic<Jsoup> mockedJsoup = mockStatic(Jsoup.class)) {
            when(Jsoup.connect(url)).thenReturn(mock(Connection.class));
            when(Jsoup.connect(url).get()).thenReturn(mockDocument);
            
            when(mockDocument.getElementById("list")).thenReturn(mockListElement);
            when(mockListElement.select("tbody > tr")).thenReturn(mockTableRows);
            when(mockTableRows.isEmpty()).thenReturn(false);
            when(mockTableRows.size()).thenReturn(2);
            when(mockTableRows.get(1)).thenReturn(mockRow);
            
            when(mockRow.selectFirst("a[href]")).thenReturn(mockLinkElement);
            when(mockLinkElement.attr("href")).thenReturn("file1.zip");
            
            List<String> result = FileFromRepoUtil.getFilesUrlByUrl(url);
            
            assertNotNull(result);
            assertFalse(result.isEmpty());
            assertEquals(1, result.size());
            assertEquals("http://example.com/repo/file1.zip", result.get(0));
        }
    }

    @Test
    void testGetBaseUrl() throws IOException {
        String projectId = "project123";
        String repoUrl = "http://example.com/repo/";
        
        when(mockMongoTemplate.findOne(any(Query.class), eq(PublishConfig.class), eq(PublishReviewCollectionName.PUBLISH_REVIEW_CONFIG)))
            .thenReturn(mockPublishConfig);
        when(mockPublishConfig.getRepoUrl()).thenReturn(repoUrl);
        
        // 由于getBaseUrl是私有方法，我们通过调用公共方法间接测试它
        FileFromRepoModel dir = new FileFromRepoModel();
        dir.setName("dir1/");
        dir.setParentDir("");
        dir.setSize(SundryConstantName.MIDDLE_LINE_TAG);
        
        try (MockedStatic<Jsoup> mockedJsoup = mockStatic(Jsoup.class)) {
            when(Jsoup.connect(repoUrl + "dir1/")).thenReturn(mock(Connection.class));
            when(Jsoup.connect(repoUrl + "dir1/").get()).thenReturn(mockDocument);
            
            Element mockTbody = mock(Element.class);
            Elements mockTbodyElements = mock(Elements.class);
            Elements mockTrElements = mock(Elements.class);
            
            when(mockDocument.getElementById("list")).thenReturn(mockListElement);
            when(mockListElement.getElementsByTag("tbody")).thenReturn(mockTbodyElements);
            when(mockTbodyElements.get(0)).thenReturn(mockTbody);
            when(mockTbody.getElementsByTag("tr")).thenReturn(mockTrElements);
            when(mockTrElements.size()).thenReturn(1);
            
            List<FileFromRepoModel> result = FileFromRepoUtil.getFiles(dir, projectId);
            
            // 验证MongoTemplate被调用
            verify(mockMongoTemplate).findOne(any(Query.class), eq(PublishConfig.class), eq(PublishReviewCollectionName.PUBLISH_REVIEW_CONFIG));
        }
    }

    @Test
    void testGetBaseUrlWithNoConfig() {
        String projectId = "project123";
        
        when(mockMongoTemplate.findOne(any(Query.class), eq(PublishConfig.class), eq(PublishReviewCollectionName.PUBLISH_REVIEW_CONFIG)))
            .thenReturn(null);
        
        // 由于getBaseUrl是私有方法，我们通过调用公共方法间接测试它
        FileFromRepoModel dir = new FileFromRepoModel();
        dir.setName("dir1/");
        dir.setParentDir("");
        dir.setSize(SundryConstantName.MIDDLE_LINE_TAG);
        
        // 预期会抛出异常，因为baseUrl为空
        try {
            List<FileFromRepoModel> result = FileFromRepoUtil.getFiles(dir, projectId);
            fail("Expected exception was not thrown");
        } catch (Exception e) {
            // 验证MongoTemplate被调用
            verify(mockMongoTemplate).findOne(any(Query.class), eq(PublishConfig.class), eq(PublishReviewCollectionName.PUBLISH_REVIEW_CONFIG));
        }
    }
}