package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class RadiaTestModel   {
  @JsonProperty("reviewId")
  private String reviewId = null;

  @JsonProperty("testType")
  private String testType = null;

  @JsonProperty("testResultUrl")
  private String testResultUrl = null;

  @JsonProperty("testMsg")
  private String testMsg = null;

  public RadiaTestModel reviewId(String reviewId) {
    this.reviewId = reviewId;
    return this;
  }

  public String getReviewId() {
    return reviewId;
  }

  public void setReviewId(String reviewId) {
    this.reviewId = reviewId;
  }

  public RadiaTestModel testType(String testType) {
    this.testType = testType;
    return this;
  }

  public String getTestType() {
    return testType;
  }

  public void setTestType(String testType) {
    this.testType = testType;
  }

  public RadiaTestModel testResultUrl(String testResultUrl) {
    this.testResultUrl = testResultUrl;
    return this;
  }

  public String getTestResultUrl() {
    return testResultUrl;
  }

  public void setTestResultUrl(String testResultUrl) {
    this.testResultUrl = testResultUrl;
  }

  public RadiaTestModel testMsg(String testMsg) {
    this.testMsg = testMsg;
    return this;
  }

  public String getTestMsg() {
    return testMsg;
  }

  public void setTestMsg(String testMsg) {
    this.testMsg = testMsg;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    RadiaTestModel radiaTestModel = (RadiaTestModel) o;
    return Objects.equals(this.reviewId, radiaTestModel.reviewId) &&
        Objects.equals(this.testType, radiaTestModel.testType) &&
        Objects.equals(this.testResultUrl, radiaTestModel.testResultUrl) &&
        Objects.equals(this.testMsg, radiaTestModel.testMsg);
  }

  @Override
  public int hashCode() {
    return Objects.hash(reviewId, testType, testResultUrl, testMsg);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class RadiaTestModel {\n");
    
    sb.append("    reviewId: ").append(toIndentedString(reviewId)).append("\n");
    sb.append("    testType: ").append(toIndentedString(testType)).append("\n");
    sb.append("    testResultUrl: ").append(toIndentedString(testResultUrl)).append("\n");
    sb.append("    testMsg: ").append(toIndentedString(testMsg)).append("\n");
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

