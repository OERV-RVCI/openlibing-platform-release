package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class CveAndBugfixListHeaderModel   {
  @JsonProperty("pageSize")
  private Integer pageSize = null;

  @JsonProperty("currentPage")
  private Integer currentPage = null;

  @JsonProperty("reviewId")
  private String reviewId = null;

  @JsonProperty("headerType")
  private String headerType = null;

  @JsonProperty("headerName")
  private String headerName = null;

  public CveAndBugfixListHeaderModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public CveAndBugfixListHeaderModel currentPage(Integer currentPage) {
    this.currentPage = currentPage;
    return this;
  }

  public Integer getCurrentPage() {
    return currentPage;
  }

  public void setCurrentPage(Integer currentPage) {
    this.currentPage = currentPage;
  }

  public CveAndBugfixListHeaderModel reviewId(String reviewId) {
    this.reviewId = reviewId;
    return this;
  }

  public String getReviewId() {
    return reviewId;
  }

  public void setReviewId(String reviewId) {
    this.reviewId = reviewId;
  }

  public CveAndBugfixListHeaderModel headerType(String headerType) {
    this.headerType = headerType;
    return this;
  }

  public String getHeaderType() {
    return headerType;
  }

  public void setHeaderType(String headerType) {
    this.headerType = headerType;
  }

  public CveAndBugfixListHeaderModel headerName(String headerName) {
    this.headerName = headerName;
    return this;
  }

  public String getHeaderName() {
    return headerName;
  }

  public void setHeaderName(String headerName) {
    this.headerName = headerName;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    CveAndBugfixListHeaderModel cveAndBugfixListHeaderModel = (CveAndBugfixListHeaderModel) o;
    return Objects.equals(this.pageSize, cveAndBugfixListHeaderModel.pageSize) &&
        Objects.equals(this.currentPage, cveAndBugfixListHeaderModel.currentPage) &&
        Objects.equals(this.reviewId, cveAndBugfixListHeaderModel.reviewId) &&
        Objects.equals(this.headerType, cveAndBugfixListHeaderModel.headerType) &&
        Objects.equals(this.headerName, cveAndBugfixListHeaderModel.headerName);
  }

  @Override
  public int hashCode() {
    return Objects.hash(pageSize, currentPage, reviewId, headerType, headerName);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class CveAndBugfixListHeaderModel {\n");
    
    sb.append("    pageSize: ").append(toIndentedString(pageSize)).append("\n");
    sb.append("    currentPage: ").append(toIndentedString(currentPage)).append("\n");
    sb.append("    reviewId: ").append(toIndentedString(reviewId)).append("\n");
    sb.append("    headerType: ").append(toIndentedString(headerType)).append("\n");
    sb.append("    headerName: ").append(toIndentedString(headerName)).append("\n");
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

