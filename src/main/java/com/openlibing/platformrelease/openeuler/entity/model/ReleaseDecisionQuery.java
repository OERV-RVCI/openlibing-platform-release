package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

import java.util.Objects;

public class ReleaseDecisionQuery   {
  @JsonProperty("manyFrameworkReviewId")
  @NotBlank(message = "评审单ID不能为空")
  private String manyFrameworkReviewId = null;

  @JsonProperty("decisionStatus")
  private String decisionStatus = null;

  @JsonProperty("decisionContent")
  private String decisionContent = null;

  public ReleaseDecisionQuery manyFrameworkReviewId(String manyFrameworkReviewId) {
    this.manyFrameworkReviewId = manyFrameworkReviewId;
    return this;
  }

  public String getManyFrameworkReviewId() {
    return manyFrameworkReviewId;
  }

  public void setManyFrameworkReviewId(String manyFrameworkReviewId) {
    this.manyFrameworkReviewId = manyFrameworkReviewId;
  }

  public ReleaseDecisionQuery decisionStatus(String decisionStatus) {
    this.decisionStatus = decisionStatus;
    return this;
  }

  public String getDecisionStatus() {
    return decisionStatus;
  }

  public void setDecisionStatus(String decisionStatus) {
    this.decisionStatus = decisionStatus;
  }

  public ReleaseDecisionQuery decisionContent(String decisionContent) {
    this.decisionContent = decisionContent;
    return this;
  }

  public String getDecisionContent() {
    return decisionContent;
  }

  public void setDecisionContent(String decisionContent) {
    this.decisionContent = decisionContent;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ReleaseDecisionQuery releaseDecisionQuery = (ReleaseDecisionQuery) o;
    return Objects.equals(this.manyFrameworkReviewId, releaseDecisionQuery.manyFrameworkReviewId) &&
        Objects.equals(this.decisionStatus, releaseDecisionQuery.decisionStatus) &&
        Objects.equals(this.decisionContent, releaseDecisionQuery.decisionContent);
  }

  @Override
  public int hashCode() {
    return Objects.hash(manyFrameworkReviewId, decisionStatus, decisionContent);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ReleaseDecisionQuery {\n");
    
    sb.append("    manyFrameworkReviewId: ").append(toIndentedString(manyFrameworkReviewId)).append("\n");
    sb.append("    decisionStatus: ").append(toIndentedString(decisionStatus)).append("\n");
    sb.append("    decisionContent: ").append(toIndentedString(decisionContent)).append("\n");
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

