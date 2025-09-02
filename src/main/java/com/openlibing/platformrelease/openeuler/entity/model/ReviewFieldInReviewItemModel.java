package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ReviewFieldInReviewItemModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("reviewId")
  private String reviewId = null;

  @JsonProperty("fieldId")
  private String fieldId = null;

  @JsonProperty("fieldItemId")
  private String fieldItemId = null;

  @JsonProperty("status")
  private String status = null;

  @JsonProperty("comment")
  private List<ReviewCommentModel> comment = new ArrayList<ReviewCommentModel>();

  @JsonProperty("content")
  private String content = null;

  @JsonProperty("reviewers")
  private List<String> reviewers = new ArrayList<String>();

  @JsonProperty("createTime")
  private String createTime = null;

  public ReviewFieldInReviewItemModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public ReviewFieldInReviewItemModel reviewId(String reviewId) {
    this.reviewId = reviewId;
    return this;
  }

  public String getReviewId() {
    return reviewId;
  }

  public void setReviewId(String reviewId) {
    this.reviewId = reviewId;
  }

  public ReviewFieldInReviewItemModel fieldId(String fieldId) {
    this.fieldId = fieldId;
    return this;
  }

  public String getFieldId() {
    return fieldId;
  }

  public void setFieldId(String fieldId) {
    this.fieldId = fieldId;
  }

  public ReviewFieldInReviewItemModel fieldItemId(String fieldItemId) {
    this.fieldItemId = fieldItemId;
    return this;
  }

  public String getFieldItemId() {
    return fieldItemId;
  }

  public void setFieldItemId(String fieldItemId) {
    this.fieldItemId = fieldItemId;
  }

  public ReviewFieldInReviewItemModel status(String status) {
    this.status = status;
    return this;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public ReviewFieldInReviewItemModel comment(List<ReviewCommentModel> comment) {
    this.comment = comment;
    return this;
  }

  public ReviewFieldInReviewItemModel addCommentItem(ReviewCommentModel commentItem) {
    this.comment.add(commentItem);
    return this;
  }

  public List<ReviewCommentModel> getComment() {
    return comment;
  }

  public void setComment(List<ReviewCommentModel> comment) {
    this.comment = comment;
  }

  public ReviewFieldInReviewItemModel content(String content) {
    this.content = content;
    return this;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  public ReviewFieldInReviewItemModel reviewers(List<String> reviewers) {
    this.reviewers = reviewers;
    return this;
  }

  public ReviewFieldInReviewItemModel addReviewersItem(String reviewersItem) {
    this.reviewers.add(reviewersItem);
    return this;
  }

  public List<String> getReviewers() {
    return reviewers;
  }

  public void setReviewers(List<String> reviewers) {
    this.reviewers = reviewers;
  }

  public ReviewFieldInReviewItemModel createTime(String createTime) {
    this.createTime = createTime;
    return this;
  }

  public String getCreateTime() {
    return createTime;
  }

  public void setCreateTime(String createTime) {
    this.createTime = createTime;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ReviewFieldInReviewItemModel reviewFieldInReviewItemModel = (ReviewFieldInReviewItemModel) o;
    return Objects.equals(this.id, reviewFieldInReviewItemModel.id) &&
        Objects.equals(this.reviewId, reviewFieldInReviewItemModel.reviewId) &&
        Objects.equals(this.fieldId, reviewFieldInReviewItemModel.fieldId) &&
        Objects.equals(this.fieldItemId, reviewFieldInReviewItemModel.fieldItemId) &&
        Objects.equals(this.status, reviewFieldInReviewItemModel.status) &&
        Objects.equals(this.comment, reviewFieldInReviewItemModel.comment) &&
        Objects.equals(this.content, reviewFieldInReviewItemModel.content) &&
        Objects.equals(this.reviewers, reviewFieldInReviewItemModel.reviewers) &&
        Objects.equals(this.createTime, reviewFieldInReviewItemModel.createTime);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, reviewId, fieldId, fieldItemId, status, comment, content, reviewers, createTime);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ReviewFieldInReviewItemModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    reviewId: ").append(toIndentedString(reviewId)).append("\n");
    sb.append("    fieldId: ").append(toIndentedString(fieldId)).append("\n");
    sb.append("    fieldItemId: ").append(toIndentedString(fieldItemId)).append("\n");
    sb.append("    status: ").append(toIndentedString(status)).append("\n");
    sb.append("    comment: ").append(toIndentedString(comment)).append("\n");
    sb.append("    content: ").append(toIndentedString(content)).append("\n");
    sb.append("    reviewers: ").append(toIndentedString(reviewers)).append("\n");
    sb.append("    createTime: ").append(toIndentedString(createTime)).append("\n");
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

