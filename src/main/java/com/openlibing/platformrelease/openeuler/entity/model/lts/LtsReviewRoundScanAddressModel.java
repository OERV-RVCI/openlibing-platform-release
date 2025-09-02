package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class LtsReviewRoundScanAddressModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("delFlag")
  private String delFlag = null;

  @JsonProperty("reviewId")
  private String reviewId = null;

  @JsonProperty("roundId")
  private String roundId = null;

  @JsonProperty("roundScanId")
  private String roundScanId = null;

  @JsonProperty("scanName")
  private String scanName = null;

  @JsonProperty("scanUrl")
  private String scanUrl = null;

  @JsonProperty("scanSort")
  private String scanSort = null;

  public LtsReviewRoundScanAddressModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsReviewRoundScanAddressModel delFlag(String delFlag) {
    this.delFlag = delFlag;
    return this;
  }

  public String getDelFlag() {
    return delFlag;
  }

  public void setDelFlag(String delFlag) {
    this.delFlag = delFlag;
  }

  public LtsReviewRoundScanAddressModel reviewId(String reviewId) {
    this.reviewId = reviewId;
    return this;
  }

  public String getReviewId() {
    return reviewId;
  }

  public void setReviewId(String reviewId) {
    this.reviewId = reviewId;
  }

  public LtsReviewRoundScanAddressModel roundId(String roundId) {
    this.roundId = roundId;
    return this;
  }

  public String getRoundId() {
    return roundId;
  }

  public void setRoundId(String roundId) {
    this.roundId = roundId;
  }

  public LtsReviewRoundScanAddressModel roundScanId(String roundScanId) {
    this.roundScanId = roundScanId;
    return this;
  }

  public String getRoundScanId() {
    return roundScanId;
  }

  public void setRoundScanId(String roundScanId) {
    this.roundScanId = roundScanId;
  }

  public LtsReviewRoundScanAddressModel scanName(String scanName) {
    this.scanName = scanName;
    return this;
  }

  public String getScanName() {
    return scanName;
  }

  public void setScanName(String scanName) {
    this.scanName = scanName;
  }

  public LtsReviewRoundScanAddressModel scanUrl(String scanUrl) {
    this.scanUrl = scanUrl;
    return this;
  }

  public String getScanUrl() {
    return scanUrl;
  }

  public void setScanUrl(String scanUrl) {
    this.scanUrl = scanUrl;
  }

  public LtsReviewRoundScanAddressModel scanSort(String scanSort) {
    this.scanSort = scanSort;
    return this;
  }

  public String getScanSort() {
    return scanSort;
  }

  public void setScanSort(String scanSort) {
    this.scanSort = scanSort;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    LtsReviewRoundScanAddressModel ltsReviewRoundScanAddressModel = (LtsReviewRoundScanAddressModel) o;
    return Objects.equals(this.id, ltsReviewRoundScanAddressModel.id) &&
        Objects.equals(this.delFlag, ltsReviewRoundScanAddressModel.delFlag) &&
        Objects.equals(this.reviewId, ltsReviewRoundScanAddressModel.reviewId) &&
        Objects.equals(this.roundId, ltsReviewRoundScanAddressModel.roundId) &&
        Objects.equals(this.roundScanId, ltsReviewRoundScanAddressModel.roundScanId) &&
        Objects.equals(this.scanName, ltsReviewRoundScanAddressModel.scanName) &&
        Objects.equals(this.scanUrl, ltsReviewRoundScanAddressModel.scanUrl) &&
        Objects.equals(this.scanSort, ltsReviewRoundScanAddressModel.scanSort);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, delFlag, reviewId, roundId, roundScanId, scanName, scanUrl, scanSort);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsReviewRoundScanAddressModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    delFlag: ").append(toIndentedString(delFlag)).append("\n");
    sb.append("    reviewId: ").append(toIndentedString(reviewId)).append("\n");
    sb.append("    roundId: ").append(toIndentedString(roundId)).append("\n");
    sb.append("    roundScanId: ").append(toIndentedString(roundScanId)).append("\n");
    sb.append("    scanName: ").append(toIndentedString(scanName)).append("\n");
    sb.append("    scanUrl: ").append(toIndentedString(scanUrl)).append("\n");
    sb.append("    scanSort: ").append(toIndentedString(scanSort)).append("\n");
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

