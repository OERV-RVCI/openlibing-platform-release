/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.model.ManyFrameworkReviewsModel;
import com.openlibing.platformrelease.openeuler.entity.model.ManyFrameworkCveAndBugfixModel;
import com.openlibing.platformrelease.openeuler.entity.model.ManyFrameworkReviewHistoryModel;
import com.openlibing.platformrelease.openeuler.entity.model.ManyFrameworkTestingRepoModel;
import com.openlibing.platformrelease.openeuler.entity.po.GiteeRepoPermissionPO;
import com.openlibing.platformrelease.openeuler.enums.PublishReviewCollectionName;
import com.openlibing.platformrelease.openeuler.enums.YesOrNoEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

public class ManyFrameworkReleaseOperationTest {

    @InjectMocks
    private ManyFrameworkReleaseOperation manyFrameworkReleaseOperation;

    @Mock
    private MongoTemplate mongoTemplate;

    @Mock
    private GiteeRepoOperation giteeRepoOperation;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        setPrivateField(manyFrameworkReleaseOperation, "mongoTemplate", mongoTemplate);
        setPrivateField(manyFrameworkReleaseOperation, "giteeRepoOperation", giteeRepoOperation);
    }

    private void setPrivateField(Object object, String fieldName, Object value) {
        try {
            Field field = object.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(object, value);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    void testAddManyFrameworkReviews_WithGiteeInfo() {
        ManyFrameworkReviewsModel model = new ManyFrameworkReviewsModel();
        model.setId("test-id");
        String userId = "user123";

        List<GiteeRepoPermissionPO> giteeInfos = new ArrayList<>();
        GiteeRepoPermissionPO giteeInfo = new GiteeRepoPermissionPO();
        giteeInfo.setUserName("Test User");
        giteeInfos.add(giteeInfo);

        when(giteeRepoOperation.findGiteeById(userId)).thenReturn(giteeInfos);
        when(mongoTemplate.save(model, PublishReviewCollectionName.MANY_FRAMEWORK_REVIEWS)).thenReturn(model);

        String result = manyFrameworkReleaseOperation.addManyFrameworkReviews(model, userId);

        assertEquals("test-id", result);
        assertEquals(YesOrNoEnum.NO.getCode(), model.getDelFlag());
        assertEquals(userId, model.getCreatorId());
        assertEquals("Test User", model.getCreatorName());
        assertNotNull(model.getCreateTime());
        assertEquals("评审中", model.getReviewStatus());
        verify(giteeRepoOperation, times(1)).findGiteeById(userId);
        verify(mongoTemplate, times(1)).save(model, PublishReviewCollectionName.MANY_FRAMEWORK_REVIEWS);
    }

    @Test
    void testAddManyFrameworkReviews_NoGiteeInfo() {
        ManyFrameworkReviewsModel model = new ManyFrameworkReviewsModel();
        model.setId("test-id");
        String userId = "user123";

        when(giteeRepoOperation.findGiteeById(userId)).thenReturn(new ArrayList<>());
        when(mongoTemplate.save(model, PublishReviewCollectionName.MANY_FRAMEWORK_REVIEWS)).thenReturn(model);

        String result = manyFrameworkReleaseOperation.addManyFrameworkReviews(model, userId);

        assertEquals("test-id", result);
        assertEquals(YesOrNoEnum.NO.getCode(), model.getDelFlag());
        assertEquals(userId, model.getCreatorId());
        assertNotNull(model.getCreateTime());
        assertEquals("评审中", model.getReviewStatus());
        verify(giteeRepoOperation, times(1)).findGiteeById(userId);
        verify(mongoTemplate, times(1)).save(model, PublishReviewCollectionName.MANY_FRAMEWORK_REVIEWS);
    }


    @Test
    void testSaveCveAndBugfix() {
        List<ManyFrameworkCveAndBugfixModel> models = new ArrayList<>();
        ManyFrameworkCveAndBugfixModel model = new ManyFrameworkCveAndBugfixModel();
        models.add(model);

        manyFrameworkReleaseOperation.saveCveAndBugfix(models);

        verify(mongoTemplate, times(1)).insert(models, PublishReviewCollectionName.MANY_FRAMEWORK_CVE_AND_BUGFIXES);
    }


    @Test
    void testSaveManyFrameworkReviewHistory() {
        String reviewId = "test-review-id";
        String content = "Test content";
        String operateId = "user123";
        String status = "APPROVED";

        manyFrameworkReleaseOperation.saveManyFrameworkReviewHistory(reviewId, content, operateId, status);

        verify(mongoTemplate, times(1)).save(any(ManyFrameworkReviewHistoryModel.class), eq(PublishReviewCollectionName.MANY_FRAMEWORK_REVIEWS_HISTORY));
    }

    @Test
    void testInsertTestingRepoInfo() {
        ManyFrameworkTestingRepoModel model = new ManyFrameworkTestingRepoModel();
        model.setId("test-id");

        manyFrameworkReleaseOperation.insertTestingRepoInfo(model);

        verify(mongoTemplate, times(1)).insert(model, PublishReviewCollectionName.MANY_FRAMEWORK_TESTING_REPO_INFO);
    }
}
