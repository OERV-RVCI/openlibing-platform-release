package com.openlibing.platformrelease.openeuler.impl;

import com.alibaba.fastjson2.JSONObject;
import com.openlibing.platformrelease.common.utils.CSVInjection;
import com.openlibing.platformrelease.common.utils.FileFromRepoUtil;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.*;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsIssueOwnerModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewRoundMilestoneModel;
import com.openlibing.platformrelease.openeuler.entity.model.lts.QueryProblemSolveModel;
import com.openlibing.platformrelease.openeuler.entity.po.JenkinsJobConfig;
import com.openlibing.platformrelease.openeuler.entity.vo.ProblemTableVo;
import com.openlibing.platformrelease.openeuler.entity.vo.platformboard.BugFixesVo;
import com.openlibing.platformrelease.openeuler.enums.YesOrNoEnum;
import com.openlibing.platformrelease.openeuler.operation.*;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 导出功能实现类
 */
@Log4j2
@Component
public class ExportDelegateImpl {

    @Autowired
    private OpenEulerJenkinsOperation openEulerJenkinsOperation;
    @Autowired
    private PlatformReleaseOperation platformReleaseOperation;
    @Autowired
    private PublishReviewOperation publishReviewOperation;
    @Autowired
    private ReleaseconfigurationDelegateImpl releaseconfigurationDelegate;
    @Autowired
    private ManyFrameworkReleaseOperation manyFrameworkReleaseOperation;
    @Autowired
    private LtsRoundOperation ltsRoundOperation;
    @Autowired
    private LtsroundDelegateImpl ltsRoundDelegate;
    @Autowired
    private PlatformboardDelegateImpl platformboardDelegate;
    @Autowired
    private PlatformBoardOperation platformBoardOperation;

    @Autowired
    private LtsConfigOperation ltsConfigOperation;


    /**
     * 设置表头属性
     *
     * @param workbook 表格
     * @param cell     列
     */
    public void setCellStyle(Workbook workbook, Cell cell) {
        // 字体作用单元格
        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 15);
        font.setFontName("黑体");
        font.setBold(true);
        // 创建单元格格式CellStyle
        CellStyle cellStyle = workbook.createCellStyle();
        cellStyle.setFont(font);

        // 设置样式-单元格边框
        cellStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);
        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setAlignment(HorizontalAlignment.CENTER);
        cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        cellStyle.setWrapText(true);

        cell.setCellStyle(cellStyle);
    }

    public Cell setContentCellStyle(Workbook workbook, Row row, int cellIndex) {
        CellStyle cellStyle = workbook.createCellStyle();
        // 设置样式-单元格边框
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);
        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setAlignment(HorizontalAlignment.CENTER);
        cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        Cell cell = row.createCell(cellIndex);
        cell.setCellStyle(cellStyle);
        return cell;
    }

    /**
     * cve和bugfix清单导出-所有数据
     *
     * @param reviewId reviewId
     * @return byte[]
     */
    public byte[] exportAllCveAndBugfixAll(String reviewId, String userId, Boolean hasFailMsg) {
        Workbook workbook = new XSSFWorkbook();
        List<String> reviewIdList = Arrays.stream(reviewId.split(","))
                .toList();
        int sheetNum = 1;
        for (String reviewIdString : reviewIdList) {
            sheetNum = this.setWorkbook(reviewIdString, workbook, sheetNum, hasFailMsg);
        }
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try {
            workbook.write(bos);
            workbook.close();
            return bos.toByteArray();
        } catch (IOException e) {
            return new byte[0];
        } finally {
            try {
                bos.close();
            } catch (Exception e) {
                log.error(e.getMessage());
            }
        }
    }

    public int setWorkbook(String reviewId, Workbook workbook, int sheetNum, Boolean hasFailMsg) {
        //rpm包列表
        ReviewInfoModel reviewInfoModel = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        List<TestingRepoModel> testingRepoModelList = openEulerJenkinsOperation.queryTestingRepoInfo(reviewId);
        List<String> publishFileList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(testingRepoModelList)) {
            JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName("operate-repo-url-prefix");
            for (TestingRepoModel testingRepoModel : testingRepoModelList) {
                if (StringUtils.isNotBlank(testingRepoModel.getRepoUrl())) {
                    String url = testingRepoModel.getRepoUrl() + "source/Packages/";
                    if (url.contains(jenkinsJobConfig.getJenkinsUrl())) {
                        url = url.replace(jenkinsJobConfig.getJenkinsUrl(), jenkinsJobConfig.getJenkinsMateUrl());
                    }
                    List<String> publishFiles = FileFromRepoUtil.getFilesByUrl(url);
                    publishFileList.addAll(publishFiles);
                }
            }
        }
        // cveAndBugfix列表
        List<CveAndBugfixModel> cveAndBugfixModelList = openEulerJenkinsOperation.queryAllCveAndBugfixList(reviewId, "accept");
        if (CollectionUtils.isNotEmpty(cveAndBugfixModelList)) {
            Map<String, List<CveAndBugfixModel>> cveAndBugfixMap = cveAndBugfixModelList.stream().collect(Collectors.groupingBy(CveAndBugfixModel::getType));
            for (Map.Entry<String, List<CveAndBugfixModel>> entry : cveAndBugfixMap.entrySet()) {
                // 创建工作表并命名
                String versionNum = Optional.ofNullable(reviewInfoModel).map(ReviewInfoModel::getVersionNum).orElse("版本号_update");
                String versionNumSub = versionNum.substring(0, versionNum.indexOf("_"));
                String sheetName = sheetNum++ + "." + versionNumSub + "-" + entry.getKey();
                Sheet sheet = workbook.createSheet(sheetName);
                this.setExcelSheet(sheet, workbook, entry.getValue(), publishFileList, hasFailMsg);
            }
        }
        return sheetNum;
    }

    public void setExcelSheet(Sheet sheet, Workbook workbook, List<CveAndBugfixModel> cveAndBugfixModelList, List<String> publishFileList, Boolean hasFailMsg) {
        int rowIndex = 0;
        // 表头
        List<String> tableName = new ArrayList<>(Arrays.asList("名称", "Issue ID", "类型", "评分", "软件包",
                "Abi变化", "状态", "版本状态", "操作", "责任田", "是否转测软件包"));
        if (hasFailMsg) {
            tableName.add("错误信息");
        }
        Row row = sheet.createRow(rowIndex++);
        for (int i = 0; i < tableName.size(); i++) {
            sheet.setColumnWidth(i, 28 * 256);
            Cell cell = row.createCell(i);
            cell.setCellValue(tableName.get(i));
            setCellStyle(workbook, cell);
        }
        for (CveAndBugfixModel model : cveAndBugfixModelList) {
            row = sheet.createRow(rowIndex++);
            this.setContentCellStyle(workbook, row, 0)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(model.getIssueTitle())).orElse("--"));// 名称
            this.setContentCellStyle(workbook, row, 1)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(model.getIssueId())).orElse("--"));// Issue ID
            this.setContentCellStyle(workbook, row, 2)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(model.getType())).orElse("--"));// 类型
            this.setContentCellStyle(workbook, row, 3)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(model.getScore())).orElse("--"));// 评分
            this.setContentCellStyle(workbook, row, 4)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(model.getSoftware())).orElse("--"));// 软件包
            this.setContentCellStyle(workbook, row, 5)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(model.getAbiChange())).orElse("--"));// Abi变化
            this.setContentCellStyle(workbook, row, 6)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(model.getStatus())).orElse("--"));// 状态
            this.setContentCellStyle(workbook, row, 7)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(model.getVersionStatus())).orElse("--"));// 版本状态
            String operations = null;
            if ("accept".equals(model.getOperations())) {
                operations = "已接受";
            } else if ("refuse".equals(model.getOperations())) {
                operations = "已拒绝";
            } else if ("unresolved".equals(model.getOperations())) {
                operations = "待处理";
            }
            this.setContentCellStyle(workbook, row, 8).setCellValue(operations);// 操作
            String software = model.getSoftware();
            if (StringUtils.isNotBlank(software)) {
                String responsibility = platformReleaseOperation.queryResponsibilityByWarehouse(software);
                this.setContentCellStyle(workbook, row, 9).setCellValue(Optional.ofNullable(responsibility).orElse("--"));// 责任田

                String sourceCode = platformReleaseOperation.querySourceCodeBySoftware(software);
                if (StringUtils.isNotBlank(sourceCode)) {
                    software = sourceCode;
                }
                String finalSoftware = software;
                String testSoftware = publishFileList.stream()
                        .filter(publishFile -> publishFile.replace(".rpm", "").contains(finalSoftware))
                        .collect(Collectors.joining(","));
                sheet.setColumnWidth(10, 15000);
                this.setContentCellStyle(workbook, row, 10)
                        .setCellValue(CSVInjection.transData(testSoftware.toString()));// 是否转测软件包
            }
            if (hasFailMsg) {
                this.setContentCellStyle(workbook, row, 11)
                        .setCellValue(Optional.ofNullable(CSVInjection.transData(model.getFailMsg())).orElse("--"));// 错误信息
            }
        }
    }

    /**
     * cve和bugfix清单导出-所有数据
     *
     * @param manyFrameworkReviewId manyFrameworkReviewId
     * @return byte[]
     */
    public byte[] exportManyFrameworkCveAndBugfix(String manyFrameworkReviewId, String userId, Boolean hasFailMsg) {
        Workbook workbook = new XSSFWorkbook();
        List<String> reviewIdList = Arrays.stream(manyFrameworkReviewId.split(","))
                .collect(Collectors.toList());
        int sheetNum = 1;
        for (String reviewIdString : reviewIdList) {
            sheetNum = this.setManyFrameworkWorkbook(reviewIdString, workbook, sheetNum, hasFailMsg);
        }
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try {
            workbook.write(bos);
            workbook.close();
            return bos.toByteArray();
        } catch (IOException e) {
            return new byte[0];
        } finally {
            try {
                bos.close();
            } catch (Exception e) {
                log.error(e.getMessage());
            }
        }
    }

    public int setManyFrameworkWorkbook(String manyFrameworkReviewId, Workbook workbook, int sheetNum, Boolean hasFailMsg) {
        // rpm包
        ManyFrameworkReviewsModel reviewInfoModel =  manyFrameworkReleaseOperation.queryManyFrameworkReviewsById(manyFrameworkReviewId);
        List<ManyFrameworkTestingRepoModel> testingRepoModelList = manyFrameworkReleaseOperation.queryTestingRepoInfoByReviewIdAndType(manyFrameworkReviewId, null);
        List<String> publishFileList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(testingRepoModelList)) {
            for (ManyFrameworkTestingRepoModel testingRepoModel : testingRepoModelList) {
                if (StringUtils.isNotBlank(testingRepoModel.getRepoUrl())) {
                    String url = testingRepoModel.getRepoUrl() + reviewInfoModel.getManyFrameworkTypeName() + "64/Packages/";
                    JenkinsJobConfig jenkinsJobConfig = openEulerJenkinsOperation.queryJobConfigByJobName("operate-repo-url-prefix");
                    if (url.contains(jenkinsJobConfig.getJenkinsUrl())) {
                        url = url.replace(jenkinsJobConfig.getJenkinsUrl(), jenkinsJobConfig.getJenkinsMateUrl());
                    }
                    List<String> publishFiles = FileFromRepoUtil.getFilesByUrl(url);
                    publishFileList.addAll(publishFiles);
                }
            }
        }
        // cveAndBugfix列表
        List<ManyFrameworkCveAndBugfixModel> cveAndBugfixModelList = manyFrameworkReleaseOperation.queryManyFrameworkCveAndBugfixModel(manyFrameworkReviewId);
        if (CollectionUtils.isNotEmpty(cveAndBugfixModelList)) {
            Map<String, List<ManyFrameworkCveAndBugfixModel>> cveAndBugfixMap = cveAndBugfixModelList.stream().collect(Collectors.groupingBy(ManyFrameworkCveAndBugfixModel::getType));
            for (Map.Entry<String, List<ManyFrameworkCveAndBugfixModel>> entry : cveAndBugfixMap.entrySet()) {
                // 创建工作表并命名
                String versionNum = Optional.ofNullable(reviewInfoModel).map(ManyFrameworkReviewsModel::getVersionNum).orElse("版本号_update");
                String sheetName = sheetNum++ + "." + versionNum + "-" + entry.getKey();
                Sheet sheet = workbook.createSheet(sheetName);
                this.setManyFrameworkExcelSheet(sheet, workbook, entry.getValue(), publishFileList, hasFailMsg);
            }
        }
        return sheetNum;
    }

    public void setManyFrameworkExcelSheet(Sheet sheet, Workbook workbook, List<ManyFrameworkCveAndBugfixModel> cveAndBugfixModelList, List<String> publishFileList, Boolean hasFailMsg) {
        int rowIndex = 0;
        // 表头
        List<String> tableName = new ArrayList<>(Arrays.asList("名称", "Issue ID", "类型", "评分", "软件包",
                "Abi变化", "状态", "是否转测软件包"));
        if (hasFailMsg) {
            tableName.add("错误信息");
        }
        Row row = sheet.createRow(rowIndex++);
        for (int i = 0; i < tableName.size(); i++) {
            sheet.setColumnWidth(i, 28 * 256);
            Cell cell = row.createCell(i);
            cell.setCellValue(tableName.get(i));
            setCellStyle(workbook, cell);
        }
        for (ManyFrameworkCveAndBugfixModel model : cveAndBugfixModelList) {
            row = sheet.createRow(rowIndex++);
            this.setContentCellStyle(workbook, row, 0)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(model.getIssueTitle())).orElse("--"));// 名称
            this.setContentCellStyle(workbook, row, 1)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(model.getIssueId())).orElse("--"));// Issue ID
            this.setContentCellStyle(workbook, row, 2)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(model.getType())).orElse("--"));// 类型
            this.setContentCellStyle(workbook, row, 3)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(model.getScore())).orElse("--"));// 评分
            this.setContentCellStyle(workbook, row, 4)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(model.getSoftware())).orElse("--"));// 软件包
            this.setContentCellStyle(workbook, row, 5)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(model.getAbiChange())).orElse("--"));// Abi变化
            this.setContentCellStyle(workbook, row, 6)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(model.getStatus())).orElse("--"));// 状态
            String software = model.getSoftware();
            if (StringUtils.isNotBlank(software)) {
                String sourceCode = platformReleaseOperation.querySourceCodeBySoftware(software);
                if (StringUtils.isNotBlank(sourceCode)) {
                    software = sourceCode;
                }
                String finalSoftware = software;
                String testSoftware = publishFileList.stream()
                        .filter(publishFile -> publishFile.replace(".rpm", "").contains(finalSoftware))
                        .findFirst() // 获取第一个匹配的文件名
                        .orElse(""); // 如果没有找到匹配的文件名，返回空字符串
                sheet.setColumnWidth(10, 15000);
                this.setContentCellStyle(workbook, row, 7)
                        .setCellValue(CSVInjection.transData(testSoftware));// 是否转测软件包
            }
            if (hasFailMsg) {
                this.setContentCellStyle(workbook, row, 8)
                        .setCellValue(Optional.ofNullable(CSVInjection.transData(model.getFailMsg())).orElse("--"));// 错误信息
            }
        }
    }

    /**
     * 版本问题解决率导出
     * @param queryInfo
     * @param userId
     * @return
     */
    public byte[] exportProblemSolve(QueryProblemSolveModel queryInfo, String userId) {
        List<LtsReviewRoundMilestoneModel> milestoneModelList = ltsRoundOperation.queryRoundMilestoneList(queryInfo.getRoundId());
        if (org.springframework.util.CollectionUtils.isEmpty(milestoneModelList)) {
            return null;
        }

        Workbook workbook = new XSSFWorkbook();
        Sheet sumSheet = workbook.createSheet("统计");
        Sheet listSheet = workbook.createSheet("列表");

        CompletableFuture<Void> one  = CompletableFuture.runAsync(() -> {
            LinkedHashMap<String, Object> resultMap = ltsRoundDelegate.queryProblemSolveSumMap(milestoneModelList, queryInfo.getDomain());
            setProblemSolveSumSheet(workbook, sumSheet, resultMap);
        });
        CompletableFuture<Void> two  = CompletableFuture.runAsync(() -> {
            List<ProblemTableVo> resultList = ltsRoundDelegate.getProblemTableAll(milestoneModelList, queryInfo.getPriority(), null, queryInfo.getDomain(), queryInfo.getFilterModel());
            setProblemSolveListSheet(workbook, listSheet, resultList);
        });

        CompletableFuture<Void> all = CompletableFuture.allOf(one, two);
        all.join();

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try {
            workbook.write(bos);
            workbook.close();
            return bos.toByteArray();
        } catch (IOException e) {
            return new byte[0];
        } finally {
            try {
                bos.close();
            } catch (Exception e) {
                log.error(e.getMessage());
            }
        }
    }

    public void setProblemSolveSumSheet(Workbook workbook, Sheet sheet, LinkedHashMap<String, Object> resultMap) {
        int rowIndex = 0;
        // 表头
        List<String> tableName = new ArrayList<>(Arrays.asList("类型", "总数", "已解决", "剩余", "解决率"));
        Row row = sheet.createRow(rowIndex++);
        for (int i = 0; i < tableName.size(); i++) {
            sheet.setColumnWidth(i, 28 * 256);
            Cell cell = row.createCell(i);
            cell.setCellValue(tableName.get(i));
            setCellStyle(workbook, cell);
        }

        // 映射特殊键
        Map<String, String> keyMap = new HashMap<>();
        keyMap.put("all", "全部");
        keyMap.put("severity", "严重");
        keyMap.put("main", "主要");
        keyMap.put("secondary", "次要");

        // 填充数据
        JSONObject jsonResultMap = new JSONObject(resultMap);
        for (String key : resultMap.keySet()) {
            row = sheet.createRow(rowIndex++);
            String displayKey = Optional.ofNullable(keyMap.get(key)).orElse(key);

            // 获取 JSONObject 对应的值
            JSONObject valueMap = jsonResultMap.getJSONObject(key);

            // 设置每一行的内容
            setCellValueWithStyle(workbook, row, 0, displayKey);
            setCellValueWithStyle(workbook, row, 1, valueMap.get("total"));
            setCellValueWithStyle(workbook, row, 2, valueMap.get("complete"));
            setCellValueWithStyle(workbook, row, 3, valueMap.get("incomplete"));
            setCellValueWithStyle(workbook, row, 4, valueMap.get("rate"));
        }
    }

    // 设置单元格值与样式
    private void setCellValueWithStyle(Workbook workbook, Row row, int columnIndex, Object value) {
        this.setContentCellStyle(workbook, row, columnIndex)
                .setCellValue(Optional.ofNullable(value.toString()).orElse("--"));
    }

    public void setProblemSolveListSheet(Workbook workbook, Sheet sheet, List<ProblemTableVo> resultList) {
        int rowIndex = 0;

        // 表头，包含第一行显示字段
        List<String> tableName = new ArrayList<>(Arrays.asList(
                "任务编号", "任务标题", "关联仓库", "任务状态", "优先级",
                "任务负责人", "", "", "", "",  // 合并任务负责人相关的列
                "标签", "任务类型", "sig组", "里程碑", "创建时间"
        ));

        // 创建表头第一行
        Row row = sheet.createRow(rowIndex++);
        for (int i = 0; i < tableName.size(); i++) {
            sheet.setColumnWidth(i, 28 * 256); // 设置列宽
            Cell cell = row.createCell(i);
            cell.setCellValue(tableName.get(i));
            setCellStyle(workbook, cell);
        }
        // 合并第一行和第二行的表头
        sheet.addMergedRegion(new CellRangeAddress(0, 1, 0, 0)); // 合并"任务编号"
        sheet.addMergedRegion(new CellRangeAddress(0, 1, 1, 1)); // 合并"任务标题"
        sheet.addMergedRegion(new CellRangeAddress(0, 1, 2, 2)); // 合并"关联仓库"
        sheet.addMergedRegion(new CellRangeAddress(0, 1, 3, 3)); // 合并"任务状态"
        sheet.addMergedRegion(new CellRangeAddress(0, 1, 4, 4)); // 合并"优先级"
        sheet.addMergedRegion(new CellRangeAddress(0, 1, 10, 10)); // 合并"标签"
        sheet.addMergedRegion(new CellRangeAddress(0, 1, 11, 11)); // 合并"任务类型"
        sheet.addMergedRegion(new CellRangeAddress(0, 1, 12, 12)); // 合并"sig组"
        sheet.addMergedRegion(new CellRangeAddress(0, 1, 13, 13)); // 合并"里程碑"
        sheet.addMergedRegion(new CellRangeAddress(0, 1, 14, 14)); // 合并"创建时间"

        // 合并 "任务负责人" 相关列
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 5, 9)); // 合并任务负责人相关列

        // 创建第二行，详细列名
        row = sheet.createRow(rowIndex++);
        List<String> subHeaders = new ArrayList<>(Arrays.asList(
                "任务编号", "任务标题", "关联仓库", "任务状态", "优先级",
                "唯一标识", "用户名", "备注", "归属边界", "归属领域",
                "标签", "任务类型", "sig组", "里程碑", "创建时间"
        ));
        // 第二行填充详细列名
        for (int i = 0; i < subHeaders.size(); i++) {
            Cell cell = row.createCell(i);
            cell.setCellValue(subHeaders.get(i));
            setCellStyle(workbook, cell);
        }

        // 填充数据
        for (ProblemTableVo vo : resultList) {
            row = sheet.createRow(rowIndex++);
            this.setContentCellStyle(workbook, row, 0)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(vo.getNumber())).orElse("--"));// 任务编号
            this.setContentCellStyle(workbook, row, 1)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(vo.getTitle())).orElse("--"));// 任务标题
            this.setContentCellStyle(workbook, row, 2)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(vo.getRepo())).orElse("--"));// 关联仓库
            this.setContentCellStyle(workbook, row, 3)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(vo.getIssue_state())).orElse("--"));// 任务状态
            this.setContentCellStyle(workbook, row, 4)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(vo.getPriority())).orElse("--"));// 优先级

            // 填充任务负责人相关列
            this.setContentCellStyle(workbook, row, 5)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(vo.getAssignee())).orElse("--"));// 任务负责人-唯一标识
            this.setContentCellStyle(workbook, row, 6)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(vo.getOwnerName())).orElse("--"));// 任务负责人-用户名
            this.setContentCellStyle(workbook, row, 7)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(vo.getOwnerRemark())).orElse("--"));// 任务负责人-备注
            this.setContentCellStyle(workbook, row, 8)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(vo.getDomain())).orElse("--"));// 任务负责人-归属边界
            this.setContentCellStyle(workbook, row, 9)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(vo.getDepartment())).orElse("--"));// 任务负责人-归属领域

            // 继续填充其它列
            this.setContentCellStyle(workbook, row, 10)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(vo.getLabels())).orElse("--"));// 标签
            this.setContentCellStyle(workbook, row, 11)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(vo.getIssue_type())).orElse("--"));// 任务类型
            this.setContentCellStyle(workbook, row, 12)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(vo.getSig())).orElse("--"));// sig组
            this.setContentCellStyle(workbook, row, 13)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(vo.getMilestone())).orElse("--"));// 里程碑
            this.setContentCellStyle(workbook, row, 14)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(vo.getCreated_at())).orElse("--"));// 创建时间
        }
    }

    /**
     * 发布情况概览导出
     * @param queryModel
     * @param userId
     * @return
     */
    public byte[] exportPlatformCveOrBugfixSumList(PlatformBoardQueryModel queryModel, String userId) {
        // 验证时间范围
        MultiResponse timeRangeValidationResponse = platformboardDelegate.validateTimeRange(queryModel);
        if (timeRangeValidationResponse != null) {
            return null;
        }

        // 查询评审单数据
        List<ReviewInfoModel> reviewInfoModelList = platformBoardOperation.queryReviewLst(queryModel.getCreateTimeStart(), queryModel.getCreateTimeEnd());
        if (reviewInfoModelList.isEmpty()) {
            return null;
        }

        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            Workbook workbook = new XSSFWorkbook();
            Sheet sumSheet = workbook.createSheet("cve发布统计");
            Sheet listSheet = workbook.createSheet("bugfix发布统计");

            CompletableFuture<Void> one  = CompletableFuture.runAsync(() -> {
                Map<String, Object> result = platformboardDelegate.queryPlatformCveOrBugfixSumListResult("cve", reviewInfoModelList);
                setPlatformCveOrBugfixSumListSheet(workbook, sumSheet, result);
            });
            CompletableFuture<Void> two  = CompletableFuture.runAsync(() -> {
                Map<String, Object> result = platformboardDelegate.queryPlatformCveOrBugfixSumListResult("bugfix", reviewInfoModelList);
                setPlatformCveOrBugfixSumListSheet(workbook, listSheet, result);
            });

            CompletableFuture<Void> all = CompletableFuture.allOf(one, two);
            all.join();

            workbook.write(bos);
            workbook.close();
            return bos.toByteArray();
        } catch (IOException e) {
            return new byte[0];
        }
    }

    // 发布情况概览导出
    public void setPlatformCveOrBugfixSumListSheet(Workbook workbook, Sheet sheet, Map<String, Object> result) {
        List<String> headerList = (List<String>)result.get("header");
        List<LinkedHashMap<String, Object>> rowsList = (List<LinkedHashMap<String, Object>>)result.get("rows");
        int rowIndex = 0;
        // 表头
        List<String> tableName = new ArrayList<>(Collections.singletonList("update版本"));
        tableName.addAll(headerList);
        Row row = sheet.createRow(rowIndex++);
        for (int i = 0; i < tableName.size(); i++) {
            sheet.setColumnWidth(i, 28 * 256);
            Cell cell = row.createCell(i);
            cell.setCellValue(tableName.get(i));
            setCellStyle(workbook, cell);
        }
        for (LinkedHashMap<String, Object> objectMap : rowsList) {
            row = sheet.createRow(rowIndex++);
            Object updateDateName = objectMap.get("updateDateName");
            this.setContentCellStyle(workbook, row, 0)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(String.valueOf(updateDateName))).orElse("--"));

            List<Long> values = (List<Long>)objectMap.get("values");
            for (int i = 0; i < values.size(); i++) {
                Object value = values.get(i);
                this.setContentCellStyle(workbook, row, i + 1)
                        .setCellValue(Optional.ofNullable(CSVInjection.transData(String.valueOf(value))).orElse("--"));
            }
        }
    }

    /**
     * 高危漏洞修复概览导出
     * @param queryModel
     * @param userId
     * @return
     */
    public byte[] exportBugFixesList(PlatformBoardQueryModel queryModel, String userId) {
        MultiResponse timeRangeValidationResponse = platformboardDelegate.validateTimeRange(queryModel);
        if (timeRangeValidationResponse != null) {
            return null;
        }

        // 查询评审单数据
        List<ReviewInfoModel> reviewInfoModelList = platformBoardOperation.queryReviewLst(queryModel.getCreateTimeStart(), queryModel.getCreateTimeEnd());
        if (reviewInfoModelList.isEmpty()) {
            return null;
        }
        // 获取所有评审单的 ID
        List<String> reviewIds = reviewInfoModelList.stream()
                .map(ReviewInfoModel::getId)
                .collect(Collectors.toList());

        // 查询所有评审单的CVE数据
        Criteria criteria = new Criteria();
        criteria.and("reviewId").in(reviewIds)
                .and("isDelete").is(0)
                .and("type").is("cve")
                .and("operations").is("accept")
                .and("scoreNumber").gte(7);

        Query query = new Query();
        query.addCriteria(criteria)
                .with(Sort.by(Sort.Direction.DESC, "scoreNumber"));
        List<BugFixesVo> resultList = platformBoardOperation.queryCveList(query);

        Workbook workbook = new XSSFWorkbook();
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            setBugFixesListExcelSheet(workbook, resultList);
            workbook.write(bos);
            workbook.close();
            return bos.toByteArray();
        } catch (IOException e) {
            return new byte[0];
        }
    }

    // 高危漏洞修复概览导出
    public void setBugFixesListExcelSheet(Workbook workbook, List<BugFixesVo> resultList) {
        Sheet sheet = workbook.createSheet("高危漏洞修复概览");
        int rowIndex = 0;
        // 表头
        List<String> tableName = new ArrayList<>(Arrays.asList("名称", "软件包", "CVSS评分"));
        Row row = sheet.createRow(rowIndex++);
        for (int i = 0; i < tableName.size(); i++) {
            sheet.setColumnWidth(i, 28 * 256);
            Cell cell = row.createCell(i);
            cell.setCellValue(tableName.get(i));
            setCellStyle(workbook, cell);
        }
        for (BugFixesVo model : resultList) {
            row = sheet.createRow(rowIndex++);
            this.setContentCellStyle(workbook, row, 0)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(model.getIssueTitle())).orElse("--"));// 名称
            this.setContentCellStyle(workbook, row, 1)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(model.getSoftware())).orElse("--"));// 软件包
            this.setContentCellStyle(workbook, row, 2)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(String.valueOf(model.getScoreNumber()))).orElse("--"));// CVSS评分
        }
    }

    /**
     * 缺陷修复各sig占比导出
     * @param queryModel
     * @param userId
     * @return
     */
    public byte[] exportSigProportionList(PlatformBoardQueryModel queryModel, String userId) {
        // 验证时间范围
        MultiResponse timeRangeValidationResponse = platformboardDelegate.validateTimeRange(queryModel);
        if (timeRangeValidationResponse != null) {
            return null;
        }

        // 查询评审单数据
        List<ReviewInfoModel> reviewInfoModelList = platformBoardOperation.queryReviewLst(queryModel.getCreateTimeStart(), queryModel.getCreateTimeEnd());
        if (reviewInfoModelList.isEmpty()) {
            return null;
        }

        List<String> reviewIds = reviewInfoModelList.stream()
                .map(ReviewInfoModel::getId)
                .collect(Collectors.toList());
        Set<String> sigNameSet = platformBoardOperation.queryAllCveAndBugfixSigNameSet(reviewIds);
        if (sigNameSet.isEmpty()) {
            return null;
        }

        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            Workbook workbook = new XSSFWorkbook();
            Sheet sumSheet = workbook.createSheet("缺陷修复各sig占比");

            Map<String, Object> result = platformboardDelegate.querySigProportionListResult(reviewInfoModelList, reviewIds, sigNameSet);
            setSigProportionListSheet(workbook, sumSheet, result);

            workbook.write(bos);
            workbook.close();
            return bos.toByteArray();
        } catch (IOException e) {
            return new byte[0];
        }
    }

    // 缺陷修复各sig占比导出
    public void setSigProportionListSheet(Workbook workbook, Sheet sheet, Map<String, Object> result) {
        List<String> headerList = (List<String>)result.get("header");
        List<LinkedHashMap<String, Object>> rowsList = (List<LinkedHashMap<String, Object>>)result.get("rows");
        int rowIndex = 0;
        // 表头
        List<String> tableName = new ArrayList<>(Collections.singletonList("sig"));
        tableName.addAll(headerList);
        Row row = sheet.createRow(rowIndex++);
        for (int i = 0; i < tableName.size(); i++) {
            sheet.setColumnWidth(i, 28 * 256);
            Cell cell = row.createCell(i);
            cell.setCellValue(tableName.get(i));
            setCellStyle(workbook, cell);
        }
        for (LinkedHashMap<String, Object> objectMap : rowsList) {
            row = sheet.createRow(rowIndex++);
            Object updateDateName = objectMap.get("updateDateName");
            this.setContentCellStyle(workbook, row, 0)
                    .setCellValue(Optional.ofNullable(CSVInjection.transData(String.valueOf(updateDateName))).orElse("--"));

            List<Long> values = (List<Long>)objectMap.get("values");
            for (int i = 0; i < values.size(); i++) {
                Object value = values.get(i);
                this.setContentCellStyle(workbook, row, i + 1)
                        .setCellValue(Optional.ofNullable(CSVInjection.transData(String.valueOf(value))).orElse("--"));
            }
        }
    }

    /**
     * issue责任人管理导出
     * @return Resource
     */
    public byte[] exportIssueOwnerManagerList() {
        HSSFWorkbook workbook = new HSSFWorkbook();
        // 创建工作表并命名
        Sheet sheet = workbook.createSheet("issue责任人管理");
        int rowIndex = 0;
        // 表头
        List<String> tableName = Arrays.asList("唯一标识", "用户名", "备注", "所属边界", "所属领域");
        Row row = sheet.createRow(rowIndex++);
        for (int i = 0; i < tableName.size(); i++) {
            sheet.setColumnWidth(i, 28 * 256);
            Cell cell = row.createCell(i);
            cell.setCellValue(tableName.get(i));
            setCellStyle(workbook, cell);
        }
        // 查询数据
        Criteria criteria = Criteria.where("delFlag").is(YesOrNoEnum.NO.getCode());
        Query query = new Query(criteria).with(Sort.by(Sort.Direction.DESC, "createTime"));
        List<LtsIssueOwnerModel> ownerList = ltsConfigOperation.queryLtsIssueOwner(query);
        if (CollectionUtils.isNotEmpty(ownerList)) {
            for (LtsIssueOwnerModel ownerModel : ownerList) {
                row = sheet.createRow(rowIndex++);
                Cell cell = row.createCell(0);
                cell.setCellValue(StringUtils.isNotBlank(ownerModel.getOwnerLogin()) ?
                    ownerModel.getOwnerLogin() : "");
                cell = row.createCell(1);
                cell.setCellValue(StringUtils.isNotBlank(ownerModel.getOwnerName()) ?
                    ownerModel.getOwnerName() : "");
                cell = row.createCell(2);
                cell.setCellValue(StringUtils.isNotBlank(ownerModel.getOwnerRemark()) ?
                    ownerModel.getOwnerRemark() : "");
                cell = row.createCell(3);
                cell.setCellValue(StringUtils.isNotBlank(ownerModel.getDomain()) ?
                    ownerModel.getDomain() : "");
                cell = row.createCell(4);
                cell.setCellValue(StringUtils.isNotBlank(ownerModel.getDepartment()) ?
                    ownerModel.getDepartment() : "");
            }
        }
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            workbook.write(bos);
            return bos.toByteArray();
        } catch (IOException e) {
            return new byte[0];
        }
    }
}
