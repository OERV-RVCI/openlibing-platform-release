package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

public class ManyFrameworkCveAndBugfixHeaderModel   {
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

  @JsonProperty("manyFrameworkReviewId")
  @NotBlank(message = "评审单ID不能为空")
  private String manyFrameworkReviewId = null;

  @JsonProperty("headerType")
  private String headerType = null;

  @JsonProperty("headerName")
  private String headerName = null;

  public ManyFrameworkCveAndBugfixHeaderModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public ManyFrameworkCveAndBugfixHeaderModel currentPage(Integer currentPage) {
    this.currentPage = currentPage;
    return this;
  }

  public Integer getCurrentPage() {
    return currentPage;
  }

  public void setCurrentPage(Integer currentPage) {
    this.currentPage = currentPage;
  }

  public ManyFrameworkCveAndBugfixHeaderModel manyFrameworkReviewId(String manyFrameworkReviewId) {
    this.manyFrameworkReviewId = manyFrameworkReviewId;
    return this;
  }

  public String getManyFrameworkReviewId() {
    return manyFrameworkReviewId;
  }

  public void setManyFrameworkReviewId(String manyFrameworkReviewId) {
    this.manyFrameworkReviewId = manyFrameworkReviewId;
  }

  public ManyFrameworkCveAndBugfixHeaderModel headerType(String headerType) {
    this.headerType = headerType;
    return this;
  }

  public String getHeaderType() {
    return headerType;
  }

  public void setHeaderType(String headerType) {
    this.headerType = headerType;
  }

  public ManyFrameworkCveAndBugfixHeaderModel headerName(String headerName) {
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
    ManyFrameworkCveAndBugfixHeaderModel manyFrameworkCveAndBugfixHeaderModel = (ManyFrameworkCveAndBugfixHeaderModel) o;
    return Objects.equals(this.pageSize, manyFrameworkCveAndBugfixHeaderModel.pageSize) &&
        Objects.equals(this.currentPage, manyFrameworkCveAndBugfixHeaderModel.currentPage) &&
        Objects.equals(this.manyFrameworkReviewId, manyFrameworkCveAndBugfixHeaderModel.manyFrameworkReviewId) &&
        Objects.equals(this.headerType, manyFrameworkCveAndBugfixHeaderModel.headerType) &&
        Objects.equals(this.headerName, manyFrameworkCveAndBugfixHeaderModel.headerName);
  }

  @Override
  public int hashCode() {
    return Objects.hash(pageSize, currentPage, manyFrameworkReviewId, headerType, headerName);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ManyFrameworkCveAndBugfixHeaderModel {\n");
    
    sb.append("    pageSize: ").append(toIndentedString(pageSize)).append("\n");
    sb.append("    currentPage: ").append(toIndentedString(currentPage)).append("\n");
    sb.append("    manyFrameworkReviewId: ").append(toIndentedString(manyFrameworkReviewId)).append("\n");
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

