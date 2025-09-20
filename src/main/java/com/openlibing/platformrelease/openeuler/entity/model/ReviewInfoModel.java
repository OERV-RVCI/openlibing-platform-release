package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

public class ReviewInfoModel   {
  @JsonProperty("id")
  @NotBlank(message = "id不能为空", groups = {CommonGroups.updateData.class})
  private String id = null;

  @JsonProperty("versionType")
  private String versionType = null;

  @JsonProperty("versionName")
  private String versionName = null;

  @JsonProperty("planIssue")
  private String planIssue = null;

  @JsonProperty("publishPath")
  private String publishPath = null;

  @JsonProperty("testReport")
  private String testReport = null;

  @JsonProperty("reviewType")
  private String reviewType = null;

  @JsonProperty("status")
  private String status = null;

  @JsonProperty("reviewerContent")
  private String reviewerContent = null;

  @JsonProperty("mainReviewer")
  private String mainReviewer = null;

  @JsonProperty("projectId")
  private String projectId = null;

  @JsonProperty("projectName")
  private String projectName = null;

  @JsonProperty("creatorId")
  private String creatorId = null;

  @JsonProperty("creatorName")
  private String creatorName = null;

  @JsonProperty("UpdaterId")
  private String updaterId = null;

  @JsonProperty("UpdaterName")
  private String updaterName = null;

  @JsonProperty("createTime")
  private String createTime = null;

  @JsonProperty("richText")
  private String richText = null;

  @JsonProperty("deleted")
  private Integer deleted = null;

  @JsonProperty("versionNum")
  @NotBlank(message = "版本号不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
  private String versionNum = null;

  @JsonProperty("publishResult")
  private String publishResult = null;

  @JsonProperty("pageSize")
  @NotNull(message = "页大小不能为空", groups = {CommonGroups.queryData.class})
  @Min(value = 1, message = "页大小不能小于1", groups = {CommonGroups.queryData.class})
  @Max(value = 100, message = "页大小不能大于100", groups = {CommonGroups.queryData.class})
  private Integer pageSize = null;

  @JsonProperty("currentPage")
  @NotNull(message = "页码不能为空", groups = {CommonGroups.queryData.class})
  @Min(value = 1, message = "页码不能小于1", groups = {CommonGroups.queryData.class})
  @Max(value = 1000000, message = "页码不能大于1000000", groups = {CommonGroups.queryData.class})
  private Integer currentPage = null;

  @JsonProperty("sbomRef")
  private String sbomRef = null;

  @JsonProperty("sbomResult")
  private String sbomResult = null;

  @JsonProperty("milestoneName")
  private String milestoneName = null;

  @JsonProperty("isoUrl")
  private String isoUrl = null;

  @JsonProperty("decisionMaker")
  private String decisionMaker = null;

  @JsonProperty("virusScanResult")
  private String virusScanResult = null;

  @JsonProperty("binaryVulnerabilityScanResult")
  private String binaryVulnerabilityScanResult = null;

  @JsonProperty("archiveAddress")
  private String archiveAddress = null;

  @JsonProperty("warehouseAddress")
  private String warehouseAddress = null;

  @JsonProperty("binaryVulnerabilityScanDetails")
  private String binaryVulnerabilityScanDetails = null;

  @JsonProperty("verifySignatureResult")
  private String verifySignatureResult = null;

  @JsonProperty("publicityIssueAddress")
  private String publicityIssueAddress = null;

  @JsonProperty("generateSafeNoticeResultDetails")
  private String generateSafeNoticeResultDetails = null;

  @JsonProperty("releaseSafeNoticeResultDetails")
  private String releaseSafeNoticeResultDetails = null;

  @JsonProperty("sbomAddProductTask")
  private String sbomAddProductTask = null;

  @JsonProperty("sbomReleaseTask")
  private String sbomReleaseTask = null;

  @JsonProperty("sbomReleaseDetails")
  private String sbomReleaseDetails = null;

  @JsonProperty("fileArchiveDetails")
  private String fileArchiveDetails = null;

  @JsonProperty("hasTag")
  private String hasTag = null;

  @JsonProperty("tagDetails")
  private String tagDetails = null;

  @JsonProperty("versionNumSub")
  private String versionNumSub = null;

  @JsonProperty("updateDateName")
  private String updateDateName = null;

  public ReviewInfoModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public ReviewInfoModel versionType(String versionType) {
    this.versionType = versionType;
    return this;
  }

  public String getVersionType() {
    return versionType;
  }

  public void setVersionType(String versionType) {
    this.versionType = versionType;
  }

  public ReviewInfoModel versionName(String versionName) {
    this.versionName = versionName;
    return this;
  }

  public String getVersionName() {
    return versionName;
  }

  public void setVersionName(String versionName) {
    this.versionName = versionName;
  }

  public ReviewInfoModel planIssue(String planIssue) {
    this.planIssue = planIssue;
    return this;
  }

  public String getPlanIssue() {
    return planIssue;
  }

  public void setPlanIssue(String planIssue) {
    this.planIssue = planIssue;
  }

  public ReviewInfoModel publishPath(String publishPath) {
    this.publishPath = publishPath;
    return this;
  }

  public String getPublishPath() {
    return publishPath;
  }

  public void setPublishPath(String publishPath) {
    this.publishPath = publishPath;
  }

  public ReviewInfoModel testReport(String testReport) {
    this.testReport = testReport;
    return this;
  }

  public String getTestReport() {
    return testReport;
  }

  public void setTestReport(String testReport) {
    this.testReport = testReport;
  }

  public ReviewInfoModel reviewType(String reviewType) {
    this.reviewType = reviewType;
    return this;
  }

  public String getReviewType() {
    return reviewType;
  }

  public void setReviewType(String reviewType) {
    this.reviewType = reviewType;
  }

  public ReviewInfoModel status(String status) {
    this.status = status;
    return this;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public ReviewInfoModel reviewerContent(String reviewerContent) {
    this.reviewerContent = reviewerContent;
    return this;
  }

  public String getReviewerContent() {
    return reviewerContent;
  }

  public void setReviewerContent(String reviewerContent) {
    this.reviewerContent = reviewerContent;
  }

  public ReviewInfoModel mainReviewer(String mainReviewer) {
    this.mainReviewer = mainReviewer;
    return this;
  }

  public String getMainReviewer() {
    return mainReviewer;
  }

  public void setMainReviewer(String mainReviewer) {
    this.mainReviewer = mainReviewer;
  }

  public ReviewInfoModel projectId(String projectId) {
    this.projectId = projectId;
    return this;
  }

  public String getProjectId() {
    return projectId;
  }

  public void setProjectId(String projectId) {
    this.projectId = projectId;
  }

  public ReviewInfoModel projectName(String projectName) {
    this.projectName = projectName;
    return this;
  }

  public String getProjectName() {
    return projectName;
  }

  public void setProjectName(String projectName) {
    this.projectName = projectName;
  }

  public ReviewInfoModel creatorId(String creatorId) {
    this.creatorId = creatorId;
    return this;
  }

  public String getCreatorId() {
    return creatorId;
  }

  public void setCreatorId(String creatorId) {
    this.creatorId = creatorId;
  }

  public ReviewInfoModel creatorName(String creatorName) {
    this.creatorName = creatorName;
    return this;
  }

  public String getCreatorName() {
    return creatorName;
  }

  public void setCreatorName(String creatorName) {
    this.creatorName = creatorName;
  }

  public ReviewInfoModel updaterId(String updaterId) {
    this.updaterId = updaterId;
    return this;
  }

  public String getUpdaterId() {
    return updaterId;
  }

  public void setUpdaterId(String updaterId) {
    this.updaterId = updaterId;
  }

  public ReviewInfoModel updaterName(String updaterName) {
    this.updaterName = updaterName;
    return this;
  }

  public String getUpdaterName() {
    return updaterName;
  }

  public void setUpdaterName(String updaterName) {
    this.updaterName = updaterName;
  }

  public ReviewInfoModel createTime(String createTime) {
    this.createTime = createTime;
    return this;
  }

  public String getCreateTime() {
    return createTime;
  }

  public void setCreateTime(String createTime) {
    this.createTime = createTime;
  }

  public ReviewInfoModel richText(String richText) {
    this.richText = richText;
    return this;
  }

  public String getRichText() {
    return richText;
  }

  public void setRichText(String richText) {
    this.richText = richText;
  }

  public ReviewInfoModel deleted(Integer deleted) {
    this.deleted = deleted;
    return this;
  }

  public Integer getDeleted() {
    return deleted;
  }

  public void setDeleted(Integer deleted) {
    this.deleted = deleted;
  }

  public ReviewInfoModel versionNum(String versionNum) {
    this.versionNum = versionNum;
    return this;
  }

  public String getVersionNum() {
    return versionNum;
  }

  public void setVersionNum(String versionNum) {
    this.versionNum = versionNum;
  }

  public ReviewInfoModel publishResult(String publishResult) {
    this.publishResult = publishResult;
    return this;
  }

  public String getPublishResult() {
    return publishResult;
  }

  public void setPublishResult(String publishResult) {
    this.publishResult = publishResult;
  }

  public ReviewInfoModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public ReviewInfoModel currentPage(Integer currentPage) {
    this.currentPage = currentPage;
    return this;
  }

  public Integer getCurrentPage() {
    return currentPage;
  }

  public void setCurrentPage(Integer currentPage) {
    this.currentPage = currentPage;
  }

  public ReviewInfoModel sbomRef(String sbomRef) {
    this.sbomRef = sbomRef;
    return this;
  }

  public String getSbomRef() {
    return sbomRef;
  }

  public void setSbomRef(String sbomRef) {
    this.sbomRef = sbomRef;
  }

  public ReviewInfoModel sbomResult(String sbomResult) {
    this.sbomResult = sbomResult;
    return this;
  }

  public String getSbomResult() {
    return sbomResult;
  }

  public void setSbomResult(String sbomResult) {
    this.sbomResult = sbomResult;
  }

  public ReviewInfoModel milestoneName(String milestoneName) {
    this.milestoneName = milestoneName;
    return this;
  }

  public String getMilestoneName() {
    return milestoneName;
  }

  public void setMilestoneName(String milestoneName) {
    this.milestoneName = milestoneName;
  }

  public ReviewInfoModel isoUrl(String isoUrl) {
    this.isoUrl = isoUrl;
    return this;
  }

  public String getIsoUrl() {
    return isoUrl;
  }

  public void setIsoUrl(String isoUrl) {
    this.isoUrl = isoUrl;
  }

  public ReviewInfoModel decisionMaker(String decisionMaker) {
    this.decisionMaker = decisionMaker;
    return this;
  }

  public String getDecisionMaker() {
    return decisionMaker;
  }

  public void setDecisionMaker(String decisionMaker) {
    this.decisionMaker = decisionMaker;
  }

  public ReviewInfoModel virusScanResult(String virusScanResult) {
    this.virusScanResult = virusScanResult;
    return this;
  }

  public String getVirusScanResult() {
    return virusScanResult;
  }

  public void setVirusScanResult(String virusScanResult) {
    this.virusScanResult = virusScanResult;
  }

  public ReviewInfoModel binaryVulnerabilityScanResult(String binaryVulnerabilityScanResult) {
    this.binaryVulnerabilityScanResult = binaryVulnerabilityScanResult;
    return this;
  }

  public String getBinaryVulnerabilityScanResult() {
    return binaryVulnerabilityScanResult;
  }

  public void setBinaryVulnerabilityScanResult(String binaryVulnerabilityScanResult) {
    this.binaryVulnerabilityScanResult = binaryVulnerabilityScanResult;
  }

  public ReviewInfoModel archiveAddress(String archiveAddress) {
    this.archiveAddress = archiveAddress;
    return this;
  }

  public String getArchiveAddress() {
    return archiveAddress;
  }

  public void setArchiveAddress(String archiveAddress) {
    this.archiveAddress = archiveAddress;
  }

  public ReviewInfoModel warehouseAddress(String warehouseAddress) {
    this.warehouseAddress = warehouseAddress;
    return this;
  }

  public String getWarehouseAddress() {
    return warehouseAddress;
  }

  public void setWarehouseAddress(String warehouseAddress) {
    this.warehouseAddress = warehouseAddress;
  }

  public ReviewInfoModel binaryVulnerabilityScanDetails(String binaryVulnerabilityScanDetails) {
    this.binaryVulnerabilityScanDetails = binaryVulnerabilityScanDetails;
    return this;
  }

  public String getBinaryVulnerabilityScanDetails() {
    return binaryVulnerabilityScanDetails;
  }

  public void setBinaryVulnerabilityScanDetails(String binaryVulnerabilityScanDetails) {
    this.binaryVulnerabilityScanDetails = binaryVulnerabilityScanDetails;
  }

  public ReviewInfoModel verifySignatureResult(String verifySignatureResult) {
    this.verifySignatureResult = verifySignatureResult;
    return this;
  }

  public String getVerifySignatureResult() {
    return verifySignatureResult;
  }

  public void setVerifySignatureResult(String verifySignatureResult) {
    this.verifySignatureResult = verifySignatureResult;
  }

  public ReviewInfoModel publicityIssueAddress(String publicityIssueAddress) {
    this.publicityIssueAddress = publicityIssueAddress;
    return this;
  }

  public String getPublicityIssueAddress() {
    return publicityIssueAddress;
  }

  public void setPublicityIssueAddress(String publicityIssueAddress) {
    this.publicityIssueAddress = publicityIssueAddress;
  }

  public ReviewInfoModel generateSafeNoticeResultDetails(String generateSafeNoticeResultDetails) {
    this.generateSafeNoticeResultDetails = generateSafeNoticeResultDetails;
    return this;
  }

  public String getGenerateSafeNoticeResultDetails() {
    return generateSafeNoticeResultDetails;
  }

  public void setGenerateSafeNoticeResultDetails(String generateSafeNoticeResultDetails) {
    this.generateSafeNoticeResultDetails = generateSafeNoticeResultDetails;
  }

  public ReviewInfoModel releaseSafeNoticeResultDetails(String releaseSafeNoticeResultDetails) {
    this.releaseSafeNoticeResultDetails = releaseSafeNoticeResultDetails;
    return this;
  }

  public String getReleaseSafeNoticeResultDetails() {
    return releaseSafeNoticeResultDetails;
  }

  public void setReleaseSafeNoticeResultDetails(String releaseSafeNoticeResultDetails) {
    this.releaseSafeNoticeResultDetails = releaseSafeNoticeResultDetails;
  }

  public ReviewInfoModel sbomAddProductTask(String sbomAddProductTask) {
    this.sbomAddProductTask = sbomAddProductTask;
    return this;
  }

  public String getSbomAddProductTask() {
    return sbomAddProductTask;
  }

  public void setSbomAddProductTask(String sbomAddProductTask) {
    this.sbomAddProductTask = sbomAddProductTask;
  }

  public ReviewInfoModel sbomReleaseTask(String sbomReleaseTask) {
    this.sbomReleaseTask = sbomReleaseTask;
    return this;
  }

  public String getSbomReleaseTask() {
    return sbomReleaseTask;
  }

  public void setSbomReleaseTask(String sbomReleaseTask) {
    this.sbomReleaseTask = sbomReleaseTask;
  }

  public ReviewInfoModel sbomReleaseDetails(String sbomReleaseDetails) {
    this.sbomReleaseDetails = sbomReleaseDetails;
    return this;
  }

  public String getSbomReleaseDetails() {
    return sbomReleaseDetails;
  }

  public void setSbomReleaseDetails(String sbomReleaseDetails) {
    this.sbomReleaseDetails = sbomReleaseDetails;
  }

  public ReviewInfoModel fileArchiveDetails(String fileArchiveDetails) {
    this.fileArchiveDetails = fileArchiveDetails;
    return this;
  }

  public String getFileArchiveDetails() {
    return fileArchiveDetails;
  }

  public void setFileArchiveDetails(String fileArchiveDetails) {
    this.fileArchiveDetails = fileArchiveDetails;
  }

  public ReviewInfoModel hasTag(String hasTag) {
    this.hasTag = hasTag;
    return this;
  }

  public String getHasTag() {
    return hasTag;
  }

  public void setHasTag(String hasTag) {
    this.hasTag = hasTag;
  }

  public ReviewInfoModel tagDetails(String tagDetails) {
    this.tagDetails = tagDetails;
    return this;
  }

  public String getTagDetails() {
    return tagDetails;
  }

  public void setTagDetails(String tagDetails) {
    this.tagDetails = tagDetails;
  }

  public ReviewInfoModel versionNumSub(String versionNumSub) {
    this.versionNumSub = versionNumSub;
    return this;
  }

  public String getVersionNumSub() {
    return versionNumSub;
  }

  public void setVersionNumSub(String versionNumSub) {
    this.versionNumSub = versionNumSub;
  }

  public ReviewInfoModel updateDateName(String updateDateName) {
    this.updateDateName = updateDateName;
    return this;
  }

  public String getUpdateDateName() {
    return updateDateName;
  }

  public void setUpdateDateName(String updateDateName) {
    this.updateDateName = updateDateName;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ReviewInfoModel reviewInfoModel = (ReviewInfoModel) o;
    return Objects.equals(this.id, reviewInfoModel.id) &&
        Objects.equals(this.versionType, reviewInfoModel.versionType) &&
        Objects.equals(this.versionName, reviewInfoModel.versionName) &&
        Objects.equals(this.planIssue, reviewInfoModel.planIssue) &&
        Objects.equals(this.publishPath, reviewInfoModel.publishPath) &&
        Objects.equals(this.testReport, reviewInfoModel.testReport) &&
        Objects.equals(this.reviewType, reviewInfoModel.reviewType) &&
        Objects.equals(this.status, reviewInfoModel.status) &&
        Objects.equals(this.reviewerContent, reviewInfoModel.reviewerContent) &&
        Objects.equals(this.mainReviewer, reviewInfoModel.mainReviewer) &&
        Objects.equals(this.projectId, reviewInfoModel.projectId) &&
        Objects.equals(this.projectName, reviewInfoModel.projectName) &&
        Objects.equals(this.creatorId, reviewInfoModel.creatorId) &&
        Objects.equals(this.creatorName, reviewInfoModel.creatorName) &&
        Objects.equals(this.updaterId, reviewInfoModel.updaterId) &&
        Objects.equals(this.updaterName, reviewInfoModel.updaterName) &&
        Objects.equals(this.createTime, reviewInfoModel.createTime) &&
        Objects.equals(this.richText, reviewInfoModel.richText) &&
        Objects.equals(this.deleted, reviewInfoModel.deleted) &&
        Objects.equals(this.versionNum, reviewInfoModel.versionNum) &&
        Objects.equals(this.publishResult, reviewInfoModel.publishResult) &&
        Objects.equals(this.pageSize, reviewInfoModel.pageSize) &&
        Objects.equals(this.currentPage, reviewInfoModel.currentPage) &&
        Objects.equals(this.sbomRef, reviewInfoModel.sbomRef) &&
        Objects.equals(this.sbomResult, reviewInfoModel.sbomResult) &&
        Objects.equals(this.milestoneName, reviewInfoModel.milestoneName) &&
        Objects.equals(this.isoUrl, reviewInfoModel.isoUrl) &&
        Objects.equals(this.decisionMaker, reviewInfoModel.decisionMaker) &&
        Objects.equals(this.virusScanResult, reviewInfoModel.virusScanResult) &&
        Objects.equals(this.binaryVulnerabilityScanResult, reviewInfoModel.binaryVulnerabilityScanResult) &&
        Objects.equals(this.archiveAddress, reviewInfoModel.archiveAddress) &&
        Objects.equals(this.warehouseAddress, reviewInfoModel.warehouseAddress) &&
        Objects.equals(this.binaryVulnerabilityScanDetails, reviewInfoModel.binaryVulnerabilityScanDetails) &&
        Objects.equals(this.verifySignatureResult, reviewInfoModel.verifySignatureResult) &&
        Objects.equals(this.publicityIssueAddress, reviewInfoModel.publicityIssueAddress) &&
        Objects.equals(this.generateSafeNoticeResultDetails, reviewInfoModel.generateSafeNoticeResultDetails) &&
        Objects.equals(this.releaseSafeNoticeResultDetails, reviewInfoModel.releaseSafeNoticeResultDetails) &&
        Objects.equals(this.sbomAddProductTask, reviewInfoModel.sbomAddProductTask) &&
        Objects.equals(this.sbomReleaseTask, reviewInfoModel.sbomReleaseTask) &&
        Objects.equals(this.sbomReleaseDetails, reviewInfoModel.sbomReleaseDetails) &&
        Objects.equals(this.fileArchiveDetails, reviewInfoModel.fileArchiveDetails) &&
        Objects.equals(this.hasTag, reviewInfoModel.hasTag) &&
        Objects.equals(this.tagDetails, reviewInfoModel.tagDetails) &&
        Objects.equals(this.versionNumSub, reviewInfoModel.versionNumSub) &&
        Objects.equals(this.updateDateName, reviewInfoModel.updateDateName);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, versionType, versionName, planIssue, publishPath, testReport, reviewType, status, reviewerContent, mainReviewer, projectId, projectName, creatorId, creatorName, updaterId, updaterName, createTime, richText, deleted, versionNum, publishResult, pageSize, currentPage, sbomRef, sbomResult, milestoneName, isoUrl, decisionMaker, virusScanResult, binaryVulnerabilityScanResult, archiveAddress, warehouseAddress, binaryVulnerabilityScanDetails, verifySignatureResult, publicityIssueAddress, generateSafeNoticeResultDetails, releaseSafeNoticeResultDetails, sbomAddProductTask, sbomReleaseTask, sbomReleaseDetails, fileArchiveDetails, hasTag, tagDetails, versionNumSub, updateDateName);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ReviewInfoModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    versionType: ").append(toIndentedString(versionType)).append("\n");
    sb.append("    versionName: ").append(toIndentedString(versionName)).append("\n");
    sb.append("    planIssue: ").append(toIndentedString(planIssue)).append("\n");
    sb.append("    publishPath: ").append(toIndentedString(publishPath)).append("\n");
    sb.append("    testReport: ").append(toIndentedString(testReport)).append("\n");
    sb.append("    reviewType: ").append(toIndentedString(reviewType)).append("\n");
    sb.append("    status: ").append(toIndentedString(status)).append("\n");
    sb.append("    reviewerContent: ").append(toIndentedString(reviewerContent)).append("\n");
    sb.append("    mainReviewer: ").append(toIndentedString(mainReviewer)).append("\n");
    sb.append("    projectId: ").append(toIndentedString(projectId)).append("\n");
    sb.append("    projectName: ").append(toIndentedString(projectName)).append("\n");
    sb.append("    creatorId: ").append(toIndentedString(creatorId)).append("\n");
    sb.append("    creatorName: ").append(toIndentedString(creatorName)).append("\n");
    sb.append("    updaterId: ").append(toIndentedString(updaterId)).append("\n");
    sb.append("    updaterName: ").append(toIndentedString(updaterName)).append("\n");
    sb.append("    createTime: ").append(toIndentedString(createTime)).append("\n");
    sb.append("    richText: ").append(toIndentedString(richText)).append("\n");
    sb.append("    deleted: ").append(toIndentedString(deleted)).append("\n");
    sb.append("    versionNum: ").append(toIndentedString(versionNum)).append("\n");
    sb.append("    publishResult: ").append(toIndentedString(publishResult)).append("\n");
    sb.append("    pageSize: ").append(toIndentedString(pageSize)).append("\n");
    sb.append("    currentPage: ").append(toIndentedString(currentPage)).append("\n");
    sb.append("    sbomRef: ").append(toIndentedString(sbomRef)).append("\n");
    sb.append("    sbomResult: ").append(toIndentedString(sbomResult)).append("\n");
    sb.append("    milestoneName: ").append(toIndentedString(milestoneName)).append("\n");
    sb.append("    isoUrl: ").append(toIndentedString(isoUrl)).append("\n");
    sb.append("    decisionMaker: ").append(toIndentedString(decisionMaker)).append("\n");
    sb.append("    virusScanResult: ").append(toIndentedString(virusScanResult)).append("\n");
    sb.append("    binaryVulnerabilityScanResult: ").append(toIndentedString(binaryVulnerabilityScanResult)).append("\n");
    sb.append("    archiveAddress: ").append(toIndentedString(archiveAddress)).append("\n");
    sb.append("    warehouseAddress: ").append(toIndentedString(warehouseAddress)).append("\n");
    sb.append("    binaryVulnerabilityScanDetails: ").append(toIndentedString(binaryVulnerabilityScanDetails)).append("\n");
    sb.append("    verifySignatureResult: ").append(toIndentedString(verifySignatureResult)).append("\n");
    sb.append("    publicityIssueAddress: ").append(toIndentedString(publicityIssueAddress)).append("\n");
    sb.append("    generateSafeNoticeResultDetails: ").append(toIndentedString(generateSafeNoticeResultDetails)).append("\n");
    sb.append("    releaseSafeNoticeResultDetails: ").append(toIndentedString(releaseSafeNoticeResultDetails)).append("\n");
    sb.append("    sbomAddProductTask: ").append(toIndentedString(sbomAddProductTask)).append("\n");
    sb.append("    sbomReleaseTask: ").append(toIndentedString(sbomReleaseTask)).append("\n");
    sb.append("    sbomReleaseDetails: ").append(toIndentedString(sbomReleaseDetails)).append("\n");
    sb.append("    fileArchiveDetails: ").append(toIndentedString(fileArchiveDetails)).append("\n");
    sb.append("    hasTag: ").append(toIndentedString(hasTag)).append("\n");
    sb.append("    tagDetails: ").append(toIndentedString(tagDetails)).append("\n");
    sb.append("    versionNumSub: ").append(toIndentedString(versionNumSub)).append("\n");
    sb.append("    updateDateName: ").append(toIndentedString(updateDateName)).append("\n");
    sb.append("}");
    return sb.toString();
  }

  /**
   * Convert the given object to string with each line indented by 4 spaces
   * (except the first line).
   */
  private String toIndentedString(Object o) {
    if (o == null) {
      return "null";
    }
    return o.toString().replace("\n", "\n    ");
  }
}

