package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class LtsFeatureModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("reviewId")
  private String reviewId = null;

  @JsonProperty("roundId")
  private String roundId = null;

  @JsonProperty("issue")
  private String issue = null;

  @JsonProperty("issueLink")
  private String issueLink = null;

  @JsonProperty("feature")
  private String feature = null;

  @JsonProperty("status")
  private String status = null;

  @JsonProperty("sig")
  private String sig = null;

  @JsonProperty("owner")
  private String owner = null;

  @JsonProperty("ownerLink")
  private String ownerLink = null;

  @JsonProperty("pageSize")
  private Integer pageSize = null;

  @JsonProperty("currentPage")
  private Integer currentPage = null;

  public LtsFeatureModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsFeatureModel reviewId(String reviewId) {
    this.reviewId = reviewId;
    return this;
  }

  public String getReviewId() {
    return reviewId;
  }

  public void setReviewId(String reviewId) {
    this.reviewId = reviewId;
  }

  public LtsFeatureModel roundId(String roundId) {
    this.roundId = roundId;
    return this;
  }

  public String getRoundId() {
    return roundId;
  }

  public void setRoundId(String roundId) {
    this.roundId = roundId;
  }

  public LtsFeatureModel issue(String issue) {
    this.issue = issue;
    return this;
  }

  public String getIssue() {
    return issue;
  }

  public void setIssue(String issue) {
    this.issue = issue;
  }

  public LtsFeatureModel issueLink(String issueLink) {
    this.issueLink = issueLink;
    return this;
  }

  public String getIssueLink() {
    return issueLink;
  }

  public void setIssueLink(String issueLink) {
    this.issueLink = issueLink;
  }

  public LtsFeatureModel feature(String feature) {
    this.feature = feature;
    return this;
  }

  public String getFeature() {
    return feature;
  }

  public void setFeature(String feature) {
    this.feature = feature;
  }

  public LtsFeatureModel status(String status) {
    this.status = status;
    return this;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public LtsFeatureModel sig(String sig) {
    this.sig = sig;
    return this;
  }

  public String getSig() {
    return sig;
  }

  public void setSig(String sig) {
    this.sig = sig;
  }

  public LtsFeatureModel owner(String owner) {
    this.owner = owner;
    return this;
  }

  public String getOwner() {
    return owner;
  }

  public void setOwner(String owner) {
    this.owner = owner;
  }

  public LtsFeatureModel ownerLink(String ownerLink) {
    this.ownerLink = ownerLink;
    return this;
  }

  public String getOwnerLink() {
    return ownerLink;
  }

  public void setOwnerLink(String ownerLink) {
    this.ownerLink = ownerLink;
  }

  public LtsFeatureModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public LtsFeatureModel currentPage(Integer currentPage) {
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
    LtsFeatureModel ltsFeatureModel = (LtsFeatureModel) o;
    return Objects.equals(this.id, ltsFeatureModel.id) &&
        Objects.equals(this.reviewId, ltsFeatureModel.reviewId) &&
        Objects.equals(this.roundId, ltsFeatureModel.roundId) &&
        Objects.equals(this.issue, ltsFeatureModel.issue) &&
        Objects.equals(this.issueLink, ltsFeatureModel.issueLink) &&
        Objects.equals(this.feature, ltsFeatureModel.feature) &&
        Objects.equals(this.status, ltsFeatureModel.status) &&
        Objects.equals(this.sig, ltsFeatureModel.sig) &&
        Objects.equals(this.owner, ltsFeatureModel.owner) &&
        Objects.equals(this.ownerLink, ltsFeatureModel.ownerLink) &&
        Objects.equals(this.pageSize, ltsFeatureModel.pageSize) &&
        Objects.equals(this.currentPage, ltsFeatureModel.currentPage);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, reviewId, roundId, issue, issueLink, feature, status, sig, owner, ownerLink, pageSize, currentPage);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsFeatureModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    reviewId: ").append(toIndentedString(reviewId)).append("\n");
    sb.append("    roundId: ").append(toIndentedString(roundId)).append("\n");
    sb.append("    issue: ").append(toIndentedString(issue)).append("\n");
    sb.append("    issueLink: ").append(toIndentedString(issueLink)).append("\n");
    sb.append("    feature: ").append(toIndentedString(feature)).append("\n");
    sb.append("    status: ").append(toIndentedString(status)).append("\n");
    sb.append("    sig: ").append(toIndentedString(sig)).append("\n");
    sb.append("    owner: ").append(toIndentedString(owner)).append("\n");
    sb.append("    ownerLink: ").append(toIndentedString(ownerLink)).append("\n");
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

