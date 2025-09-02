package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class ManyFrameworkReviewsStatusModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("manyFrameworkReviewId")
  private String manyFrameworkReviewId = null;

  @JsonProperty("saveCveAndBugfixStatus")
  private String saveCveAndBugfixStatus = null;

  @JsonProperty("createOrUpdateRepo")
  private String createOrUpdateRepo = null;

  @JsonProperty("releaseDecisionStatus")
  private String releaseDecisionStatus = null;

  @JsonProperty("releaseSoftwareResult")
  private String releaseSoftwareResult = null;

  @JsonProperty("generateSafeNoticeResult")
  private String generateSafeNoticeResult = null;

  @JsonProperty("releaseSafeNoticeResult")
  private String releaseSafeNoticeResult = null;

  @JsonProperty("updateInfoStatus")
  private String updateInfoStatus = null;

  @JsonProperty("fileArchiveStatus")
  private String fileArchiveStatus = null;

  public ManyFrameworkReviewsStatusModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public ManyFrameworkReviewsStatusModel manyFrameworkReviewId(String manyFrameworkReviewId) {
    this.manyFrameworkReviewId = manyFrameworkReviewId;
    return this;
  }

  public String getManyFrameworkReviewId() {
    return manyFrameworkReviewId;
  }

  public void setManyFrameworkReviewId(String manyFrameworkReviewId) {
    this.manyFrameworkReviewId = manyFrameworkReviewId;
  }

  public ManyFrameworkReviewsStatusModel saveCveAndBugfixStatus(String saveCveAndBugfixStatus) {
    this.saveCveAndBugfixStatus = saveCveAndBugfixStatus;
    return this;
  }

  public String getSaveCveAndBugfixStatus() {
    return saveCveAndBugfixStatus;
  }

  public void setSaveCveAndBugfixStatus(String saveCveAndBugfixStatus) {
    this.saveCveAndBugfixStatus = saveCveAndBugfixStatus;
  }

  public ManyFrameworkReviewsStatusModel createOrUpdateRepo(String createOrUpdateRepo) {
    this.createOrUpdateRepo = createOrUpdateRepo;
    return this;
  }

  public String getCreateOrUpdateRepo() {
    return createOrUpdateRepo;
  }

  public void setCreateOrUpdateRepo(String createOrUpdateRepo) {
    this.createOrUpdateRepo = createOrUpdateRepo;
  }

  public ManyFrameworkReviewsStatusModel releaseDecisionStatus(String releaseDecisionStatus) {
    this.releaseDecisionStatus = releaseDecisionStatus;
    return this;
  }

  public String getReleaseDecisionStatus() {
    return releaseDecisionStatus;
  }

  public void setReleaseDecisionStatus(String releaseDecisionStatus) {
    this.releaseDecisionStatus = releaseDecisionStatus;
  }

  public ManyFrameworkReviewsStatusModel releaseSoftwareResult(String releaseSoftwareResult) {
    this.releaseSoftwareResult = releaseSoftwareResult;
    return this;
  }

  public String getReleaseSoftwareResult() {
    return releaseSoftwareResult;
  }

  public void setReleaseSoftwareResult(String releaseSoftwareResult) {
    this.releaseSoftwareResult = releaseSoftwareResult;
  }

  public ManyFrameworkReviewsStatusModel generateSafeNoticeResult(String generateSafeNoticeResult) {
    this.generateSafeNoticeResult = generateSafeNoticeResult;
    return this;
  }

  public String getGenerateSafeNoticeResult() {
    return generateSafeNoticeResult;
  }

  public void setGenerateSafeNoticeResult(String generateSafeNoticeResult) {
    this.generateSafeNoticeResult = generateSafeNoticeResult;
  }

  public ManyFrameworkReviewsStatusModel releaseSafeNoticeResult(String releaseSafeNoticeResult) {
    this.releaseSafeNoticeResult = releaseSafeNoticeResult;
    return this;
  }

  public String getReleaseSafeNoticeResult() {
    return releaseSafeNoticeResult;
  }

  public void setReleaseSafeNoticeResult(String releaseSafeNoticeResult) {
    this.releaseSafeNoticeResult = releaseSafeNoticeResult;
  }

  public ManyFrameworkReviewsStatusModel updateInfoStatus(String updateInfoStatus) {
    this.updateInfoStatus = updateInfoStatus;
    return this;
  }

  public String getUpdateInfoStatus() {
    return updateInfoStatus;
  }

  public void setUpdateInfoStatus(String updateInfoStatus) {
    this.updateInfoStatus = updateInfoStatus;
  }

  public ManyFrameworkReviewsStatusModel fileArchiveStatus(String fileArchiveStatus) {
    this.fileArchiveStatus = fileArchiveStatus;
    return this;
  }

  public String getFileArchiveStatus() {
    return fileArchiveStatus;
  }

  public void setFileArchiveStatus(String fileArchiveStatus) {
    this.fileArchiveStatus = fileArchiveStatus;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ManyFrameworkReviewsStatusModel manyFrameworkReviewsStatusModel = (ManyFrameworkReviewsStatusModel) o;
    return Objects.equals(this.id, manyFrameworkReviewsStatusModel.id) &&
        Objects.equals(this.manyFrameworkReviewId, manyFrameworkReviewsStatusModel.manyFrameworkReviewId) &&
        Objects.equals(this.saveCveAndBugfixStatus, manyFrameworkReviewsStatusModel.saveCveAndBugfixStatus) &&
        Objects.equals(this.createOrUpdateRepo, manyFrameworkReviewsStatusModel.createOrUpdateRepo) &&
        Objects.equals(this.releaseDecisionStatus, manyFrameworkReviewsStatusModel.releaseDecisionStatus) &&
        Objects.equals(this.releaseSoftwareResult, manyFrameworkReviewsStatusModel.releaseSoftwareResult) &&
        Objects.equals(this.generateSafeNoticeResult, manyFrameworkReviewsStatusModel.generateSafeNoticeResult) &&
        Objects.equals(this.releaseSafeNoticeResult, manyFrameworkReviewsStatusModel.releaseSafeNoticeResult) &&
        Objects.equals(this.updateInfoStatus, manyFrameworkReviewsStatusModel.updateInfoStatus) &&
        Objects.equals(this.fileArchiveStatus, manyFrameworkReviewsStatusModel.fileArchiveStatus);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, manyFrameworkReviewId, saveCveAndBugfixStatus, createOrUpdateRepo, releaseDecisionStatus, releaseSoftwareResult, generateSafeNoticeResult, releaseSafeNoticeResult, updateInfoStatus, fileArchiveStatus);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ManyFrameworkReviewsStatusModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    manyFrameworkReviewId: ").append(toIndentedString(manyFrameworkReviewId)).append("\n");
    sb.append("    saveCveAndBugfixStatus: ").append(toIndentedString(saveCveAndBugfixStatus)).append("\n");
    sb.append("    createOrUpdateRepo: ").append(toIndentedString(createOrUpdateRepo)).append("\n");
    sb.append("    releaseDecisionStatus: ").append(toIndentedString(releaseDecisionStatus)).append("\n");
    sb.append("    releaseSoftwareResult: ").append(toIndentedString(releaseSoftwareResult)).append("\n");
    sb.append("    generateSafeNoticeResult: ").append(toIndentedString(generateSafeNoticeResult)).append("\n");
    sb.append("    releaseSafeNoticeResult: ").append(toIndentedString(releaseSafeNoticeResult)).append("\n");
    sb.append("    updateInfoStatus: ").append(toIndentedString(updateInfoStatus)).append("\n");
    sb.append("    fileArchiveStatus: ").append(toIndentedString(fileArchiveStatus)).append("\n");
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

