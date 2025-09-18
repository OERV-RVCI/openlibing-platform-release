package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;

public class CommentAndHistoryModel   {
  @JsonProperty("reviewCommentModel")
  private ReviewCommentModel reviewCommentModel = null;

  @JsonProperty("reviewHistoryModel")
  private ReviewHistoryModel reviewHistoryModel = null;

  public CommentAndHistoryModel reviewCommentModel(ReviewCommentModel reviewCommentModel) {
    this.reviewCommentModel = reviewCommentModel;
    return this;
  }

  public ReviewCommentModel getReviewCommentModel() {
    return reviewCommentModel;
  }

  public void setReviewCommentModel(ReviewCommentModel reviewCommentModel) {
    this.reviewCommentModel = reviewCommentModel;
  }

  public CommentAndHistoryModel reviewHistoryModel(ReviewHistoryModel reviewHistoryModel) {
    this.reviewHistoryModel = reviewHistoryModel;
    return this;
  }

  public ReviewHistoryModel getReviewHistoryModel() {
    return reviewHistoryModel;
  }

  public void setReviewHistoryModel(ReviewHistoryModel reviewHistoryModel) {
    this.reviewHistoryModel = reviewHistoryModel;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    CommentAndHistoryModel commentAndHistoryModel = (CommentAndHistoryModel) o;
    return Objects.equals(this.reviewCommentModel, commentAndHistoryModel.reviewCommentModel) &&
        Objects.equals(this.reviewHistoryModel, commentAndHistoryModel.reviewHistoryModel);
  }

  @Override
  public int hashCode() {
    return Objects.hash(reviewCommentModel, reviewHistoryModel);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class CommentAndHistoryModel {\n");
    
    sb.append("    reviewCommentModel: ").append(toIndentedString(reviewCommentModel)).append("\n");
    sb.append("    reviewHistoryModel: ").append(toIndentedString(reviewHistoryModel)).append("\n");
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

