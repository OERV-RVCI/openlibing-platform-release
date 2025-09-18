package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class LtsAtTestResultModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("reviewId")
  private String reviewId = null;

  @JsonProperty("roundId")
  private String roundId = null;

  @JsonProperty("testSuiteId")
  private String testSuiteId = null;

  @JsonProperty("arrch64Status")
  private String arrch64Status = null;

  @JsonProperty("x8664Status")
  private String x8664Status = null;

  @JsonProperty("pageSize")
  private Integer pageSize = null;

  @JsonProperty("currentPage")
  private Integer currentPage = null;

  public LtsAtTestResultModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsAtTestResultModel reviewId(String reviewId) {
    this.reviewId = reviewId;
    return this;
  }

  public String getReviewId() {
    return reviewId;
  }

  public void setReviewId(String reviewId) {
    this.reviewId = reviewId;
  }

  public LtsAtTestResultModel roundId(String roundId) {
    this.roundId = roundId;
    return this;
  }

  public String getRoundId() {
    return roundId;
  }

  public void setRoundId(String roundId) {
    this.roundId = roundId;
  }

  public LtsAtTestResultModel testSuiteId(String testSuiteId) {
    this.testSuiteId = testSuiteId;
    return this;
  }

  public String getTestSuiteId() {
    return testSuiteId;
  }

  public void setTestSuiteId(String testSuiteId) {
    this.testSuiteId = testSuiteId;
  }

  public LtsAtTestResultModel arrch64Status(String arrch64Status) {
    this.arrch64Status = arrch64Status;
    return this;
  }

  public String getArrch64Status() {
    return arrch64Status;
  }

  public void setArrch64Status(String arrch64Status) {
    this.arrch64Status = arrch64Status;
  }

  public LtsAtTestResultModel x8664Status(String x8664Status) {
    this.x8664Status = x8664Status;
    return this;
  }

  public String getX8664Status() {
    return x8664Status;
  }

  public void setX8664Status(String x8664Status) {
    this.x8664Status = x8664Status;
  }

  public LtsAtTestResultModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public LtsAtTestResultModel currentPage(Integer currentPage) {
    this.currentPage = currentPage;
    return this;
  }

  public Integer getCurrentPage() {
    return currentPage;
  }

  public void setCurrentPage(Integer currentPage) {
    this.currentPage = currentPage;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    LtsAtTestResultModel ltsAtTestResultModel = (LtsAtTestResultModel) o;
    return Objects.equals(this.id, ltsAtTestResultModel.id) &&
        Objects.equals(this.reviewId, ltsAtTestResultModel.reviewId) &&
        Objects.equals(this.roundId, ltsAtTestResultModel.roundId) &&
        Objects.equals(this.testSuiteId, ltsAtTestResultModel.testSuiteId) &&
        Objects.equals(this.arrch64Status, ltsAtTestResultModel.arrch64Status) &&
        Objects.equals(this.x8664Status, ltsAtTestResultModel.x8664Status) &&
        Objects.equals(this.pageSize, ltsAtTestResultModel.pageSize) &&
        Objects.equals(this.currentPage, ltsAtTestResultModel.currentPage);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, reviewId, roundId, testSuiteId, arrch64Status, x8664Status, pageSize, currentPage);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsAtTestResultModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    reviewId: ").append(toIndentedString(reviewId)).append("\n");
    sb.append("    roundId: ").append(toIndentedString(roundId)).append("\n");
    sb.append("    testSuiteId: ").append(toIndentedString(testSuiteId)).append("\n");
    sb.append("    arrch64Status: ").append(toIndentedString(arrch64Status)).append("\n");
    sb.append("    x8664Status: ").append(toIndentedString(x8664Status)).append("\n");
    sb.append("    pageSize: ").append(toIndentedString(pageSize)).append("\n");
    sb.append("    currentPage: ").append(toIndentedString(currentPage)).append("\n");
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

