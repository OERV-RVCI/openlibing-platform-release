package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class LtsReviewFieldItemModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("delFlag")
  private String delFlag = null;

  @JsonProperty("dataSort")
  private String dataSort = null;

  @JsonProperty("fieldId")
  private String fieldId = null;

  @JsonProperty("itemName")
  private String itemName = null;

  @JsonProperty("responsibleTeam")
  private String responsibleTeam = null;

  @JsonProperty("sigId")
  private String sigId = null;

  @JsonProperty("sigName")
  private String sigName = null;

  @JsonProperty("type")
  private String type = null;

  @JsonProperty("pageSize")
  private Integer pageSize = null;

  @JsonProperty("currentPage")
  private Integer currentPage = null;

  public LtsReviewFieldItemModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsReviewFieldItemModel delFlag(String delFlag) {
    this.delFlag = delFlag;
    return this;
  }

  public String getDelFlag() {
    return delFlag;
  }

  public void setDelFlag(String delFlag) {
    this.delFlag = delFlag;
  }

  public LtsReviewFieldItemModel dataSort(String dataSort) {
    this.dataSort = dataSort;
    return this;
  }

  public String getDataSort() {
    return dataSort;
  }

  public void setDataSort(String dataSort) {
    this.dataSort = dataSort;
  }

  public LtsReviewFieldItemModel fieldId(String fieldId) {
    this.fieldId = fieldId;
    return this;
  }

  public String getFieldId() {
    return fieldId;
  }

  public void setFieldId(String fieldId) {
    this.fieldId = fieldId;
  }

  public LtsReviewFieldItemModel itemName(String itemName) {
    this.itemName = itemName;
    return this;
  }

  public String getItemName() {
    return itemName;
  }

  public void setItemName(String itemName) {
    this.itemName = itemName;
  }

  public LtsReviewFieldItemModel responsibleTeam(String responsibleTeam) {
    this.responsibleTeam = responsibleTeam;
    return this;
  }

  public String getResponsibleTeam() {
    return responsibleTeam;
  }

  public void setResponsibleTeam(String responsibleTeam) {
    this.responsibleTeam = responsibleTeam;
  }

  public LtsReviewFieldItemModel sigId(String sigId) {
    this.sigId = sigId;
    return this;
  }

  public String getSigId() {
    return sigId;
  }

  public void setSigId(String sigId) {
    this.sigId = sigId;
  }

  public LtsReviewFieldItemModel sigName(String sigName) {
    this.sigName = sigName;
    return this;
  }

  public String getSigName() {
    return sigName;
  }

  public void setSigName(String sigName) {
    this.sigName = sigName;
  }

  public LtsReviewFieldItemModel type(String type) {
    this.type = type;
    return this;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public LtsReviewFieldItemModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public LtsReviewFieldItemModel currentPage(Integer currentPage) {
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
    LtsReviewFieldItemModel ltsReviewFieldItemModel = (LtsReviewFieldItemModel) o;
    return Objects.equals(this.id, ltsReviewFieldItemModel.id) &&
        Objects.equals(this.delFlag, ltsReviewFieldItemModel.delFlag) &&
        Objects.equals(this.dataSort, ltsReviewFieldItemModel.dataSort) &&
        Objects.equals(this.fieldId, ltsReviewFieldItemModel.fieldId) &&
        Objects.equals(this.itemName, ltsReviewFieldItemModel.itemName) &&
        Objects.equals(this.responsibleTeam, ltsReviewFieldItemModel.responsibleTeam) &&
        Objects.equals(this.sigId, ltsReviewFieldItemModel.sigId) &&
        Objects.equals(this.sigName, ltsReviewFieldItemModel.sigName) &&
        Objects.equals(this.type, ltsReviewFieldItemModel.type) &&
        Objects.equals(this.pageSize, ltsReviewFieldItemModel.pageSize) &&
        Objects.equals(this.currentPage, ltsReviewFieldItemModel.currentPage);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, delFlag, dataSort, fieldId, itemName, responsibleTeam, sigId, sigName, type, pageSize, currentPage);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsReviewFieldItemModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    delFlag: ").append(toIndentedString(delFlag)).append("\n");
    sb.append("    dataSort: ").append(toIndentedString(dataSort)).append("\n");
    sb.append("    fieldId: ").append(toIndentedString(fieldId)).append("\n");
    sb.append("    itemName: ").append(toIndentedString(itemName)).append("\n");
    sb.append("    responsibleTeam: ").append(toIndentedString(responsibleTeam)).append("\n");
    sb.append("    sigId: ").append(toIndentedString(sigId)).append("\n");
    sb.append("    sigName: ").append(toIndentedString(sigName)).append("\n");
    sb.append("    type: ").append(toIndentedString(type)).append("\n");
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

