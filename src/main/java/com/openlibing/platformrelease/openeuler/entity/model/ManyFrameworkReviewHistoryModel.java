package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class ManyFrameworkReviewHistoryModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("manyFrameworkReviewId")
  private String manyFrameworkReviewId = null;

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

  public ManyFrameworkReviewHistoryModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public ManyFrameworkReviewHistoryModel manyFrameworkReviewId(String manyFrameworkReviewId) {
    this.manyFrameworkReviewId = manyFrameworkReviewId;
    return this;
  }

  public String getManyFrameworkReviewId() {
    return manyFrameworkReviewId;
  }

  public void setManyFrameworkReviewId(String manyFrameworkReviewId) {
    this.manyFrameworkReviewId = manyFrameworkReviewId;
  }

  public ManyFrameworkReviewHistoryModel operateId(String operateId) {
    this.operateId = operateId;
    return this;
  }

  public String getOperateId() {
    return operateId;
  }

  public void setOperateId(String operateId) {
    this.operateId = operateId;
  }

  public ManyFrameworkReviewHistoryModel content(String content) {
    this.content = content;
    return this;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  public ManyFrameworkReviewHistoryModel status(String status) {
    this.status = status;
    return this;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public ManyFrameworkReviewHistoryModel operateTime(String operateTime) {
    this.operateTime = operateTime;
    return this;
  }

  public String getOperateTime() {
    return operateTime;
  }

  public void setOperateTime(String operateTime) {
    this.operateTime = operateTime;
  }

  public ManyFrameworkReviewHistoryModel jobUuid(String jobUuid) {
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
    ManyFrameworkReviewHistoryModel manyFrameworkReviewHistoryModel = (ManyFrameworkReviewHistoryModel) o;
    return Objects.equals(this.id, manyFrameworkReviewHistoryModel.id) &&
        Objects.equals(this.manyFrameworkReviewId, manyFrameworkReviewHistoryModel.manyFrameworkReviewId) &&
        Objects.equals(this.operateId, manyFrameworkReviewHistoryModel.operateId) &&
        Objects.equals(this.content, manyFrameworkReviewHistoryModel.content) &&
        Objects.equals(this.status, manyFrameworkReviewHistoryModel.status) &&
        Objects.equals(this.operateTime, manyFrameworkReviewHistoryModel.operateTime) &&
        Objects.equals(this.jobUuid, manyFrameworkReviewHistoryModel.jobUuid);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, manyFrameworkReviewId, operateId, content, status, operateTime, jobUuid);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ManyFrameworkReviewHistoryModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    manyFrameworkReviewId: ").append(toIndentedString(manyFrameworkReviewId)).append("\n");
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

