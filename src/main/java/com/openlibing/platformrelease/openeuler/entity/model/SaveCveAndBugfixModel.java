package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SaveCveAndBugfixModel   {
  @JsonProperty("manyFrameworkReviewId")
  private String manyFrameworkReviewId = null;

  @JsonProperty("cveAndBugfixModelList")
  private List<CveAndBugfixModel> cveAndBugfixModelList = new ArrayList<CveAndBugfixModel>();

  public SaveCveAndBugfixModel manyFrameworkReviewId(String manyFrameworkReviewId) {
    this.manyFrameworkReviewId = manyFrameworkReviewId;
    return this;
  }

  public String getManyFrameworkReviewId() {
    return manyFrameworkReviewId;
  }

  public void setManyFrameworkReviewId(String manyFrameworkReviewId) {
    this.manyFrameworkReviewId = manyFrameworkReviewId;
  }

  public SaveCveAndBugfixModel cveAndBugfixModelList(List<CveAndBugfixModel> cveAndBugfixModelList) {
    this.cveAndBugfixModelList = cveAndBugfixModelList;
    return this;
  }

  public SaveCveAndBugfixModel addCveAndBugfixModelListItem(CveAndBugfixModel cveAndBugfixModelListItem) {
    this.cveAndBugfixModelList.add(cveAndBugfixModelListItem);
    return this;
  }

  public List<CveAndBugfixModel> getCveAndBugfixModelList() {
    return cveAndBugfixModelList;
  }

  public void setCveAndBugfixModelList(List<CveAndBugfixModel> cveAndBugfixModelList) {
    this.cveAndBugfixModelList = cveAndBugfixModelList;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    SaveCveAndBugfixModel saveCveAndBugfixModel = (SaveCveAndBugfixModel) o;
    return Objects.equals(this.manyFrameworkReviewId, saveCveAndBugfixModel.manyFrameworkReviewId) &&
        Objects.equals(this.cveAndBugfixModelList, saveCveAndBugfixModel.cveAndBugfixModelList);
  }

  @Override
  public int hashCode() {
    return Objects.hash(manyFrameworkReviewId, cveAndBugfixModelList);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class SaveCveAndBugfixModel {\n");
    
    sb.append("    manyFrameworkReviewId: ").append(toIndentedString(manyFrameworkReviewId)).append("\n");
    sb.append("    cveAndBugfixModelList: ").append(toIndentedString(cveAndBugfixModelList)).append("\n");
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

