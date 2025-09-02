package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class TransferTestEmailAddressModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("emailType")
  private String emailType = null;

  @JsonProperty("emailSource")
  private String emailSource = null;

  @JsonProperty("emailAddress")
  private String emailAddress = null;

  @JsonProperty("isDelete")
  private Integer isDelete = null;

  @JsonProperty("createTime")
  private String createTime = null;

  @JsonProperty("creatorId")
  private String creatorId = null;

  public TransferTestEmailAddressModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public TransferTestEmailAddressModel emailType(String emailType) {
    this.emailType = emailType;
    return this;
  }

  public String getEmailType() {
    return emailType;
  }

  public void setEmailType(String emailType) {
    this.emailType = emailType;
  }

  public TransferTestEmailAddressModel emailSource(String emailSource) {
    this.emailSource = emailSource;
    return this;
  }

  public String getEmailSource() {
    return emailSource;
  }

  public void setEmailSource(String emailSource) {
    this.emailSource = emailSource;
  }

  public TransferTestEmailAddressModel emailAddress(String emailAddress) {
    this.emailAddress = emailAddress;
    return this;
  }

  public String getEmailAddress() {
    return emailAddress;
  }

  public void setEmailAddress(String emailAddress) {
    this.emailAddress = emailAddress;
  }

  public TransferTestEmailAddressModel isDelete(Integer isDelete) {
    this.isDelete = isDelete;
    return this;
  }

  public Integer getIsDelete() {
    return isDelete;
  }

  public void setIsDelete(Integer isDelete) {
    this.isDelete = isDelete;
  }

  public TransferTestEmailAddressModel createTime(String createTime) {
    this.createTime = createTime;
    return this;
  }

  public String getCreateTime() {
    return createTime;
  }

  public void setCreateTime(String createTime) {
    this.createTime = createTime;
  }

  public TransferTestEmailAddressModel creatorId(String creatorId) {
    this.creatorId = creatorId;
    return this;
  }

  public String getCreatorId() {
    return creatorId;
  }

  public void setCreatorId(String creatorId) {
    this.creatorId = creatorId;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    TransferTestEmailAddressModel transferTestEmailAddressModel = (TransferTestEmailAddressModel) o;
    return Objects.equals(this.id, transferTestEmailAddressModel.id) &&
        Objects.equals(this.emailType, transferTestEmailAddressModel.emailType) &&
        Objects.equals(this.emailSource, transferTestEmailAddressModel.emailSource) &&
        Objects.equals(this.emailAddress, transferTestEmailAddressModel.emailAddress) &&
        Objects.equals(this.isDelete, transferTestEmailAddressModel.isDelete) &&
        Objects.equals(this.createTime, transferTestEmailAddressModel.createTime) &&
        Objects.equals(this.creatorId, transferTestEmailAddressModel.creatorId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, emailType, emailSource, emailAddress, isDelete, createTime, creatorId);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class TransferTestEmailAddressModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    emailType: ").append(toIndentedString(emailType)).append("\n");
    sb.append("    emailSource: ").append(toIndentedString(emailSource)).append("\n");
    sb.append("    emailAddress: ").append(toIndentedString(emailAddress)).append("\n");
    sb.append("    isDelete: ").append(toIndentedString(isDelete)).append("\n");
    sb.append("    createTime: ").append(toIndentedString(createTime)).append("\n");
    sb.append("    creatorId: ").append(toIndentedString(creatorId)).append("\n");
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

