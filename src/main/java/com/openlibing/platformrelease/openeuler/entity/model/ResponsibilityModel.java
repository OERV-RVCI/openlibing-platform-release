package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class ResponsibilityModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("warehouseName")
  private String warehouseName = null;

  @JsonProperty("responsibilityName")
  private String responsibilityName = null;

  @JsonProperty("isDelete")
  private Integer isDelete = null;

  @JsonProperty("createTime")
  private String createTime = null;

  @JsonProperty("creatorId")
  private String creatorId = null;

  public ResponsibilityModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public ResponsibilityModel warehouseName(String warehouseName) {
    this.warehouseName = warehouseName;
    return this;
  }

  public String getWarehouseName() {
    return warehouseName;
  }

  public void setWarehouseName(String warehouseName) {
    this.warehouseName = warehouseName;
  }

  public ResponsibilityModel responsibilityName(String responsibilityName) {
    this.responsibilityName = responsibilityName;
    return this;
  }

  public String getResponsibilityName() {
    return responsibilityName;
  }

  public void setResponsibilityName(String responsibilityName) {
    this.responsibilityName = responsibilityName;
  }

  public ResponsibilityModel isDelete(Integer isDelete) {
    this.isDelete = isDelete;
    return this;
  }

  public Integer getIsDelete() {
    return isDelete;
  }

  public void setIsDelete(Integer isDelete) {
    this.isDelete = isDelete;
  }

  public ResponsibilityModel createTime(String createTime) {
    this.createTime = createTime;
    return this;
  }

  public String getCreateTime() {
    return createTime;
  }

  public void setCreateTime(String createTime) {
    this.createTime = createTime;
  }

  public ResponsibilityModel creatorId(String creatorId) {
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
    ResponsibilityModel responsibilityModel = (ResponsibilityModel) o;
    return Objects.equals(this.id, responsibilityModel.id) &&
        Objects.equals(this.warehouseName, responsibilityModel.warehouseName) &&
        Objects.equals(this.responsibilityName, responsibilityModel.responsibilityName) &&
        Objects.equals(this.isDelete, responsibilityModel.isDelete) &&
        Objects.equals(this.createTime, responsibilityModel.createTime) &&
        Objects.equals(this.creatorId, responsibilityModel.creatorId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, warehouseName, responsibilityName, isDelete, createTime, creatorId);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ResponsibilityModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    warehouseName: ").append(toIndentedString(warehouseName)).append("\n");
    sb.append("    responsibilityName: ").append(toIndentedString(responsibilityName)).append("\n");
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

