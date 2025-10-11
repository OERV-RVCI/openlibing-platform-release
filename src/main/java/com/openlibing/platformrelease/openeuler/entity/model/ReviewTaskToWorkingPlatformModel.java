package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class ReviewTaskToWorkingPlatformModel   {
  @JsonProperty("pageSize")
  private Integer pageSize = null;

  @JsonProperty("currentPage")
  private Integer currentPage = null;

  @JsonProperty("userId")
  private String userId = null;

  @JsonProperty("reviewStatus")
  private String reviewStatus = null;

  @JsonProperty("reviewItemStatus")
  private String reviewItemStatus = null;

  @JsonProperty("isCreatorId")
  private Boolean isCreatorId = null;

  public ReviewTaskToWorkingPlatformModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public ReviewTaskToWorkingPlatformModel currentPage(Integer currentPage) {
    this.currentPage = currentPage;
    return this;
  }

  public Integer getCurrentPage() {
    return currentPage;
  }

  public void setCurrentPage(Integer currentPage) {
    this.currentPage = currentPage;
  }

  public ReviewTaskToWorkingPlatformModel userId(String userId) {
    this.userId = userId;
    return this;
  }

  public String getUserId() {
    return userId;
  }

  public void setUserId(String userId) {
    this.userId = userId;
  }

  public ReviewTaskToWorkingPlatformModel reviewStatus(String reviewStatus) {
    this.reviewStatus = reviewStatus;
    return this;
  }

  public String getReviewStatus() {
    return reviewStatus;
  }

  public void setReviewStatus(String reviewStatus) {
    this.reviewStatus = reviewStatus;
  }

  public ReviewTaskToWorkingPlatformModel reviewItemStatus(String reviewItemStatus) {
    this.reviewItemStatus = reviewItemStatus;
    return this;
  }

  public String getReviewItemStatus() {
    return reviewItemStatus;
  }

  public void setReviewItemStatus(String reviewItemStatus) {
    this.reviewItemStatus = reviewItemStatus;
  }

  public ReviewTaskToWorkingPlatformModel isCreatorId(Boolean isCreatorId) {
    this.isCreatorId = isCreatorId;
    return this;
  }

  public Boolean getIsCreatorId() {
    return isCreatorId;
  }

  public void setIsCreatorId(Boolean isCreatorId) {
    this.isCreatorId = isCreatorId;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ReviewTaskToWorkingPlatformModel reviewTaskToWorkingPlatformModel = (ReviewTaskToWorkingPlatformModel) o;
    return Objects.equals(this.pageSize, reviewTaskToWorkingPlatformModel.pageSize) &&
        Objects.equals(this.currentPage, reviewTaskToWorkingPlatformModel.currentPage) &&
        Objects.equals(this.userId, reviewTaskToWorkingPlatformModel.userId) &&
        Objects.equals(this.reviewStatus, reviewTaskToWorkingPlatformModel.reviewStatus) &&
        Objects.equals(this.reviewItemStatus, reviewTaskToWorkingPlatformModel.reviewItemStatus) &&
        Objects.equals(this.isCreatorId, reviewTaskToWorkingPlatformModel.isCreatorId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(pageSize, currentPage, userId, reviewStatus, reviewItemStatus, isCreatorId);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ReviewTaskToWorkingPlatformModel {\n");
    
    sb.append("    pageSize: ").append(toIndentedString(pageSize)).append("\n");
    sb.append("    currentPage: ").append(toIndentedString(currentPage)).append("\n");
    sb.append("    userId: ").append(toIndentedString(userId)).append("\n");
    sb.append("    reviewStatus: ").append(toIndentedString(reviewStatus)).append("\n");
    sb.append("    reviewItemStatus: ").append(toIndentedString(reviewItemStatus)).append("\n");
    sb.append("    isCreatorId: ").append(toIndentedString(isCreatorId)).append("\n");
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

