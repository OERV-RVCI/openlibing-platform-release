package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class LtsReviewFieldItemVo   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("fieldId")
  private String fieldId = null;

  @JsonProperty("itemName")
  private String itemName = null;

  @JsonProperty("responsibleTeam")
  private String responsibleTeam = null;

  @JsonProperty("sigId")
  private String sigId = null;

  @JsonProperty("selectStatus")
  private Boolean selectStatus = null;

  @JsonProperty("dataSort")
  private String dataSort = null;

  public LtsReviewFieldItemVo id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsReviewFieldItemVo fieldId(String fieldId) {
    this.fieldId = fieldId;
    return this;
  }

  public String getFieldId() {
    return fieldId;
  }

  public void setFieldId(String fieldId) {
    this.fieldId = fieldId;
  }

  public LtsReviewFieldItemVo itemName(String itemName) {
    this.itemName = itemName;
    return this;
  }

  public String getItemName() {
    return itemName;
  }

  public void setItemName(String itemName) {
    this.itemName = itemName;
  }

  public LtsReviewFieldItemVo responsibleTeam(String responsibleTeam) {
    this.responsibleTeam = responsibleTeam;
    return this;
  }

  public String getResponsibleTeam() {
    return responsibleTeam;
  }

  public void setResponsibleTeam(String responsibleTeam) {
    this.responsibleTeam = responsibleTeam;
  }

  public LtsReviewFieldItemVo sigId(String sigId) {
    this.sigId = sigId;
    return this;
  }

  public String getSigId() {
    return sigId;
  }

  public void setSigId(String sigId) {
    this.sigId = sigId;
  }

  public LtsReviewFieldItemVo selectStatus(Boolean selectStatus) {
    this.selectStatus = selectStatus;
    return this;
  }

  public Boolean getSelectStatus() {
    return selectStatus;
  }

  public void setSelectStatus(Boolean selectStatus) {
    this.selectStatus = selectStatus;
  }

  public LtsReviewFieldItemVo dataSort(String dataSort) {
    this.dataSort = dataSort;
    return this;
  }

  public String getDataSort() {
    return dataSort;
  }

  public void setDataSort(String dataSort) {
    this.dataSort = dataSort;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    LtsReviewFieldItemVo ltsReviewFieldItemVo = (LtsReviewFieldItemVo) o;
    return Objects.equals(this.id, ltsReviewFieldItemVo.id) &&
        Objects.equals(this.fieldId, ltsReviewFieldItemVo.fieldId) &&
        Objects.equals(this.itemName, ltsReviewFieldItemVo.itemName) &&
        Objects.equals(this.responsibleTeam, ltsReviewFieldItemVo.responsibleTeam) &&
        Objects.equals(this.sigId, ltsReviewFieldItemVo.sigId) &&
        Objects.equals(this.selectStatus, ltsReviewFieldItemVo.selectStatus) &&
        Objects.equals(this.dataSort, ltsReviewFieldItemVo.dataSort);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, fieldId, itemName, responsibleTeam, sigId, selectStatus, dataSort);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsReviewFieldItemVo {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    fieldId: ").append(toIndentedString(fieldId)).append("\n");
    sb.append("    itemName: ").append(toIndentedString(itemName)).append("\n");
    sb.append("    responsibleTeam: ").append(toIndentedString(responsibleTeam)).append("\n");
    sb.append("    sigId: ").append(toIndentedString(sigId)).append("\n");
    sb.append("    selectStatus: ").append(toIndentedString(selectStatus)).append("\n");
    sb.append("    dataSort: ").append(toIndentedString(dataSort)).append("\n");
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

