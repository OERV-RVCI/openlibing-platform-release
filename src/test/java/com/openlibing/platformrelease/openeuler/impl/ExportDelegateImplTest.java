/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.openeuler.impl;

import com.openlibing.platformrelease.common.utils.FileFromRepoUtil;
import com.openlibing.platformrelease.openeuler.entity.model.*;
import com.openlibing.platformrelease.openeuler.entity.model.lts.QueryProblemSolveModel;
import com.openlibing.platformrelease.openeuler.entity.po.JenkinsJobConfig;
import com.openlibing.platformrelease.openeuler.operation.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExportDelegateImplTest {

    private ExportDelegateImpl exportDelegate;

    @Mock
    private OpenEulerJenkinsOperation openEulerJenkinsOperation;
    @Mock
    private PlatformReleaseOperation platformReleaseOperation;
    @Mock
    private PublishReviewOperation publishReviewOperation;
    @Mock
    private ReleaseconfigurationDelegateImpl releaseconfigurationDelegate;
    @Mock
    private ManyFrameworkReleaseOperation manyFrameworkReleaseOperation;
    @Mock
    private LtsRoundOperation ltsRoundOperation;
    @Mock
    private LtsroundDelegateImpl ltsRoundDelegate;
    @Mock
    private PlatformboardDelegateImpl platformboardDelegate;
    @Mock
    private PlatformBoardOperation platformBoardOperation;
    @Mock
    private LtsConfigOperation ltsConfigOperation;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        exportDelegate = new ExportDelegateImpl();

        // 使用反射设置私有字段
        setPrivateField(exportDelegate, "openEulerJenkinsOperation", openEulerJenkinsOperation);
        setPrivateField(exportDelegate, "platformReleaseOperation", platformReleaseOperation);
        setPrivateField(exportDelegate, "publishReviewOperation", publishReviewOperation);
        setPrivateField(exportDelegate, "releaseconfigurationDelegate", releaseconfigurationDelegate);
        setPrivateField(exportDelegate, "manyFrameworkReleaseOperation", manyFrameworkReleaseOperation);
        setPrivateField(exportDelegate, "ltsRoundOperation", ltsRoundOperation);
        setPrivateField(exportDelegate, "ltsRoundDelegate", ltsRoundDelegate);
        setPrivateField(exportDelegate, "platformboardDelegate", platformboardDelegate);
        setPrivateField(exportDelegate, "platformBoardOperation", platformBoardOperation);
        setPrivateField(exportDelegate, "ltsConfigOperation", ltsConfigOperation);
    }

    // 反射设置私有字段的方法
    private void setPrivateField(Object obj, String fieldName, Object value) throws Exception {
        Field field = obj.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(obj, value);
    }

    @Test
    void testSetCellStyle() {
        // 创建模拟对象
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet();
        Row row = sheet.createRow(0);
        Cell cell = row.createCell(0);

        // 调用方法
        exportDelegate.setCellStyle(workbook, cell);

        // 验证单元格是否设置了样式
        assertNotNull(cell.getCellStyle());

        // 清理资源
        try {
            workbook.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Test
    void testSetContentCellStyle() {
        // 创建模拟对象
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet();
        Row row = sheet.createRow(0);

        // 调用方法
        Cell cell = exportDelegate.setContentCellStyle(workbook, row, 0);

        // 验证返回的单元格是否不为空
        assertNotNull(cell);
        assertNotNull(cell.getCellStyle());

        // 清理资源
        try {
            workbook.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Test
    void testExportAllCveAndBugfixAll_Success() throws Exception {
        // 准备测试数据
        String reviewId = "123";
        String userId = "user1";
        Boolean hasFailMsg = false;

        // 创建模拟对象
        ReviewInfoModel reviewInfoModel = new ReviewInfoModel();
        reviewInfoModel.setVersionNum("20.03_update");

        List<TestingRepoModel> testingRepoModelList = new ArrayList<>();
        TestingRepoModel testingRepoModel = new TestingRepoModel();
        testingRepoModel.setRepoUrl("http://example.com/repo/");
        testingRepoModelList.add(testingRepoModel);

        JenkinsJobConfig jenkinsJobConfig = new JenkinsJobConfig();
        jenkinsJobConfig.setJenkinsUrl("http://jenkins.example.com");
        jenkinsJobConfig.setJenkinsMateUrl("http://mate.jenkins.example.com");

        List<CveAndBugfixModel> cveAndBugfixModelList = new ArrayList<>();
        CveAndBugfixModel cveAndBugfixModel = new CveAndBugfixModel();
        cveAndBugfixModel.setIssueTitle("Test CVE");
        cveAndBugfixModel.setIssueId("CVE-2021-1234");
        cveAndBugfixModel.setType("CVE");
        cveAndBugfixModel.setScore("7.5");
        cveAndBugfixModel.setSoftware("test-package");
        cveAndBugfixModel.setAbiChange("no");
        cveAndBugfixModel.setStatus("fixed");
        cveAndBugfixModel.setVersionStatus("released");
        cveAndBugfixModel.setOperations("accept");
        cveAndBugfixModelList.add(cveAndBugfixModel);

        // 设置模拟行为
        when(publishReviewOperation.queryReviewInfoByReviewId(reviewId)).thenReturn(reviewInfoModel);
        when(openEulerJenkinsOperation.queryTestingRepoInfo(reviewId)).thenReturn(testingRepoModelList);
        when(openEulerJenkinsOperation.queryJobConfigByJobName("operate-repo-url-prefix")).thenReturn(jenkinsJobConfig);
        when(openEulerJenkinsOperation.queryAllCveAndBugfixList(reviewId, "accept")).thenReturn(cveAndBugfixModelList);
        when(platformReleaseOperation.queryResponsibilityByWarehouse("test-package")).thenReturn("team1");
        when(platformReleaseOperation.querySourceCodeBySoftware("test-package")).thenReturn("test-package");

        // 模拟静态方法
        try (MockedStatic<FileFromRepoUtil> mockedFileUtil = Mockito.mockStatic(FileFromRepoUtil.class)) {
            mockedFileUtil.when(() -> FileFromRepoUtil.getFilesByUrl(anyString())).thenReturn(Arrays.asList("test-package-1.0.0.rpm"));

            // 调用方法
            byte[] result = exportDelegate.exportAllCveAndBugfixAll(reviewId, userId, hasFailMsg);

            // 验证结果
            assertTrue(result.length > 0);
        }
    }

    @Test
    void testExportAllCveAndBugfixAll_EmptyData() {
        // 准备测试数据
        String reviewId = "123";
        String userId = "user1";
        Boolean hasFailMsg = false;

        // 设置模拟行为
        when(publishReviewOperation.queryReviewInfoByReviewId(reviewId)).thenReturn(null);
        when(openEulerJenkinsOperation.queryTestingRepoInfo(reviewId)).thenReturn(Collections.emptyList());
        when(openEulerJenkinsOperation.queryAllCveAndBugfixList(reviewId, "accept")).thenReturn(Collections.emptyList());

        // 模拟静态方法
        try (MockedStatic<FileFromRepoUtil> mockedFileUtil = Mockito.mockStatic(FileFromRepoUtil.class)) {
            mockedFileUtil.when(() -> FileFromRepoUtil.getFilesByUrl(anyString())).thenReturn(Collections.emptyList());

            // 调用方法
            byte[] result = exportDelegate.exportAllCveAndBugfixAll(reviewId, userId, hasFailMsg);

            // 验证结果
            assertTrue(result.length > 0);
        }
    }

    @Test
    void testExportManyFrameworkCveAndBugfix_Success() throws Exception {
        // 准备测试数据
        String manyFrameworkReviewId = "456";
        String userId = "user1";
        Boolean hasFailMsg = false;

        // 创建模拟对象
        ManyFrameworkReviewsModel reviewInfoModel = new ManyFrameworkReviewsModel();
        reviewInfoModel.setVersionNum("20.03");
        reviewInfoModel.setManyFrameworkTypeName("x86_");

        List<ManyFrameworkTestingRepoModel> testingRepoModelList = new ArrayList<>();
        ManyFrameworkTestingRepoModel testingRepoModel = new ManyFrameworkTestingRepoModel();
        testingRepoModel.setRepoUrl("http://example.com/repo/");
        testingRepoModelList.add(testingRepoModel);

        JenkinsJobConfig jenkinsJobConfig = new JenkinsJobConfig();
        jenkinsJobConfig.setJenkinsUrl("http://jenkins.example.com");
        jenkinsJobConfig.setJenkinsMateUrl("http://mate.jenkins.example.com");

        List<ManyFrameworkCveAndBugfixModel> cveAndBugfixModelList = new ArrayList<>();
        ManyFrameworkCveAndBugfixModel cveAndBugfixModel = new ManyFrameworkCveAndBugfixModel();
        cveAndBugfixModel.setIssueTitle("Test CVE");
        cveAndBugfixModel.setIssueId("CVE-2021-1234");
        cveAndBugfixModel.setType("CVE");
        cveAndBugfixModel.setScore("7.5");
        cveAndBugfixModel.setSoftware("test-package");
        cveAndBugfixModel.setAbiChange("no");
        cveAndBugfixModel.setStatus("fixed");
        cveAndBugfixModelList.add(cveAndBugfixModel);

        // 设置模拟行为
        when(manyFrameworkReleaseOperation.queryManyFrameworkReviewsById(manyFrameworkReviewId)).thenReturn(reviewInfoModel);
        when(manyFrameworkReleaseOperation.queryTestingRepoInfoByReviewIdAndType(manyFrameworkReviewId, null)).thenReturn(testingRepoModelList);
        when(manyFrameworkReleaseOperation.queryManyFrameworkCveAndBugfixModel(manyFrameworkReviewId)).thenReturn(cveAndBugfixModelList);
        when(openEulerJenkinsOperation.queryJobConfigByJobName("operate-repo-url-prefix")).thenReturn(jenkinsJobConfig);
        when(platformReleaseOperation.querySourceCodeBySoftware("test-package")).thenReturn("test-package");

        // 模拟静态方法
        try (MockedStatic<FileFromRepoUtil> mockedFileUtil = Mockito.mockStatic(FileFromRepoUtil.class)) {
            mockedFileUtil.when(() -> FileFromRepoUtil.getFilesByUrl(anyString())).thenReturn(Arrays.asList("test-package-1.0.0.rpm"));

            // 调用方法
            byte[] result = exportDelegate.exportManyFrameworkCveAndBugfix(manyFrameworkReviewId, userId, hasFailMsg);

            // 验证结果
            assertTrue(result.length > 0);
        }
    }

    @Test
    void testExportProblemSolve_EmptyMilestone() {
        // 准备测试数据
        QueryProblemSolveModel queryInfo = new QueryProblemSolveModel();
        queryInfo.setRoundId("789");

        String userId = "user1";

        // 设置模拟行为
        when(ltsRoundOperation.queryRoundMilestoneList("789")).thenReturn(Collections.emptyList());

        // 调用方法
        byte[] result = exportDelegate.exportProblemSolve(queryInfo, userId);

        // 验证结果
        assertNull(result);
    }

}
