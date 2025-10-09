package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

public class LtsReviewSigMemberModel   {
  @JsonProperty("id")
  @NotBlank(message = "id不能为空", groups = {CommonGroups.updateData.class})
  private String id = null;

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

  @JsonProperty("sigId")
  @NotBlank(message = "sigId不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
  private String sigId = null;

  @JsonProperty("sigMemberRole")
  @NotBlank(message = "sigMemberRole不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
  private String sigMemberRole = null;

  @JsonProperty("sigMemberId")
  @NotBlank(message = "sigMemberId不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
  private String sigMemberId = null;

  @JsonProperty("sigMemberName")
  private String sigMemberName = null;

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

  public LtsReviewSigMemberModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsReviewSigMemberModel delFlag(String delFlag) {
    this.delFlag = delFlag;
    return this;
  }

  public String getDelFlag() {
    return delFlag;
  }

  public void setDelFlag(String delFlag) {
    this.delFlag = delFlag;
  }

  public LtsReviewSigMemberModel creatorId(String creatorId) {
    this.creatorId = creatorId;
    return this;
  }

  public String getCreatorId() {
    return creatorId;
  }

  public void setCreatorId(String creatorId) {
    this.creatorId = creatorId;
  }

  public LtsReviewSigMemberModel creatorName(String creatorName) {
    this.creatorName = creatorName;
    return this;
  }

  public String getCreatorName() {
    return creatorName;
  }

  public void setCreatorName(String creatorName) {
    this.creatorName = creatorName;
  }

  public LtsReviewSigMemberModel createTime(String createTime) {
    this.createTime = createTime;
    return this;
  }

  public String getCreateTime() {
    return createTime;
  }

  public void setCreateTime(String createTime) {
    this.createTime = createTime;
  }

  public LtsReviewSigMemberModel updaterId(String updaterId) {
    this.updaterId = updaterId;
    return this;
  }

  public String getUpdaterId() {
    return updaterId;
  }

  public void setUpdaterId(String updaterId) {
    this.updaterId = updaterId;
  }

  public LtsReviewSigMemberModel updaterName(String updaterName) {
    this.updaterName = updaterName;
    return this;
  }

  public String getUpdaterName() {
    return updaterName;
  }

  public void setUpdaterName(String updaterName) {
    this.updaterName = updaterName;
  }

  public LtsReviewSigMemberModel updateTime(String updateTime) {
    this.updateTime = updateTime;
    return this;
  }

  public String getUpdateTime() {
    return updateTime;
  }

  public void setUpdateTime(String updateTime) {
    this.updateTime = updateTime;
  }

  public LtsReviewSigMemberModel sigId(String sigId) {
    this.sigId = sigId;
    return this;
  }

  public String getSigId() {
    return sigId;
  }

  public void setSigId(String sigId) {
    this.sigId = sigId;
  }

  public LtsReviewSigMemberModel sigMemberRole(String sigMemberRole) {
    this.sigMemberRole = sigMemberRole;
    return this;
  }

  public String getSigMemberRole() {
    return sigMemberRole;
  }

  public void setSigMemberRole(String sigMemberRole) {
    this.sigMemberRole = sigMemberRole;
  }

  public LtsReviewSigMemberModel sigMemberId(String sigMemberId) {
    this.sigMemberId = sigMemberId;
    return this;
  }

  public String getSigMemberId() {
    return sigMemberId;
  }

  public void setSigMemberId(String sigMemberId) {
    this.sigMemberId = sigMemberId;
  }

  public LtsReviewSigMemberModel sigMemberName(String sigMemberName) {
    this.sigMemberName = sigMemberName;
    return this;
  }

  public String getSigMemberName() {
    return sigMemberName;
  }

  public void setSigMemberName(String sigMemberName) {
    this.sigMemberName = sigMemberName;
  }

  public LtsReviewSigMemberModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public LtsReviewSigMemberModel currentPage(Integer currentPage) {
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
    LtsReviewSigMemberModel ltsReviewSigMemberModel = (LtsReviewSigMemberModel) o;
    return Objects.equals(this.id, ltsReviewSigMemberModel.id) &&
        Objects.equals(this.delFlag, ltsReviewSigMemberModel.delFlag) &&
        Objects.equals(this.creatorId, ltsReviewSigMemberModel.creatorId) &&
        Objects.equals(this.creatorName, ltsReviewSigMemberModel.creatorName) &&
        Objects.equals(this.createTime, ltsReviewSigMemberModel.createTime) &&
        Objects.equals(this.updaterId, ltsReviewSigMemberModel.updaterId) &&
        Objects.equals(this.updaterName, ltsReviewSigMemberModel.updaterName) &&
        Objects.equals(this.updateTime, ltsReviewSigMemberModel.updateTime) &&
        Objects.equals(this.sigId, ltsReviewSigMemberModel.sigId) &&
        Objects.equals(this.sigMemberRole, ltsReviewSigMemberModel.sigMemberRole) &&
        Objects.equals(this.sigMemberId, ltsReviewSigMemberModel.sigMemberId) &&
        Objects.equals(this.sigMemberName, ltsReviewSigMemberModel.sigMemberName) &&
        Objects.equals(this.pageSize, ltsReviewSigMemberModel.pageSize) &&
        Objects.equals(this.currentPage, ltsReviewSigMemberModel.currentPage);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, delFlag, creatorId, creatorName, createTime, updaterId, updaterName, updateTime, sigId, sigMemberRole, sigMemberId, sigMemberName, pageSize, currentPage);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsReviewSigMemberModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    delFlag: ").append(toIndentedString(delFlag)).append("\n");
    sb.append("    creatorId: ").append(toIndentedString(creatorId)).append("\n");
    sb.append("    creatorName: ").append(toIndentedString(creatorName)).append("\n");
    sb.append("    createTime: ").append(toIndentedString(createTime)).append("\n");
    sb.append("    updaterId: ").append(toIndentedString(updaterId)).append("\n");
    sb.append("    updaterName: ").append(toIndentedString(updaterName)).append("\n");
    sb.append("    updateTime: ").append(toIndentedString(updateTime)).append("\n");
    sb.append("    sigId: ").append(toIndentedString(sigId)).append("\n");
    sb.append("    sigMemberRole: ").append(toIndentedString(sigMemberRole)).append("\n");
    sb.append("    sigMemberId: ").append(toIndentedString(sigMemberId)).append("\n");
    sb.append("    sigMemberName: ").append(toIndentedString(sigMemberName)).append("\n");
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

