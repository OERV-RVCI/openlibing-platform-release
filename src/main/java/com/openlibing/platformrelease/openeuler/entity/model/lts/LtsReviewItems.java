package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LtsReviewItems   {
  @JsonProperty("id")
  @NotBlank(message = "id不能为空", groups = {CommonGroups.updateData.class})
  private String id = null;

  @JsonProperty("delFlag")
  private String delFlag = null;

  @JsonProperty("creatorId")
  private String creatorId = null;

  @JsonProperty("creatorName")
  private String creatorName = null;

  @JsonProperty("decisionMakerId")
  @NotBlank(message = "决策人不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
  private String decisionMakerId = null;

  @JsonProperty("decisionMakerName")
  private String decisionMakerName = null;

  @JsonProperty("reviewSigs")
  private List<String> reviewSigs = new ArrayList<String>();

  @JsonProperty("releaseDescription")
  private String releaseDescription = null;

  @JsonProperty("createTime")
  private String createTime = null;

  @JsonProperty("updaterId")
  private String updaterId = null;

  @JsonProperty("updaterName")
  private String updaterName = null;

  @JsonProperty("updateTime")
  private String updateTime = null;

  @JsonProperty("reviewName")
  @NotBlank(message = "评审单名称不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
  private String reviewName = null;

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

  @JsonProperty("status")
  private String status = null;

  @JsonProperty("mainReviewer")
  private String mainReviewer = null;

  public LtsReviewItems id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsReviewItems delFlag(String delFlag) {
    this.delFlag = delFlag;
    return this;
  }

  public String getDelFlag() {
    return delFlag;
  }

  public void setDelFlag(String delFlag) {
    this.delFlag = delFlag;
  }

  public LtsReviewItems creatorId(String creatorId) {
    this.creatorId = creatorId;
    return this;
  }

  public String getCreatorId() {
    return creatorId;
  }

  public void setCreatorId(String creatorId) {
    this.creatorId = creatorId;
  }

  public LtsReviewItems creatorName(String creatorName) {
    this.creatorName = creatorName;
    return this;
  }

  public String getCreatorName() {
    return creatorName;
  }

  public void setCreatorName(String creatorName) {
    this.creatorName = creatorName;
  }

  public LtsReviewItems decisionMakerId(String decisionMakerId) {
    this.decisionMakerId = decisionMakerId;
    return this;
  }

  public String getDecisionMakerId() {
    return decisionMakerId;
  }

  public void setDecisionMakerId(String decisionMakerId) {
    this.decisionMakerId = decisionMakerId;
  }

  public LtsReviewItems decisionMakerName(String decisionMakerName) {
    this.decisionMakerName = decisionMakerName;
    return this;
  }

  public String getDecisionMakerName() {
    return decisionMakerName;
  }

  public void setDecisionMakerName(String decisionMakerName) {
    this.decisionMakerName = decisionMakerName;
  }

  public LtsReviewItems reviewSigs(List<String> reviewSigs) {
    this.reviewSigs = reviewSigs;
    return this;
  }

  public LtsReviewItems addReviewSigsItem(String reviewSigsItem) {
    this.reviewSigs.add(reviewSigsItem);
    return this;
  }

  public List<String> getReviewSigs() {
    return reviewSigs;
  }

  public void setReviewSigs(List<String> reviewSigs) {
    this.reviewSigs = reviewSigs;
  }

  public LtsReviewItems releaseDescription(String releaseDescription) {
    this.releaseDescription = releaseDescription;
    return this;
  }

  public String getReleaseDescription() {
    return releaseDescription;
  }

  public void setReleaseDescription(String releaseDescription) {
    this.releaseDescription = releaseDescription;
  }

  public LtsReviewItems createTime(String createTime) {
    this.createTime = createTime;
    return this;
  }

  public String getCreateTime() {
    return createTime;
  }

  public void setCreateTime(String createTime) {
    this.createTime = createTime;
  }

  public LtsReviewItems updaterId(String updaterId) {
    this.updaterId = updaterId;
    return this;
  }

  public String getUpdaterId() {
    return updaterId;
  }

  public void setUpdaterId(String updaterId) {
    this.updaterId = updaterId;
  }

  public LtsReviewItems updaterName(String updaterName) {
    this.updaterName = updaterName;
    return this;
  }

  public String getUpdaterName() {
    return updaterName;
  }

  public void setUpdaterName(String updaterName) {
    this.updaterName = updaterName;
  }

  public LtsReviewItems updateTime(String updateTime) {
    this.updateTime = updateTime;
    return this;
  }

  public String getUpdateTime() {
    return updateTime;
  }

  public void setUpdateTime(String updateTime) {
    this.updateTime = updateTime;
  }

  public LtsReviewItems reviewName(String reviewName) {
    this.reviewName = reviewName;
    return this;
  }

  public String getReviewName() {
    return reviewName;
  }

  public void setReviewName(String reviewName) {
    this.reviewName = reviewName;
  }

  public LtsReviewItems pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public LtsReviewItems currentPage(Integer currentPage) {
    this.currentPage = currentPage;
    return this;
  }

  public Integer getCurrentPage() {
    return currentPage;
  }

  public void setCurrentPage(Integer currentPage) {
    this.currentPage = currentPage;
  }

  public LtsReviewItems status(String status) {
    this.status = status;
    return this;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public LtsReviewItems mainReviewer(String mainReviewer) {
    this.mainReviewer = mainReviewer;
    return this;
  }

  public String getMainReviewer() {
    return mainReviewer;
  }

  public void setMainReviewer(String mainReviewer) {
    this.mainReviewer = mainReviewer;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    LtsReviewItems ltsReviewItems = (LtsReviewItems) o;
    return Objects.equals(this.id, ltsReviewItems.id) &&
        Objects.equals(this.delFlag, ltsReviewItems.delFlag) &&
        Objects.equals(this.creatorId, ltsReviewItems.creatorId) &&
        Objects.equals(this.creatorName, ltsReviewItems.creatorName) &&
        Objects.equals(this.decisionMakerId, ltsReviewItems.decisionMakerId) &&
        Objects.equals(this.decisionMakerName, ltsReviewItems.decisionMakerName) &&
        Objects.equals(this.reviewSigs, ltsReviewItems.reviewSigs) &&
        Objects.equals(this.releaseDescription, ltsReviewItems.releaseDescription) &&
        Objects.equals(this.createTime, ltsReviewItems.createTime) &&
        Objects.equals(this.updaterId, ltsReviewItems.updaterId) &&
        Objects.equals(this.updaterName, ltsReviewItems.updaterName) &&
        Objects.equals(this.updateTime, ltsReviewItems.updateTime) &&
        Objects.equals(this.reviewName, ltsReviewItems.reviewName) &&
        Objects.equals(this.pageSize, ltsReviewItems.pageSize) &&
        Objects.equals(this.currentPage, ltsReviewItems.currentPage) &&
        Objects.equals(this.status, ltsReviewItems.status) &&
        Objects.equals(this.mainReviewer, ltsReviewItems.mainReviewer);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, delFlag, creatorId, creatorName, decisionMakerId, decisionMakerName, reviewSigs, releaseDescription, createTime, updaterId, updaterName, updateTime, reviewName, pageSize, currentPage, status, mainReviewer);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsReviewItems {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    delFlag: ").append(toIndentedString(delFlag)).append("\n");
    sb.append("    creatorId: ").append(toIndentedString(creatorId)).append("\n");
    sb.append("    creatorName: ").append(toIndentedString(creatorName)).append("\n");
    sb.append("    decisionMakerId: ").append(toIndentedString(decisionMakerId)).append("\n");
    sb.append("    decisionMakerName: ").append(toIndentedString(decisionMakerName)).append("\n");
    sb.append("    reviewSigs: ").append(toIndentedString(reviewSigs)).append("\n");
    sb.append("    releaseDescription: ").append(toIndentedString(releaseDescription)).append("\n");
    sb.append("    createTime: ").append(toIndentedString(createTime)).append("\n");
    sb.append("    updaterId: ").append(toIndentedString(updaterId)).append("\n");
    sb.append("    updaterName: ").append(toIndentedString(updaterName)).append("\n");
    sb.append("    updateTime: ").append(toIndentedString(updateTime)).append("\n");
    sb.append("    reviewName: ").append(toIndentedString(reviewName)).append("\n");
    sb.append("    pageSize: ").append(toIndentedString(pageSize)).append("\n");
    sb.append("    currentPage: ").append(toIndentedString(currentPage)).append("\n");
    sb.append("    status: ").append(toIndentedString(status)).append("\n");
    sb.append("    mainReviewer: ").append(toIndentedString(mainReviewer)).append("\n");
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

