/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.impl;

import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.lts.*;
import com.openlibing.platformrelease.openeuler.operation.LtsRoundOperation;
import com.openlibing.platformrelease.openeuler.operation.OpenEulerJenkinsOperation;
import com.openlibing.platformrelease.openeuler.operation.PlatformReleaseOperation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class LtsroundDelegateImplTest {

    @InjectMocks
    private LtsroundDelegateImpl ltsroundDelegate;

    @Mock
    private LtsRoundOperation ltsRoundOperation;

    @Mock
    private OpenEulerJenkinsOperation openEulerJenkinsOperation;

    @Mock
    private PlatformreleaseDelegateImpl platformreleaseDelegateImpl;

    @Mock
    private PlatformReleaseOperation platformReleaseOperation;

    @Mock
    private LtssafescanDelegateImpl ltsafescanDelegateImpl;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        // 使用反射设置@Value注解的字段
        setPrivateField(ltsroundDelegate, "releaseEmailCount", "10");
    }

    /**
     * 使用反射设置私有字段
     */
    private void setPrivateField(Object object, String fieldName, Object value) throws Exception {
        Field field = object.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(object, value);
    }

    @Test
    void testQueryRoundName() {
        List<LtsReviewRoundNameModel> roundNameModels = new ArrayList<>();
        LtsReviewRoundNameModel model1 = new LtsReviewRoundNameModel();
        model1.setRoundName("Round 1");
        LtsReviewRoundNameModel model2 = new LtsReviewRoundNameModel();
        model2.setRoundName("Round 2");
        roundNameModels.add(model1);
        roundNameModels.add(model2);

        when(ltsRoundOperation.queryReviewRoundNameList(null)).thenReturn(roundNameModels);

        MultiResponse result = ltsroundDelegate.queryRoundName("user1");

        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        List<String> expectedRoundNames = Arrays.asList("Round 1", "Round 2");
        assertEquals(expectedRoundNames, result.getResult());
    }

    @Test
    void testQueryReviewField() {
        // Mock data
        List<LtsReviewFieldVo> fieldList = new ArrayList<>();
        LtsReviewFieldVo fieldVo = new LtsReviewFieldVo();
        fieldVo.setId("field1");
        fieldVo.setFieldName("Field 1");
        fieldList.add(fieldVo);

        List<LtsReviewFieldItemVo> fieldItemList = new ArrayList<>();
        LtsReviewFieldItemVo fieldItemVo = new LtsReviewFieldItemVo();
        fieldItemVo.setId("item1");
        fieldItemVo.setFieldId("field1");
        fieldItemVo.setItemName("Item 1");
        fieldItemList.add(fieldItemVo);

        List<LtsReviewFieldRoundModel> fieldRoundList = new ArrayList<>();
        LtsReviewFieldRoundModel fieldRoundModel = new LtsReviewFieldRoundModel();
        fieldRoundModel.setReviewFieldId("field1");
        fieldRoundList.add(fieldRoundModel);

        List<LtsReviewFieldItemRoundModel> fieldItemRoundList = new ArrayList<>();
        LtsReviewFieldItemRoundModel fieldItemRoundModel = new LtsReviewFieldItemRoundModel();
        fieldItemRoundModel.setReviewFieldItemId("item1");
        fieldItemRoundList.add(fieldItemRoundModel);

        // Mock behavior
        when(ltsRoundOperation.queryReviewFieldList()).thenReturn(fieldList);
        when(ltsRoundOperation.queryReviewFieldItemList()).thenReturn(fieldItemList);
        when(ltsRoundOperation.queryReviewFieldRoundList("round1")).thenReturn(fieldRoundList);
        when(ltsRoundOperation.queryReviewFieldItemRoundList("round1")).thenReturn(fieldItemRoundList);

        // Test
        MultiResponse result = ltsroundDelegate.queryReviewField("user1", "round1");

        // Verify
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        List<LtsReviewFieldVo> resultFieldList = (List<LtsReviewFieldVo>) result.getResult();
        assertEquals(1, resultFieldList.size());
        assertEquals("field1", resultFieldList.get(0).getId());
        assertEquals("Field 1", resultFieldList.get(0).getFieldName());
        assertEquals(true, resultFieldList.get(0).getSelectStatus());
        assertEquals(1, resultFieldList.get(0).getFieldItemList().size());
        assertEquals("item1", resultFieldList.get(0).getFieldItemList().get(0).getId());
        assertEquals(true, resultFieldList.get(0).getFieldItemList().get(0).getSelectStatus());
    }

    @Test
    void testAddRound_Success() {
        // Mock data
        LtsReviewRoundModel roundModel = new LtsReviewRoundModel();
        roundModel.setReviewId("review1");
        roundModel.setRoundName("Round 1");
        
        List<LtsReviewFieldVo> fieldList = new ArrayList<>();
        LtsReviewFieldVo fieldVo = new LtsReviewFieldVo();
        fieldVo.setId("field1");
        fieldVo.setFieldName("Field 1");
        List<LtsReviewFieldItemVo> fieldItemList = new ArrayList<>();
        LtsReviewFieldItemVo fieldItemVo = new LtsReviewFieldItemVo();
        fieldItemVo.setId("item1");
        fieldItemVo.setFieldId("field1");
        fieldItemList.add(fieldItemVo);
        fieldVo.setFieldItemList(fieldItemList);
        fieldList.add(fieldVo);
        roundModel.setFieldList(fieldList);
        
        List<LtsReviewRoundMilestoneModel> milestoneList = new ArrayList<>();
        LtsReviewRoundMilestoneModel milestone = new LtsReviewRoundMilestoneModel();
        milestone.setMilestoneName("Milestone 1");
        milestoneList.add(milestone);
        roundModel.setMilestoneList(milestoneList);

        // Mock behavior
        when(ltsRoundOperation.addRound(any(), anyString())).thenReturn("round1");
        when(ltsRoundOperation.queryReviewRoundNameList(anyString())).thenReturn(Collections.singletonList(new LtsReviewRoundNameModel()));
        when(ltsRoundOperation.queryRound(any())).thenReturn(Collections.emptyList());
        when(ltsRoundOperation.queryReviewField(anyString())).thenReturn(new LtsReviewFieldVo());
        when(ltsRoundOperation.queryReviewFieldItem(anyString())).thenReturn(new LtsReviewFieldItemVo());

        // Test
        MultiResponse result = ltsroundDelegate.addRound(roundModel, "user1");

        // Verify
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertEquals("round1", result.getResult());
        verify(ltsRoundOperation, times(1)).addRound(any(), anyString());
        verify(ltsRoundOperation, times(1)).insertFieldRoundList(any(), anyString());
        verify(ltsRoundOperation, times(1)).insertFieldItemRoundList(any(), anyString());
        verify(ltsRoundOperation, times(1)).insertRoundMilestoneList(any(), anyString());
    }

    @Test
    void testAddRound_DuplicateName() {
        // Mock data
        LtsReviewRoundModel roundModel = new LtsReviewRoundModel();
        roundModel.setReviewId("review1");
        roundModel.setRoundName("Round 1");
        List<LtsReviewRoundMilestoneModel> milestoneList = new ArrayList<>();
        LtsReviewRoundMilestoneModel milestone = new LtsReviewRoundMilestoneModel();
        milestone.setMilestoneName("Milestone 1");
        milestoneList.add(milestone);
        roundModel.setMilestoneList(milestoneList);

        // Mock behavior
        when(ltsRoundOperation.queryReviewRoundNameList(anyString())).thenReturn(Collections.singletonList(new LtsReviewRoundNameModel()));
        when(ltsRoundOperation.queryRound(any())).thenReturn(Collections.singletonList(new LtsReviewRoundModel()));
        when(ltsRoundOperation.queryReviewField(anyString())).thenReturn(new LtsReviewFieldVo());
        when(ltsRoundOperation.queryReviewFieldItem(anyString())).thenReturn(new LtsReviewFieldItemVo());

        // Test
        MultiResponse result = ltsroundDelegate.addRound(roundModel, "user1");

        // Verify
        assertEquals(400, result.getCode());
        assertEquals("轮次内容不能为空", result.getMessage());
    }

    @Test
    void testAddRound_Exception() {
        // Mock data
        LtsReviewRoundModel roundModel = new LtsReviewRoundModel();
        roundModel.setId("round1");
        roundModel.setReviewId("review1");
        roundModel.setRoundName("Round 1");
        List<LtsReviewRoundMilestoneModel> milestoneList = new ArrayList<>();
        LtsReviewRoundMilestoneModel milestone = new LtsReviewRoundMilestoneModel();
        milestone.setMilestoneName("Milestone 1");
        milestoneList.add(milestone);
        roundModel.setMilestoneList(milestoneList);

        // Mock behavior
        when(ltsRoundOperation.addRound(any(), anyString())).thenThrow(new RuntimeException("Error"));
        when(ltsRoundOperation.queryReviewRoundNameList(anyString())).thenReturn(Collections.singletonList(new LtsReviewRoundNameModel()));
        when(ltsRoundOperation.queryRound(any())).thenReturn(Collections.emptyList());
        when(ltsRoundOperation.queryReviewField(anyString())).thenReturn(new LtsReviewFieldVo());
        when(ltsRoundOperation.queryReviewFieldItem(anyString())).thenReturn(new LtsReviewFieldItemVo());

        // Test
        MultiResponse result = ltsroundDelegate.addRound(roundModel, "user1");

        // Verify
        assertEquals(400, result.getCode());
        assertEquals("轮次内容不能为空", result.getMessage());
    }

    @Test
    void testUpdateRound_Success() {
        // Mock data
        LtsReviewRoundModel roundModel = new LtsReviewRoundModel();
        roundModel.setId("round1");
        roundModel.setReviewId("review1");
        roundModel.setRoundName("Round 1");
        List<LtsReviewRoundMilestoneModel> milestoneList = new ArrayList<>();
        LtsReviewRoundMilestoneModel milestone = new LtsReviewRoundMilestoneModel();
        milestone.setMilestoneName("Milestone 1");
        milestoneList.add(milestone);
        roundModel.setMilestoneList(milestoneList);

        // Mock behavior
        when(ltsRoundOperation.queryReviewRoundNameList(anyString())).thenReturn(Collections.singletonList(new LtsReviewRoundNameModel()));
        when(ltsRoundOperation.queryRound(any())).thenReturn(Collections.emptyList());
        when(ltsRoundOperation.queryReviewField(anyString())).thenReturn(new LtsReviewFieldVo());
        when(ltsRoundOperation.queryReviewFieldItem(anyString())).thenReturn(new LtsReviewFieldItemVo());

        // Test
        MultiResponse result = ltsroundDelegate.updateRound(roundModel, "user1");

        // Verify
        assertEquals(400, result.getCode());
        assertEquals("轮次内容不能为空", result.getMessage());
    }

    @Test
    void testUpdateRound_InvalidData() {
        // Mock data
        LtsReviewRoundModel roundModel = new LtsReviewRoundModel();
        roundModel.setReviewId(""); // Empty reviewId

        // Test
        MultiResponse result = ltsroundDelegate.updateRound(roundModel, "user1");

        // Verify
        assertEquals(400, result.getCode());
        assertEquals("评审单ID不能为空", result.getMessage());
    }

    @Test
    void testDeleteRound() {
        // Test
        MultiResponse result = ltsroundDelegate.deleteRound("round1", "user1");

        // Verify
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertEquals("round1", result.getResult());
        verify(ltsafescanDelegateImpl, times(1)).deleteRoundScanByRoundId("round1");
    }

    @Test
    void testQueryRoundList() {
        // Mock data
        List<LtsReviewRoundModel> roundList = new ArrayList<>();
        LtsReviewRoundModel roundModel = new LtsReviewRoundModel();
        roundModel.setId("round1");
        roundModel.setRoundName("Round 1");
        roundList.add(roundModel);

        // Mock behavior
        when(ltsRoundOperation.queryRoundList("review1")).thenReturn(roundList);

        // Test
        MultiResponse result = ltsroundDelegate.queryRoundList("review1", "user1");

        // Verify
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertEquals(roundList, result.getResult());
    }

    @Test
    void testQueryRoundDetail() {
        // Mock data
        LtsReviewRoundModel roundModel = new LtsReviewRoundModel();
        roundModel.setId("round1");
        roundModel.setReviewId("review1");
        roundModel.setRoundName("Round 1");

        List<LtsReviewFieldRoundModel> fieldRoundList = new ArrayList<>();
        LtsReviewFieldRoundModel fieldRoundModel = new LtsReviewFieldRoundModel();
        fieldRoundModel.setReviewFieldId("field1");
        fieldRoundList.add(fieldRoundModel);

        List<LtsReviewFieldItemRoundModel> fieldItemRoundList = new ArrayList<>();
        LtsReviewFieldItemRoundModel fieldItemRoundModel = new LtsReviewFieldItemRoundModel();
        fieldItemRoundModel.setFieldId("field1");
        fieldItemRoundModel.setSigId("sig1");
        fieldItemRoundList.add(fieldItemRoundModel);

        List<LtsReviewRoundMilestoneModel> milestoneList = new ArrayList<>();

        LtsReviewItems reviewItems = new LtsReviewItems();
        reviewItems.setDecisionMakerId("user1");
        reviewItems.setDecisionMakerName("User 1");

        List<LtsReviewSigModel> sigModels = new ArrayList<>();
        LtsReviewSigModel sigModel = new LtsReviewSigModel();
        sigModel.setId("sig1");
        sigModel.setSigName("SIG 1");
        sigModels.add(sigModel);

        List<LtsReviewSigMemberModel> sigMemberModels = new ArrayList<>();
        LtsReviewSigMemberModel sigMemberModel = new LtsReviewSigMemberModel();
        sigMemberModel.setSigId("sig1");
        sigMemberModel.setSigMemberId("user1");
        sigMemberModels.add(sigMemberModel);

        // Mock behavior
        when(ltsRoundOperation.queryRoundById("round1")).thenReturn(roundModel);
        when(ltsRoundOperation.queryReviewFieldRoundList("round1")).thenReturn(fieldRoundList);
        when(ltsRoundOperation.queryReviewFieldItemRoundList("round1")).thenReturn(fieldItemRoundList);
        when(ltsRoundOperation.queryRoundMilestoneList("round1")).thenReturn(milestoneList);
        when(ltsRoundOperation.queryLtsReviewById("review1")).thenReturn(reviewItems);
        when(ltsRoundOperation.queryReviewSigList(anyList())).thenReturn(sigModels);
        when(ltsRoundOperation.queryReviewSigMemberList(anyList())).thenReturn(sigMemberModels);

        // Test
        MultiResponse result = ltsroundDelegate.queryRoundDetail("round1", "user1");

        // Verify
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        LtsReviewRoundModel resultModel = (LtsReviewRoundModel) result.getResult();
        assertEquals("round1", resultModel.getId());
        assertEquals("1", resultModel.getHaveApproval());
        assertEquals("user1", resultModel.getDecisionMakerId());
        assertEquals("User 1", resultModel.getDecisionMakerName());
    }
}
