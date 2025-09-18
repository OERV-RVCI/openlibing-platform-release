package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class ExecuteTagModel   {
  @JsonProperty("reviewId")
  private String reviewId = null;

  @JsonProperty("tagType")
  private String tagType = null;

  @JsonProperty("tagPackage")
  private String tagPackage = null;

  public ExecuteTagModel reviewId(String reviewId) {
    this.reviewId = reviewId;
    return this;
  }

  public String getReviewId() {
    return reviewId;
  }

  public void setReviewId(String reviewId) {
    this.reviewId = reviewId;
  }

  public ExecuteTagModel tagType(String tagType) {
    this.tagType = tagType;
    return this;
  }

  public String getTagType() {
    return tagType;
  }

  public void setTagType(String tagType) {
    this.tagType = tagType;
  }

  public ExecuteTagModel tagPackage(String tagPackage) {
    this.tagPackage = tagPackage;
    return this;
  }

  public String getTagPackage() {
    return tagPackage;
  }

  public void setTagPackage(String tagPackage) {
    this.tagPackage = tagPackage;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ExecuteTagModel executeTagModel = (ExecuteTagModel) o;
    return Objects.equals(this.reviewId, executeTagModel.reviewId) &&
        Objects.equals(this.tagType, executeTagModel.tagType) &&
        Objects.equals(this.tagPackage, executeTagModel.tagPackage);
  }

  @Override
  public int hashCode() {
    return Objects.hash(reviewId, tagType, tagPackage);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ExecuteTagModel {\n");
    
    sb.append("    reviewId: ").append(toIndentedString(reviewId)).append("\n");
    sb.append("    tagType: ").append(toIndentedString(tagType)).append("\n");
    sb.append("    tagPackage: ").append(toIndentedString(tagPackage)).append("\n");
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

