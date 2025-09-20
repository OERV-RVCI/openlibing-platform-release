package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import jakarta.validation.constraints.NotBlank;

import java.util.Objects;

public class LtsIssueOwnerModel   {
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

  @JsonProperty("ownerName")
  private String ownerName = null;

  @JsonProperty("ownerLogin")
  @NotBlank(message = "标识不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
  private String ownerLogin = null;

  @JsonProperty("ownerId")
  private String ownerId = null;

  @JsonProperty("ownerRemark")
  private String ownerRemark = null;

  @JsonProperty("department")
  @NotBlank(message = "所属边界不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
  private String department = null;

  @JsonProperty("domain")
  @NotBlank(message = "所属领域不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
  private String domain = null;

  public LtsIssueOwnerModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsIssueOwnerModel delFlag(String delFlag) {
    this.delFlag = delFlag;
    return this;
  }

  public String getDelFlag() {
    return delFlag;
  }

  public void setDelFlag(String delFlag) {
    this.delFlag = delFlag;
  }

  public LtsIssueOwnerModel creatorId(String creatorId) {
    this.creatorId = creatorId;
    return this;
  }

  public String getCreatorId() {
    return creatorId;
  }

  public void setCreatorId(String creatorId) {
    this.creatorId = creatorId;
  }

  public LtsIssueOwnerModel creatorName(String creatorName) {
    this.creatorName = creatorName;
    return this;
  }

  public String getCreatorName() {
    return creatorName;
  }

  public void setCreatorName(String creatorName) {
    this.creatorName = creatorName;
  }

  public LtsIssueOwnerModel createTime(String createTime) {
    this.createTime = createTime;
    return this;
  }

  public String getCreateTime() {
    return createTime;
  }

  public void setCreateTime(String createTime) {
    this.createTime = createTime;
  }

  public LtsIssueOwnerModel updaterId(String updaterId) {
    this.updaterId = updaterId;
    return this;
  }

  public String getUpdaterId() {
    return updaterId;
  }

  public void setUpdaterId(String updaterId) {
    this.updaterId = updaterId;
  }

  public LtsIssueOwnerModel updaterName(String updaterName) {
    this.updaterName = updaterName;
    return this;
  }

  public String getUpdaterName() {
    return updaterName;
  }

  public void setUpdaterName(String updaterName) {
    this.updaterName = updaterName;
  }

  public LtsIssueOwnerModel updateTime(String updateTime) {
    this.updateTime = updateTime;
    return this;
  }

  public String getUpdateTime() {
    return updateTime;
  }

  public void setUpdateTime(String updateTime) {
    this.updateTime = updateTime;
  }

  public LtsIssueOwnerModel ownerName(String ownerName) {
    this.ownerName = ownerName;
    return this;
  }

  public String getOwnerName() {
    return ownerName;
  }

  public void setOwnerName(String ownerName) {
    this.ownerName = ownerName;
  }

  public LtsIssueOwnerModel ownerLogin(String ownerLogin) {
    this.ownerLogin = ownerLogin;
    return this;
  }

  public String getOwnerLogin() {
    return ownerLogin;
  }

  public void setOwnerLogin(String ownerLogin) {
    this.ownerLogin = ownerLogin;
  }

  public LtsIssueOwnerModel ownerId(String ownerId) {
    this.ownerId = ownerId;
    return this;
  }

  public String getOwnerId() {
    return ownerId;
  }

  public void setOwnerId(String ownerId) {
    this.ownerId = ownerId;
  }

  public LtsIssueOwnerModel ownerRemark(String ownerRemark) {
    this.ownerRemark = ownerRemark;
    return this;
  }

  public String getOwnerRemark() {
    return ownerRemark;
  }

  public void setOwnerRemark(String ownerRemark) {
    this.ownerRemark = ownerRemark;
  }

  public LtsIssueOwnerModel department(String department) {
    this.department = department;
    return this;
  }

  public String getDepartment() {
    return department;
  }

  public void setDepartment(String department) {
    this.department = department;
  }

  public LtsIssueOwnerModel domain(String domain) {
    this.domain = domain;
    return this;
  }

  public String getDomain() {
    return domain;
  }

  public void setDomain(String domain) {
    this.domain = domain;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    LtsIssueOwnerModel ltsIssueOwnerModel = (LtsIssueOwnerModel) o;
    return Objects.equals(this.id, ltsIssueOwnerModel.id) &&
        Objects.equals(this.delFlag, ltsIssueOwnerModel.delFlag) &&
        Objects.equals(this.creatorId, ltsIssueOwnerModel.creatorId) &&
        Objects.equals(this.creatorName, ltsIssueOwnerModel.creatorName) &&
        Objects.equals(this.createTime, ltsIssueOwnerModel.createTime) &&
        Objects.equals(this.updaterId, ltsIssueOwnerModel.updaterId) &&
        Objects.equals(this.updaterName, ltsIssueOwnerModel.updaterName) &&
        Objects.equals(this.updateTime, ltsIssueOwnerModel.updateTime) &&
        Objects.equals(this.ownerName, ltsIssueOwnerModel.ownerName) &&
        Objects.equals(this.ownerLogin, ltsIssueOwnerModel.ownerLogin) &&
        Objects.equals(this.ownerId, ltsIssueOwnerModel.ownerId) &&
        Objects.equals(this.ownerRemark, ltsIssueOwnerModel.ownerRemark) &&
        Objects.equals(this.department, ltsIssueOwnerModel.department) &&
        Objects.equals(this.domain, ltsIssueOwnerModel.domain);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, delFlag, creatorId, creatorName, createTime, updaterId, updaterName, updateTime, ownerName, ownerLogin, ownerId, ownerRemark, department, domain);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsIssueOwnerModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    delFlag: ").append(toIndentedString(delFlag)).append("\n");
    sb.append("    creatorId: ").append(toIndentedString(creatorId)).append("\n");
    sb.append("    creatorName: ").append(toIndentedString(creatorName)).append("\n");
    sb.append("    createTime: ").append(toIndentedString(createTime)).append("\n");
    sb.append("    updaterId: ").append(toIndentedString(updaterId)).append("\n");
    sb.append("    updaterName: ").append(toIndentedString(updaterName)).append("\n");
    sb.append("    updateTime: ").append(toIndentedString(updateTime)).append("\n");
    sb.append("    ownerName: ").append(toIndentedString(ownerName)).append("\n");
    sb.append("    ownerLogin: ").append(toIndentedString(ownerLogin)).append("\n");
    sb.append("    ownerId: ").append(toIndentedString(ownerId)).append("\n");
    sb.append("    ownerRemark: ").append(toIndentedString(ownerRemark)).append("\n");
    sb.append("    department: ").append(toIndentedString(department)).append("\n");
    sb.append("    domain: ").append(toIndentedString(domain)).append("\n");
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

