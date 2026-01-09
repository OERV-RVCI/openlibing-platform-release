/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.operation;

import com.openlibing.platformrelease.openeuler.entity.model.CveAndBugfixModel;
import com.openlibing.platformrelease.openeuler.entity.model.TestingRepoModel;
import com.openlibing.platformrelease.openeuler.entity.po.JenkinsJobConfig;
import com.openlibing.platformrelease.openeuler.entity.po.JenkinsJobReviewRelation;
import com.openlibing.platformrelease.openeuler.entity.vo.CveModelVo;
import com.openlibing.platformrelease.openeuler.enums.PublishReviewCollectionName;
import com.openlibing.platformrelease.openeuler.enums.YesOrNoEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

public class OpenEulerJenkinsOperationTest {

    @InjectMocks
    private OpenEulerJenkinsOperation openEulerJenkinsOperation;

    @Mock
    private MongoTemplate mongoTemplate;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        setPrivateField(openEulerJenkinsOperation, "mongoTemplate", mongoTemplate);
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
    void testQuerySoftwareList() {
        String reviewId = "test-review-id";
        List<CveAndBugfixModel> cveList = new ArrayList<>();
        CveAndBugfixModel cve1 = new CveAndBugfixModel();
        cve1.setSoftware("package1");
        CveAndBugfixModel cve2 = new CveAndBugfixModel();
        cve2.setSoftware("package2");
        cveList.add(cve1);
        cveList.add(cve2);

        when(mongoTemplate.find(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES))).thenReturn(cveList);

        List<String> result = openEulerJenkinsOperation.querySoftwareList(reviewId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("package1"));
        assertTrue(result.contains("package2"));
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testQueryAcceptSoftwareList() {
        String reviewId = "test-review-id";
        List<CveAndBugfixModel> cveList = new ArrayList<>();
        CveAndBugfixModel cve1 = new CveAndBugfixModel();
        cve1.setSoftware("package1");
        cve1.setOperations("accept");
        CveAndBugfixModel cve2 = new CveAndBugfixModel();
        cve2.setSoftware("package2");
        cve2.setOperations("accept");
        cveList.add(cve1);
        cveList.add(cve2);

        when(mongoTemplate.find(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES))).thenReturn(cveList);

        List<String> result = openEulerJenkinsOperation.queryAcceptSoftwareList(reviewId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("package1"));
        assertTrue(result.contains("package2"));
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testQuerySoftwareListById() {
        List<String> ids = List.of("id1", "id2");
        String reviewId = "test-review-id";
        List<CveAndBugfixModel> cveList = new ArrayList<>();
        CveAndBugfixModel cve1 = new CveAndBugfixModel();
        cve1.setSoftware("package1");
        cve1.setOperations("accept");
        CveAndBugfixModel cve2 = new CveAndBugfixModel();
        cve2.setSoftware("package2");
        cve2.setOperations("accept");
        cveList.add(cve1);
        cveList.add(cve2);

        when(mongoTemplate.find(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES))).thenReturn(cveList);

        List<String> result = openEulerJenkinsOperation.querySoftwareListById(ids, reviewId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("package1"));
        assertTrue(result.contains("package2"));
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testQuerySoftwareListByIdAndReviewId() {
        List<String> ids = List.of("id1", "id2");
        String reviewId = "test-review-id";
        List<CveAndBugfixModel> cveList = new ArrayList<>();
        CveAndBugfixModel cve1 = new CveAndBugfixModel();
        cve1.setId("id1");
        cve1.setSoftware("package1");
        cve1.setOperations("accept");
        CveAndBugfixModel cve2 = new CveAndBugfixModel();
        cve2.setId("id2");
        cve2.setSoftware("package2");
        cve2.setOperations("accept");
        cveList.add(cve1);
        cveList.add(cve2);

        when(mongoTemplate.find(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES))).thenReturn(cveList);

        List<CveAndBugfixModel> result = openEulerJenkinsOperation.querySoftwareListByIdAndReviewId(ids, reviewId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("id1", result.get(0).getId());
        assertEquals("id2", result.get(1).getId());
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testQueryJobConfigByJobName() {
        String jobName = "test-job";
        JenkinsJobConfig expectedConfig = new JenkinsJobConfig();
        expectedConfig.setJobName(jobName);

        when(mongoTemplate.findOne(any(Query.class), eq(JenkinsJobConfig.class), eq(PublishReviewCollectionName.OPENEULER_JENKINS_JOBCONFIG))).thenReturn(expectedConfig);

        JenkinsJobConfig result = openEulerJenkinsOperation.queryJobConfigByJobName(jobName);

        assertNotNull(result);
        assertEquals(jobName, result.getJobName());
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(JenkinsJobConfig.class), eq(PublishReviewCollectionName.OPENEULER_JENKINS_JOBCONFIG));
    }

    @Test
    void testSaveJobReviewRelation() {
        JenkinsJobReviewRelation relation = new JenkinsJobReviewRelation();
        relation.setJobUuid("test-uuid");

        openEulerJenkinsOperation.saveJobReviewRelation(relation);

        verify(mongoTemplate, times(1)).save(relation, PublishReviewCollectionName.JENKINS_JOB_REVIEW_RELATION);
    }

    @Test
    void testSaveCveAndBugfixList() {
        List<CveAndBugfixModel> cveList = new ArrayList<>();
        CveAndBugfixModel cve = new CveAndBugfixModel();
        cve.setId("test-id");
        cveList.add(cve);

        openEulerJenkinsOperation.saveCveAndBugfixList(cveList);

        verify(mongoTemplate, times(1)).insert(cveList, PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    @Test
    void testQueryJobReviewRelationByUuid() {
        String uuid = "test-uuid";
        JenkinsJobReviewRelation expectedRelation = new JenkinsJobReviewRelation();
        expectedRelation.setJobUuid(uuid);

        when(mongoTemplate.findOne(any(Query.class), eq(JenkinsJobReviewRelation.class), eq(PublishReviewCollectionName.JENKINS_JOB_REVIEW_RELATION))).thenReturn(expectedRelation);

        JenkinsJobReviewRelation result = openEulerJenkinsOperation.queryJobReviewRelationByUuid(uuid);

        assertNotNull(result);
        assertEquals(uuid, result.getJobUuid());
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(JenkinsJobReviewRelation.class), eq(PublishReviewCollectionName.JENKINS_JOB_REVIEW_RELATION));
    }

    @Test
    void testInsertCveOrBugfix() {
        List<CveAndBugfixModel> cveList = new ArrayList<>();
        CveAndBugfixModel cve = new CveAndBugfixModel();
        cve.setId("test-id");
        cveList.add(cve);

        openEulerJenkinsOperation.insertCveOrBugfix(cveList);

        verify(mongoTemplate, times(1)).insert(cveList, PublishReviewCollectionName.CVE_AND_BUGFIXES);
    }

    @Test
    void testQueryCveOrBugfix() {
        String issueId = "test-issue-id";
        String reviewId = "test-review-id";
        CveAndBugfixModel expectedModel = new CveAndBugfixModel();
        expectedModel.setIssueId(issueId);
        expectedModel.setReviewId(reviewId);

        when(mongoTemplate.findOne(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES))).thenReturn(expectedModel);

        CveAndBugfixModel result = openEulerJenkinsOperation.queryCveOrBugfix(issueId, reviewId);

        assertNotNull(result);
        assertEquals(issueId, result.getIssueId());
        assertEquals(reviewId, result.getReviewId());
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testQueryCveOrBugfixGitcode() {
        String issueUrl = "test-issue-url";
        String reviewId = "test-review-id";
        CveAndBugfixModel expectedModel = new CveAndBugfixModel();
        expectedModel.setIssueUrl(issueUrl);
        expectedModel.setReviewId(reviewId);

        when(mongoTemplate.findOne(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES))).thenReturn(expectedModel);

        CveAndBugfixModel result = openEulerJenkinsOperation.queryCveOrBugfixGitcode(issueUrl, reviewId);

        assertNotNull(result);
        assertEquals(issueUrl, result.getIssueUrl());
        assertEquals(reviewId, result.getReviewId());
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testUpdateFailMsgByIssueId() {
        String issueId = "test-issue-id";
        String reviewId = "test-review-id";
        String failMsg = "Test failure message";

        openEulerJenkinsOperation.updateFailMsgByIssueId(issueId, reviewId, failMsg);

        verify(mongoTemplate, times(1)).updateMulti(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testUpdateFailMsgByIssueUrlGitcode() {
        String issueUrl = "test-issue-url";
        String reviewId = "test-review-id";
        String failMsg = "Test failure message";

        openEulerJenkinsOperation.updateFailMsgByIssueUrlGitcode(issueUrl, reviewId, failMsg);

        verify(mongoTemplate, times(1)).updateMulti(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testUpdateIsGenerateNoticeByIssueId() {
        String issueId = "test-issue-id";
        String reviewId = "test-review-id";
        String isGenerateNotice = YesOrNoEnum.YES.getCode();

        openEulerJenkinsOperation.updateIsGenerateNoticeByIssueId(issueId, reviewId, isGenerateNotice);

        verify(mongoTemplate, times(1)).updateMulti(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testUpdateIsGenerateNoticeByIssueUrlGitcode() {
        String issueUrl = "test-issue-url";
        String reviewId = "test-review-id";
        String isGenerateNotice = YesOrNoEnum.YES.getCode();

        openEulerJenkinsOperation.updateIsGenerateNoticeByIssueUrlGitcode(issueUrl, reviewId, isGenerateNotice);

        verify(mongoTemplate, times(1)).updateMulti(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testUpdateScoreByIssueId() {
        String issueId = "test-issue-id";
        String reviewId = "test-review-id";
        String score = "9.5";

        openEulerJenkinsOperation.updateScoreByIssueId(issueId, reviewId, score);

        verify(mongoTemplate, times(1)).updateMulti(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testUpdateScoreByIssueUrlGitcode() {
        String issueUrl = "test-issue-url";
        String reviewId = "test-review-id";
        String score = "9.5";

        openEulerJenkinsOperation.updateScoreByIssueUrlGitcode(issueUrl, reviewId, score);

        verify(mongoTemplate, times(1)).updateMulti(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testUpdateStatusByIssueId() {
        String issueId = "test-issue-id";
        String reviewId = "test-review-id";
        String status = "COMPLETED";

        openEulerJenkinsOperation.updateStatusByIssueId(issueId, reviewId, status);

        verify(mongoTemplate, times(1)).updateMulti(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testUpdateStatusByIssueUrlGitcode() {
        String issueUrl = "test-issue-url";
        String reviewId = "test-review-id";
        String status = "COMPLETED";

        openEulerJenkinsOperation.updateStatusByIssueUrlGitcode(issueUrl, reviewId, status);

        verify(mongoTemplate, times(1)).updateMulti(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testUpdateNoticeStatusByIssueUrl() {
        List<String> issueUrlList = List.of("url1", "url2");
        String reviewId = "test-review-id";
        String noticeStatus = "PUBLISHED";

        openEulerJenkinsOperation.updateNoticeStatusByIssueUrl(issueUrlList, reviewId, noticeStatus);

        verify(mongoTemplate, times(1)).updateMulti(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testQueryAllCveAndBugfix() {
        String reviewId = "test-review-id";
        List<CveAndBugfixModel> cveList = new ArrayList<>();
        CveAndBugfixModel cve1 = new CveAndBugfixModel();
        cve1.setType("cve");
        CveAndBugfixModel cve2 = new CveAndBugfixModel();
        cve2.setType("bugfix");
        cveList.add(cve1);
        cveList.add(cve2);

        when(mongoTemplate.find(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES))).thenReturn(cveList);

        Map<String, List<CveAndBugfixModel>> result = openEulerJenkinsOperation.queryAllCveAndBugfix(reviewId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.containsKey("cve"));
        assertTrue(result.containsKey("bugfix"));
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testQueryAllCveList() {
        String reviewId = "test-review-id";
        List<CveAndBugfixModel> cveList = new ArrayList<>();
        CveAndBugfixModel cve1 = new CveAndBugfixModel();
        cve1.setType("cve");
        CveAndBugfixModel cve2 = new CveAndBugfixModel();
        cve2.setType("cve");
        cveList.add(cve1);
        cveList.add(cve2);

        when(mongoTemplate.find(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES))).thenReturn(cveList);

        List<CveAndBugfixModel> result = openEulerJenkinsOperation.queryAllCveList(reviewId);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(CveAndBugfixModel.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testQueryIsGenerateNoticeCveList() {
        String reviewId = "test-review-id";
        List<CveModelVo> cveList = new ArrayList<>();
        CveModelVo cve1 = new CveModelVo();
        cve1.setIssueTitle("CVE-2023-0001");
        CveModelVo cve2 = new CveModelVo();
        cve2.setIssueTitle("CVE-2023-0002");
        cveList.add(cve1);
        cveList.add(cve2);

        when(mongoTemplate.find(any(Query.class), eq(CveModelVo.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES))).thenReturn(cveList);

        List<CveModelVo> result = openEulerJenkinsOperation.queryIsGenerateNoticeCveList(reviewId);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(CveModelVo.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testDeleteAllCveAndBugfix() {
        List<String> reviewIds = List.of("review1", "review2");

        openEulerJenkinsOperation.deleteAllCveAndBugfix(reviewIds);

        verify(mongoTemplate, times(1)).updateMulti(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testBatchUpdateVersionStatus() {
        List<String> softwares = List.of("package1", "package2");
        String reviewId = "test-review-id";
        String status = "PUBLISHED";

        openEulerJenkinsOperation.batchUpdateVersionStatus(softwares, reviewId, status);

        verify(mongoTemplate, times(1)).updateMulti(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testUpdateVersionStatus() {
        String issueUrl = "test-issue-url";
        String reviewId = "test-review-id";
        String status = "PUBLISHED";

        openEulerJenkinsOperation.updateVersionStatus(issueUrl, reviewId, status);

        verify(mongoTemplate, times(1)).updateFirst(any(Query.class), any(Update.class), eq(PublishReviewCollectionName.CVE_AND_BUGFIXES));
    }

    @Test
    void testInsertTestingRepoInfo() {
        TestingRepoModel repoModel = new TestingRepoModel();
        repoModel.setId("test-id");

        openEulerJenkinsOperation.insertTestingRepoInfo(repoModel);

        verify(mongoTemplate, times(1)).insert(repoModel, PublishReviewCollectionName.TESTING_REPO_INFO);
    }

    @Test
    void testQueryTestingRepoInfo() {
        String reviewId = "test-review-id";
        List<TestingRepoModel> repoList = new ArrayList<>();
        TestingRepoModel repo1 = new TestingRepoModel();
        repo1.setId("repo1");
        TestingRepoModel repo2 = new TestingRepoModel();
        repo2.setId("repo2");
        repoList.add(repo1);
        repoList.add(repo2);

        when(mongoTemplate.find(any(Query.class), eq(TestingRepoModel.class), eq(PublishReviewCollectionName.TESTING_REPO_INFO))).thenReturn(repoList);

        List<TestingRepoModel> result = openEulerJenkinsOperation.queryTestingRepoInfo(reviewId);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(TestingRepoModel.class), eq(PublishReviewCollectionName.TESTING_REPO_INFO));
    }

    @Test
    void testQueryTestingRepoInfoByReviewIdAndType() {
        String reviewId = "test-review-id";
        String repoType = "test";
        List<TestingRepoModel> repoList = new ArrayList<>();
        TestingRepoModel repo1 = new TestingRepoModel();
        repo1.setId("repo1");
        repoList.add(repo1);

        when(mongoTemplate.find(any(Query.class), eq(TestingRepoModel.class), eq(PublishReviewCollectionName.TESTING_REPO_INFO))).thenReturn(repoList);

        List<TestingRepoModel> result = openEulerJenkinsOperation.queryTestingRepoInfoByReviewIdAndType(reviewId, repoType);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(TestingRepoModel.class), eq(PublishReviewCollectionName.TESTING_REPO_INFO));
    }

    @Test
    void testQueryTestingRepoByReviewIdAndType() {
        String reviewId = "test-review-id";
        String repoType = "test";
        TestingRepoModel expectedRepo = new TestingRepoModel();
        expectedRepo.setId("test-repo");

        when(mongoTemplate.findOne(any(Query.class), eq(TestingRepoModel.class), eq(PublishReviewCollectionName.TESTING_REPO_INFO))).thenReturn(expectedRepo);

        TestingRepoModel result = openEulerJenkinsOperation.queryTestingRepoByReviewIdAndType(reviewId, repoType);

        assertNotNull(result);
        assertEquals("test-repo", result.getId());
        verify(mongoTemplate, times(1)).findOne(any(Query.class), eq(TestingRepoModel.class), eq(PublishReviewCollectionName.TESTING_REPO_INFO));
    }
}
