package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LtsReviewFieldRoundModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("delFlag")
  private String delFlag = null;

  @JsonProperty("creatorId")
  private String creatorId = null;

  @JsonProperty("creatorName")
  private String creatorName = null;

  @JsonProperty("createTime")
  private String createTime = null;

  @JsonProperty("fieldName")
  private String fieldName = null;

  @JsonProperty("dataSort")
  private String dataSort = null;

  @JsonProperty("reviewFieldId")
  private String reviewFieldId = null;

  @JsonProperty("reviewId")
  private String reviewId = null;

  @JsonProperty("roundId")
  private String roundId = null;

  @JsonProperty("fieldItemList")
  private List<LtsReviewFieldItemRoundModel> fieldItemList = new ArrayList<LtsReviewFieldItemRoundModel>();

  public LtsReviewFieldRoundModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsReviewFieldRoundModel delFlag(String delFlag) {
    this.delFlag = delFlag;
    return this;
  }

  public String getDelFlag() {
    return delFlag;
  }

  public void setDelFlag(String delFlag) {
    this.delFlag = delFlag;
  }

  public LtsReviewFieldRoundModel creatorId(String creatorId) {
    this.creatorId = creatorId;
    return this;
  }

  public String getCreatorId() {
    return creatorId;
  }

  public void setCreatorId(String creatorId) {
    this.creatorId = creatorId;
  }

  public LtsReviewFieldRoundModel creatorName(String creatorName) {
    this.creatorName = creatorName;
    return this;
  }

  public String getCreatorName() {
    return creatorName;
  }

  public void setCreatorName(String creatorName) {
    this.creatorName = creatorName;
  }

  public LtsReviewFieldRoundModel createTime(String createTime) {
    this.createTime = createTime;
    return this;
  }

  public String getCreateTime() {
    return createTime;
  }

  public void setCreateTime(String createTime) {
    this.createTime = createTime;
  }

  public LtsReviewFieldRoundModel fieldName(String fieldName) {
    this.fieldName = fieldName;
    return this;
  }

  public String getFieldName() {
    return fieldName;
  }

  public void setFieldName(String fieldName) {
    this.fieldName = fieldName;
  }

  public LtsReviewFieldRoundModel dataSort(String dataSort) {
    this.dataSort = dataSort;
    return this;
  }

  public String getDataSort() {
    return dataSort;
  }

  public void setDataSort(String dataSort) {
    this.dataSort = dataSort;
  }

  public LtsReviewFieldRoundModel reviewFieldId(String reviewFieldId) {
    this.reviewFieldId = reviewFieldId;
    return this;
  }

  public String getReviewFieldId() {
    return reviewFieldId;
  }

  public void setReviewFieldId(String reviewFieldId) {
    this.reviewFieldId = reviewFieldId;
  }

  public LtsReviewFieldRoundModel reviewId(String reviewId) {
    this.reviewId = reviewId;
    return this;
  }

  public String getReviewId() {
    return reviewId;
  }

  public void setReviewId(String reviewId) {
    this.reviewId = reviewId;
  }

  public LtsReviewFieldRoundModel roundId(String roundId) {
    this.roundId = roundId;
    return this;
  }

  public String getRoundId() {
    return roundId;
  }

  public void setRoundId(String roundId) {
    this.roundId = roundId;
  }

  public LtsReviewFieldRoundModel fieldItemList(List<LtsReviewFieldItemRoundModel> fieldItemList) {
    this.fieldItemList = fieldItemList;
    return this;
  }

  public LtsReviewFieldRoundModel addFieldItemListItem(LtsReviewFieldItemRoundModel fieldItemListItem) {
    this.fieldItemList.add(fieldItemListItem);
    return this;
  }

  public List<LtsReviewFieldItemRoundModel> getFieldItemList() {
    return fieldItemList;
  }

  public void setFieldItemList(List<LtsReviewFieldItemRoundModel> fieldItemList) {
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
    LtsReviewFieldRoundModel ltsReviewFieldRoundModel = (LtsReviewFieldRoundModel) o;
    return Objects.equals(this.id, ltsReviewFieldRoundModel.id) &&
        Objects.equals(this.delFlag, ltsReviewFieldRoundModel.delFlag) &&
        Objects.equals(this.creatorId, ltsReviewFieldRoundModel.creatorId) &&
        Objects.equals(this.creatorName, ltsReviewFieldRoundModel.creatorName) &&
        Objects.equals(this.createTime, ltsReviewFieldRoundModel.createTime) &&
        Objects.equals(this.fieldName, ltsReviewFieldRoundModel.fieldName) &&
        Objects.equals(this.dataSort, ltsReviewFieldRoundModel.dataSort) &&
        Objects.equals(this.reviewFieldId, ltsReviewFieldRoundModel.reviewFieldId) &&
        Objects.equals(this.reviewId, ltsReviewFieldRoundModel.reviewId) &&
        Objects.equals(this.roundId, ltsReviewFieldRoundModel.roundId) &&
        Objects.equals(this.fieldItemList, ltsReviewFieldRoundModel.fieldItemList);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, delFlag, creatorId, creatorName, createTime, fieldName, dataSort, reviewFieldId, reviewId, roundId, fieldItemList);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsReviewFieldRoundModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    delFlag: ").append(toIndentedString(delFlag)).append("\n");
    sb.append("    creatorId: ").append(toIndentedString(creatorId)).append("\n");
    sb.append("    creatorName: ").append(toIndentedString(creatorName)).append("\n");
    sb.append("    createTime: ").append(toIndentedString(createTime)).append("\n");
    sb.append("    fieldName: ").append(toIndentedString(fieldName)).append("\n");
    sb.append("    dataSort: ").append(toIndentedString(dataSort)).append("\n");
    sb.append("    reviewFieldId: ").append(toIndentedString(reviewFieldId)).append("\n");
    sb.append("    reviewId: ").append(toIndentedString(reviewId)).append("\n");
    sb.append("    roundId: ").append(toIndentedString(roundId)).append("\n");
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

