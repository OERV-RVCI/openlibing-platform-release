package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class LtsReviewItemHistoryModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("reviewItemId")
  private String reviewItemId = null;

  @JsonProperty("content")
  private String content = null;

  @JsonProperty("operatorId")
  private String operatorId = null;

  @JsonProperty("operatorName")
  private String operatorName = null;

  @JsonProperty("operatingTime")
  private String operatingTime = null;

  public LtsReviewItemHistoryModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsReviewItemHistoryModel reviewItemId(String reviewItemId) {
    this.reviewItemId = reviewItemId;
    return this;
  }

  public String getReviewItemId() {
    return reviewItemId;
  }

  public void setReviewItemId(String reviewItemId) {
    this.reviewItemId = reviewItemId;
  }

  public LtsReviewItemHistoryModel content(String content) {
    this.content = content;
    return this;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  public LtsReviewItemHistoryModel operatorId(String operatorId) {
    this.operatorId = operatorId;
    return this;
  }

  public String getOperatorId() {
    return operatorId;
  }

  public void setOperatorId(String operatorId) {
    this.operatorId = operatorId;
  }

  public LtsReviewItemHistoryModel operatorName(String operatorName) {
    this.operatorName = operatorName;
    return this;
  }

  public String getOperatorName() {
    return operatorName;
  }

  public void setOperatorName(String operatorName) {
    this.operatorName = operatorName;
  }

  public LtsReviewItemHistoryModel operatingTime(String operatingTime) {
    this.operatingTime = operatingTime;
    return this;
  }

  public String getOperatingTime() {
    return operatingTime;
  }

  public void setOperatingTime(String operatingTime) {
    this.operatingTime = operatingTime;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    LtsReviewItemHistoryModel ltsReviewItemHistoryModel = (LtsReviewItemHistoryModel) o;
    return Objects.equals(this.id, ltsReviewItemHistoryModel.id) &&
        Objects.equals(this.reviewItemId, ltsReviewItemHistoryModel.reviewItemId) &&
        Objects.equals(this.content, ltsReviewItemHistoryModel.content) &&
        Objects.equals(this.operatorId, ltsReviewItemHistoryModel.operatorId) &&
        Objects.equals(this.operatorName, ltsReviewItemHistoryModel.operatorName) &&
        Objects.equals(this.operatingTime, ltsReviewItemHistoryModel.operatingTime);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, reviewItemId, content, operatorId, operatorName, operatingTime);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsReviewItemHistoryModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    reviewItemId: ").append(toIndentedString(reviewItemId)).append("\n");
    sb.append("    content: ").append(toIndentedString(content)).append("\n");
    sb.append("    operatorId: ").append(toIndentedString(operatorId)).append("\n");
    sb.append("    operatorName: ").append(toIndentedString(operatorName)).append("\n");
    sb.append("    operatingTime: ").append(toIndentedString(operatingTime)).append("\n");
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

