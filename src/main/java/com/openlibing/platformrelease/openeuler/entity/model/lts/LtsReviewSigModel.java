package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import jakarta.validation.constraints.NotBlank;

import java.util.Objects;

public class LtsReviewSigModel   {
  @JsonProperty("id")
  @NotBlank(message = "id不能为空", groups = {CommonGroups.updateData.class})
  private String id = null;

  @JsonProperty("sigName")
  @NotBlank(message = "名称不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
  private String sigName = null;

  @JsonProperty("delFlag")
  private String delFlag = null;

  @JsonProperty("creatorId")
  private String creatorId = null;

  @JsonProperty("creatorName")
  private String creatorName = null;

  @JsonProperty("createTime")
  private String createTime = null;

  @JsonProperty("updaterId")
  private String updaterId = null;

  @JsonProperty("updaterName")
  private String updaterName = null;

  @JsonProperty("updateTime")
  private String updateTime = null;

  @JsonProperty("usedFlag")
  private String usedFlag = null;

  @JsonProperty("pageSize")
  private Integer pageSize = null;

  @JsonProperty("currentPage")
  private Integer currentPage = null;

  public LtsReviewSigModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsReviewSigModel sigName(String sigName) {
    this.sigName = sigName;
    return this;
  }

  public String getSigName() {
    return sigName;
  }

  public void setSigName(String sigName) {
    this.sigName = sigName;
  }

  public LtsReviewSigModel delFlag(String delFlag) {
    this.delFlag = delFlag;
    return this;
  }

  public String getDelFlag() {
    return delFlag;
  }

  public void setDelFlag(String delFlag) {
    this.delFlag = delFlag;
  }

  public LtsReviewSigModel creatorId(String creatorId) {
    this.creatorId = creatorId;
    return this;
  }

  public String getCreatorId() {
    return creatorId;
  }

  public void setCreatorId(String creatorId) {
    this.creatorId = creatorId;
  }

  public LtsReviewSigModel creatorName(String creatorName) {
    this.creatorName = creatorName;
    return this;
  }

  public String getCreatorName() {
    return creatorName;
  }

  public void setCreatorName(String creatorName) {
    this.creatorName = creatorName;
  }

  public LtsReviewSigModel createTime(String createTime) {
    this.createTime = createTime;
    return this;
  }

  public String getCreateTime() {
    return createTime;
  }

  public void setCreateTime(String createTime) {
    this.createTime = createTime;
  }

  public LtsReviewSigModel updaterId(String updaterId) {
    this.updaterId = updaterId;
    return this;
  }

  public String getUpdaterId() {
    return updaterId;
  }

  public void setUpdaterId(String updaterId) {
    this.updaterId = updaterId;
  }

  public LtsReviewSigModel updaterName(String updaterName) {
    this.updaterName = updaterName;
    return this;
  }

  public String getUpdaterName() {
    return updaterName;
  }

  public void setUpdaterName(String updaterName) {
    this.updaterName = updaterName;
  }

  public LtsReviewSigModel updateTime(String updateTime) {
    this.updateTime = updateTime;
    return this;
  }

  public String getUpdateTime() {
    return updateTime;
  }

  public void setUpdateTime(String updateTime) {
    this.updateTime = updateTime;
  }

  public LtsReviewSigModel usedFlag(String usedFlag) {
    this.usedFlag = usedFlag;
    return this;
  }

  public String getUsedFlag() {
    return usedFlag;
  }

  public void setUsedFlag(String usedFlag) {
    this.usedFlag = usedFlag;
  }

  public LtsReviewSigModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public LtsReviewSigModel currentPage(Integer currentPage) {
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
    LtsReviewSigModel ltsReviewSigModel = (LtsReviewSigModel) o;
    return Objects.equals(this.id, ltsReviewSigModel.id) &&
        Objects.equals(this.sigName, ltsReviewSigModel.sigName) &&
        Objects.equals(this.delFlag, ltsReviewSigModel.delFlag) &&
        Objects.equals(this.creatorId, ltsReviewSigModel.creatorId) &&
        Objects.equals(this.creatorName, ltsReviewSigModel.creatorName) &&
        Objects.equals(this.createTime, ltsReviewSigModel.createTime) &&
        Objects.equals(this.updaterId, ltsReviewSigModel.updaterId) &&
        Objects.equals(this.updaterName, ltsReviewSigModel.updaterName) &&
        Objects.equals(this.updateTime, ltsReviewSigModel.updateTime) &&
        Objects.equals(this.usedFlag, ltsReviewSigModel.usedFlag) &&
        Objects.equals(this.pageSize, ltsReviewSigModel.pageSize) &&
        Objects.equals(this.currentPage, ltsReviewSigModel.currentPage);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, sigName, delFlag, creatorId, creatorName, createTime, updaterId, updaterName, updateTime, usedFlag, pageSize, currentPage);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsReviewSigModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    sigName: ").append(toIndentedString(sigName)).append("\n");
    sb.append("    delFlag: ").append(toIndentedString(delFlag)).append("\n");
    sb.append("    creatorId: ").append(toIndentedString(creatorId)).append("\n");
    sb.append("    creatorName: ").append(toIndentedString(creatorName)).append("\n");
    sb.append("    createTime: ").append(toIndentedString(createTime)).append("\n");
    sb.append("    updaterId: ").append(toIndentedString(updaterId)).append("\n");
    sb.append("    updaterName: ").append(toIndentedString(updaterName)).append("\n");
    sb.append("    updateTime: ").append(toIndentedString(updateTime)).append("\n");
    sb.append("    usedFlag: ").append(toIndentedString(usedFlag)).append("\n");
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

