package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

public class LtsReviewVersionModel   {
  @JsonProperty("id")
  @NotBlank(message = "id不能为空", groups = {CommonGroups.updateData.class})
  private String id = null;

  @JsonProperty("versionName")
  @NotBlank(message = "名称不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
  private String versionName = null;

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
  @NotNull(message = "页大小不能为空", groups = {CommonGroups.queryData.class})
  @Min(value = 1, message = "页大小不能小于1", groups = {CommonGroups.queryData.class})
  @Max(value = 100, message = "页大小不能大于100", groups = {CommonGroups.queryData.class})
  private Integer pageSize = null;

  @JsonProperty("currentPage")
  @NotNull(message = "页码不能为空", groups = {CommonGroups.queryData.class})
  @Min(value = 1, message = "页码不能小于1", groups = {CommonGroups.queryData.class})
  @Max(value = 1000000, message = "页码不能大于1000000", groups = {CommonGroups.queryData.class})
  private Integer currentPage = null;

  public LtsReviewVersionModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsReviewVersionModel versionName(String versionName) {
    this.versionName = versionName;
    return this;
  }

  public String getVersionName() {
    return versionName;
  }

  public void setVersionName(String versionName) {
    this.versionName = versionName;
  }

  public LtsReviewVersionModel delFlag(String delFlag) {
    this.delFlag = delFlag;
    return this;
  }

  public String getDelFlag() {
    return delFlag;
  }

  public void setDelFlag(String delFlag) {
    this.delFlag = delFlag;
  }

  public LtsReviewVersionModel creatorId(String creatorId) {
    this.creatorId = creatorId;
    return this;
  }

  public String getCreatorId() {
    return creatorId;
  }

  public void setCreatorId(String creatorId) {
    this.creatorId = creatorId;
  }

  public LtsReviewVersionModel creatorName(String creatorName) {
    this.creatorName = creatorName;
    return this;
  }

  public String getCreatorName() {
    return creatorName;
  }

  public void setCreatorName(String creatorName) {
    this.creatorName = creatorName;
  }

  public LtsReviewVersionModel createTime(String createTime) {
    this.createTime = createTime;
    return this;
  }

  public String getCreateTime() {
    return createTime;
  }

  public void setCreateTime(String createTime) {
    this.createTime = createTime;
  }

  public LtsReviewVersionModel updaterId(String updaterId) {
    this.updaterId = updaterId;
    return this;
  }

  public String getUpdaterId() {
    return updaterId;
  }

  public void setUpdaterId(String updaterId) {
    this.updaterId = updaterId;
  }

  public LtsReviewVersionModel updaterName(String updaterName) {
    this.updaterName = updaterName;
    return this;
  }

  public String getUpdaterName() {
    return updaterName;
  }

  public void setUpdaterName(String updaterName) {
    this.updaterName = updaterName;
  }

  public LtsReviewVersionModel updateTime(String updateTime) {
    this.updateTime = updateTime;
    return this;
  }

  public String getUpdateTime() {
    return updateTime;
  }

  public void setUpdateTime(String updateTime) {
    this.updateTime = updateTime;
  }

  public LtsReviewVersionModel usedFlag(String usedFlag) {
    this.usedFlag = usedFlag;
    return this;
  }

  public String getUsedFlag() {
    return usedFlag;
  }

  public void setUsedFlag(String usedFlag) {
    this.usedFlag = usedFlag;
  }

  public LtsReviewVersionModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public LtsReviewVersionModel currentPage(Integer currentPage) {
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
    LtsReviewVersionModel ltsReviewVersionModel = (LtsReviewVersionModel) o;
    return Objects.equals(this.id, ltsReviewVersionModel.id) &&
        Objects.equals(this.versionName, ltsReviewVersionModel.versionName) &&
        Objects.equals(this.delFlag, ltsReviewVersionModel.delFlag) &&
        Objects.equals(this.creatorId, ltsReviewVersionModel.creatorId) &&
        Objects.equals(this.creatorName, ltsReviewVersionModel.creatorName) &&
        Objects.equals(this.createTime, ltsReviewVersionModel.createTime) &&
        Objects.equals(this.updaterId, ltsReviewVersionModel.updaterId) &&
        Objects.equals(this.updaterName, ltsReviewVersionModel.updaterName) &&
        Objects.equals(this.updateTime, ltsReviewVersionModel.updateTime) &&
        Objects.equals(this.usedFlag, ltsReviewVersionModel.usedFlag) &&
        Objects.equals(this.pageSize, ltsReviewVersionModel.pageSize) &&
        Objects.equals(this.currentPage, ltsReviewVersionModel.currentPage);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, versionName, delFlag, creatorId, creatorName, createTime, updaterId, updaterName, updateTime, usedFlag, pageSize, currentPage);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsReviewVersionModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    versionName: ").append(toIndentedString(versionName)).append("\n");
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

