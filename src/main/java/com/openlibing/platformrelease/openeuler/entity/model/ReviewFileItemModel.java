package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ReviewFileItemModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("parentId")
  private String parentId = null;

  @JsonProperty("parentDir")
  private String parentDir = null;

  @JsonProperty("projectId")
  private String projectId = null;

  @JsonProperty("reviewId")
  private String reviewId = null;

  @JsonProperty("size")
  private String size = null;

  @JsonProperty("fileName")
  private String fileName = null;

  @JsonProperty("sha1")
  private String sha1 = null;

  @JsonProperty("sha256")
  private String sha256 = null;

  @JsonProperty("children")
  private List<ReviewFileItemModel> children = new ArrayList<ReviewFileItemModel>();

  @JsonProperty("repoType")
  private String repoType = null;

  public ReviewFileItemModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public ReviewFileItemModel parentId(String parentId) {
    this.parentId = parentId;
    return this;
  }

  public String getParentId() {
    return parentId;
  }

  public void setParentId(String parentId) {
    this.parentId = parentId;
  }

  public ReviewFileItemModel parentDir(String parentDir) {
    this.parentDir = parentDir;
    return this;
  }

  public String getParentDir() {
    return parentDir;
  }

  public void setParentDir(String parentDir) {
    this.parentDir = parentDir;
  }

  public ReviewFileItemModel projectId(String projectId) {
    this.projectId = projectId;
    return this;
  }

  public String getProjectId() {
    return projectId;
  }

  public void setProjectId(String projectId) {
    this.projectId = projectId;
  }

  public ReviewFileItemModel reviewId(String reviewId) {
    this.reviewId = reviewId;
    return this;
  }

  public String getReviewId() {
    return reviewId;
  }

  public void setReviewId(String reviewId) {
    this.reviewId = reviewId;
  }

  public ReviewFileItemModel size(String size) {
    this.size = size;
    return this;
  }

  public String getSize() {
    return size;
  }

  public void setSize(String size) {
    this.size = size;
  }

  public ReviewFileItemModel fileName(String fileName) {
    this.fileName = fileName;
    return this;
  }

  public String getFileName() {
    return fileName;
  }

  public void setFileName(String fileName) {
    this.fileName = fileName;
  }

  public ReviewFileItemModel sha1(String sha1) {
    this.sha1 = sha1;
    return this;
  }

  public String getSha1() {
    return sha1;
  }

  public void setSha1(String sha1) {
    this.sha1 = sha1;
  }

  public ReviewFileItemModel sha256(String sha256) {
    this.sha256 = sha256;
    return this;
  }

  public String getSha256() {
    return sha256;
  }

  public void setSha256(String sha256) {
    this.sha256 = sha256;
  }

  public ReviewFileItemModel children(List<ReviewFileItemModel> children) {
    this.children = children;
    return this;
  }

  public ReviewFileItemModel addChildrenItem(ReviewFileItemModel childrenItem) {
    this.children.add(childrenItem);
    return this;
  }

  public List<ReviewFileItemModel> getChildren() {
    return children;
  }

  public void setChildren(List<ReviewFileItemModel> children) {
    this.children = children;
  }

  public ReviewFileItemModel repoType(String repoType) {
    this.repoType = repoType;
    return this;
  }

  public String getRepoType() {
    return repoType;
  }

  public void setRepoType(String repoType) {
    this.repoType = repoType;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ReviewFileItemModel reviewFileItemModel = (ReviewFileItemModel) o;
    return Objects.equals(this.id, reviewFileItemModel.id) &&
        Objects.equals(this.parentId, reviewFileItemModel.parentId) &&
        Objects.equals(this.parentDir, reviewFileItemModel.parentDir) &&
        Objects.equals(this.projectId, reviewFileItemModel.projectId) &&
        Objects.equals(this.reviewId, reviewFileItemModel.reviewId) &&
        Objects.equals(this.size, reviewFileItemModel.size) &&
        Objects.equals(this.fileName, reviewFileItemModel.fileName) &&
        Objects.equals(this.sha1, reviewFileItemModel.sha1) &&
        Objects.equals(this.sha256, reviewFileItemModel.sha256) &&
        Objects.equals(this.children, reviewFileItemModel.children) &&
        Objects.equals(this.repoType, reviewFileItemModel.repoType);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, parentId, parentDir, projectId, reviewId, size, fileName, sha1, sha256, children, repoType);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ReviewFileItemModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    parentId: ").append(toIndentedString(parentId)).append("\n");
    sb.append("    parentDir: ").append(toIndentedString(parentDir)).append("\n");
    sb.append("    projectId: ").append(toIndentedString(projectId)).append("\n");
    sb.append("    reviewId: ").append(toIndentedString(reviewId)).append("\n");
    sb.append("    size: ").append(toIndentedString(size)).append("\n");
    sb.append("    fileName: ").append(toIndentedString(fileName)).append("\n");
    sb.append("    sha1: ").append(toIndentedString(sha1)).append("\n");
    sb.append("    sha256: ").append(toIndentedString(sha256)).append("\n");
    sb.append("    children: ").append(toIndentedString(children)).append("\n");
    sb.append("    repoType: ").append(toIndentedString(repoType)).append("\n");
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

