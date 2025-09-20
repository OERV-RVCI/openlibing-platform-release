package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ReviewFieldWriteModel   {
  @JsonProperty("id")
  @NotBlank(message = "id不能为空", groups = {CommonGroups.updateData.class})
  private String id = null;

  @JsonProperty("createTime")
  private String createTime = null;

  @JsonProperty("fieldName")
  @NotBlank(message = "领域名称不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
  private String fieldName = null;

  @JsonProperty("reviewers")
  private List<String> reviewers = new ArrayList<String>();

  @JsonProperty("projectId")
  private String projectId = null;

  @JsonProperty("creatorId")
  private String creatorId = null;

  @JsonProperty("deleted")
  private Integer deleted = null;

  public ReviewFieldWriteModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public ReviewFieldWriteModel createTime(String createTime) {
    this.createTime = createTime;
    return this;
  }

  public String getCreateTime() {
    return createTime;
  }

  public void setCreateTime(String createTime) {
    this.createTime = createTime;
  }

  public ReviewFieldWriteModel fieldName(String fieldName) {
    this.fieldName = fieldName;
    return this;
  }

  public String getFieldName() {
    return fieldName;
  }

  public void setFieldName(String fieldName) {
    this.fieldName = fieldName;
  }

  public ReviewFieldWriteModel reviewers(List<String> reviewers) {
    this.reviewers = reviewers;
    return this;
  }

  public ReviewFieldWriteModel addReviewersItem(String reviewersItem) {
    this.reviewers.add(reviewersItem);
    return this;
  }

  public List<String> getReviewers() {
    return reviewers;
  }

  public void setReviewers(List<String> reviewers) {
    this.reviewers = reviewers;
  }

  public ReviewFieldWriteModel projectId(String projectId) {
    this.projectId = projectId;
    return this;
  }

  public String getProjectId() {
    return projectId;
  }

  public void setProjectId(String projectId) {
    this.projectId = projectId;
  }

  public ReviewFieldWriteModel creatorId(String creatorId) {
    this.creatorId = creatorId;
    return this;
  }

  public String getCreatorId() {
    return creatorId;
  }

  public void setCreatorId(String creatorId) {
    this.creatorId = creatorId;
  }

  public ReviewFieldWriteModel deleted(Integer deleted) {
    this.deleted = deleted;
    return this;
  }

  public Integer getDeleted() {
    return deleted;
  }

  public void setDeleted(Integer deleted) {
    this.deleted = deleted;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ReviewFieldWriteModel reviewFieldWriteModel = (ReviewFieldWriteModel) o;
    return Objects.equals(this.id, reviewFieldWriteModel.id) &&
        Objects.equals(this.createTime, reviewFieldWriteModel.createTime) &&
        Objects.equals(this.fieldName, reviewFieldWriteModel.fieldName) &&
        Objects.equals(this.reviewers, reviewFieldWriteModel.reviewers) &&
        Objects.equals(this.projectId, reviewFieldWriteModel.projectId) &&
        Objects.equals(this.creatorId, reviewFieldWriteModel.creatorId) &&
        Objects.equals(this.deleted, reviewFieldWriteModel.deleted);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, createTime, fieldName, reviewers, projectId, creatorId, deleted);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ReviewFieldWriteModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    createTime: ").append(toIndentedString(createTime)).append("\n");
    sb.append("    fieldName: ").append(toIndentedString(fieldName)).append("\n");
    sb.append("    reviewers: ").append(toIndentedString(reviewers)).append("\n");
    sb.append("    projectId: ").append(toIndentedString(projectId)).append("\n");
    sb.append("    creatorId: ").append(toIndentedString(creatorId)).append("\n");
    sb.append("    deleted: ").append(toIndentedString(deleted)).append("\n");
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

