package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class LtsOpenSourceComplianceModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("community")
  private String community = null;

  @JsonProperty("repository")
  private String repository = null;

  @JsonProperty("riskFileNum")
  private Integer riskFileNum = null;

  @JsonProperty("reposUrl")
  private String reposUrl = null;

  @JsonProperty("unConfirmedFileNum")
  private Integer unConfirmedFileNum = null;

  @JsonProperty("branch")
  private String branch = null;

  @JsonProperty("reposId")
  private String reposId = null;

  @JsonProperty("commitId")
  private String commitId = null;

  @JsonProperty("logId")
  private Integer logId = null;

  @JsonProperty("scanResult")
  private String scanResult = null;

  @JsonProperty("failCause")
  private String failCause = null;

  @JsonProperty("scanTime")
  private String scanTime = null;

  @JsonProperty("fileName")
  private String fileName = null;

  @JsonProperty("repoType")
  private String repoType = null;

  @JsonProperty("count")
  private String count = null;

  @JsonProperty("highRiskUnconfirmedFileNum")
  private Integer highRiskUnconfirmedFileNum = null;

  @JsonProperty("lowRiskUnconfirmedFileNum")
  private Integer lowRiskUnconfirmedFileNum = null;

  @JsonProperty("confirmedFileNum")
  private Integer confirmedFileNum = null;

  @JsonProperty("confirmedByRobotNum")
  private Integer confirmedByRobotNum = null;

  @JsonProperty("confirmedByManual")
  private Integer confirmedByManual = null;

  @JsonProperty("licenseunConfirmedFileNum")
  private Integer licenseunConfirmedFileNum = null;

  @JsonProperty("copyrightunConfirmedFileNum")
  private Integer copyrightunConfirmedFileNum = null;

  @JsonProperty("copyrightAndLicenseunConfirmedFileNum")
  private Integer copyrightAndLicenseunConfirmedFileNum = null;

  public LtsOpenSourceComplianceModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsOpenSourceComplianceModel community(String community) {
    this.community = community;
    return this;
  }

  public String getCommunity() {
    return community;
  }

  public void setCommunity(String community) {
    this.community = community;
  }

  public LtsOpenSourceComplianceModel repository(String repository) {
    this.repository = repository;
    return this;
  }

  public String getRepository() {
    return repository;
  }

  public void setRepository(String repository) {
    this.repository = repository;
  }

  public LtsOpenSourceComplianceModel riskFileNum(Integer riskFileNum) {
    this.riskFileNum = riskFileNum;
    return this;
  }

  public Integer getRiskFileNum() {
    return riskFileNum;
  }

  public void setRiskFileNum(Integer riskFileNum) {
    this.riskFileNum = riskFileNum;
  }

  public LtsOpenSourceComplianceModel reposUrl(String reposUrl) {
    this.reposUrl = reposUrl;
    return this;
  }

  public String getReposUrl() {
    return reposUrl;
  }

  public void setReposUrl(String reposUrl) {
    this.reposUrl = reposUrl;
  }

  public LtsOpenSourceComplianceModel unConfirmedFileNum(Integer unConfirmedFileNum) {
    this.unConfirmedFileNum = unConfirmedFileNum;
    return this;
  }

  public Integer getUnConfirmedFileNum() {
    return unConfirmedFileNum;
  }

  public void setUnConfirmedFileNum(Integer unConfirmedFileNum) {
    this.unConfirmedFileNum = unConfirmedFileNum;
  }

  public LtsOpenSourceComplianceModel branch(String branch) {
    this.branch = branch;
    return this;
  }

  public String getBranch() {
    return branch;
  }

  public void setBranch(String branch) {
    this.branch = branch;
  }

  public LtsOpenSourceComplianceModel reposId(String reposId) {
    this.reposId = reposId;
    return this;
  }

  public String getReposId() {
    return reposId;
  }

  public void setReposId(String reposId) {
    this.reposId = reposId;
  }

  public LtsOpenSourceComplianceModel commitId(String commitId) {
    this.commitId = commitId;
    return this;
  }

  public String getCommitId() {
    return commitId;
  }

  public void setCommitId(String commitId) {
    this.commitId = commitId;
  }

  public LtsOpenSourceComplianceModel logId(Integer logId) {
    this.logId = logId;
    return this;
  }

  public Integer getLogId() {
    return logId;
  }

  public void setLogId(Integer logId) {
    this.logId = logId;
  }

  public LtsOpenSourceComplianceModel scanResult(String scanResult) {
    this.scanResult = scanResult;
    return this;
  }

  public String getScanResult() {
    return scanResult;
  }

  public void setScanResult(String scanResult) {
    this.scanResult = scanResult;
  }

  public LtsOpenSourceComplianceModel failCause(String failCause) {
    this.failCause = failCause;
    return this;
  }

  public String getFailCause() {
    return failCause;
  }

  public void setFailCause(String failCause) {
    this.failCause = failCause;
  }

  public LtsOpenSourceComplianceModel scanTime(String scanTime) {
    this.scanTime = scanTime;
    return this;
  }

  public String getScanTime() {
    return scanTime;
  }

  public void setScanTime(String scanTime) {
    this.scanTime = scanTime;
  }

  public LtsOpenSourceComplianceModel fileName(String fileName) {
    this.fileName = fileName;
    return this;
  }

  public String getFileName() {
    return fileName;
  }

  public void setFileName(String fileName) {
    this.fileName = fileName;
  }

  public LtsOpenSourceComplianceModel repoType(String repoType) {
    this.repoType = repoType;
    return this;
  }

  public String getRepoType() {
    return repoType;
  }

  public void setRepoType(String repoType) {
    this.repoType = repoType;
  }

  public LtsOpenSourceComplianceModel count(String count) {
    this.count = count;
    return this;
  }

  public String getCount() {
    return count;
  }

  public void setCount(String count) {
    this.count = count;
  }

  public LtsOpenSourceComplianceModel highRiskUnconfirmedFileNum(Integer highRiskUnconfirmedFileNum) {
    this.highRiskUnconfirmedFileNum = highRiskUnconfirmedFileNum;
    return this;
  }

  public Integer getHighRiskUnconfirmedFileNum() {
    return highRiskUnconfirmedFileNum;
  }

  public void setHighRiskUnconfirmedFileNum(Integer highRiskUnconfirmedFileNum) {
    this.highRiskUnconfirmedFileNum = highRiskUnconfirmedFileNum;
  }

  public LtsOpenSourceComplianceModel lowRiskUnconfirmedFileNum(Integer lowRiskUnconfirmedFileNum) {
    this.lowRiskUnconfirmedFileNum = lowRiskUnconfirmedFileNum;
    return this;
  }

  public Integer getLowRiskUnconfirmedFileNum() {
    return lowRiskUnconfirmedFileNum;
  }

  public void setLowRiskUnconfirmedFileNum(Integer lowRiskUnconfirmedFileNum) {
    this.lowRiskUnconfirmedFileNum = lowRiskUnconfirmedFileNum;
  }

  public LtsOpenSourceComplianceModel confirmedFileNum(Integer confirmedFileNum) {
    this.confirmedFileNum = confirmedFileNum;
    return this;
  }

  public Integer getConfirmedFileNum() {
    return confirmedFileNum;
  }

  public void setConfirmedFileNum(Integer confirmedFileNum) {
    this.confirmedFileNum = confirmedFileNum;
  }

  public LtsOpenSourceComplianceModel confirmedByRobotNum(Integer confirmedByRobotNum) {
    this.confirmedByRobotNum = confirmedByRobotNum;
    return this;
  }

  public Integer getConfirmedByRobotNum() {
    return confirmedByRobotNum;
  }

  public void setConfirmedByRobotNum(Integer confirmedByRobotNum) {
    this.confirmedByRobotNum = confirmedByRobotNum;
  }

  public LtsOpenSourceComplianceModel confirmedByManual(Integer confirmedByManual) {
    this.confirmedByManual = confirmedByManual;
    return this;
  }

  public Integer getConfirmedByManual() {
    return confirmedByManual;
  }

  public void setConfirmedByManual(Integer confirmedByManual) {
    this.confirmedByManual = confirmedByManual;
  }

  public LtsOpenSourceComplianceModel licenseunConfirmedFileNum(Integer licenseunConfirmedFileNum) {
    this.licenseunConfirmedFileNum = licenseunConfirmedFileNum;
    return this;
  }

  public Integer getLicenseunConfirmedFileNum() {
    return licenseunConfirmedFileNum;
  }

  public void setLicenseunConfirmedFileNum(Integer licenseunConfirmedFileNum) {
    this.licenseunConfirmedFileNum = licenseunConfirmedFileNum;
  }

  public LtsOpenSourceComplianceModel copyrightunConfirmedFileNum(Integer copyrightunConfirmedFileNum) {
    this.copyrightunConfirmedFileNum = copyrightunConfirmedFileNum;
    return this;
  }

  public Integer getCopyrightunConfirmedFileNum() {
    return copyrightunConfirmedFileNum;
  }

  public void setCopyrightunConfirmedFileNum(Integer copyrightunConfirmedFileNum) {
    this.copyrightunConfirmedFileNum = copyrightunConfirmedFileNum;
  }

  public LtsOpenSourceComplianceModel copyrightAndLicenseunConfirmedFileNum(Integer copyrightAndLicenseunConfirmedFileNum) {
    this.copyrightAndLicenseunConfirmedFileNum = copyrightAndLicenseunConfirmedFileNum;
    return this;
  }

  public Integer getCopyrightAndLicenseunConfirmedFileNum() {
    return copyrightAndLicenseunConfirmedFileNum;
  }

  public void setCopyrightAndLicenseunConfirmedFileNum(Integer copyrightAndLicenseunConfirmedFileNum) {
    this.copyrightAndLicenseunConfirmedFileNum = copyrightAndLicenseunConfirmedFileNum;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    LtsOpenSourceComplianceModel ltsOpenSourceComplianceModel = (LtsOpenSourceComplianceModel) o;
    return Objects.equals(this.id, ltsOpenSourceComplianceModel.id) &&
        Objects.equals(this.community, ltsOpenSourceComplianceModel.community) &&
        Objects.equals(this.repository, ltsOpenSourceComplianceModel.repository) &&
        Objects.equals(this.riskFileNum, ltsOpenSourceComplianceModel.riskFileNum) &&
        Objects.equals(this.reposUrl, ltsOpenSourceComplianceModel.reposUrl) &&
        Objects.equals(this.unConfirmedFileNum, ltsOpenSourceComplianceModel.unConfirmedFileNum) &&
        Objects.equals(this.branch, ltsOpenSourceComplianceModel.branch) &&
        Objects.equals(this.reposId, ltsOpenSourceComplianceModel.reposId) &&
        Objects.equals(this.commitId, ltsOpenSourceComplianceModel.commitId) &&
        Objects.equals(this.logId, ltsOpenSourceComplianceModel.logId) &&
        Objects.equals(this.scanResult, ltsOpenSourceComplianceModel.scanResult) &&
        Objects.equals(this.failCause, ltsOpenSourceComplianceModel.failCause) &&
        Objects.equals(this.scanTime, ltsOpenSourceComplianceModel.scanTime) &&
        Objects.equals(this.fileName, ltsOpenSourceComplianceModel.fileName) &&
        Objects.equals(this.repoType, ltsOpenSourceComplianceModel.repoType) &&
        Objects.equals(this.count, ltsOpenSourceComplianceModel.count) &&
        Objects.equals(this.highRiskUnconfirmedFileNum, ltsOpenSourceComplianceModel.highRiskUnconfirmedFileNum) &&
        Objects.equals(this.lowRiskUnconfirmedFileNum, ltsOpenSourceComplianceModel.lowRiskUnconfirmedFileNum) &&
        Objects.equals(this.confirmedFileNum, ltsOpenSourceComplianceModel.confirmedFileNum) &&
        Objects.equals(this.confirmedByRobotNum, ltsOpenSourceComplianceModel.confirmedByRobotNum) &&
        Objects.equals(this.confirmedByManual, ltsOpenSourceComplianceModel.confirmedByManual) &&
        Objects.equals(this.licenseunConfirmedFileNum, ltsOpenSourceComplianceModel.licenseunConfirmedFileNum) &&
        Objects.equals(this.copyrightunConfirmedFileNum, ltsOpenSourceComplianceModel.copyrightunConfirmedFileNum) &&
        Objects.equals(this.copyrightAndLicenseunConfirmedFileNum, ltsOpenSourceComplianceModel.copyrightAndLicenseunConfirmedFileNum);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, community, repository, riskFileNum, reposUrl, unConfirmedFileNum, branch, reposId, commitId, logId, scanResult, failCause, scanTime, fileName, repoType, count, highRiskUnconfirmedFileNum, lowRiskUnconfirmedFileNum, confirmedFileNum, confirmedByRobotNum, confirmedByManual, licenseunConfirmedFileNum, copyrightunConfirmedFileNum, copyrightAndLicenseunConfirmedFileNum);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsOpenSourceComplianceModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    community: ").append(toIndentedString(community)).append("\n");
    sb.append("    repository: ").append(toIndentedString(repository)).append("\n");
    sb.append("    riskFileNum: ").append(toIndentedString(riskFileNum)).append("\n");
    sb.append("    reposUrl: ").append(toIndentedString(reposUrl)).append("\n");
    sb.append("    unConfirmedFileNum: ").append(toIndentedString(unConfirmedFileNum)).append("\n");
    sb.append("    branch: ").append(toIndentedString(branch)).append("\n");
    sb.append("    reposId: ").append(toIndentedString(reposId)).append("\n");
    sb.append("    commitId: ").append(toIndentedString(commitId)).append("\n");
    sb.append("    logId: ").append(toIndentedString(logId)).append("\n");
    sb.append("    scanResult: ").append(toIndentedString(scanResult)).append("\n");
    sb.append("    failCause: ").append(toIndentedString(failCause)).append("\n");
    sb.append("    scanTime: ").append(toIndentedString(scanTime)).append("\n");
    sb.append("    fileName: ").append(toIndentedString(fileName)).append("\n");
    sb.append("    repoType: ").append(toIndentedString(repoType)).append("\n");
    sb.append("    count: ").append(toIndentedString(count)).append("\n");
    sb.append("    highRiskUnconfirmedFileNum: ").append(toIndentedString(highRiskUnconfirmedFileNum)).append("\n");
    sb.append("    lowRiskUnconfirmedFileNum: ").append(toIndentedString(lowRiskUnconfirmedFileNum)).append("\n");
    sb.append("    confirmedFileNum: ").append(toIndentedString(confirmedFileNum)).append("\n");
    sb.append("    confirmedByRobotNum: ").append(toIndentedString(confirmedByRobotNum)).append("\n");
    sb.append("    confirmedByManual: ").append(toIndentedString(confirmedByManual)).append("\n");
    sb.append("    licenseunConfirmedFileNum: ").append(toIndentedString(licenseunConfirmedFileNum)).append("\n");
    sb.append("    copyrightunConfirmedFileNum: ").append(toIndentedString(copyrightunConfirmedFileNum)).append("\n");
    sb.append("    copyrightAndLicenseunConfirmedFileNum: ").append(toIndentedString(copyrightAndLicenseunConfirmedFileNum)).append("\n");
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

