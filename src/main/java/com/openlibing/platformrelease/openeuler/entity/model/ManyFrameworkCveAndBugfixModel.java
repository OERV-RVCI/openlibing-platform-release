package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

public class ManyFrameworkCveAndBugfixModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("cve")
  private String cve = null;

  @JsonProperty("issueId")
  private String issueId = null;

  @JsonProperty("issueTitle")
  private String issueTitle = null;

  @JsonProperty("issueUrl")
  private String issueUrl = null;

  @JsonProperty("issuePr")
  private String issuePr = null;

  @JsonProperty("type")
  private String type = null;

  @JsonProperty("score")
  private String score = null;

  @JsonProperty("software")
  private String software = null;

  @JsonProperty("status")
  private String status = null;

  @JsonProperty("abiChange")
  private String abiChange = null;

  @JsonProperty("rpmStatus")
  private String rpmStatus = null;

  @JsonProperty("versionStatus")
  private String versionStatus = null;

  @JsonProperty("version")
  private String version = null;

  @JsonProperty("reviewId")
  private String reviewId = null;

  @JsonProperty("isDelete")
  private Integer isDelete = null;

  @JsonProperty("operations")
  private String operations = null;

  @JsonProperty("sourceType")
  private String sourceType = null;

  @JsonProperty("isGenerateNotice")
  private String isGenerateNotice = null;

  @JsonProperty("failMsg")
  private String failMsg = null;

  @JsonProperty("cveAndBugfixId")
  private String cveAndBugfixId = null;

  @JsonProperty("manyFrameworkReviewId")
  @NotBlank(message = "评审单ID不能为空")
  private String manyFrameworkReviewId = null;

  @JsonProperty("pageSize")
  @NotNull(message = "页大小不能为空")
  @Min(value = 1, message = "页大小不能小于1")
  @Max(value = 100, message = "页大小不能大于100")
  private Integer pageSize = null;

  @JsonProperty("currentPage")
  @NotNull(message = "页码不能为空")
  @Min(value = 1, message = "页码不能小于1")
  @Max(value = 1000000, message = "页码不能大于1000000")
  private Integer currentPage = null;

  @JsonProperty("sourceCodeTestName")
  private String sourceCodeTestName = null;

  public ManyFrameworkCveAndBugfixModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public ManyFrameworkCveAndBugfixModel cve(String cve) {
    this.cve = cve;
    return this;
  }

  public String getCve() {
    return cve;
  }

  public void setCve(String cve) {
    this.cve = cve;
  }

  public ManyFrameworkCveAndBugfixModel issueId(String issueId) {
    this.issueId = issueId;
    return this;
  }

  public String getIssueId() {
    return issueId;
  }

  public void setIssueId(String issueId) {
    this.issueId = issueId;
  }

  public ManyFrameworkCveAndBugfixModel issueTitle(String issueTitle) {
    this.issueTitle = issueTitle;
    return this;
  }

  public String getIssueTitle() {
    return issueTitle;
  }

  public void setIssueTitle(String issueTitle) {
    this.issueTitle = issueTitle;
  }

  public ManyFrameworkCveAndBugfixModel issueUrl(String issueUrl) {
    this.issueUrl = issueUrl;
    return this;
  }

  public String getIssueUrl() {
    return issueUrl;
  }

  public void setIssueUrl(String issueUrl) {
    this.issueUrl = issueUrl;
  }

  public ManyFrameworkCveAndBugfixModel issuePr(String issuePr) {
    this.issuePr = issuePr;
    return this;
  }

  public String getIssuePr() {
    return issuePr;
  }

  public void setIssuePr(String issuePr) {
    this.issuePr = issuePr;
  }

  public ManyFrameworkCveAndBugfixModel type(String type) {
    this.type = type;
    return this;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public ManyFrameworkCveAndBugfixModel score(String score) {
    this.score = score;
    return this;
  }

  public String getScore() {
    return score;
  }

  public void setScore(String score) {
    this.score = score;
  }

  public ManyFrameworkCveAndBugfixModel software(String software) {
    this.software = software;
    return this;
  }

  public String getSoftware() {
    return software;
  }

  public void setSoftware(String software) {
    this.software = software;
  }

  public ManyFrameworkCveAndBugfixModel status(String status) {
    this.status = status;
    return this;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public ManyFrameworkCveAndBugfixModel abiChange(String abiChange) {
    this.abiChange = abiChange;
    return this;
  }

  public String getAbiChange() {
    return abiChange;
  }

  public void setAbiChange(String abiChange) {
    this.abiChange = abiChange;
  }

  public ManyFrameworkCveAndBugfixModel rpmStatus(String rpmStatus) {
    this.rpmStatus = rpmStatus;
    return this;
  }

  public String getRpmStatus() {
    return rpmStatus;
  }

  public void setRpmStatus(String rpmStatus) {
    this.rpmStatus = rpmStatus;
  }

  public ManyFrameworkCveAndBugfixModel versionStatus(String versionStatus) {
    this.versionStatus = versionStatus;
    return this;
  }

  public String getVersionStatus() {
    return versionStatus;
  }

  public void setVersionStatus(String versionStatus) {
    this.versionStatus = versionStatus;
  }

  public ManyFrameworkCveAndBugfixModel version(String version) {
    this.version = version;
    return this;
  }

  public String getVersion() {
    return version;
  }

  public void setVersion(String version) {
    this.version = version;
  }

  public ManyFrameworkCveAndBugfixModel reviewId(String reviewId) {
    this.reviewId = reviewId;
    return this;
  }

  public String getReviewId() {
    return reviewId;
  }

  public void setReviewId(String reviewId) {
    this.reviewId = reviewId;
  }

  public ManyFrameworkCveAndBugfixModel isDelete(Integer isDelete) {
    this.isDelete = isDelete;
    return this;
  }

  public Integer getIsDelete() {
    return isDelete;
  }

  public void setIsDelete(Integer isDelete) {
    this.isDelete = isDelete;
  }

  public ManyFrameworkCveAndBugfixModel operations(String operations) {
    this.operations = operations;
    return this;
  }

  public String getOperations() {
    return operations;
  }

  public void setOperations(String operations) {
    this.operations = operations;
  }

  public ManyFrameworkCveAndBugfixModel sourceType(String sourceType) {
    this.sourceType = sourceType;
    return this;
  }

  public String getSourceType() {
    return sourceType;
  }

  public void setSourceType(String sourceType) {
    this.sourceType = sourceType;
  }

  public ManyFrameworkCveAndBugfixModel isGenerateNotice(String isGenerateNotice) {
    this.isGenerateNotice = isGenerateNotice;
    return this;
  }

  public String getIsGenerateNotice() {
    return isGenerateNotice;
  }

  public void setIsGenerateNotice(String isGenerateNotice) {
    this.isGenerateNotice = isGenerateNotice;
  }

  public ManyFrameworkCveAndBugfixModel failMsg(String failMsg) {
    this.failMsg = failMsg;
    return this;
  }

  public String getFailMsg() {
    return failMsg;
  }

  public void setFailMsg(String failMsg) {
    this.failMsg = failMsg;
  }

  public ManyFrameworkCveAndBugfixModel cveAndBugfixId(String cveAndBugfixId) {
    this.cveAndBugfixId = cveAndBugfixId;
    return this;
  }

  public String getCveAndBugfixId() {
    return cveAndBugfixId;
  }

  public void setCveAndBugfixId(String cveAndBugfixId) {
    this.cveAndBugfixId = cveAndBugfixId;
  }

  public ManyFrameworkCveAndBugfixModel manyFrameworkReviewId(String manyFrameworkReviewId) {
    this.manyFrameworkReviewId = manyFrameworkReviewId;
    return this;
  }

  public String getManyFrameworkReviewId() {
    return manyFrameworkReviewId;
  }

  public void setManyFrameworkReviewId(String manyFrameworkReviewId) {
    this.manyFrameworkReviewId = manyFrameworkReviewId;
  }

  public ManyFrameworkCveAndBugfixModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public ManyFrameworkCveAndBugfixModel currentPage(Integer currentPage) {
    this.currentPage = currentPage;
    return this;
  }

  public Integer getCurrentPage() {
    return currentPage;
  }

  public void setCurrentPage(Integer currentPage) {
    this.currentPage = currentPage;
  }

  public ManyFrameworkCveAndBugfixModel sourceCodeTestName(String sourceCodeTestName) {
    this.sourceCodeTestName = sourceCodeTestName;
    return this;
  }

  public String getSourceCodeTestName() {
    return sourceCodeTestName;
  }

  public void setSourceCodeTestName(String sourceCodeTestName) {
    this.sourceCodeTestName = sourceCodeTestName;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ManyFrameworkCveAndBugfixModel manyFrameworkCveAndBugfixModel = (ManyFrameworkCveAndBugfixModel) o;
    return Objects.equals(this.id, manyFrameworkCveAndBugfixModel.id) &&
        Objects.equals(this.cve, manyFrameworkCveAndBugfixModel.cve) &&
        Objects.equals(this.issueId, manyFrameworkCveAndBugfixModel.issueId) &&
        Objects.equals(this.issueTitle, manyFrameworkCveAndBugfixModel.issueTitle) &&
        Objects.equals(this.issueUrl, manyFrameworkCveAndBugfixModel.issueUrl) &&
        Objects.equals(this.issuePr, manyFrameworkCveAndBugfixModel.issuePr) &&
        Objects.equals(this.type, manyFrameworkCveAndBugfixModel.type) &&
        Objects.equals(this.score, manyFrameworkCveAndBugfixModel.score) &&
        Objects.equals(this.software, manyFrameworkCveAndBugfixModel.software) &&
        Objects.equals(this.status, manyFrameworkCveAndBugfixModel.status) &&
        Objects.equals(this.abiChange, manyFrameworkCveAndBugfixModel.abiChange) &&
        Objects.equals(this.rpmStatus, manyFrameworkCveAndBugfixModel.rpmStatus) &&
        Objects.equals(this.versionStatus, manyFrameworkCveAndBugfixModel.versionStatus) &&
        Objects.equals(this.version, manyFrameworkCveAndBugfixModel.version) &&
        Objects.equals(this.reviewId, manyFrameworkCveAndBugfixModel.reviewId) &&
        Objects.equals(this.isDelete, manyFrameworkCveAndBugfixModel.isDelete) &&
        Objects.equals(this.operations, manyFrameworkCveAndBugfixModel.operations) &&
        Objects.equals(this.sourceType, manyFrameworkCveAndBugfixModel.sourceType) &&
        Objects.equals(this.isGenerateNotice, manyFrameworkCveAndBugfixModel.isGenerateNotice) &&
        Objects.equals(this.failMsg, manyFrameworkCveAndBugfixModel.failMsg) &&
        Objects.equals(this.cveAndBugfixId, manyFrameworkCveAndBugfixModel.cveAndBugfixId) &&
        Objects.equals(this.manyFrameworkReviewId, manyFrameworkCveAndBugfixModel.manyFrameworkReviewId) &&
        Objects.equals(this.pageSize, manyFrameworkCveAndBugfixModel.pageSize) &&
        Objects.equals(this.currentPage, manyFrameworkCveAndBugfixModel.currentPage) &&
        Objects.equals(this.sourceCodeTestName, manyFrameworkCveAndBugfixModel.sourceCodeTestName);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, cve, issueId, issueTitle, issueUrl, issuePr, type, score, software, status, abiChange, rpmStatus, versionStatus, version, reviewId, isDelete, operations, sourceType, isGenerateNotice, failMsg, cveAndBugfixId, manyFrameworkReviewId, pageSize, currentPage, sourceCodeTestName);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ManyFrameworkCveAndBugfixModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    cve: ").append(toIndentedString(cve)).append("\n");
    sb.append("    issueId: ").append(toIndentedString(issueId)).append("\n");
    sb.append("    issueTitle: ").append(toIndentedString(issueTitle)).append("\n");
    sb.append("    issueUrl: ").append(toIndentedString(issueUrl)).append("\n");
    sb.append("    issuePr: ").append(toIndentedString(issuePr)).append("\n");
    sb.append("    type: ").append(toIndentedString(type)).append("\n");
    sb.append("    score: ").append(toIndentedString(score)).append("\n");
    sb.append("    software: ").append(toIndentedString(software)).append("\n");
    sb.append("    status: ").append(toIndentedString(status)).append("\n");
    sb.append("    abiChange: ").append(toIndentedString(abiChange)).append("\n");
    sb.append("    rpmStatus: ").append(toIndentedString(rpmStatus)).append("\n");
    sb.append("    versionStatus: ").append(toIndentedString(versionStatus)).append("\n");
    sb.append("    version: ").append(toIndentedString(version)).append("\n");
    sb.append("    reviewId: ").append(toIndentedString(reviewId)).append("\n");
    sb.append("    isDelete: ").append(toIndentedString(isDelete)).append("\n");
    sb.append("    operations: ").append(toIndentedString(operations)).append("\n");
    sb.append("    sourceType: ").append(toIndentedString(sourceType)).append("\n");
    sb.append("    isGenerateNotice: ").append(toIndentedString(isGenerateNotice)).append("\n");
    sb.append("    failMsg: ").append(toIndentedString(failMsg)).append("\n");
    sb.append("    cveAndBugfixId: ").append(toIndentedString(cveAndBugfixId)).append("\n");
    sb.append("    manyFrameworkReviewId: ").append(toIndentedString(manyFrameworkReviewId)).append("\n");
    sb.append("    pageSize: ").append(toIndentedString(pageSize)).append("\n");
    sb.append("    currentPage: ").append(toIndentedString(currentPage)).append("\n");
    sb.append("    sourceCodeTestName: ").append(toIndentedString(sourceCodeTestName)).append("\n");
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

