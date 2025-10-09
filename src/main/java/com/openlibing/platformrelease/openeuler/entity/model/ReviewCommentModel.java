package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class ReviewCommentModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("reviewId")
  private String reviewId = null;

  @JsonProperty("fieldItemId")
  private String fieldItemId = null;

  @JsonProperty("userId")
  private String userId = null;

  @JsonProperty("userName")
  private String userName = null;

  @JsonProperty("userRole")
  private String userRole = null;

  @JsonProperty("comment")
  private String comment = null;

  @JsonProperty("status")
  private String status = null;

  public ReviewCommentModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public ReviewCommentModel reviewId(String reviewId) {
    this.reviewId = reviewId;
    return this;
  }

  public String getReviewId() {
    return reviewId;
  }

  public void setReviewId(String reviewId) {
    this.reviewId = reviewId;
  }

  public ReviewCommentModel fieldItemId(String fieldItemId) {
    this.fieldItemId = fieldItemId;
    return this;
  }

  public String getFieldItemId() {
    return fieldItemId;
  }

  public void setFieldItemId(String fieldItemId) {
    this.fieldItemId = fieldItemId;
  }

  public ReviewCommentModel userId(String userId) {
    this.userId = userId;
    return this;
  }

  public String getUserId() {
    return userId;
  }

  public void setUserId(String userId) {
    this.userId = userId;
  }

  public ReviewCommentModel userName(String userName) {
    this.userName = userName;
    return this;
  }

  public String getUserName() {
    return userName;
  }

  public void setUserName(String userName) {
    this.userName = userName;
  }

  public ReviewCommentModel userRole(String userRole) {
    this.userRole = userRole;
    return this;
  }

  public String getUserRole() {
    return userRole;
  }

  public void setUserRole(String userRole) {
    this.userRole = userRole;
  }

  public ReviewCommentModel comment(String comment) {
    this.comment = comment;
    return this;
  }

  public String getComment() {
    return comment;
  }

  public void setComment(String comment) {
    this.comment = comment;
  }

  public ReviewCommentModel status(String status) {
    this.status = status;
    return this;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ReviewCommentModel reviewCommentModel = (ReviewCommentModel) o;
    return Objects.equals(this.id, reviewCommentModel.id) &&
        Objects.equals(this.reviewId, reviewCommentModel.reviewId) &&
        Objects.equals(this.fieldItemId, reviewCommentModel.fieldItemId) &&
        Objects.equals(this.userId, reviewCommentModel.userId) &&
        Objects.equals(this.userName, reviewCommentModel.userName) &&
        Objects.equals(this.userRole, reviewCommentModel.userRole) &&
        Objects.equals(this.comment, reviewCommentModel.comment) &&
        Objects.equals(this.status, reviewCommentModel.status);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, reviewId, fieldItemId, userId, userName, userRole, comment, status);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ReviewCommentModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    reviewId: ").append(toIndentedString(reviewId)).append("\n");
    sb.append("    fieldItemId: ").append(toIndentedString(fieldItemId)).append("\n");
    sb.append("    userId: ").append(toIndentedString(userId)).append("\n");
    sb.append("    userName: ").append(toIndentedString(userName)).append("\n");
    sb.append("    userRole: ").append(toIndentedString(userRole)).append("\n");
    sb.append("    comment: ").append(toIndentedString(comment)).append("\n");
    sb.append("    status: ").append(toIndentedString(status)).append("\n");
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

