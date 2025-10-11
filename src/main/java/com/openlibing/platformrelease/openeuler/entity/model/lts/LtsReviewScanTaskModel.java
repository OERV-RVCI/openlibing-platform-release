package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.Objects;

public class LtsReviewScanTaskModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("createTime")
  private String createTime = null;

  @JsonProperty("reviewId")
  private String reviewId = null;

  @JsonProperty("roundId")
  private String roundId = null;

  @JsonProperty("roundScanId")
  private String roundScanId = null;

  @JsonProperty("roundScanAddressId")
  private String roundScanAddressId = null;

  @JsonProperty("taskName")
  private String taskName = null;

  @JsonProperty("taskStatus")
  private Integer taskStatus = null;

  @JsonProperty("failCount")
  private Integer failCount = null;

  @JsonProperty("softwareTotalSize")
  private BigDecimal softwareTotalSize = null;

  @JsonProperty("softwareTotalNum")
  private BigDecimal softwareTotalNum = null;

  @JsonProperty("scanSort")
  private String scanSort = null;

  @JsonProperty("scanStatus")
  private String scanStatus = null;

  @JsonProperty("binaryVulnerabilityScan")
  private String binaryVulnerabilityScan = null;

  @JsonProperty("virusScan")
  private String virusScan = null;

  @JsonProperty("verifySignature")
  private String verifySignature = null;

  @JsonProperty("sbomStatus")
  private String sbomStatus = null;

  @JsonProperty("binaryVulnerabilityScanTaskId")
  private String binaryVulnerabilityScanTaskId = null;

  @JsonProperty("binaryVulnerabilitySummary")
  private String binaryVulnerabilitySummary = null;

  @JsonProperty("virusScanSummary")
  private String virusScanSummary = null;

  @JsonProperty("verifySignatureSummary")
  private String verifySignatureSummary = null;

  @JsonProperty("sbomSummary")
  private String sbomSummary = null;

  public LtsReviewScanTaskModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsReviewScanTaskModel createTime(String createTime) {
    this.createTime = createTime;
    return this;
  }

  public String getCreateTime() {
    return createTime;
  }

  public void setCreateTime(String createTime) {
    this.createTime = createTime;
  }

  public LtsReviewScanTaskModel reviewId(String reviewId) {
    this.reviewId = reviewId;
    return this;
  }

  public String getReviewId() {
    return reviewId;
  }

  public void setReviewId(String reviewId) {
    this.reviewId = reviewId;
  }

  public LtsReviewScanTaskModel roundId(String roundId) {
    this.roundId = roundId;
    return this;
  }

  public String getRoundId() {
    return roundId;
  }

  public void setRoundId(String roundId) {
    this.roundId = roundId;
  }

  public LtsReviewScanTaskModel roundScanId(String roundScanId) {
    this.roundScanId = roundScanId;
    return this;
  }

  public String getRoundScanId() {
    return roundScanId;
  }

  public void setRoundScanId(String roundScanId) {
    this.roundScanId = roundScanId;
  }

  public LtsReviewScanTaskModel roundScanAddressId(String roundScanAddressId) {
    this.roundScanAddressId = roundScanAddressId;
    return this;
  }

  public String getRoundScanAddressId() {
    return roundScanAddressId;
  }

  public void setRoundScanAddressId(String roundScanAddressId) {
    this.roundScanAddressId = roundScanAddressId;
  }

  public LtsReviewScanTaskModel taskName(String taskName) {
    this.taskName = taskName;
    return this;
  }

  public String getTaskName() {
    return taskName;
  }

  public void setTaskName(String taskName) {
    this.taskName = taskName;
  }

  public LtsReviewScanTaskModel taskStatus(Integer taskStatus) {
    this.taskStatus = taskStatus;
    return this;
  }

  public Integer getTaskStatus() {
    return taskStatus;
  }

  public void setTaskStatus(Integer taskStatus) {
    this.taskStatus = taskStatus;
  }

  public LtsReviewScanTaskModel failCount(Integer failCount) {
    this.failCount = failCount;
    return this;
  }

  public Integer getFailCount() {
    return failCount;
  }

  public void setFailCount(Integer failCount) {
    this.failCount = failCount;
  }

  public LtsReviewScanTaskModel softwareTotalSize(BigDecimal softwareTotalSize) {
    this.softwareTotalSize = softwareTotalSize;
    return this;
  }

  public BigDecimal getSoftwareTotalSize() {
    return softwareTotalSize;
  }

  public void setSoftwareTotalSize(BigDecimal softwareTotalSize) {
    this.softwareTotalSize = softwareTotalSize;
  }

  public LtsReviewScanTaskModel softwareTotalNum(BigDecimal softwareTotalNum) {
    this.softwareTotalNum = softwareTotalNum;
    return this;
  }

  public BigDecimal getSoftwareTotalNum() {
    return softwareTotalNum;
  }

  public void setSoftwareTotalNum(BigDecimal softwareTotalNum) {
    this.softwareTotalNum = softwareTotalNum;
  }

  public LtsReviewScanTaskModel scanSort(String scanSort) {
    this.scanSort = scanSort;
    return this;
  }

  public String getScanSort() {
    return scanSort;
  }

  public void setScanSort(String scanSort) {
    this.scanSort = scanSort;
  }

  public LtsReviewScanTaskModel scanStatus(String scanStatus) {
    this.scanStatus = scanStatus;
    return this;
  }

  public String getScanStatus() {
    return scanStatus;
  }

  public void setScanStatus(String scanStatus) {
    this.scanStatus = scanStatus;
  }

  public LtsReviewScanTaskModel binaryVulnerabilityScan(String binaryVulnerabilityScan) {
    this.binaryVulnerabilityScan = binaryVulnerabilityScan;
    return this;
  }

  public String getBinaryVulnerabilityScan() {
    return binaryVulnerabilityScan;
  }

  public void setBinaryVulnerabilityScan(String binaryVulnerabilityScan) {
    this.binaryVulnerabilityScan = binaryVulnerabilityScan;
  }

  public LtsReviewScanTaskModel virusScan(String virusScan) {
    this.virusScan = virusScan;
    return this;
  }

  public String getVirusScan() {
    return virusScan;
  }

  public void setVirusScan(String virusScan) {
    this.virusScan = virusScan;
  }

  public LtsReviewScanTaskModel verifySignature(String verifySignature) {
    this.verifySignature = verifySignature;
    return this;
  }

  public String getVerifySignature() {
    return verifySignature;
  }

  public void setVerifySignature(String verifySignature) {
    this.verifySignature = verifySignature;
  }

  public LtsReviewScanTaskModel sbomStatus(String sbomStatus) {
    this.sbomStatus = sbomStatus;
    return this;
  }

  public String getSbomStatus() {
    return sbomStatus;
  }

  public void setSbomStatus(String sbomStatus) {
    this.sbomStatus = sbomStatus;
  }

  public LtsReviewScanTaskModel binaryVulnerabilityScanTaskId(String binaryVulnerabilityScanTaskId) {
    this.binaryVulnerabilityScanTaskId = binaryVulnerabilityScanTaskId;
    return this;
  }

  public String getBinaryVulnerabilityScanTaskId() {
    return binaryVulnerabilityScanTaskId;
  }

  public void setBinaryVulnerabilityScanTaskId(String binaryVulnerabilityScanTaskId) {
    this.binaryVulnerabilityScanTaskId = binaryVulnerabilityScanTaskId;
  }

  public LtsReviewScanTaskModel binaryVulnerabilitySummary(String binaryVulnerabilitySummary) {
    this.binaryVulnerabilitySummary = binaryVulnerabilitySummary;
    return this;
  }

  public String getBinaryVulnerabilitySummary() {
    return binaryVulnerabilitySummary;
  }

  public void setBinaryVulnerabilitySummary(String binaryVulnerabilitySummary) {
    this.binaryVulnerabilitySummary = binaryVulnerabilitySummary;
  }

  public LtsReviewScanTaskModel virusScanSummary(String virusScanSummary) {
    this.virusScanSummary = virusScanSummary;
    return this;
  }

  public String getVirusScanSummary() {
    return virusScanSummary;
  }

  public void setVirusScanSummary(String virusScanSummary) {
    this.virusScanSummary = virusScanSummary;
  }

  public LtsReviewScanTaskModel verifySignatureSummary(String verifySignatureSummary) {
    this.verifySignatureSummary = verifySignatureSummary;
    return this;
  }

  public String getVerifySignatureSummary() {
    return verifySignatureSummary;
  }

  public void setVerifySignatureSummary(String verifySignatureSummary) {
    this.verifySignatureSummary = verifySignatureSummary;
  }

  public LtsReviewScanTaskModel sbomSummary(String sbomSummary) {
    this.sbomSummary = sbomSummary;
    return this;
  }

  public String getSbomSummary() {
    return sbomSummary;
  }

  public void setSbomSummary(String sbomSummary) {
    this.sbomSummary = sbomSummary;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    LtsReviewScanTaskModel ltsReviewScanTaskModel = (LtsReviewScanTaskModel) o;
    return Objects.equals(this.id, ltsReviewScanTaskModel.id) &&
        Objects.equals(this.createTime, ltsReviewScanTaskModel.createTime) &&
        Objects.equals(this.reviewId, ltsReviewScanTaskModel.reviewId) &&
        Objects.equals(this.roundId, ltsReviewScanTaskModel.roundId) &&
        Objects.equals(this.roundScanId, ltsReviewScanTaskModel.roundScanId) &&
        Objects.equals(this.roundScanAddressId, ltsReviewScanTaskModel.roundScanAddressId) &&
        Objects.equals(this.taskName, ltsReviewScanTaskModel.taskName) &&
        Objects.equals(this.taskStatus, ltsReviewScanTaskModel.taskStatus) &&
        Objects.equals(this.failCount, ltsReviewScanTaskModel.failCount) &&
        Objects.equals(this.softwareTotalSize, ltsReviewScanTaskModel.softwareTotalSize) &&
        Objects.equals(this.softwareTotalNum, ltsReviewScanTaskModel.softwareTotalNum) &&
        Objects.equals(this.scanSort, ltsReviewScanTaskModel.scanSort) &&
        Objects.equals(this.scanStatus, ltsReviewScanTaskModel.scanStatus) &&
        Objects.equals(this.binaryVulnerabilityScan, ltsReviewScanTaskModel.binaryVulnerabilityScan) &&
        Objects.equals(this.virusScan, ltsReviewScanTaskModel.virusScan) &&
        Objects.equals(this.verifySignature, ltsReviewScanTaskModel.verifySignature) &&
        Objects.equals(this.sbomStatus, ltsReviewScanTaskModel.sbomStatus) &&
        Objects.equals(this.binaryVulnerabilityScanTaskId, ltsReviewScanTaskModel.binaryVulnerabilityScanTaskId) &&
        Objects.equals(this.binaryVulnerabilitySummary, ltsReviewScanTaskModel.binaryVulnerabilitySummary) &&
        Objects.equals(this.virusScanSummary, ltsReviewScanTaskModel.virusScanSummary) &&
        Objects.equals(this.verifySignatureSummary, ltsReviewScanTaskModel.verifySignatureSummary) &&
        Objects.equals(this.sbomSummary, ltsReviewScanTaskModel.sbomSummary);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, createTime, reviewId, roundId, roundScanId, roundScanAddressId, taskName, taskStatus, failCount, softwareTotalSize, softwareTotalNum, scanSort, scanStatus, binaryVulnerabilityScan, virusScan, verifySignature, sbomStatus, binaryVulnerabilityScanTaskId, binaryVulnerabilitySummary, virusScanSummary, verifySignatureSummary, sbomSummary);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsReviewScanTaskModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    createTime: ").append(toIndentedString(createTime)).append("\n");
    sb.append("    reviewId: ").append(toIndentedString(reviewId)).append("\n");
    sb.append("    roundId: ").append(toIndentedString(roundId)).append("\n");
    sb.append("    roundScanId: ").append(toIndentedString(roundScanId)).append("\n");
    sb.append("    roundScanAddressId: ").append(toIndentedString(roundScanAddressId)).append("\n");
    sb.append("    taskName: ").append(toIndentedString(taskName)).append("\n");
    sb.append("    taskStatus: ").append(toIndentedString(taskStatus)).append("\n");
    sb.append("    failCount: ").append(toIndentedString(failCount)).append("\n");
    sb.append("    softwareTotalSize: ").append(toIndentedString(softwareTotalSize)).append("\n");
    sb.append("    softwareTotalNum: ").append(toIndentedString(softwareTotalNum)).append("\n");
    sb.append("    scanSort: ").append(toIndentedString(scanSort)).append("\n");
    sb.append("    scanStatus: ").append(toIndentedString(scanStatus)).append("\n");
    sb.append("    binaryVulnerabilityScan: ").append(toIndentedString(binaryVulnerabilityScan)).append("\n");
    sb.append("    virusScan: ").append(toIndentedString(virusScan)).append("\n");
    sb.append("    verifySignature: ").append(toIndentedString(verifySignature)).append("\n");
    sb.append("    sbomStatus: ").append(toIndentedString(sbomStatus)).append("\n");
    sb.append("    binaryVulnerabilityScanTaskId: ").append(toIndentedString(binaryVulnerabilityScanTaskId)).append("\n");
    sb.append("    binaryVulnerabilitySummary: ").append(toIndentedString(binaryVulnerabilitySummary)).append("\n");
    sb.append("    virusScanSummary: ").append(toIndentedString(virusScanSummary)).append("\n");
    sb.append("    verifySignatureSummary: ").append(toIndentedString(verifySignatureSummary)).append("\n");
    sb.append("    sbomSummary: ").append(toIndentedString(sbomSummary)).append("\n");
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

