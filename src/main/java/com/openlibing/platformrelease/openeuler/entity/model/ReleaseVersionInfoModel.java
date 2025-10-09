package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ReleaseVersionInfoModel   {
  @JsonProperty("id")
  @NotBlank(message = "id不能为空", groups = {CommonGroups.updateData.class})
  private String id = null;

  @JsonProperty("projectId")
  private String projectId = null;

  @JsonProperty("versionNumber")
  @NotBlank(message = "版本号不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
  private String versionNumber = null;

  @JsonProperty("hasTag")
  @NotBlank(message = "是否tag流程不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
  private String hasTag = null;

  @JsonProperty("isMultiVersion")
  @NotBlank(message = "是否多架构不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
  private String isMultiVersion = null;

  @JsonProperty("milestoneList")
  @NotEmpty(message = "里程碑列表不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
  private List<ReviewVersionMilestoneModel> milestoneList = new ArrayList<ReviewVersionMilestoneModel>();

  public ReleaseVersionInfoModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public ReleaseVersionInfoModel projectId(String projectId) {
    this.projectId = projectId;
    return this;
  }

  public String getProjectId() {
    return projectId;
  }

  public void setProjectId(String projectId) {
    this.projectId = projectId;
  }

  public ReleaseVersionInfoModel versionNumber(String versionNumber) {
    this.versionNumber = versionNumber;
    return this;
  }

  public String getVersionNumber() {
    return versionNumber;
  }

  public void setVersionNumber(String versionNumber) {
    this.versionNumber = versionNumber;
  }

  public ReleaseVersionInfoModel hasTag(String hasTag) {
    this.hasTag = hasTag;
    return this;
  }

  public String getHasTag() {
    return hasTag;
  }

  public void setHasTag(String hasTag) {
    this.hasTag = hasTag;
  }

  public ReleaseVersionInfoModel isMultiVersion(String isMultiVersion) {
    this.isMultiVersion = isMultiVersion;
    return this;
  }

  public String getIsMultiVersion() {
    return isMultiVersion;
  }

  public void setIsMultiVersion(String isMultiVersion) {
    this.isMultiVersion = isMultiVersion;
  }

  public ReleaseVersionInfoModel milestoneList(List<ReviewVersionMilestoneModel> milestoneList) {
    this.milestoneList = milestoneList;
    return this;
  }

  public ReleaseVersionInfoModel addMilestoneListItem(ReviewVersionMilestoneModel milestoneListItem) {
    this.milestoneList.add(milestoneListItem);
    return this;
  }

  public List<ReviewVersionMilestoneModel> getMilestoneList() {
    return milestoneList;
  }

  public void setMilestoneList(List<ReviewVersionMilestoneModel> milestoneList) {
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
    ReleaseVersionInfoModel releaseVersionInfoModel = (ReleaseVersionInfoModel) o;
    return Objects.equals(this.id, releaseVersionInfoModel.id) &&
        Objects.equals(this.projectId, releaseVersionInfoModel.projectId) &&
        Objects.equals(this.versionNumber, releaseVersionInfoModel.versionNumber) &&
        Objects.equals(this.hasTag, releaseVersionInfoModel.hasTag) &&
        Objects.equals(this.isMultiVersion, releaseVersionInfoModel.isMultiVersion) &&
        Objects.equals(this.milestoneList, releaseVersionInfoModel.milestoneList);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, projectId, versionNumber, hasTag, isMultiVersion, milestoneList);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ReleaseVersionInfoModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    projectId: ").append(toIndentedString(projectId)).append("\n");
    sb.append("    versionNumber: ").append(toIndentedString(versionNumber)).append("\n");
    sb.append("    hasTag: ").append(toIndentedString(hasTag)).append("\n");
    sb.append("    isMultiVersion: ").append(toIndentedString(isMultiVersion)).append("\n");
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

