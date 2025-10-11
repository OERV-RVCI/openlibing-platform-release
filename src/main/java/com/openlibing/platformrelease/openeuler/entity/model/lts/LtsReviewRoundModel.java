package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LtsReviewRoundModel   {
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

  @JsonProperty("reviewId")
  private String reviewId = null;

  @JsonProperty("roundName")
  @NotBlank(message = "名称不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
  private String roundName = null;

  @JsonProperty("haveApproval")
  private String haveApproval = null;

  @JsonProperty("approvalUserId")
  private String approvalUserId = null;

  @JsonProperty("approvalUserName")
  private String approvalUserName = null;

  @JsonProperty("approvalContent")
  private String approvalContent = null;

  @JsonProperty("approvalStatus")
  private String approvalStatus = null;

  @JsonProperty("decisionMakerId")
  private String decisionMakerId = null;

  @JsonProperty("decisionMakerName")
  private String decisionMakerName = null;

  @JsonProperty("fieldList")
  private List<LtsReviewFieldVo> fieldList = new ArrayList<LtsReviewFieldVo>();

  @JsonProperty("fieldRoundList")
  private List<LtsReviewFieldRoundModel> fieldRoundList = new ArrayList<LtsReviewFieldRoundModel>();

  @JsonProperty("milestoneList")
  private List<LtsReviewRoundMilestoneModel> milestoneList = new ArrayList<LtsReviewRoundMilestoneModel>();

  public LtsReviewRoundModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsReviewRoundModel delFlag(String delFlag) {
    this.delFlag = delFlag;
    return this;
  }

  public String getDelFlag() {
    return delFlag;
  }

  public void setDelFlag(String delFlag) {
    this.delFlag = delFlag;
  }

  public LtsReviewRoundModel creatorId(String creatorId) {
    this.creatorId = creatorId;
    return this;
  }

  public String getCreatorId() {
    return creatorId;
  }

  public void setCreatorId(String creatorId) {
    this.creatorId = creatorId;
  }

  public LtsReviewRoundModel creatorName(String creatorName) {
    this.creatorName = creatorName;
    return this;
  }

  public String getCreatorName() {
    return creatorName;
  }

  public void setCreatorName(String creatorName) {
    this.creatorName = creatorName;
  }

  public LtsReviewRoundModel createTime(String createTime) {
    this.createTime = createTime;
    return this;
  }

  public String getCreateTime() {
    return createTime;
  }

  public void setCreateTime(String createTime) {
    this.createTime = createTime;
  }

  public LtsReviewRoundModel updaterId(String updaterId) {
    this.updaterId = updaterId;
    return this;
  }

  public String getUpdaterId() {
    return updaterId;
  }

  public void setUpdaterId(String updaterId) {
    this.updaterId = updaterId;
  }

  public LtsReviewRoundModel updaterName(String updaterName) {
    this.updaterName = updaterName;
    return this;
  }

  public String getUpdaterName() {
    return updaterName;
  }

  public void setUpdaterName(String updaterName) {
    this.updaterName = updaterName;
  }

  public LtsReviewRoundModel updateTime(String updateTime) {
    this.updateTime = updateTime;
    return this;
  }

  public String getUpdateTime() {
    return updateTime;
  }

  public void setUpdateTime(String updateTime) {
    this.updateTime = updateTime;
  }

  public LtsReviewRoundModel reviewId(String reviewId) {
    this.reviewId = reviewId;
    return this;
  }

  public String getReviewId() {
    return reviewId;
  }

  public void setReviewId(String reviewId) {
    this.reviewId = reviewId;
  }

  public LtsReviewRoundModel roundName(String roundName) {
    this.roundName = roundName;
    return this;
  }

  public String getRoundName() {
    return roundName;
  }

  public void setRoundName(String roundName) {
    this.roundName = roundName;
  }

  public LtsReviewRoundModel haveApproval(String haveApproval) {
    this.haveApproval = haveApproval;
    return this;
  }

  public String getHaveApproval() {
    return haveApproval;
  }

  public void setHaveApproval(String haveApproval) {
    this.haveApproval = haveApproval;
  }

  public LtsReviewRoundModel approvalUserId(String approvalUserId) {
    this.approvalUserId = approvalUserId;
    return this;
  }

  public String getApprovalUserId() {
    return approvalUserId;
  }

  public void setApprovalUserId(String approvalUserId) {
    this.approvalUserId = approvalUserId;
  }

  public LtsReviewRoundModel approvalUserName(String approvalUserName) {
    this.approvalUserName = approvalUserName;
    return this;
  }

  public String getApprovalUserName() {
    return approvalUserName;
  }

  public void setApprovalUserName(String approvalUserName) {
    this.approvalUserName = approvalUserName;
  }

  public LtsReviewRoundModel approvalContent(String approvalContent) {
    this.approvalContent = approvalContent;
    return this;
  }

  public String getApprovalContent() {
    return approvalContent;
  }

  public void setApprovalContent(String approvalContent) {
    this.approvalContent = approvalContent;
  }

  public LtsReviewRoundModel approvalStatus(String approvalStatus) {
    this.approvalStatus = approvalStatus;
    return this;
  }

  public String getApprovalStatus() {
    return approvalStatus;
  }

  public void setApprovalStatus(String approvalStatus) {
    this.approvalStatus = approvalStatus;
  }

  public LtsReviewRoundModel decisionMakerId(String decisionMakerId) {
    this.decisionMakerId = decisionMakerId;
    return this;
  }

  public String getDecisionMakerId() {
    return decisionMakerId;
  }

  public void setDecisionMakerId(String decisionMakerId) {
    this.decisionMakerId = decisionMakerId;
  }

  public LtsReviewRoundModel decisionMakerName(String decisionMakerName) {
    this.decisionMakerName = decisionMakerName;
    return this;
  }

  public String getDecisionMakerName() {
    return decisionMakerName;
  }

  public void setDecisionMakerName(String decisionMakerName) {
    this.decisionMakerName = decisionMakerName;
  }

  public LtsReviewRoundModel fieldList(List<LtsReviewFieldVo> fieldList) {
    this.fieldList = fieldList;
    return this;
  }

  public LtsReviewRoundModel addFieldListItem(LtsReviewFieldVo fieldListItem) {
    this.fieldList.add(fieldListItem);
    return this;
  }

  public List<LtsReviewFieldVo> getFieldList() {
    return fieldList;
  }

  public void setFieldList(List<LtsReviewFieldVo> fieldList) {
    this.fieldList = fieldList;
  }

  public LtsReviewRoundModel fieldRoundList(List<LtsReviewFieldRoundModel> fieldRoundList) {
    this.fieldRoundList = fieldRoundList;
    return this;
  }

  public LtsReviewRoundModel addFieldRoundListItem(LtsReviewFieldRoundModel fieldRoundListItem) {
    this.fieldRoundList.add(fieldRoundListItem);
    return this;
  }

  public List<LtsReviewFieldRoundModel> getFieldRoundList() {
    return fieldRoundList;
  }

  public void setFieldRoundList(List<LtsReviewFieldRoundModel> fieldRoundList) {
    this.fieldRoundList = fieldRoundList;
  }

  public LtsReviewRoundModel milestoneList(List<LtsReviewRoundMilestoneModel> milestoneList) {
    this.milestoneList = milestoneList;
    return this;
  }

  public LtsReviewRoundModel addMilestoneListItem(LtsReviewRoundMilestoneModel milestoneListItem) {
    this.milestoneList.add(milestoneListItem);
    return this;
  }

  public List<LtsReviewRoundMilestoneModel> getMilestoneList() {
    return milestoneList;
  }

  public void setMilestoneList(List<LtsReviewRoundMilestoneModel> milestoneList) {
    this.milestoneList = milestoneList;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    LtsReviewRoundModel ltsReviewRoundModel = (LtsReviewRoundModel) o;
    return Objects.equals(this.id, ltsReviewRoundModel.id) &&
        Objects.equals(this.delFlag, ltsReviewRoundModel.delFlag) &&
        Objects.equals(this.creatorId, ltsReviewRoundModel.creatorId) &&
        Objects.equals(this.creatorName, ltsReviewRoundModel.creatorName) &&
        Objects.equals(this.createTime, ltsReviewRoundModel.createTime) &&
        Objects.equals(this.updaterId, ltsReviewRoundModel.updaterId) &&
        Objects.equals(this.updaterName, ltsReviewRoundModel.updaterName) &&
        Objects.equals(this.updateTime, ltsReviewRoundModel.updateTime) &&
        Objects.equals(this.reviewId, ltsReviewRoundModel.reviewId) &&
        Objects.equals(this.roundName, ltsReviewRoundModel.roundName) &&
        Objects.equals(this.haveApproval, ltsReviewRoundModel.haveApproval) &&
        Objects.equals(this.approvalUserId, ltsReviewRoundModel.approvalUserId) &&
        Objects.equals(this.approvalUserName, ltsReviewRoundModel.approvalUserName) &&
        Objects.equals(this.approvalContent, ltsReviewRoundModel.approvalContent) &&
        Objects.equals(this.approvalStatus, ltsReviewRoundModel.approvalStatus) &&
        Objects.equals(this.decisionMakerId, ltsReviewRoundModel.decisionMakerId) &&
        Objects.equals(this.decisionMakerName, ltsReviewRoundModel.decisionMakerName) &&
        Objects.equals(this.fieldList, ltsReviewRoundModel.fieldList) &&
        Objects.equals(this.fieldRoundList, ltsReviewRoundModel.fieldRoundList) &&
        Objects.equals(this.milestoneList, ltsReviewRoundModel.milestoneList);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, delFlag, creatorId, creatorName, createTime, updaterId, updaterName, updateTime, reviewId, roundName, haveApproval, approvalUserId, approvalUserName, approvalContent, approvalStatus, decisionMakerId, decisionMakerName, fieldList, fieldRoundList, milestoneList);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsReviewRoundModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    delFlag: ").append(toIndentedString(delFlag)).append("\n");
    sb.append("    creatorId: ").append(toIndentedString(creatorId)).append("\n");
    sb.append("    creatorName: ").append(toIndentedString(creatorName)).append("\n");
    sb.append("    createTime: ").append(toIndentedString(createTime)).append("\n");
    sb.append("    updaterId: ").append(toIndentedString(updaterId)).append("\n");
    sb.append("    updaterName: ").append(toIndentedString(updaterName)).append("\n");
    sb.append("    updateTime: ").append(toIndentedString(updateTime)).append("\n");
    sb.append("    reviewId: ").append(toIndentedString(reviewId)).append("\n");
    sb.append("    roundName: ").append(toIndentedString(roundName)).append("\n");
    sb.append("    haveApproval: ").append(toIndentedString(haveApproval)).append("\n");
    sb.append("    approvalUserId: ").append(toIndentedString(approvalUserId)).append("\n");
    sb.append("    approvalUserName: ").append(toIndentedString(approvalUserName)).append("\n");
    sb.append("    approvalContent: ").append(toIndentedString(approvalContent)).append("\n");
    sb.append("    approvalStatus: ").append(toIndentedString(approvalStatus)).append("\n");
    sb.append("    decisionMakerId: ").append(toIndentedString(decisionMakerId)).append("\n");
    sb.append("    decisionMakerName: ").append(toIndentedString(decisionMakerName)).append("\n");
    sb.append("    fieldList: ").append(toIndentedString(fieldList)).append("\n");
    sb.append("    fieldRoundList: ").append(toIndentedString(fieldRoundList)).append("\n");
    sb.append("    milestoneList: ").append(toIndentedString(milestoneList)).append("\n");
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

