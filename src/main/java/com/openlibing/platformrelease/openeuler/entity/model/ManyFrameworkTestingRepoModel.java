package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class ManyFrameworkTestingRepoModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("manyFrameworkReviewId")
  private String manyFrameworkReviewId = null;

  @JsonProperty("repoType")
  private String repoType = null;

  @JsonProperty("repoUrl")
  private String repoUrl = null;

  @JsonProperty("isDelete")
  private Integer isDelete = null;

  public ManyFrameworkTestingRepoModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public ManyFrameworkTestingRepoModel manyFrameworkReviewId(String manyFrameworkReviewId) {
    this.manyFrameworkReviewId = manyFrameworkReviewId;
    return this;
  }

  public String getManyFrameworkReviewId() {
    return manyFrameworkReviewId;
  }

  public void setManyFrameworkReviewId(String manyFrameworkReviewId) {
    this.manyFrameworkReviewId = manyFrameworkReviewId;
  }

  public ManyFrameworkTestingRepoModel repoType(String repoType) {
    this.repoType = repoType;
    return this;
  }

  public String getRepoType() {
    return repoType;
  }

  public void setRepoType(String repoType) {
    this.repoType = repoType;
  }

  public ManyFrameworkTestingRepoModel repoUrl(String repoUrl) {
    this.repoUrl = repoUrl;
    return this;
  }

  public String getRepoUrl() {
    return repoUrl;
  }

  public void setRepoUrl(String repoUrl) {
    this.repoUrl = repoUrl;
  }

  public ManyFrameworkTestingRepoModel isDelete(Integer isDelete) {
    this.isDelete = isDelete;
    return this;
  }

  public Integer getIsDelete() {
    return isDelete;
  }

  public void setIsDelete(Integer isDelete) {
    this.isDelete = isDelete;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ManyFrameworkTestingRepoModel manyFrameworkTestingRepoModel = (ManyFrameworkTestingRepoModel) o;
    return Objects.equals(this.id, manyFrameworkTestingRepoModel.id) &&
        Objects.equals(this.manyFrameworkReviewId, manyFrameworkTestingRepoModel.manyFrameworkReviewId) &&
        Objects.equals(this.repoType, manyFrameworkTestingRepoModel.repoType) &&
        Objects.equals(this.repoUrl, manyFrameworkTestingRepoModel.repoUrl) &&
        Objects.equals(this.isDelete, manyFrameworkTestingRepoModel.isDelete);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, manyFrameworkReviewId, repoType, repoUrl, isDelete);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ManyFrameworkTestingRepoModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    manyFrameworkReviewId: ").append(toIndentedString(manyFrameworkReviewId)).append("\n");
    sb.append("    repoType: ").append(toIndentedString(repoType)).append("\n");
    sb.append("    repoUrl: ").append(toIndentedString(repoUrl)).append("\n");
    sb.append("    isDelete: ").append(toIndentedString(isDelete)).append("\n");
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

