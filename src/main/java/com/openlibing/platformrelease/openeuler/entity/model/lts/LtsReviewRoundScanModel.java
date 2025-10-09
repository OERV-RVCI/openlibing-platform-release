package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

import java.util.Objects;

public class LtsReviewRoundScanModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("delFlag")
  private String delFlag = null;

  @JsonProperty("creatorId")
  private String creatorId = null;

  @JsonProperty("creatorName")
  private String creatorName = null;

  @JsonProperty("createTime")
  private String createTime = null;

  @JsonProperty("reviewId")
  private String reviewId = null;

  @JsonProperty("roundId")
  private String roundId = null;

  @JsonProperty("scanUrl")
  @NotBlank(message = "扫描路径不能为空")
  private String scanUrl = null;

  @JsonProperty("haveBinaryVulnerabilityScan")
  private String haveBinaryVulnerabilityScan = null;

  @JsonProperty("haveVirusScan")
  private String haveVirusScan = null;

  @JsonProperty("haveVerifySignature")
  private String haveVerifySignature = null;

  @JsonProperty("haveSbomStatus")
  private String haveSbomStatus = null;

  @JsonProperty("scanStatus")
  private String scanStatus = null;

  public LtsReviewRoundScanModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsReviewRoundScanModel delFlag(String delFlag) {
    this.delFlag = delFlag;
    return this;
  }

  public String getDelFlag() {
    return delFlag;
  }

  public void setDelFlag(String delFlag) {
    this.delFlag = delFlag;
  }

  public LtsReviewRoundScanModel creatorId(String creatorId) {
    this.creatorId = creatorId;
    return this;
  }

  public String getCreatorId() {
    return creatorId;
  }

  public void setCreatorId(String creatorId) {
    this.creatorId = creatorId;
  }

  public LtsReviewRoundScanModel creatorName(String creatorName) {
    this.creatorName = creatorName;
    return this;
  }

  public String getCreatorName() {
    return creatorName;
  }

  public void setCreatorName(String creatorName) {
    this.creatorName = creatorName;
  }

  public LtsReviewRoundScanModel createTime(String createTime) {
    this.createTime = createTime;
    return this;
  }

  public String getCreateTime() {
    return createTime;
  }

  public void setCreateTime(String createTime) {
    this.createTime = createTime;
  }

  public LtsReviewRoundScanModel reviewId(String reviewId) {
    this.reviewId = reviewId;
    return this;
  }

  public String getReviewId() {
    return reviewId;
  }

  public void setReviewId(String reviewId) {
    this.reviewId = reviewId;
  }

  public LtsReviewRoundScanModel roundId(String roundId) {
    this.roundId = roundId;
    return this;
  }

  public String getRoundId() {
    return roundId;
  }

  public void setRoundId(String roundId) {
    this.roundId = roundId;
  }

  public LtsReviewRoundScanModel scanUrl(String scanUrl) {
    this.scanUrl = scanUrl;
    return this;
  }

  public String getScanUrl() {
    return scanUrl;
  }

  public void setScanUrl(String scanUrl) {
    this.scanUrl = scanUrl;
  }

  public LtsReviewRoundScanModel haveBinaryVulnerabilityScan(String haveBinaryVulnerabilityScan) {
    this.haveBinaryVulnerabilityScan = haveBinaryVulnerabilityScan;
    return this;
  }

  public String getHaveBinaryVulnerabilityScan() {
    return haveBinaryVulnerabilityScan;
  }

  public void setHaveBinaryVulnerabilityScan(String haveBinaryVulnerabilityScan) {
    this.haveBinaryVulnerabilityScan = haveBinaryVulnerabilityScan;
  }

  public LtsReviewRoundScanModel haveVirusScan(String haveVirusScan) {
    this.haveVirusScan = haveVirusScan;
    return this;
  }

  public String getHaveVirusScan() {
    return haveVirusScan;
  }

  public void setHaveVirusScan(String haveVirusScan) {
    this.haveVirusScan = haveVirusScan;
  }

  public LtsReviewRoundScanModel haveVerifySignature(String haveVerifySignature) {
    this.haveVerifySignature = haveVerifySignature;
    return this;
  }

  public String getHaveVerifySignature() {
    return haveVerifySignature;
  }

  public void setHaveVerifySignature(String haveVerifySignature) {
    this.haveVerifySignature = haveVerifySignature;
  }

  public LtsReviewRoundScanModel haveSbomStatus(String haveSbomStatus) {
    this.haveSbomStatus = haveSbomStatus;
    return this;
  }

  public String getHaveSbomStatus() {
    return haveSbomStatus;
  }

  public void setHaveSbomStatus(String haveSbomStatus) {
    this.haveSbomStatus = haveSbomStatus;
  }

  public LtsReviewRoundScanModel scanStatus(String scanStatus) {
    this.scanStatus = scanStatus;
    return this;
  }

  public String getScanStatus() {
    return scanStatus;
  }

  public void setScanStatus(String scanStatus) {
    this.scanStatus = scanStatus;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    LtsReviewRoundScanModel ltsReviewRoundScanModel = (LtsReviewRoundScanModel) o;
    return Objects.equals(this.id, ltsReviewRoundScanModel.id) &&
        Objects.equals(this.delFlag, ltsReviewRoundScanModel.delFlag) &&
        Objects.equals(this.creatorId, ltsReviewRoundScanModel.creatorId) &&
        Objects.equals(this.creatorName, ltsReviewRoundScanModel.creatorName) &&
        Objects.equals(this.createTime, ltsReviewRoundScanModel.createTime) &&
        Objects.equals(this.reviewId, ltsReviewRoundScanModel.reviewId) &&
        Objects.equals(this.roundId, ltsReviewRoundScanModel.roundId) &&
        Objects.equals(this.scanUrl, ltsReviewRoundScanModel.scanUrl) &&
        Objects.equals(this.haveBinaryVulnerabilityScan, ltsReviewRoundScanModel.haveBinaryVulnerabilityScan) &&
        Objects.equals(this.haveVirusScan, ltsReviewRoundScanModel.haveVirusScan) &&
        Objects.equals(this.haveVerifySignature, ltsReviewRoundScanModel.haveVerifySignature) &&
        Objects.equals(this.haveSbomStatus, ltsReviewRoundScanModel.haveSbomStatus) &&
        Objects.equals(this.scanStatus, ltsReviewRoundScanModel.scanStatus);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, delFlag, creatorId, creatorName, createTime, reviewId, roundId, scanUrl, haveBinaryVulnerabilityScan, haveVirusScan, haveVerifySignature, haveSbomStatus, scanStatus);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsReviewRoundScanModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    delFlag: ").append(toIndentedString(delFlag)).append("\n");
    sb.append("    creatorId: ").append(toIndentedString(creatorId)).append("\n");
    sb.append("    creatorName: ").append(toIndentedString(creatorName)).append("\n");
    sb.append("    createTime: ").append(toIndentedString(createTime)).append("\n");
    sb.append("    reviewId: ").append(toIndentedString(reviewId)).append("\n");
    sb.append("    roundId: ").append(toIndentedString(roundId)).append("\n");
    sb.append("    scanUrl: ").append(toIndentedString(scanUrl)).append("\n");
    sb.append("    haveBinaryVulnerabilityScan: ").append(toIndentedString(haveBinaryVulnerabilityScan)).append("\n");
    sb.append("    haveVirusScan: ").append(toIndentedString(haveVirusScan)).append("\n");
    sb.append("    haveVerifySignature: ").append(toIndentedString(haveVerifySignature)).append("\n");
    sb.append("    haveSbomStatus: ").append(toIndentedString(haveSbomStatus)).append("\n");
    sb.append("    scanStatus: ").append(toIndentedString(scanStatus)).append("\n");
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

