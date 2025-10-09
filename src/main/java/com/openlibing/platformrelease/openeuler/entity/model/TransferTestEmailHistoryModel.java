package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class TransferTestEmailHistoryModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("reviewId")
  private String reviewId = null;

  @JsonProperty("title")
  private String title = null;

  @JsonProperty("content")
  private String content = null;

  @JsonProperty("recipientList")
  private String recipientList = null;

  @JsonProperty("carBonCopyList")
  private String carBonCopyList = null;

  @JsonProperty("isDelete")
  private Integer isDelete = null;

  @JsonProperty("createTime")
  private String createTime = null;

  @JsonProperty("creatorId")
  private String creatorId = null;

  public TransferTestEmailHistoryModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public TransferTestEmailHistoryModel reviewId(String reviewId) {
    this.reviewId = reviewId;
    return this;
  }

  public String getReviewId() {
    return reviewId;
  }

  public void setReviewId(String reviewId) {
    this.reviewId = reviewId;
  }

  public TransferTestEmailHistoryModel title(String title) {
    this.title = title;
    return this;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public TransferTestEmailHistoryModel content(String content) {
    this.content = content;
    return this;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  public TransferTestEmailHistoryModel recipientList(String recipientList) {
    this.recipientList = recipientList;
    return this;
  }

  public String getRecipientList() {
    return recipientList;
  }

  public void setRecipientList(String recipientList) {
    this.recipientList = recipientList;
  }

  public TransferTestEmailHistoryModel carBonCopyList(String carBonCopyList) {
    this.carBonCopyList = carBonCopyList;
    return this;
  }

  public String getCarBonCopyList() {
    return carBonCopyList;
  }

  public void setCarBonCopyList(String carBonCopyList) {
    this.carBonCopyList = carBonCopyList;
  }

  public TransferTestEmailHistoryModel isDelete(Integer isDelete) {
    this.isDelete = isDelete;
    return this;
  }

  public Integer getIsDelete() {
    return isDelete;
  }

  public void setIsDelete(Integer isDelete) {
    this.isDelete = isDelete;
  }

  public TransferTestEmailHistoryModel createTime(String createTime) {
    this.createTime = createTime;
    return this;
  }

  public String getCreateTime() {
    return createTime;
  }

  public void setCreateTime(String createTime) {
    this.createTime = createTime;
  }

  public TransferTestEmailHistoryModel creatorId(String creatorId) {
    this.creatorId = creatorId;
    return this;
  }

  public String getCreatorId() {
    return creatorId;
  }

  public void setCreatorId(String creatorId) {
    this.creatorId = creatorId;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    TransferTestEmailHistoryModel transferTestEmailHistoryModel = (TransferTestEmailHistoryModel) o;
    return Objects.equals(this.id, transferTestEmailHistoryModel.id) &&
        Objects.equals(this.reviewId, transferTestEmailHistoryModel.reviewId) &&
        Objects.equals(this.title, transferTestEmailHistoryModel.title) &&
        Objects.equals(this.content, transferTestEmailHistoryModel.content) &&
        Objects.equals(this.recipientList, transferTestEmailHistoryModel.recipientList) &&
        Objects.equals(this.carBonCopyList, transferTestEmailHistoryModel.carBonCopyList) &&
        Objects.equals(this.isDelete, transferTestEmailHistoryModel.isDelete) &&
        Objects.equals(this.createTime, transferTestEmailHistoryModel.createTime) &&
        Objects.equals(this.creatorId, transferTestEmailHistoryModel.creatorId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, reviewId, title, content, recipientList, carBonCopyList, isDelete, createTime, creatorId);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class TransferTestEmailHistoryModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    reviewId: ").append(toIndentedString(reviewId)).append("\n");
    sb.append("    title: ").append(toIndentedString(title)).append("\n");
    sb.append("    content: ").append(toIndentedString(content)).append("\n");
    sb.append("    recipientList: ").append(toIndentedString(recipientList)).append("\n");
    sb.append("    carBonCopyList: ").append(toIndentedString(carBonCopyList)).append("\n");
    sb.append("    isDelete: ").append(toIndentedString(isDelete)).append("\n");
    sb.append("    createTime: ").append(toIndentedString(createTime)).append("\n");
    sb.append("    creatorId: ").append(toIndentedString(creatorId)).append("\n");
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

