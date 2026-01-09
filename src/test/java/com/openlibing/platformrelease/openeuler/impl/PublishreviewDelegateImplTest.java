/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.impl;

import com.openlibing.platformrelease.common.exception.BusinessException;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.*;
import com.openlibing.platformrelease.openeuler.operation.GiteeRepoOperation;
import com.openlibing.platformrelease.openeuler.operation.OpenEulerJenkinsOperation;
import com.openlibing.platformrelease.openeuler.operation.PublishReviewOperation;
import com.openlibing.platformrelease.openeuler.operation.ReleaseConfigurationOperation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class PublishreviewDelegateImplTest {

    private PublishreviewDelegateImpl publishreviewDelegate;

    @Mock
    private PublishReviewOperation publishReviewOperation;
    @Mock
    private GiteeRepoOperation giteeRepoOperation;
    @Mock
    private OpenEulerJenkinsOperation openEulerJenkinsOperation;
    @Mock
    private OpeneulerjenkinsDelegateImpl openeulerjenkinsDelegateImpl;
    @Mock
    private ReleaseConfigurationOperation releaseConfigurationOperation;
    @Mock
    private PlatformreleaseDelegateImpl platformreleaseDelegateImpl;

    @BeforeEach
    public void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        publishreviewDelegate = new PublishreviewDelegateImpl();

        // 使用反射设置私有属性
        setPrivateField(publishreviewDelegate, "publishReviewOperation", publishReviewOperation);
        setPrivateField(publishreviewDelegate, "giteeRepoOperation", giteeRepoOperation);
        setPrivateField(publishreviewDelegate, "openEulerJenkinsOperation", openEulerJenkinsOperation);
        setPrivateField(publishreviewDelegate, "openeulerjenkinsDelegateImpl", openeulerjenkinsDelegateImpl);
        setPrivateField(publishreviewDelegate, "releaseConfigurationOperation", releaseConfigurationOperation);
        setPrivateField(publishreviewDelegate, "platformreleaseDelegateImpl", platformreleaseDelegateImpl);

        // 设置@Value注解的属性
        setPrivateField(publishreviewDelegate, "updatePlatform", "https://update.platform");
        setPrivateField(publishreviewDelegate, "openlibingCIGitCodeToken", "token1");
        setPrivateField(publishreviewDelegate, "openlibingBotGiteeToken", "token2");
        setPrivateField(publishreviewDelegate, "part1", "part1");
    }

    /**
     * 使用反射设置私有字段
     */
    private void setPrivateField(Object object, String fieldName, Object value) throws Exception {
        Field field = object.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(object, value);
    }

    /**
     * 测试 addPublishReviewField 方法
     */
    @Test
    public void testAddPublishReviewField() {
        // 准备测试数据
        ReviewFieldWriteModel fieldModel = new ReviewFieldWriteModel();
        fieldModel.setId("1");

        // 模拟依赖方法调用
        when(publishReviewOperation.addField(fieldModel)).thenReturn(fieldModel);

        // 调用方法
        MultiResponse response = publishreviewDelegate.addPublishReviewField(fieldModel);

        // 验证结果
        assertEquals(200, response.getCode());
        assertEquals("success", response.getMessage());
        assertEquals("1", response.getResult());
    }

    /**
     * 测试 modifyPublishReviewField 方法
     */
    @Test
    public void testModifyPublishReviewField() {
        // 准备测试数据
        ReviewFieldWriteModel fieldModel = new ReviewFieldWriteModel();
        fieldModel.setId("1");

        // 模拟依赖方法调用
        doNothing().when(publishReviewOperation).modifyField(fieldModel);

        // 调用方法
        MultiResponse response = publishreviewDelegate.modifyPublishReviewField(fieldModel);

        // 验证结果
        assertEquals(200, response.getCode());
        assertEquals("success", response.getMessage());
        assertEquals("1", response.getResult());
    }

    /**
     * 测试 deletePublishReviewField 方法
     */
    @Test
    public void testDeletePublishReviewField() {
        // 准备测试数据
        String fieldId = "1";

        // 模拟依赖方法调用
        doNothing().when(publishReviewOperation).deleteField(fieldId);

        // 调用方法
        MultiResponse response = publishreviewDelegate.deletePublishReviewField(fieldId);

        // 验证结果
        assertEquals(200, response.getCode());
        assertEquals("success", response.getMessage());
        assertEquals("1", response.getResult());
    }

    /**
     * 测试 getPublishReviewFieldItems 方法
     */
    @Test
    public void testGetPublishReviewFieldItems() {
        // 准备测试数据
        ReviewFieldItemWriteModel queryInfo = new ReviewFieldItemWriteModel();
        queryInfo.setFieldId("1");
        queryInfo.setCurrentPage(1);
        queryInfo.setPageSize(10);

        // 模拟依赖方法调用
        when(publishReviewOperation.queryReviewFieldItemTotalNum(any(Query.class))).thenReturn(2L);
        List<ReviewFieldItemWriteModel> items = new ArrayList<>();
        when(publishReviewOperation.queryReviewFieldItems(any(Query.class))).thenReturn(items);

        // 调用方法
        MultiResponse response = publishreviewDelegate.getPublishReviewFieldItems(queryInfo);

        // 验证结果
        assertEquals(200, response.getCode());
        assertEquals("success", response.getMessage());
        assertNotNull(response.getResult());
    }

    /**
     * 测试 addPublishReviewFieldItem 方法 - 版本类型验证失败
     */
    @Test
    public void testAddPublishReviewFieldItem_InvalidVersionType() {
        // 准备测试数据
        ReviewFieldItemWriteModel itemModel = new ReviewFieldItemWriteModel();
        itemModel.setVersionType(Arrays.asList("invalid"));

        // 调用方法
        MultiResponse response = publishreviewDelegate.addPublishReviewFieldItem(itemModel);

        // 验证结果
        assertEquals(400, response.getCode());
        assertEquals("version type not support", response.getMessage());
    }

    /**
     * 测试 addPublishReviewFieldItem 方法 - 成功场景
     */
    @Test
    public void testAddPublishReviewFieldItem_Success() {
        // 准备测试数据
        ReviewFieldItemWriteModel itemModel = new ReviewFieldItemWriteModel();
        itemModel.setVersionType(Arrays.asList("补丁"));
        itemModel.setId("1");

        // 模拟依赖方法调用
        when(publishReviewOperation.addFieldItem(itemModel)).thenReturn(itemModel);

        // 调用方法
        MultiResponse response = publishreviewDelegate.addPublishReviewFieldItem(itemModel);

        // 验证结果
        assertEquals(200, response.getCode());
        assertEquals("success", response.getMessage());
        assertEquals("1", response.getResult());
    }

    /**
     * 测试 modifyPublishReviewFieldItem 方法
     */
    @Test
    public void testModifyPublishReviewFieldItem() {
        // 准备测试数据
        ReviewFieldItemWriteModel itemModel = new ReviewFieldItemWriteModel();
        itemModel.setId("1");

        // 模拟依赖方法调用
        doNothing().when(publishReviewOperation).modifyFieldItem(itemModel);

        // 调用方法
        MultiResponse response = publishreviewDelegate.modifyPublishReviewFieldItem(itemModel);

        // 验证结果
        assertEquals(200, response.getCode());
        assertEquals("success", response.getMessage());
        assertEquals("1", response.getResult());
    }

    /**
     * 测试 deleteFieldItem 方法
     */
    @Test
    public void testDeleteFieldItem() {
        // 准备测试数据
        String fieldItemId = "1";

        // 模拟依赖方法调用
        doNothing().when(publishReviewOperation).deleteFieldItemByFieldItemId(fieldItemId);

        // 调用方法
        MultiResponse response = publishreviewDelegate.deleteFieldItem(fieldItemId);

        // 验证结果
        assertEquals(200, response.getCode());
        assertEquals("success", response.getMessage());
        assertEquals("1", response.getResult());
    }

    /**
     * 测试 getReviews 方法 - 成功场景
     */
    @Test
    public void testGetReviews_Success() {
        // 准备测试数据
        String userId = "user1";
        ReviewInfoModel queryInfo = new ReviewInfoModel();
        queryInfo.setProjectId("1");
        queryInfo.setCurrentPage(1);
        queryInfo.setPageSize(10);

        // 模拟依赖方法调用
        when(publishReviewOperation.queryReviewTotalNum(any(Query.class))).thenReturn(2L);
        List<ReviewInfoModel> reviews = new ArrayList<>();
        when(publishReviewOperation.queryReviewInfos(any(Query.class))).thenReturn(reviews);

        // 调用方法
        MultiResponse response = publishreviewDelegate.getReviews(userId, queryInfo);

        // 验证结果
        assertEquals(200, response.getCode());
        assertEquals("success", response.getMessage());
        assertNotNull(response.getResult());
    }

    /**
     * 测试 getReviews 方法 - 异常场景
     */
    @Test
    public void testGetReviews_Exception() {
        // 准备测试数据
        String userId = "user1";
        ReviewInfoModel queryInfo = new ReviewInfoModel();
        queryInfo.setProjectId("1");
        queryInfo.setCurrentPage(1);
        queryInfo.setPageSize(10);

        // 模拟依赖方法调用
        when(publishReviewOperation.queryReviewTotalNum(any(Query.class))).thenThrow(new RuntimeException());

        // 调用方法
        MultiResponse response = publishreviewDelegate.getReviews(userId, queryInfo);

        // 验证结果
        assertEquals(500, response.getCode());
        assertEquals("查询失败", response.getMessage());
    }

    /**
     * 测试 getReviewByReviewId 方法
     */
    @Test
    public void testGetReviewByReviewId() {
        // 准备测试数据
        String reviewId = "1";
        String userId = "user1";
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        ReviewItemModel reviewItem = new ReviewItemModel();

        // 模拟依赖方法调用
        when(publishReviewOperation.queryReviewInfoByReviewId(reviewId)).thenReturn(reviewInfo);
        when(openeulerjenkinsDelegateImpl.getReviewByReviewId(reviewInfo)).thenReturn(reviewItem);

        // 调用方法
        MultiResponse response = publishreviewDelegate.getReviewByReviewId(reviewId, userId);

        // 验证结果
        assertEquals(200, response.getCode());
        assertEquals("success", response.getMessage());
        assertNotNull(response.getResult());
    }

    /**
     * 测试 queryReviewFields 方法
     */
    @Test
    public void testQueryReviewFields() {
        // 准备测试数据
        String reviewId = "1";

        // 模拟依赖方法调用
        List<ReviewFieldInReviewItemModel> itemsInReviews = new ArrayList<>();
        when(publishReviewOperation.queryReviewFieldItems(reviewId)).thenReturn(itemsInReviews);

        // 调用方法
        List<ReviewFieldInReviewModel> result = publishreviewDelegate.queryReviewFields(reviewId);

        // 验证结果
        assertNotNull(result);
    }

    /**
     * 测试 validateFormat 方法 - 有效格式
     */
    @Test
    public void testValidateFormat_Valid() {
        // 准备测试数据
        String versionNum = "22.03_update20230101";

        // 调用方法
        boolean result = publishreviewDelegate.validateFormat(versionNum);

        // 验证结果
        assertTrue(result);
    }

    /**
     * 测试 validateFormat 方法 - 无效格式
     */
    @Test
    public void testValidateFormat_Invalid() {
        // 准备测试数据
        String versionNum = "invalid_version";

        // 调用方法
        boolean result = publishreviewDelegate.validateFormat(versionNum);

        // 验证结果
        assertFalse(result);
    }

    /**
     * 测试 verifyIsExist 方法 - 记录已存在
     */
    @Test
    public void testVerifyIsExist_RecordExists() {
        // 准备测试数据
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setVersionNum("22.03_update20230101");

        // 模拟依赖方法调用
        List<ReviewInfoModel> reviews = Arrays.asList(new ReviewInfoModel());
        when(publishReviewOperation.getReviews(any(Criteria.class))).thenReturn(reviews);

        // 验证异常
        assertThrows(BusinessException.class, () -> publishreviewDelegate.verifyIsExist(reviewInfo));
    }

    /**
     * 测试 verifyIsExist 方法 - 记录不存在
     */
    @Test
    public void testVerifyIsExist_RecordNotExists() {
        // 准备测试数据
        ReviewInfoModel reviewInfo = new ReviewInfoModel();
        reviewInfo.setVersionNum("22.03_update20230101");

        // 模拟依赖方法调用
        List<ReviewInfoModel> reviews = new ArrayList<>();
        when(publishReviewOperation.getReviews(any(Criteria.class))).thenReturn(reviews);

        // 验证无异常
        assertDoesNotThrow(() -> publishreviewDelegate.verifyIsExist(reviewInfo));
    }

}
