package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

public class QueryInfoModel   {
  @JsonProperty("projectId")
  private String projectId = null;

  @JsonProperty("versionNumber")
  private String versionNumber = null;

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

  public QueryInfoModel projectId(String projectId) {
    this.projectId = projectId;
    return this;
  }

  public String getProjectId() {
    return projectId;
  }

  public void setProjectId(String projectId) {
    this.projectId = projectId;
  }

  public QueryInfoModel versionNumber(String versionNumber) {
    this.versionNumber = versionNumber;
    return this;
  }

  public String getVersionNumber() {
    return versionNumber;
  }

  public void setVersionNumber(String versionNumber) {
    this.versionNumber = versionNumber;
  }

  public QueryInfoModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public QueryInfoModel currentPage(Integer currentPage) {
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
    QueryInfoModel queryInfoModel = (QueryInfoModel) o;
    return Objects.equals(this.projectId, queryInfoModel.projectId) &&
        Objects.equals(this.versionNumber, queryInfoModel.versionNumber) &&
        Objects.equals(this.pageSize, queryInfoModel.pageSize) &&
        Objects.equals(this.currentPage, queryInfoModel.currentPage);
  }

  @Override
  public int hashCode() {
    return Objects.hash(projectId, versionNumber, pageSize, currentPage);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class QueryInfoModel {\n");
    
    sb.append("    projectId: ").append(toIndentedString(projectId)).append("\n");
    sb.append("    versionNumber: ").append(toIndentedString(versionNumber)).append("\n");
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

