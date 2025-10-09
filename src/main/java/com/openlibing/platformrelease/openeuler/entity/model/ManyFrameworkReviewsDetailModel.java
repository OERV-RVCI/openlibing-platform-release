package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ManyFrameworkReviewsDetailModel   {
  @JsonProperty("reviewsModel")
  private ManyFrameworkReviewsModel reviewsModel = null;

  @JsonProperty("reviewsStatusModel")
  private ManyFrameworkReviewsStatusModel reviewsStatusModel = null;

  @JsonProperty("cveAndBugfixModelList")
  private List<ManyFrameworkCveAndBugfixModel> cveAndBugfixModelList = new ArrayList<ManyFrameworkCveAndBugfixModel>();

  @JsonProperty("testingRepos")
  private List<ManyFrameworkTestingRepoModel> testingRepos = new ArrayList<ManyFrameworkTestingRepoModel>();

  public ManyFrameworkReviewsDetailModel reviewsModel(ManyFrameworkReviewsModel reviewsModel) {
    this.reviewsModel = reviewsModel;
    return this;
  }

  public ManyFrameworkReviewsModel getReviewsModel() {
    return reviewsModel;
  }

  public void setReviewsModel(ManyFrameworkReviewsModel reviewsModel) {
    this.reviewsModel = reviewsModel;
  }

  public ManyFrameworkReviewsDetailModel reviewsStatusModel(ManyFrameworkReviewsStatusModel reviewsStatusModel) {
    this.reviewsStatusModel = reviewsStatusModel;
    return this;
  }

  public ManyFrameworkReviewsStatusModel getReviewsStatusModel() {
    return reviewsStatusModel;
  }

  public void setReviewsStatusModel(ManyFrameworkReviewsStatusModel reviewsStatusModel) {
    this.reviewsStatusModel = reviewsStatusModel;
  }

  public ManyFrameworkReviewsDetailModel cveAndBugfixModelList(List<ManyFrameworkCveAndBugfixModel> cveAndBugfixModelList) {
    this.cveAndBugfixModelList = cveAndBugfixModelList;
    return this;
  }

  public ManyFrameworkReviewsDetailModel addCveAndBugfixModelListItem(ManyFrameworkCveAndBugfixModel cveAndBugfixModelListItem) {
    this.cveAndBugfixModelList.add(cveAndBugfixModelListItem);
    return this;
  }

  public List<ManyFrameworkCveAndBugfixModel> getCveAndBugfixModelList() {
    return cveAndBugfixModelList;
  }

  public void setCveAndBugfixModelList(List<ManyFrameworkCveAndBugfixModel> cveAndBugfixModelList) {
    this.cveAndBugfixModelList = cveAndBugfixModelList;
  }

  public ManyFrameworkReviewsDetailModel testingRepos(List<ManyFrameworkTestingRepoModel> testingRepos) {
    this.testingRepos = testingRepos;
    return this;
  }

  public ManyFrameworkReviewsDetailModel addTestingReposItem(ManyFrameworkTestingRepoModel testingReposItem) {
    this.testingRepos.add(testingReposItem);
    return this;
  }

  public List<ManyFrameworkTestingRepoModel> getTestingRepos() {
    return testingRepos;
  }

  public void setTestingRepos(List<ManyFrameworkTestingRepoModel> testingRepos) {
    this.testingRepos = testingRepos;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ManyFrameworkReviewsDetailModel manyFrameworkReviewsDetailModel = (ManyFrameworkReviewsDetailModel) o;
    return Objects.equals(this.reviewsModel, manyFrameworkReviewsDetailModel.reviewsModel) &&
        Objects.equals(this.reviewsStatusModel, manyFrameworkReviewsDetailModel.reviewsStatusModel) &&
        Objects.equals(this.cveAndBugfixModelList, manyFrameworkReviewsDetailModel.cveAndBugfixModelList) &&
        Objects.equals(this.testingRepos, manyFrameworkReviewsDetailModel.testingRepos);
  }

  @Override
  public int hashCode() {
    return Objects.hash(reviewsModel, reviewsStatusModel, cveAndBugfixModelList, testingRepos);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ManyFrameworkReviewsDetailModel {\n");
    
    sb.append("    reviewsModel: ").append(toIndentedString(reviewsModel)).append("\n");
    sb.append("    reviewsStatusModel: ").append(toIndentedString(reviewsStatusModel)).append("\n");
    sb.append("    cveAndBugfixModelList: ").append(toIndentedString(cveAndBugfixModelList)).append("\n");
    sb.append("    testingRepos: ").append(toIndentedString(testingRepos)).append("\n");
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

