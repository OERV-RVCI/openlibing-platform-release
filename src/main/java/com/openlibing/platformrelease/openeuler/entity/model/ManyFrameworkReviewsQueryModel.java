package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

public class ManyFrameworkReviewsQueryModel   {
  @JsonProperty("reviewName")
  private String reviewName = null;

  @JsonProperty("mainReviewer")
  private String mainReviewer = null;

  @JsonProperty("reviewStatus")
  private String reviewStatus = null;

  @JsonProperty("pageSize")
  @NotNull(message = "页大小不能为空")
  @Min(value = 1, message = "页大小不能小于1")
  @Max(value = 100, message = "页大小不能大于100")
  private Integer pageSize = null;

  @JsonProperty("currentPage")
  @NotNull(message = "页码不能为空")
  @Min(value = 1, message = "页码不能小于1")
  @Max(value = 1000000, message = "页码不能大于1000000")
  private Integer currentPage = null;

  public ManyFrameworkReviewsQueryModel reviewName(String reviewName) {
    this.reviewName = reviewName;
    return this;
  }

  public String getReviewName() {
    return reviewName;
  }

  public void setReviewName(String reviewName) {
    this.reviewName = reviewName;
  }

  public ManyFrameworkReviewsQueryModel mainReviewer(String mainReviewer) {
    this.mainReviewer = mainReviewer;
    return this;
  }

  public String getMainReviewer() {
    return mainReviewer;
  }

  public void setMainReviewer(String mainReviewer) {
    this.mainReviewer = mainReviewer;
  }

  public ManyFrameworkReviewsQueryModel reviewStatus(String reviewStatus) {
    this.reviewStatus = reviewStatus;
    return this;
  }

  public String getReviewStatus() {
    return reviewStatus;
  }

  public void setReviewStatus(String reviewStatus) {
    this.reviewStatus = reviewStatus;
  }

  public ManyFrameworkReviewsQueryModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public ManyFrameworkReviewsQueryModel currentPage(Integer currentPage) {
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
    ManyFrameworkReviewsQueryModel manyFrameworkReviewsQueryModel = (ManyFrameworkReviewsQueryModel) o;
    return Objects.equals(this.reviewName, manyFrameworkReviewsQueryModel.reviewName) &&
        Objects.equals(this.mainReviewer, manyFrameworkReviewsQueryModel.mainReviewer) &&
        Objects.equals(this.reviewStatus, manyFrameworkReviewsQueryModel.reviewStatus) &&
        Objects.equals(this.pageSize, manyFrameworkReviewsQueryModel.pageSize) &&
        Objects.equals(this.currentPage, manyFrameworkReviewsQueryModel.currentPage);
  }

  @Override
  public int hashCode() {
    return Objects.hash(reviewName, mainReviewer, reviewStatus, pageSize, currentPage);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ManyFrameworkReviewsQueryModel {\n");
    
    sb.append("    reviewName: ").append(toIndentedString(reviewName)).append("\n");
    sb.append("    mainReviewer: ").append(toIndentedString(mainReviewer)).append("\n");
    sb.append("    reviewStatus: ").append(toIndentedString(reviewStatus)).append("\n");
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

