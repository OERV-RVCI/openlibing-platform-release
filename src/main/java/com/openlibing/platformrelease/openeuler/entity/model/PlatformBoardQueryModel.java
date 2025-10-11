package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

import java.util.Objects;

public class PlatformBoardQueryModel   {
  @JsonProperty("createTimeStart")
  @NotBlank(message = "创建时间不能为空")
  private String createTimeStart = null;

  @JsonProperty("createTimeEnd")
  @NotBlank(message = "创建时间不能为空")
  private String createTimeEnd = null;

  @JsonProperty("queryType")
  private String queryType = null;

  @JsonProperty("pageSize")
  private Integer pageSize = null;

  @JsonProperty("currentPage")
  private Integer currentPage = null;

  public PlatformBoardQueryModel createTimeStart(String createTimeStart) {
    this.createTimeStart = createTimeStart;
    return this;
  }

  public String getCreateTimeStart() {
    return createTimeStart;
  }

  public void setCreateTimeStart(String createTimeStart) {
    this.createTimeStart = createTimeStart;
  }

  public PlatformBoardQueryModel createTimeEnd(String createTimeEnd) {
    this.createTimeEnd = createTimeEnd;
    return this;
  }

  public String getCreateTimeEnd() {
    return createTimeEnd;
  }

  public void setCreateTimeEnd(String createTimeEnd) {
    this.createTimeEnd = createTimeEnd;
  }

  public PlatformBoardQueryModel queryType(String queryType) {
    this.queryType = queryType;
    return this;
  }

  public String getQueryType() {
    return queryType;
  }

  public void setQueryType(String queryType) {
    this.queryType = queryType;
  }

  public PlatformBoardQueryModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public PlatformBoardQueryModel currentPage(Integer currentPage) {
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
    PlatformBoardQueryModel platformBoardQueryModel = (PlatformBoardQueryModel) o;
    return Objects.equals(this.createTimeStart, platformBoardQueryModel.createTimeStart) &&
        Objects.equals(this.createTimeEnd, platformBoardQueryModel.createTimeEnd) &&
        Objects.equals(this.queryType, platformBoardQueryModel.queryType) &&
        Objects.equals(this.pageSize, platformBoardQueryModel.pageSize) &&
        Objects.equals(this.currentPage, platformBoardQueryModel.currentPage);
  }

  @Override
  public int hashCode() {
    return Objects.hash(createTimeStart, createTimeEnd, queryType, pageSize, currentPage);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class PlatformBoardQueryModel {\n");
    
    sb.append("    createTimeStart: ").append(toIndentedString(createTimeStart)).append("\n");
    sb.append("    createTimeEnd: ").append(toIndentedString(createTimeEnd)).append("\n");
    sb.append("    queryType: ").append(toIndentedString(queryType)).append("\n");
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

