package com.openlibing.platformrelease.openeuler.entity.model;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.Objects;

public class CveAndBugfixModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("cve")
  @JSONField(name = "CVE")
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

  @JsonProperty("scoreNumber")
  private BigDecimal scoreNumber = null;

  @JsonProperty("sigName")
  private String sigName = null;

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

  @JsonProperty("pageSize")
  private Integer pageSize = null;

  @JsonProperty("currentPage")
  private Integer currentPage = null;

  @JsonProperty("cveAndBugfixId")
  private String cveAndBugfixId = null;

  @JsonProperty("noticeStatus")
  private String noticeStatus = null;

  @JsonProperty("boldStatus")
  private Boolean boldStatus = null;

  @JsonProperty("sourceCodeTestName")
  private String sourceCodeTestName = null;

  public CveAndBugfixModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public CveAndBugfixModel cve(String cve) {
    this.cve = cve;
    return this;
  }

  public String getCve() {
    return cve;
  }

  public void setCve(String cve) {
    this.cve = cve;
  }

  public CveAndBugfixModel issueId(String issueId) {
    this.issueId = issueId;
    return this;
  }

  public String getIssueId() {
    return issueId;
  }

  public void setIssueId(String issueId) {
    this.issueId = issueId;
  }

  public CveAndBugfixModel issueTitle(String issueTitle) {
    this.issueTitle = issueTitle;
    return this;
  }

  public String getIssueTitle() {
    return issueTitle;
  }

  public void setIssueTitle(String issueTitle) {
    this.issueTitle = issueTitle;
  }

  public CveAndBugfixModel issueUrl(String issueUrl) {
    this.issueUrl = issueUrl;
    return this;
  }

  public String getIssueUrl() {
    return issueUrl;
  }

  public void setIssueUrl(String issueUrl) {
    this.issueUrl = issueUrl;
  }

  public CveAndBugfixModel issuePr(String issuePr) {
    this.issuePr = issuePr;
    return this;
  }

  public String getIssuePr() {
    return issuePr;
  }

  public void setIssuePr(String issuePr) {
    this.issuePr = issuePr;
  }

  public CveAndBugfixModel type(String type) {
    this.type = type;
    return this;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public CveAndBugfixModel score(String score) {
    this.score = score;
    return this;
  }

  public String getScore() {
    return score;
  }

  public void setScore(String score) {
    this.score = score;
  }

  public CveAndBugfixModel scoreNumber(BigDecimal scoreNumber) {
    this.scoreNumber = scoreNumber;
    return this;
  }

  public BigDecimal getScoreNumber() {
    return scoreNumber;
  }

  public void setScoreNumber(BigDecimal scoreNumber) {
    this.scoreNumber = scoreNumber;
  }

  public CveAndBugfixModel sigName(String sigName) {
    this.sigName = sigName;
    return this;
  }

  public String getSigName() {
    return sigName;
  }

  public void setSigName(String sigName) {
    this.sigName = sigName;
  }

  public CveAndBugfixModel software(String software) {
    this.software = software;
    return this;
  }

  public String getSoftware() {
    return software;
  }

  public void setSoftware(String software) {
    this.software = software;
  }

  public CveAndBugfixModel status(String status) {
    this.status = status;
    return this;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public CveAndBugfixModel abiChange(String abiChange) {
    this.abiChange = abiChange;
    return this;
  }

  public String getAbiChange() {
    return abiChange;
  }

  public void setAbiChange(String abiChange) {
    this.abiChange = abiChange;
  }

  public CveAndBugfixModel rpmStatus(String rpmStatus) {
    this.rpmStatus = rpmStatus;
    return this;
  }

  public String getRpmStatus() {
    return rpmStatus;
  }

  public void setRpmStatus(String rpmStatus) {
    this.rpmStatus = rpmStatus;
  }

  public CveAndBugfixModel versionStatus(String versionStatus) {
    this.versionStatus = versionStatus;
    return this;
  }

  public String getVersionStatus() {
    return versionStatus;
  }

  public void setVersionStatus(String versionStatus) {
    this.versionStatus = versionStatus;
  }

  public CveAndBugfixModel version(String version) {
    this.version = version;
    return this;
  }

  public String getVersion() {
    return version;
  }

  public void setVersion(String version) {
    this.version = version;
  }

  public CveAndBugfixModel reviewId(String reviewId) {
    this.reviewId = reviewId;
    return this;
  }

  public String getReviewId() {
    return reviewId;
  }

  public void setReviewId(String reviewId) {
    this.reviewId = reviewId;
  }

  public CveAndBugfixModel isDelete(Integer isDelete) {
    this.isDelete = isDelete;
    return this;
  }

  public Integer getIsDelete() {
    return isDelete;
  }

  public void setIsDelete(Integer isDelete) {
    this.isDelete = isDelete;
  }

  public CveAndBugfixModel operations(String operations) {
    this.operations = operations;
    return this;
  }

  public String getOperations() {
    return operations;
  }

  public void setOperations(String operations) {
    this.operations = operations;
  }

  public CveAndBugfixModel sourceType(String sourceType) {
    this.sourceType = sourceType;
    return this;
  }

  public String getSourceType() {
    return sourceType;
  }

  public void setSourceType(String sourceType) {
    this.sourceType = sourceType;
  }

  public CveAndBugfixModel isGenerateNotice(String isGenerateNotice) {
    this.isGenerateNotice = isGenerateNotice;
    return this;
  }

  public String getIsGenerateNotice() {
    return isGenerateNotice;
  }

  public void setIsGenerateNotice(String isGenerateNotice) {
    this.isGenerateNotice = isGenerateNotice;
  }

  public CveAndBugfixModel failMsg(String failMsg) {
    this.failMsg = failMsg;
    return this;
  }

  public String getFailMsg() {
    return failMsg;
  }

  public void setFailMsg(String failMsg) {
    this.failMsg = failMsg;
  }

  public CveAndBugfixModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public CveAndBugfixModel currentPage(Integer currentPage) {
    this.currentPage = currentPage;
    return this;
  }

  public Integer getCurrentPage() {
    return currentPage;
  }

  public void setCurrentPage(Integer currentPage) {
    this.currentPage = currentPage;
  }

  public CveAndBugfixModel cveAndBugfixId(String cveAndBugfixId) {
    this.cveAndBugfixId = cveAndBugfixId;
    return this;
  }

  public String getCveAndBugfixId() {
    return cveAndBugfixId;
  }

  public void setCveAndBugfixId(String cveAndBugfixId) {
    this.cveAndBugfixId = cveAndBugfixId;
  }

  public CveAndBugfixModel noticeStatus(String noticeStatus) {
    this.noticeStatus = noticeStatus;
    return this;
  }

  public String getNoticeStatus() {
    return noticeStatus;
  }

  public void setNoticeStatus(String noticeStatus) {
    this.noticeStatus = noticeStatus;
  }

  public CveAndBugfixModel boldStatus(Boolean boldStatus) {
    this.boldStatus = boldStatus;
    return this;
  }

  public Boolean getBoldStatus() {
    return boldStatus;
  }

  public void setBoldStatus(Boolean boldStatus) {
    this.boldStatus = boldStatus;
  }

  public CveAndBugfixModel sourceCodeTestName(String sourceCodeTestName) {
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
    CveAndBugfixModel cveAndBugfixModel = (CveAndBugfixModel) o;
    return Objects.equals(this.id, cveAndBugfixModel.id) &&
        Objects.equals(this.cve, cveAndBugfixModel.cve) &&
        Objects.equals(this.issueId, cveAndBugfixModel.issueId) &&
        Objects.equals(this.issueTitle, cveAndBugfixModel.issueTitle) &&
        Objects.equals(this.issueUrl, cveAndBugfixModel.issueUrl) &&
        Objects.equals(this.issuePr, cveAndBugfixModel.issuePr) &&
        Objects.equals(this.type, cveAndBugfixModel.type) &&
        Objects.equals(this.score, cveAndBugfixModel.score) &&
        Objects.equals(this.scoreNumber, cveAndBugfixModel.scoreNumber) &&
        Objects.equals(this.sigName, cveAndBugfixModel.sigName) &&
        Objects.equals(this.software, cveAndBugfixModel.software) &&
        Objects.equals(this.status, cveAndBugfixModel.status) &&
        Objects.equals(this.abiChange, cveAndBugfixModel.abiChange) &&
        Objects.equals(this.rpmStatus, cveAndBugfixModel.rpmStatus) &&
        Objects.equals(this.versionStatus, cveAndBugfixModel.versionStatus) &&
        Objects.equals(this.version, cveAndBugfixModel.version) &&
        Objects.equals(this.reviewId, cveAndBugfixModel.reviewId) &&
        Objects.equals(this.isDelete, cveAndBugfixModel.isDelete) &&
        Objects.equals(this.operations, cveAndBugfixModel.operations) &&
        Objects.equals(this.sourceType, cveAndBugfixModel.sourceType) &&
        Objects.equals(this.isGenerateNotice, cveAndBugfixModel.isGenerateNotice) &&
        Objects.equals(this.failMsg, cveAndBugfixModel.failMsg) &&
        Objects.equals(this.pageSize, cveAndBugfixModel.pageSize) &&
        Objects.equals(this.currentPage, cveAndBugfixModel.currentPage) &&
        Objects.equals(this.cveAndBugfixId, cveAndBugfixModel.cveAndBugfixId) &&
        Objects.equals(this.noticeStatus, cveAndBugfixModel.noticeStatus) &&
        Objects.equals(this.boldStatus, cveAndBugfixModel.boldStatus) &&
        Objects.equals(this.sourceCodeTestName, cveAndBugfixModel.sourceCodeTestName);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, cve, issueId, issueTitle, issueUrl, issuePr, type, score, scoreNumber, sigName, software, status, abiChange, rpmStatus, versionStatus, version, reviewId, isDelete, operations, sourceType, isGenerateNotice, failMsg, pageSize, currentPage, cveAndBugfixId, noticeStatus, boldStatus, sourceCodeTestName);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class CveAndBugfixModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    cve: ").append(toIndentedString(cve)).append("\n");
    sb.append("    issueId: ").append(toIndentedString(issueId)).append("\n");
    sb.append("    issueTitle: ").append(toIndentedString(issueTitle)).append("\n");
    sb.append("    issueUrl: ").append(toIndentedString(issueUrl)).append("\n");
    sb.append("    issuePr: ").append(toIndentedString(issuePr)).append("\n");
    sb.append("    type: ").append(toIndentedString(type)).append("\n");
    sb.append("    score: ").append(toIndentedString(score)).append("\n");
    sb.append("    scoreNumber: ").append(toIndentedString(scoreNumber)).append("\n");
    sb.append("    sigName: ").append(toIndentedString(sigName)).append("\n");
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
    sb.append("    pageSize: ").append(toIndentedString(pageSize)).append("\n");
    sb.append("    currentPage: ").append(toIndentedString(currentPage)).append("\n");
    sb.append("    cveAndBugfixId: ").append(toIndentedString(cveAndBugfixId)).append("\n");
    sb.append("    noticeStatus: ").append(toIndentedString(noticeStatus)).append("\n");
    sb.append("    boldStatus: ").append(toIndentedString(boldStatus)).append("\n");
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

