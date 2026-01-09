/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.model.lts.*;
import com.openlibing.platformrelease.openeuler.entity.po.GiteeRepoPermissionPO;
import com.openlibing.platformrelease.openeuler.entity.vo.IssueOwnerVo;
import com.openlibing.platformrelease.openeuler.enums.LtsReviewCollectionName;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LtsRoundOperationTest {

    @InjectMocks
    private LtsRoundOperation ltsRoundOperation;

    @Mock
    private MongoTemplate mongoTemplate;

    @Mock
    private GiteeRepoOperation giteeRepoOperation;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // 使用反射注入私有属性
        setPrivateField(ltsRoundOperation, "mongoTemplate", mongoTemplate);
        setPrivateField(ltsRoundOperation, "giteeRepoOperation", giteeRepoOperation);
    }

    // 反射设置私有属性的方法
    private void setPrivateField(Object object, String fieldName, Object value) {
        try {
            java.lang.reflect.Field field = object.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(object, value);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    void testQueryReviewRoundNameList_WithRoundName() {
        String roundName = "test-round";
        List<LtsReviewRoundNameModel> expectedList = new ArrayList<>();
        LtsReviewRoundNameModel model = new LtsReviewRoundNameModel();
        model.setRoundName(roundName);
        expectedList.add(model);

        when(mongoTemplate.find(org.mockito.ArgumentMatchers.any(Query.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewRoundNameModel.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_ROUND_NAME)))
                .thenReturn(expectedList);

        List<LtsReviewRoundNameModel> result = ltsRoundOperation.queryReviewRoundNameList(roundName);

        assertEquals(expectedList, result);
        verify(mongoTemplate, times(1)).find(org.mockito.ArgumentMatchers.any(Query.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewRoundNameModel.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_ROUND_NAME));
    }

    @Test
    void testQueryReviewRoundNameList_WithoutRoundName() {
        List<LtsReviewRoundNameModel> expectedList = new ArrayList<>();

        when(mongoTemplate.find(org.mockito.ArgumentMatchers.any(Query.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewRoundNameModel.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_ROUND_NAME)))
                .thenReturn(expectedList);

        List<LtsReviewRoundNameModel> result = ltsRoundOperation.queryReviewRoundNameList(null);

        assertEquals(expectedList, result);
        verify(mongoTemplate, times(1)).find(org.mockito.ArgumentMatchers.any(Query.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewRoundNameModel.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_ROUND_NAME));
    }

    @Test
    void testAddRound_WithGiteeInfo() {
        LtsReviewRoundModel model = new LtsReviewRoundModel();
        model.setId("test-id");
        String userId = "user123";

        List<GiteeRepoPermissionPO> giteeInfos = new ArrayList<>();
        GiteeRepoPermissionPO giteeInfo = new GiteeRepoPermissionPO();
        giteeInfo.setUserName("Test User");
        giteeInfos.add(giteeInfo);

        when(giteeRepoOperation.findGiteeById(userId)).thenReturn(giteeInfos);
        when(mongoTemplate.save(model, LtsReviewCollectionName.LTS_REVIEW_ROUND)).thenReturn(model);

        String result = ltsRoundOperation.addRound(model, userId);

        assertEquals("test-id", result);
        verify(giteeRepoOperation, times(1)).findGiteeById(userId);
        verify(mongoTemplate, times(1)).save(model, LtsReviewCollectionName.LTS_REVIEW_ROUND);
    }

    @Test
    void testAddRound_WithoutGiteeInfo() {
        LtsReviewRoundModel model = new LtsReviewRoundModel();
        model.setId("test-id");
        String userId = "user123";

        when(giteeRepoOperation.findGiteeById(userId)).thenReturn(new ArrayList<>());
        when(mongoTemplate.save(model, LtsReviewCollectionName.LTS_REVIEW_ROUND)).thenReturn(model);

        String result = ltsRoundOperation.addRound(model, userId);

        assertEquals("test-id", result);
        verify(giteeRepoOperation, times(1)).findGiteeById(userId);
        verify(mongoTemplate, times(1)).save(model, LtsReviewCollectionName.LTS_REVIEW_ROUND);
    }

    @Test
    void testUpdateRound() {
        LtsReviewRoundModel model = new LtsReviewRoundModel();
        model.setId("test-id");
        model.setRoundName("Updated Round");
        String userId = "user123";

        List<GiteeRepoPermissionPO> giteeInfos = new ArrayList<>();
        GiteeRepoPermissionPO giteeInfo = new GiteeRepoPermissionPO();
        giteeInfo.setUserName("Test User");
        giteeInfos.add(giteeInfo);

        when(giteeRepoOperation.findGiteeById(userId)).thenReturn(giteeInfos);

        ltsRoundOperation.updateRound(model, userId);

        verify(giteeRepoOperation, times(1)).findGiteeById(userId);
        verify(mongoTemplate, times(1)).updateFirst(org.mockito.ArgumentMatchers.any(Query.class), 
                org.mockito.ArgumentMatchers.any(Update.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_ROUND));
    }

    @Test
    void testDeleteRoundById() {
        String roundId = "test-id";

        ltsRoundOperation.deleteRoundById(roundId);

        verify(mongoTemplate, times(1)).updateMulti(org.mockito.ArgumentMatchers.any(Query.class), 
                org.mockito.ArgumentMatchers.any(Update.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_ROUND));
    }

    @Test
    void testQueryRoundById() {
        String roundId = "test-id";
        LtsReviewRoundModel expectedModel = new LtsReviewRoundModel();
        expectedModel.setId(roundId);

        when(mongoTemplate.findOne(org.mockito.ArgumentMatchers.any(Query.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewRoundModel.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_ROUND)))
                .thenReturn(expectedModel);

        LtsReviewRoundModel result = ltsRoundOperation.queryRoundById(roundId);

        assertEquals(expectedModel, result);
        verify(mongoTemplate, times(1)).findOne(org.mockito.ArgumentMatchers.any(Query.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewRoundModel.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_ROUND));
    }

    @Test
    void testInsertFieldRoundList() {
        List<LtsReviewFieldRoundModel> fieldRoundList = new ArrayList<>();
        LtsReviewFieldRoundModel model = new LtsReviewFieldRoundModel();
        fieldRoundList.add(model);
        String userId = "user123";

        ltsRoundOperation.insertFieldRoundList(fieldRoundList, userId);

        verify(mongoTemplate, times(1)).insert(fieldRoundList, LtsReviewCollectionName.LTS_REVIEW_FIELD_ROUND);
    }

    @Test
    void testInsertFieldItemRoundList() {
        List<LtsReviewFieldItemRoundModel> fieldItemRoundList = new ArrayList<>();
        LtsReviewFieldItemRoundModel model = new LtsReviewFieldItemRoundModel();
        fieldItemRoundList.add(model);
        String userId = "user123";

        ltsRoundOperation.insertFieldItemRoundList(fieldItemRoundList, userId);

        verify(mongoTemplate, times(1)).insert(fieldItemRoundList, LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM_ROUND);
    }

    @Test
    void testQueryReviewFieldRoundList_WithRoundId() {
        String roundId = "test-id";
        List<LtsReviewFieldRoundModel> expectedList = new ArrayList<>();
        LtsReviewFieldRoundModel model = new LtsReviewFieldRoundModel();
        model.setRoundId(roundId);
        expectedList.add(model);

        when(mongoTemplate.find(org.mockito.ArgumentMatchers.any(Query.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewFieldRoundModel.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_FIELD_ROUND)))
                .thenReturn(expectedList);

        List<LtsReviewFieldRoundModel> result = ltsRoundOperation.queryReviewFieldRoundList(roundId);

        assertEquals(expectedList, result);
        verify(mongoTemplate, times(1)).find(org.mockito.ArgumentMatchers.any(Query.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewFieldRoundModel.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_FIELD_ROUND));
    }

    @Test
    void testQueryReviewFieldRoundList_WithoutRoundId() {
        List<LtsReviewFieldRoundModel> result = ltsRoundOperation.queryReviewFieldRoundList(null);
        assertNull(result);
    }

    @Test
    void testQueryReviewFieldItemRoundList_WithRoundId() {
        String roundId = "test-id";
        List<LtsReviewFieldItemRoundModel> expectedList = new ArrayList<>();
        LtsReviewFieldItemRoundModel model = new LtsReviewFieldItemRoundModel();
        model.setRoundId(roundId);
        expectedList.add(model);

        when(mongoTemplate.find(org.mockito.ArgumentMatchers.any(Query.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewFieldItemRoundModel.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM_ROUND)))
                .thenReturn(expectedList);

        List<LtsReviewFieldItemRoundModel> result = ltsRoundOperation.queryReviewFieldItemRoundList(roundId);

        assertEquals(expectedList, result);
        verify(mongoTemplate, times(1)).find(org.mockito.ArgumentMatchers.any(Query.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewFieldItemRoundModel.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_FIELD_ITEM_ROUND));
    }

    @Test
    void testQueryReviewFieldItemRoundList_WithoutRoundId() {
        List<LtsReviewFieldItemRoundModel> result = ltsRoundOperation.queryReviewFieldItemRoundList(null);
        assertNull(result);
    }

    @Test
    void testInsertRoundMilestoneList() {
        List<LtsReviewRoundMilestoneModel> milestoneList = new ArrayList<>();
        LtsReviewRoundMilestoneModel model = new LtsReviewRoundMilestoneModel();
        milestoneList.add(model);
        String userId = "user123";

        ltsRoundOperation.insertRoundMilestoneList(milestoneList, userId);

        verify(mongoTemplate, times(1)).insert(milestoneList, LtsReviewCollectionName.LTS_REVIEW_ROUND_MILESTONE);
    }

    @Test
    void testDeleteRoundMilestoneByRoundId() {
        String roundId = "test-id";

        ltsRoundOperation.deleteRoundMilestoneByRoundId(roundId);

        verify(mongoTemplate, times(1)).remove(org.mockito.ArgumentMatchers.any(Query.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_ROUND_MILESTONE));
    }

    @Test
    void testQueryRoundMilestoneList() {
        String roundId = "test-id";
        List<LtsReviewRoundMilestoneModel> expectedList = new ArrayList<>();
        LtsReviewRoundMilestoneModel model = new LtsReviewRoundMilestoneModel();
        model.setRoundId(roundId);
        expectedList.add(model);

        when(mongoTemplate.find(org.mockito.ArgumentMatchers.any(Query.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewRoundMilestoneModel.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_ROUND_MILESTONE)))
                .thenReturn(expectedList);

        List<LtsReviewRoundMilestoneModel> result = ltsRoundOperation.queryRoundMilestoneList(roundId);

        assertEquals(expectedList, result);
        verify(mongoTemplate, times(1)).find(org.mockito.ArgumentMatchers.any(Query.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewRoundMilestoneModel.class), 
                org.mockito.ArgumentMatchers.eq(LtsReviewCollectionName.LTS_REVIEW_ROUND_MILESTONE));
    }

    @Test
    void testQueryIssueOwnerAll() {
        List<IssueOwnerVo> expectedList = new ArrayList<>();
        IssueOwnerVo vo = new IssueOwnerVo();
        expectedList.add(vo);

        when(mongoTemplate.find(org.mockito.ArgumentMatchers.any(Query.class), 
                org.mockito.ArgumentMatchers.eq(IssueOwnerVo.class), 
                org.mockito.ArgumentMatchers.eq("lts_issue_owner")))
                .thenReturn(expectedList);

        List<IssueOwnerVo> result = ltsRoundOperation.queryIssueOwnerAll();

        assertEquals(expectedList, result);
        verify(mongoTemplate, times(1)).find(org.mockito.ArgumentMatchers.any(Query.class), 
                org.mockito.ArgumentMatchers.eq(IssueOwnerVo.class), 
                org.mockito.ArgumentMatchers.eq("lts_issue_owner"));
    }

}
