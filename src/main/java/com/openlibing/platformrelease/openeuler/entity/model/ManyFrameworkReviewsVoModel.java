package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import jakarta.validation.constraints.NotBlank;

import java.util.Objects;

public class ManyFrameworkReviewsVoModel   {
  @JsonProperty("id")
  @NotBlank(message = "id不能为空", groups = {CommonGroups.updateData.class})
  private String id = null;

  @JsonProperty("projectId")
  private String projectId = null;

  @JsonProperty("reviewName")
  @NotBlank(message = "评审单名称不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
  private String reviewName = null;

  @JsonProperty("decisionMakerId")
  @NotBlank(message = "决策人不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
  private String decisionMakerId = null;

  @JsonProperty("releaseDescription")
  private String releaseDescription = null;

  public ManyFrameworkReviewsVoModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public ManyFrameworkReviewsVoModel projectId(String projectId) {
    this.projectId = projectId;
    return this;
  }

  public String getProjectId() {
    return projectId;
  }

  public void setProjectId(String projectId) {
    this.projectId = projectId;
  }

  public ManyFrameworkReviewsVoModel reviewName(String reviewName) {
    this.reviewName = reviewName;
    return this;
  }

  public String getReviewName() {
    return reviewName;
  }

  public void setReviewName(String reviewName) {
    this.reviewName = reviewName;
  }

  public ManyFrameworkReviewsVoModel decisionMakerId(String decisionMakerId) {
    this.decisionMakerId = decisionMakerId;
    return this;
  }

  public String getDecisionMakerId() {
    return decisionMakerId;
  }

  public void setDecisionMakerId(String decisionMakerId) {
    this.decisionMakerId = decisionMakerId;
  }

  public ManyFrameworkReviewsVoModel releaseDescription(String releaseDescription) {
    this.releaseDescription = releaseDescription;
    return this;
  }

  public String getReleaseDescription() {
    return releaseDescription;
  }

  public void setReleaseDescription(String releaseDescription) {
    this.releaseDescription = releaseDescription;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ManyFrameworkReviewsVoModel manyFrameworkReviewsVoModel = (ManyFrameworkReviewsVoModel) o;
    return Objects.equals(this.id, manyFrameworkReviewsVoModel.id) &&
        Objects.equals(this.projectId, manyFrameworkReviewsVoModel.projectId) &&
        Objects.equals(this.reviewName, manyFrameworkReviewsVoModel.reviewName) &&
        Objects.equals(this.decisionMakerId, manyFrameworkReviewsVoModel.decisionMakerId) &&
        Objects.equals(this.releaseDescription, manyFrameworkReviewsVoModel.releaseDescription);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, projectId, reviewName, decisionMakerId, releaseDescription);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ManyFrameworkReviewsVoModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    projectId: ").append(toIndentedString(projectId)).append("\n");
    sb.append("    reviewName: ").append(toIndentedString(reviewName)).append("\n");
    sb.append("    decisionMakerId: ").append(toIndentedString(decisionMakerId)).append("\n");
    sb.append("    releaseDescription: ").append(toIndentedString(releaseDescription)).append("\n");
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

