package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ReviewFieldItemWriteModel   {
  @JsonProperty("id")
  @NotBlank(message = "id不能为空", groups = {CommonGroups.updateData.class})
  private String id = null;

  @JsonProperty("fieldId")
  private String fieldId = null;

  @JsonProperty("content")
  private String content = null;

  @JsonProperty("comment")
  @NotBlank(message = "评审项不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
  private String comment = null;

  @JsonProperty("creatorId")
  private String creatorId = null;

  @JsonProperty("createTime")
  private String createTime = null;

  @JsonProperty("deleted")
  private Integer deleted = null;

  @JsonProperty("versionType")
  private List<String> versionType = new ArrayList<String>();

  @JsonProperty("pageSize")
  @NotNull(message = "页大小不能为空", groups = {CommonGroups.queryData.class})
  @Min(value = 1, message = "页大小不能小于1", groups = {CommonGroups.queryData.class})
  @Max(value = 100, message = "页大小不能大于100", groups = {CommonGroups.queryData.class})
  private Integer pageSize = null;

  @JsonProperty("currentPage")
  @NotNull(message = "页码不能为空", groups = {CommonGroups.queryData.class})
  @Min(value = 1, message = "页码不能小于1", groups = {CommonGroups.queryData.class})
  @Max(value = 1000000, message = "页码不能大于1000000", groups = {CommonGroups.queryData.class})
  private Integer currentPage = null;

  public ReviewFieldItemWriteModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public ReviewFieldItemWriteModel fieldId(String fieldId) {
    this.fieldId = fieldId;
    return this;
  }

  public String getFieldId() {
    return fieldId;
  }

  public void setFieldId(String fieldId) {
    this.fieldId = fieldId;
  }

  public ReviewFieldItemWriteModel content(String content) {
    this.content = content;
    return this;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  public ReviewFieldItemWriteModel comment(String comment) {
    this.comment = comment;
    return this;
  }

  public String getComment() {
    return comment;
  }

  public void setComment(String comment) {
    this.comment = comment;
  }

  public ReviewFieldItemWriteModel creatorId(String creatorId) {
    this.creatorId = creatorId;
    return this;
  }

  public String getCreatorId() {
    return creatorId;
  }

  public void setCreatorId(String creatorId) {
    this.creatorId = creatorId;
  }

  public ReviewFieldItemWriteModel createTime(String createTime) {
    this.createTime = createTime;
    return this;
  }

  public String getCreateTime() {
    return createTime;
  }

  public void setCreateTime(String createTime) {
    this.createTime = createTime;
  }

  public ReviewFieldItemWriteModel deleted(Integer deleted) {
    this.deleted = deleted;
    return this;
  }

  public Integer getDeleted() {
    return deleted;
  }

  public void setDeleted(Integer deleted) {
    this.deleted = deleted;
  }

  public ReviewFieldItemWriteModel versionType(List<String> versionType) {
    this.versionType = versionType;
    return this;
  }

  public ReviewFieldItemWriteModel addVersionTypeItem(String versionTypeItem) {
    this.versionType.add(versionTypeItem);
    return this;
  }

  public List<String> getVersionType() {
    return versionType;
  }

  public void setVersionType(List<String> versionType) {
    this.versionType = versionType;
  }

  public ReviewFieldItemWriteModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public ReviewFieldItemWriteModel currentPage(Integer currentPage) {
    this.currentPage = currentPage;
    return this;
  }

  public Integer getCurrentPage() {
    return currentPage;
  }

  public void setCurrentPage(Integer currentPage) {
    this.currentPage = currentPage;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ReviewFieldItemWriteModel reviewFieldItemWriteModel = (ReviewFieldItemWriteModel) o;
    return Objects.equals(this.id, reviewFieldItemWriteModel.id) &&
        Objects.equals(this.fieldId, reviewFieldItemWriteModel.fieldId) &&
        Objects.equals(this.content, reviewFieldItemWriteModel.content) &&
        Objects.equals(this.comment, reviewFieldItemWriteModel.comment) &&
        Objects.equals(this.creatorId, reviewFieldItemWriteModel.creatorId) &&
        Objects.equals(this.createTime, reviewFieldItemWriteModel.createTime) &&
        Objects.equals(this.deleted, reviewFieldItemWriteModel.deleted) &&
        Objects.equals(this.versionType, reviewFieldItemWriteModel.versionType) &&
        Objects.equals(this.pageSize, reviewFieldItemWriteModel.pageSize) &&
        Objects.equals(this.currentPage, reviewFieldItemWriteModel.currentPage);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, fieldId, content, comment, creatorId, createTime, deleted, versionType, pageSize, currentPage);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ReviewFieldItemWriteModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    fieldId: ").append(toIndentedString(fieldId)).append("\n");
    sb.append("    content: ").append(toIndentedString(content)).append("\n");
    sb.append("    comment: ").append(toIndentedString(comment)).append("\n");
    sb.append("    creatorId: ").append(toIndentedString(creatorId)).append("\n");
    sb.append("    createTime: ").append(toIndentedString(createTime)).append("\n");
    sb.append("    deleted: ").append(toIndentedString(deleted)).append("\n");
    sb.append("    versionType: ").append(toIndentedString(versionType)).append("\n");
    sb.append("    pageSize: ").append(toIndentedString(pageSize)).append("\n");
    sb.append("    currentPage: ").append(toIndentedString(currentPage)).append("\n");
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

