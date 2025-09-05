package com.openlibing.platformrelease.openeuler.impl;

import com.openlibing.platformrelease.common.exception.BusinessException;
import com.openlibing.platformrelease.common.utils.GiteeUtil;
import com.openlibing.platformrelease.openeuler.entity.model.*;
import com.openlibing.platformrelease.openeuler.entity.po.GiteeRepoPermissionPO;
import com.openlibing.platformrelease.openeuler.entity.po.JenkinsJobConfig;
import com.openlibing.platformrelease.openeuler.entity.po.RadiaTestPO;
import com.openlibing.platformrelease.openeuler.entity.po.ReviewMaterialPO;
import com.openlibing.platformrelease.openeuler.enums.ProjectName;
import com.openlibing.platformrelease.openeuler.enums.SundryConstantName;
import com.openlibing.platformrelease.openeuler.file.FileResponse;
import com.openlibing.platformrelease.openeuler.operation.GiteeRepoOperation;
import com.openlibing.platformrelease.openeuler.operation.OpenEulerJenkinsOperation;
import com.openlibing.platformrelease.openeuler.operation.PublishReviewOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * FileDownloadDelegateImpl
 *
 * @author jrsgxtc
 * @since 2023/3/13
 */
@Component
public class FileDownloadDelegateImpl {
    private static final Logger LOGGER = LoggerFactory.getLogger(FileDownloadDelegateImpl.class);

    @Autowired
    private PublishReviewOperation publishReviewOperation;

    @Autowired
    private OpenEulerJenkinsOperation openEulerJenkinsOperation;

    @Autowired
    private PublishreviewDelegateImpl publishreviewDelegate;

    @Autowired
    private GiteeRepoOperation giteeRepoOperation;

    @Autowired
    private ReleaseconfigurationDelegateImpl releaseconfigurationDelegate;

    /**
     * 获取模板---》填充数据---》评审详情导出
     *
     * @param reviewId 评审单id
     * @return FileResponse
     */
    public FileResponse reviewDetailDownload(String reviewId, String userId) {
        // 评审单信息
        ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
        if(releaseconfigurationDelegate.verifyPermissions(userId, reviewInfo.getProjectId())) {
            try {
                throw new BusinessException("no permission", 400);
            } catch (BusinessException e) {
                throw new RuntimeException(e);
            }
        }
        String versionNum = reviewInfo.getVersionNum();
        if (!"成功".equals(reviewInfo.getPublishResult())) {
            LOGGER.error("评审单发布未完成");
            return new FileResponse("publish file result is not success".getBytes(StandardCharsets.UTF_8),
                    versionNum + "评审详情.md");
        }
        String projectId = reviewInfo.getProjectId();
        byte[] bytes;
        if (ProjectName.OPEN_EULER.equals(projectId)) {
            bytes = buildOpenEulerReviewDetail(reviewInfo);
        } else {
            bytes = buildCommonReviewDetail(reviewInfo);
        }
        return new FileResponse(bytes, versionNum + "评审详情.md");
    }


    /**
     * 构建openEuler 版本发布公告文档内容
     *
     * @param reviewInfo 评审单信息
     * @return byte[]
     */
    public byte[] buildOpenEulerPublishBulletin(ReviewInfoModel reviewInfo) {
        String reviewId = reviewInfo.getId();
        String versionNum = reviewInfo.getVersionNum();
        String branch = versionNum.split("_")[0];
        // cve和bugfix信息
        Map<String, List<CveAndBugfixModel>> map = openEulerJenkinsOperation.queryAllCveAndBugfix(reviewId);
        Map<String, String> cveMap = getHtmlCveTable(map.get("cve"));
        Map<String, String> bugfixMap = getHtmlBugfixTable(map.get("bugfix"));
        // 测试repo的信息
        List<TestingRepoModel> repoInfos = openEulerJenkinsOperation.queryTestingRepoInfo(reviewId);
        // 版本编译构建信息
        String buildInfo = getHtmlBuildInfoTable(repoInfos, branch);
        // 发布源信息
        String repoInfo = getHtmlRepoInfoTable(repoInfos);
        String bulletinTemplate;
        try {
            // 获取模板
            bulletinTemplate = getOpenEulerBulletinTemplate();
        } catch (BusinessException e) {
            return e.getErrorMessage().getBytes();
        }
        JenkinsJobConfig jenkinsJobConfigCve = openEulerJenkinsOperation.queryJobConfigByJobName("release-email-url-prefix");
        JenkinsJobConfig jenkinsJobConfigRepo = openEulerJenkinsOperation.queryJobConfigByJobName("openeuler-transfer-test-email");
        JenkinsJobConfig jenkinsJobConfigMajun = openEulerJenkinsOperation.queryJobConfigByJobName("majun-url-prefix");
        return bulletinTemplate.replace("{versionNum}", versionNum)
                .replace("{branch}", branch)
                .replace("{cveSize}", cveMap.get("size"))
                .replace("{bugfixSize}", bugfixMap.get("size"))
                .replace("{cveList}", cveMap.get("cveList"))
                .replace("{bugfixList}", bugfixMap.get("bugfixList"))
                .replace("{buildInfoList}", buildInfo)
                .replace("{repoList}", repoInfo)
                .replace("{openeulerUrlPrefix}", jenkinsJobConfigCve.getJenkinsUrl())
                .replace("{repoUrlPrefix}", jenkinsJobConfigRepo.getJenkinsUrl())
                .replace("{majunUrlPrefix}", jenkinsJobConfigMajun.getJenkinsUrl())
                .getBytes(StandardCharsets.UTF_8);
    }

    /**
     * 构造repo发布源信息表--html
     *
     * @param repoInfos repo源
     * @return String
     */
    private String getHtmlRepoInfoTable(List<TestingRepoModel> repoInfos) {
        if (CollectionUtils.isEmpty(repoInfos)) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (TestingRepoModel repoInfo : repoInfos) {
            String repoUrl = repoInfo.getRepoUrl();
            int start = repoUrl.indexOf("openEuler");
            int end = repoUrl.indexOf("update");
            String publishUrl = GiteeUtil.getPublicNetworkAddress(SundryConstantName.OPENEULER_REPO_KEY)
                    + repoUrl.substring(start, end)
                    + "update/";
            sb.append("<a href=").append(publishUrl).append(" target=\"_blank\">").append(publishUrl).append("</a>\n");
        }
        return sb.toString();
    }

    /**
     * 构造repo构建信息表--html
     *
     * @param repoInfos repo源
     * @param branch    分支
     * @return String
     */
    private String getHtmlBuildInfoTable(List<TestingRepoModel> repoInfos, String branch) {
        if (CollectionUtils.isEmpty(repoInfos)) {
            return "";
        }
        String versionInfo = branch.replace("-", ":");
        final String url = GiteeUtil.getPublicNetworkAddress(SundryConstantName.BUILD_OPENEULER_KEY)
                + "project/show/{versionInfo}";
        String standardInfo = url.replace("{versionInfo}", versionInfo);
        String epolInfo = url.replace("{versionInfo}", versionInfo + ":Epol");
        boolean isExist = false;
        for (TestingRepoModel repoInfo : repoInfos) {
            if ("epol".equalsIgnoreCase(repoInfo.getRepoType())) {
                isExist = true;
                break;
            }
        }
        StringBuilder sb = new StringBuilder();
        sb.append("<a href=").append(standardInfo).append(" target=\"_blank\">").append(standardInfo).append("</a>\n");
        if (isExist) {
            sb.append("<a href=").append(epolInfo).append(" target=\"_blank\">").append(epolInfo).append("</a>\n");
        }
        return sb.toString();
    }

    /**
     * 构造bugfix信息表--html
     *
     * @param bugfixModels bugfix信息
     * @return bugfix信息表
     */
    private Map<String, String> getHtmlBugfixTable(List<CveAndBugfixModel> bugfixModels) {
        Map<String, String> map = new HashMap<>();
        if (CollectionUtils.isEmpty(bugfixModels)) {
            map.put("size", "0");
            map.put("bugfixList", "");
            return map;
        }
        StringBuilder sb = new StringBuilder();
        for (CveAndBugfixModel bugfixModel : bugfixModels) {
            sb.append("<tr>\n");
            sb.append("<td>").append(bugfixModel.getIssueTitle()).append("</td>\n");
            sb.append("<td>").append(bugfixModel.getSoftware()).append("</td>\n");
            sb.append("</tr>\n");
        }
        map.put("size", String.valueOf(bugfixModels.size()));
        map.put("bugfixList", sb.toString());
        return map;
    }

    /**
     * 构造cve信息表--html
     *
     * @param cveModels cve信息
     * @return cve信息表
     */
    private Map<String, String> getHtmlCveTable(List<CveAndBugfixModel> cveModels) {
        Map<String, String> map = new HashMap<>();
        if (CollectionUtils.isEmpty(cveModels)) {
            map.put("size", "0");
            map.put("cveList", "");
            return map;
        }
        StringBuilder sb = new StringBuilder();
        for (CveAndBugfixModel cveModel : cveModels) {
            sb.append("<tr>\n");
            sb.append("<td>").append(cveModel.getIssueTitle()).append("</td>\n");
            sb.append("<td>").append(cveModel.getSoftware()).append("</td>\n");
            sb.append("<td>").append(cveModel.getScore()).append("</td>\n");
            sb.append("</tr>\n");
        }
        map.put("size", String.valueOf(cveModels.size()));
        map.put("cveList", sb.toString());
        return map;
    }

    /**
     * 构建openGauss/mindSpore markdown发布评审详情文档内容
     *
     * @param reviewInfo 评审单信息
     * @return byte[]
     */
    private byte[] buildCommonReviewDetail(ReviewInfoModel reviewInfo) {
        String reviewId = reviewInfo.getId();
        String versionNum = reviewInfo.getVersionNum();
        String creatorName = reviewInfo.getCreatorName();
        String mainReviewerId = reviewInfo.getMainReviewer();
        List<GiteeRepoPermissionPO> giteeUser = giteeRepoOperation.findGiteeById(mainReviewerId);
        List<String> list = giteeUser.stream()
                .map(GiteeRepoPermissionPO::getUserName).distinct().collect(Collectors.toList());
        // 仲裁人意见
        String reviewContent = reviewInfo.getReviewerContent();
        // 评审材料清单
        List<ReviewMaterialPO> reviewMaterials = publishReviewOperation.queryReviewMaterials(reviewId);
        String materialTable = getMarkdownMaterialTable(reviewMaterials);
        // 评审领域信息
        List<ReviewFieldInReviewModel> reviewFields = publishreviewDelegate.queryReviewFields(reviewId);
        String reviewTable = getMarkdownReviewTable(reviewFields);
        String reviewTemplate;
        try {
            // 获取模板
            reviewTemplate = getCommonReviewTemplate();
        } catch (BusinessException e) {
            return e.getErrorMessage().getBytes();
        }
        return reviewTemplate.replace("{versionNum}", versionNum)
                .replace("{creatorName}", creatorName)
                .replace("{materialList}", materialTable)
                .replace("{reviewList}", reviewTable)
                .replace("{reviewContent}", reviewContent)
                .replace("{mainReviewer}", list.get(0))
                .getBytes(StandardCharsets.UTF_8);
    }

    /**
     * 构造评审材料信息表
     *
     * @param reviewMaterials 评审材料信息
     * @return 材料信息表
     */
    private String getMarkdownMaterialTable(List<ReviewMaterialPO> reviewMaterials) {
        if (CollectionUtils.isEmpty(reviewMaterials)) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (ReviewMaterialPO item : reviewMaterials) {
            sb.append("| ").append(item.getMaterialName());
            sb.append(" | ").append(item.getMaterialUrl()).append(" |\n");
        }
        return sb.toString();
    }

    /**
     * 构建openEuler markdown发布评审详情文档内容
     *
     * @param reviewInfo 评审单信息
     * @return byte[]
     */
    public byte[] buildOpenEulerReviewDetail(ReviewInfoModel reviewInfo) {
        String reviewId = reviewInfo.getId();
        String versionNum = reviewInfo.getVersionNum();
        String creatorName = reviewInfo.getCreatorName();
        String mainReviewerId = reviewInfo.getMainReviewer();
        List<GiteeRepoPermissionPO> giteeUser = giteeRepoOperation.findGiteeById(mainReviewerId);
        List<String> list = giteeUser.stream()
                .map(GiteeRepoPermissionPO::getUserName).distinct().collect(Collectors.toList());
        // 仲裁人意见
        String reviewContent = reviewInfo.getReviewerContent();
        // cve和bugfix信息
        Map<String, List<CveAndBugfixModel>> map = openEulerJenkinsOperation.queryAllCveAndBugfix(reviewId);
        String cveTable = getMarkdownCveTable(map.get("cve"));
        String bugfixTable = getMarkdownBugfixTable(map.get("bugfix"));
        // 测试repo的信息
        List<TestingRepoModel> repoInfos = openEulerJenkinsOperation.queryTestingRepoInfo(reviewId);
        String repoTable = getMarkdownRepoTable(repoInfos);
        // radiaTest测试结果
        List<RadiaTestPO> radiaTestInfo = openEulerJenkinsOperation.queryRadiaTestResult(reviewId);
        String testTable = getMarkdownTestTable(radiaTestInfo);
        // 评审领域信息
        List<ReviewFieldInReviewModel> reviewFields = publishreviewDelegate.queryReviewFields(reviewId);
        String reviewTable = getMarkdownReviewTable(reviewFields);
        String reviewTemplate;
        try {
            // 获取模板
            reviewTemplate = getOpenEulerReviewTemplate();
        } catch (BusinessException e) {
            return e.getErrorMessage().getBytes();
        }
        return reviewTemplate.replace("{versionNum}", versionNum)
                .replace("{branch}", versionNum.split("_")[0])
                .replace("{creatorName}", creatorName)
                .replace("{cveList}", cveTable)
                .replace("{bugfixList}", bugfixTable)
                .replace("{repoList}", repoTable)
                .replace("{radiaTestList}", testTable)
                .replace("{reviewList}", reviewTable)
                .replace("{reviewContent}", reviewContent)
                .replace("{mainReviewer}", list.get(0))
                .getBytes(StandardCharsets.UTF_8);
    }

    /**
     * 构造评审领域信息表--markdown
     *
     * @param reviewFields 领域信息
     * @return 领域信息表
     */
    private String getMarkdownReviewTable(List<ReviewFieldInReviewModel> reviewFields) {
        if (CollectionUtils.isEmpty(reviewFields)) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (ReviewFieldInReviewModel reviewField : reviewFields) {
            sb.append("#### ").append(reviewField.getField().getFieldName()).append("\n");
            sb.append("| 评审项 | 评审结果 | 评审专家 | 专家意见 |\n");
            sb.append("| -------------| -------------| -------------| -------------|\n");
            List<ReviewFieldInReviewItemModel> reviewFieldItems = reviewField.getItems();
            for (ReviewFieldInReviewItemModel reviewFieldItem : reviewFieldItems) {
                sb.append("| ").append(reviewFieldItem.getContent());
                String status = "01".equals(reviewFieldItem.getStatus()) ? "通过" : "不涉及";
                sb.append(" | ").append(status);
                List<String> userNames = reviewFieldItem.getComment().stream()
                        .map(ReviewCommentModel::getUserName).collect(Collectors.toList());
                List<String> comments = reviewFieldItem.getComment().stream()
                        .map(ReviewCommentModel::getComment).collect(Collectors.toList());
                sb.append(" | ").append(String.join("；", userNames));
                sb.append(" | ").append(String.join("；", comments)).append(" |\n");
            }
        }
        return sb.toString();
    }

    /**
     * 构造radiaTest信息表--markdown
     *
     * @param radiaTests 测试信息
     * @return 测试信息表
     */
    private String getMarkdownTestTable(List<RadiaTestPO> radiaTests) {
        if (CollectionUtils.isEmpty(radiaTests)) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (RadiaTestPO item : radiaTests) {
            sb.append("| ").append(item.getTestType());
            sb.append(" | ").append(item.getTestResultUrl()).append(" |\n");
        }
        return sb.toString();
    }

    /**
     * 构造repo源信息表--markdown
     *
     * @param repoInfos repo源信息
     * @return repo源信息表
     */
    private String getMarkdownRepoTable(List<TestingRepoModel> repoInfos) {
        StringBuilder sb = new StringBuilder();
        for (TestingRepoModel repoInfo : repoInfos) {
            sb.append("| ").append(repoInfo.getRepoType());
            sb.append(" | ").append(repoInfo.getRepoUrl()).append(" |\n");
        }
        return sb.toString();
    }

    /**
     * 构造bugfix信息表--markdown
     *
     * @param bugfixModels bugfix信息
     * @return bugfix信息表
     */
    private String getMarkdownBugfixTable(List<CveAndBugfixModel> bugfixModels) {
        if (CollectionUtils.isEmpty(bugfixModels)) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (CveAndBugfixModel bugfixModel : bugfixModels) {
            sb.append("| ").append(bugfixModel.getIssueTitle());
            sb.append(" | ").append(bugfixModel.getIssueId());
            sb.append(" | ").append(bugfixModel.getSoftware());
            sb.append(" | ").append(bugfixModel.getStatus());
            sb.append(" | ").append(StringUtils.isEmpty(bugfixModel.getVersionStatus())
                    ? "-" : bugfixModel.getVersionStatus());
            sb.append(" | ").append(SundryConstantName.CVE_OPERATIONS_ACCEPT
                    .equals(bugfixModel.getOperations()) ? "已接受" : "已拒绝").append(" |\n");
        }
        return sb.toString();
    }

    /**
     * 构造cve信息表--markdown
     *
     * @param cveModels cve信息
     * @return cve信息表
     */
    private String getMarkdownCveTable(List<CveAndBugfixModel> cveModels) {
        if (CollectionUtils.isEmpty(cveModels)) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (CveAndBugfixModel cveModel : cveModels) {
            sb.append("| ").append(cveModel.getIssueTitle());
            sb.append(" | ").append(cveModel.getIssueId());
            sb.append(" | ").append(cveModel.getScore());
            sb.append(" | ").append(cveModel.getSoftware());
            sb.append(" | ").append(cveModel.getAbiChange());
            sb.append(" | ").append(cveModel.getStatus());
            sb.append(" | ").append(StringUtils.isEmpty(cveModel.getVersionStatus())
                    ? "-" : cveModel.getVersionStatus());
            sb.append(" | ").append(SundryConstantName.CVE_OPERATIONS_ACCEPT
                    .equals(cveModel.getOperations()) ? "已接受" : "已拒绝").append(" |\n");
        }
        return sb.toString();
    }

    /**
     * 获取公共发布评审模板
     *
     * @return String
     * @throws BusinessException
     */
    private String getCommonReviewTemplate() throws BusinessException {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             InputStream is = this.getClass().getResourceAsStream("/template/commonReviewTemplate.md")) {

            byte[] buffer = new byte[1024];
            int len;
            while ((len = is.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
            return out.toString();
        } catch (IOException e) {
            throw new BusinessException("模板文件缺失", 400);
        }
    }

    /**
     * 获取openEuler发布评审模板
     *
     * @return String
     * @throws BusinessException 异常
     */
    private String getOpenEulerReviewTemplate() throws BusinessException {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             InputStream is = this.getClass().getResourceAsStream("/template/openEulerReviewTemplate.md")) {
            byte[] buffer = new byte[1024];
            int len;
            while ((len = is.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
            return out.toString();
        } catch (IOException e) {
            throw new BusinessException("模板文件缺失", 400);
        }
    }

    /**
     * 获取openEuler 版本发布公告模板（一个分支）
     *
     * @return String
     * @throws BusinessException
     */
    private String getOpenEulerBulletinTemplate() throws BusinessException {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             InputStream is = this.getClass().getResourceAsStream("/template/openEulerBulletinTemplate.html")) {
            byte[] buffer = new byte[1024];
            int len;
            while ((len = is.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
            return out.toString();
        } catch (IOException e) {
            throw new BusinessException("模板文件缺失", 400);
        }
    }
}
