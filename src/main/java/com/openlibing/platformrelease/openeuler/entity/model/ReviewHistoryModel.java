package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class ReviewHistoryModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("reviewId")
  private String reviewId = null;

  @JsonProperty("operateId")
  private String operateId = null;

  @JsonProperty("content")
  private String content = null;

  @JsonProperty("status")
  private String status = null;

  @JsonProperty("operateTime")
  private String operateTime = null;

  @JsonProperty("jobUuid")
  private String jobUuid = null;

  public ReviewHistoryModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public ReviewHistoryModel reviewId(String reviewId) {
    this.reviewId = reviewId;
    return this;
  }

  public String getReviewId() {
    return reviewId;
  }

  public void setReviewId(String reviewId) {
    this.reviewId = reviewId;
  }

  public ReviewHistoryModel operateId(String operateId) {
    this.operateId = operateId;
    return this;
  }

  public String getOperateId() {
    return operateId;
  }

  public void setOperateId(String operateId) {
    this.operateId = operateId;
  }

  public ReviewHistoryModel content(String content) {
    this.content = content;
    return this;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  public ReviewHistoryModel status(String status) {
    this.status = status;
    return this;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public ReviewHistoryModel operateTime(String operateTime) {
    this.operateTime = operateTime;
    return this;
  }

  public String getOperateTime() {
    return operateTime;
  }

  public void setOperateTime(String operateTime) {
    this.operateTime = operateTime;
  }

  public ReviewHistoryModel jobUuid(String jobUuid) {
    this.jobUuid = jobUuid;
    return this;
  }

  public String getJobUuid() {
    return jobUuid;
  }

  public void setJobUuid(String jobUuid) {
    this.jobUuid = jobUuid;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ReviewHistoryModel reviewHistoryModel = (ReviewHistoryModel) o;
    return Objects.equals(this.id, reviewHistoryModel.id) &&
        Objects.equals(this.reviewId, reviewHistoryModel.reviewId) &&
        Objects.equals(this.operateId, reviewHistoryModel.operateId) &&
        Objects.equals(this.content, reviewHistoryModel.content) &&
        Objects.equals(this.status, reviewHistoryModel.status) &&
        Objects.equals(this.operateTime, reviewHistoryModel.operateTime) &&
        Objects.equals(this.jobUuid, reviewHistoryModel.jobUuid);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, reviewId, operateId, content, status, operateTime, jobUuid);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ReviewHistoryModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    reviewId: ").append(toIndentedString(reviewId)).append("\n");
    sb.append("    operateId: ").append(toIndentedString(operateId)).append("\n");
    sb.append("    content: ").append(toIndentedString(content)).append("\n");
    sb.append("    status: ").append(toIndentedString(status)).append("\n");
    sb.append("    operateTime: ").append(toIndentedString(operateTime)).append("\n");
    sb.append("    jobUuid: ").append(toIndentedString(jobUuid)).append("\n");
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

