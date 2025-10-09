package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LtsReviewFieldVo   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("fieldName")
  private String fieldName = null;

  @JsonProperty("selectStatus")
  private Boolean selectStatus = null;

  @JsonProperty("dataSort")
  private String dataSort = null;

  @JsonProperty("fieldItemList")
  private List<LtsReviewFieldItemVo> fieldItemList = new ArrayList<LtsReviewFieldItemVo>();

  public LtsReviewFieldVo id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsReviewFieldVo fieldName(String fieldName) {
    this.fieldName = fieldName;
    return this;
  }

  public String getFieldName() {
    return fieldName;
  }

  public void setFieldName(String fieldName) {
    this.fieldName = fieldName;
  }

  public LtsReviewFieldVo selectStatus(Boolean selectStatus) {
    this.selectStatus = selectStatus;
    return this;
  }

  public Boolean getSelectStatus() {
    return selectStatus;
  }

  public void setSelectStatus(Boolean selectStatus) {
    this.selectStatus = selectStatus;
  }

  public LtsReviewFieldVo dataSort(String dataSort) {
    this.dataSort = dataSort;
    return this;
  }

  public String getDataSort() {
    return dataSort;
  }

  public void setDataSort(String dataSort) {
    this.dataSort = dataSort;
  }

  public LtsReviewFieldVo fieldItemList(List<LtsReviewFieldItemVo> fieldItemList) {
    this.fieldItemList = fieldItemList;
    return this;
  }

  public LtsReviewFieldVo addFieldItemListItem(LtsReviewFieldItemVo fieldItemListItem) {
    this.fieldItemList.add(fieldItemListItem);
    return this;
  }

  public List<LtsReviewFieldItemVo> getFieldItemList() {
    return fieldItemList;
  }

  public void setFieldItemList(List<LtsReviewFieldItemVo> fieldItemList) {
    this.fieldItemList = fieldItemList;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    LtsReviewFieldVo ltsReviewFieldVo = (LtsReviewFieldVo) o;
    return Objects.equals(this.id, ltsReviewFieldVo.id) &&
        Objects.equals(this.fieldName, ltsReviewFieldVo.fieldName) &&
        Objects.equals(this.selectStatus, ltsReviewFieldVo.selectStatus) &&
        Objects.equals(this.dataSort, ltsReviewFieldVo.dataSort) &&
        Objects.equals(this.fieldItemList, ltsReviewFieldVo.fieldItemList);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, fieldName, selectStatus, dataSort, fieldItemList);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsReviewFieldVo {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    fieldName: ").append(toIndentedString(fieldName)).append("\n");
    sb.append("    selectStatus: ").append(toIndentedString(selectStatus)).append("\n");
    sb.append("    dataSort: ").append(toIndentedString(dataSort)).append("\n");
    sb.append("    fieldItemList: ").append(toIndentedString(fieldItemList)).append("\n");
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

