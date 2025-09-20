package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.*;

public class ReviewItemModel   {
  @JsonProperty("reviewInfo")
  @NotNull(message = "评审单信息不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
  @Valid
  private ReviewInfoModel reviewInfo = null;

  @JsonProperty("reviewFields")
  private List<ReviewFieldInReviewModel> reviewFields = new ArrayList<ReviewFieldInReviewModel>();

  @JsonProperty("files")
  private List<ReviewFileItemModel> files = new ArrayList<ReviewFileItemModel>();

  @JsonProperty("cveAndBugfixes")
  private Map<String, List<CveAndBugfixModel>> cveAndBugfixes = new HashMap<String, List<CveAndBugfixModel>>();

  @JsonProperty("histories")
  private List<ReviewHistoryModel> histories = new ArrayList<ReviewHistoryModel>();

  @JsonProperty("radiaTestInfo")
  private List<RadiaTestModel> radiaTestInfo = new ArrayList<RadiaTestModel>();

  @JsonProperty("testingRepos")
  private List<TestingRepoModel> testingRepos = new ArrayList<TestingRepoModel>();

  @JsonProperty("jenkinsJobExecStatusInfo")
  private JenkinsJobExecStatusModel jenkinsJobExecStatusInfo = null;

  @JsonProperty("reviewMaterials")
  private List<ReviewMaterialModel> reviewMaterials = new ArrayList<ReviewMaterialModel>();

  public ReviewItemModel reviewInfo(ReviewInfoModel reviewInfo) {
    this.reviewInfo = reviewInfo;
    return this;
  }

  public ReviewInfoModel getReviewInfo() {
    return reviewInfo;
  }

  public void setReviewInfo(ReviewInfoModel reviewInfo) {
    this.reviewInfo = reviewInfo;
  }

  public ReviewItemModel reviewFields(List<ReviewFieldInReviewModel> reviewFields) {
    this.reviewFields = reviewFields;
    return this;
  }

  public ReviewItemModel addReviewFieldsItem(ReviewFieldInReviewModel reviewFieldsItem) {
    this.reviewFields.add(reviewFieldsItem);
    return this;
  }

  public List<ReviewFieldInReviewModel> getReviewFields() {
    return reviewFields;
  }

  public void setReviewFields(List<ReviewFieldInReviewModel> reviewFields) {
    this.reviewFields = reviewFields;
  }

  public ReviewItemModel files(List<ReviewFileItemModel> files) {
    this.files = files;
    return this;
  }

  public ReviewItemModel addFilesItem(ReviewFileItemModel filesItem) {
    this.files.add(filesItem);
    return this;
  }

  public List<ReviewFileItemModel> getFiles() {
    return files;
  }

  public void setFiles(List<ReviewFileItemModel> files) {
    this.files = files;
  }

  public ReviewItemModel cveAndBugfixes(Map<String, List<CveAndBugfixModel>> cveAndBugfixes) {
    this.cveAndBugfixes = cveAndBugfixes;
    return this;
  }

  public ReviewItemModel putCveAndBugfixesItem(String key, List<CveAndBugfixModel> cveAndBugfixesItem) {
    this.cveAndBugfixes.put(key, cveAndBugfixesItem);
    return this;
  }

  public Map<String, List<CveAndBugfixModel>> getCveAndBugfixes() {
    return cveAndBugfixes;
  }

  public void setCveAndBugfixes(Map<String, List<CveAndBugfixModel>> cveAndBugfixes) {
    this.cveAndBugfixes = cveAndBugfixes;
  }

  public ReviewItemModel histories(List<ReviewHistoryModel> histories) {
    this.histories = histories;
    return this;
  }

  public ReviewItemModel addHistoriesItem(ReviewHistoryModel historiesItem) {
    this.histories.add(historiesItem);
    return this;
  }

  public List<ReviewHistoryModel> getHistories() {
    return histories;
  }

  public void setHistories(List<ReviewHistoryModel> histories) {
    this.histories = histories;
  }

  public ReviewItemModel radiaTestInfo(List<RadiaTestModel> radiaTestInfo) {
    this.radiaTestInfo = radiaTestInfo;
    return this;
  }

  public ReviewItemModel addRadiaTestInfoItem(RadiaTestModel radiaTestInfoItem) {
    this.radiaTestInfo.add(radiaTestInfoItem);
    return this;
  }

  public List<RadiaTestModel> getRadiaTestInfo() {
    return radiaTestInfo;
  }

  public void setRadiaTestInfo(List<RadiaTestModel> radiaTestInfo) {
    this.radiaTestInfo = radiaTestInfo;
  }

  public ReviewItemModel testingRepos(List<TestingRepoModel> testingRepos) {
    this.testingRepos = testingRepos;
    return this;
  }

  public ReviewItemModel addTestingReposItem(TestingRepoModel testingReposItem) {
    this.testingRepos.add(testingReposItem);
    return this;
  }

  public List<TestingRepoModel> getTestingRepos() {
    return testingRepos;
  }

  public void setTestingRepos(List<TestingRepoModel> testingRepos) {
    this.testingRepos = testingRepos;
  }

  public ReviewItemModel jenkinsJobExecStatusInfo(JenkinsJobExecStatusModel jenkinsJobExecStatusInfo) {
    this.jenkinsJobExecStatusInfo = jenkinsJobExecStatusInfo;
    return this;
  }

  public JenkinsJobExecStatusModel getJenkinsJobExecStatusInfo() {
    return jenkinsJobExecStatusInfo;
  }

  public void setJenkinsJobExecStatusInfo(JenkinsJobExecStatusModel jenkinsJobExecStatusInfo) {
    this.jenkinsJobExecStatusInfo = jenkinsJobExecStatusInfo;
  }

  public ReviewItemModel reviewMaterials(List<ReviewMaterialModel> reviewMaterials) {
    this.reviewMaterials = reviewMaterials;
    return this;
  }

  public ReviewItemModel addReviewMaterialsItem(ReviewMaterialModel reviewMaterialsItem) {
    this.reviewMaterials.add(reviewMaterialsItem);
    return this;
  }

  public List<ReviewMaterialModel> getReviewMaterials() {
    return reviewMaterials;
  }

  public void setReviewMaterials(List<ReviewMaterialModel> reviewMaterials) {
    this.reviewMaterials = reviewMaterials;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ReviewItemModel reviewItemModel = (ReviewItemModel) o;
    return Objects.equals(this.reviewInfo, reviewItemModel.reviewInfo) &&
        Objects.equals(this.reviewFields, reviewItemModel.reviewFields) &&
        Objects.equals(this.files, reviewItemModel.files) &&
        Objects.equals(this.cveAndBugfixes, reviewItemModel.cveAndBugfixes) &&
        Objects.equals(this.histories, reviewItemModel.histories) &&
        Objects.equals(this.radiaTestInfo, reviewItemModel.radiaTestInfo) &&
        Objects.equals(this.testingRepos, reviewItemModel.testingRepos) &&
        Objects.equals(this.jenkinsJobExecStatusInfo, reviewItemModel.jenkinsJobExecStatusInfo) &&
        Objects.equals(this.reviewMaterials, reviewItemModel.reviewMaterials);
  }

  @Override
  public int hashCode() {
    return Objects.hash(reviewInfo, reviewFields, files, cveAndBugfixes, histories, radiaTestInfo, testingRepos, jenkinsJobExecStatusInfo, reviewMaterials);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ReviewItemModel {\n");
    
    sb.append("    reviewInfo: ").append(toIndentedString(reviewInfo)).append("\n");
    sb.append("    reviewFields: ").append(toIndentedString(reviewFields)).append("\n");
    sb.append("    files: ").append(toIndentedString(files)).append("\n");
    sb.append("    cveAndBugfixes: ").append(toIndentedString(cveAndBugfixes)).append("\n");
    sb.append("    histories: ").append(toIndentedString(histories)).append("\n");
    sb.append("    radiaTestInfo: ").append(toIndentedString(radiaTestInfo)).append("\n");
    sb.append("    testingRepos: ").append(toIndentedString(testingRepos)).append("\n");
    sb.append("    jenkinsJobExecStatusInfo: ").append(toIndentedString(jenkinsJobExecStatusInfo)).append("\n");
    sb.append("    reviewMaterials: ").append(toIndentedString(reviewMaterials)).append("\n");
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

