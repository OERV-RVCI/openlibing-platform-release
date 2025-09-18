package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class ProblemSolveListHeaderModel   {
  @JsonProperty("pageSize")
  private Integer pageSize = null;

  @JsonProperty("currentPage")
  private Integer currentPage = null;

  @JsonProperty("roundId")
  private String roundId = null;

  @JsonProperty("domain")
  private String domain = null;

  @JsonProperty("priority")
  private String priority = null;

  @JsonProperty("headerType")
  private String headerType = null;

  @JsonProperty("headerName")
  private String headerName = null;

  public ProblemSolveListHeaderModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public ProblemSolveListHeaderModel currentPage(Integer currentPage) {
    this.currentPage = currentPage;
    return this;
  }

  public Integer getCurrentPage() {
    return currentPage;
  }

  public void setCurrentPage(Integer currentPage) {
    this.currentPage = currentPage;
  }

  public ProblemSolveListHeaderModel roundId(String roundId) {
    this.roundId = roundId;
    return this;
  }

  public String getRoundId() {
    return roundId;
  }

  public void setRoundId(String roundId) {
    this.roundId = roundId;
  }

  public ProblemSolveListHeaderModel domain(String domain) {
    this.domain = domain;
    return this;
  }

  public String getDomain() {
    return domain;
  }

  public void setDomain(String domain) {
    this.domain = domain;
  }

  public ProblemSolveListHeaderModel priority(String priority) {
    this.priority = priority;
    return this;
  }

  public String getPriority() {
    return priority;
  }

  public void setPriority(String priority) {
    this.priority = priority;
  }

  public ProblemSolveListHeaderModel headerType(String headerType) {
    this.headerType = headerType;
    return this;
  }

  public String getHeaderType() {
    return headerType;
  }

  public void setHeaderType(String headerType) {
    this.headerType = headerType;
  }

  public ProblemSolveListHeaderModel headerName(String headerName) {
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
    ProblemSolveListHeaderModel problemSolveListHeaderModel = (ProblemSolveListHeaderModel) o;
    return Objects.equals(this.pageSize, problemSolveListHeaderModel.pageSize) &&
        Objects.equals(this.currentPage, problemSolveListHeaderModel.currentPage) &&
        Objects.equals(this.roundId, problemSolveListHeaderModel.roundId) &&
        Objects.equals(this.domain, problemSolveListHeaderModel.domain) &&
        Objects.equals(this.priority, problemSolveListHeaderModel.priority) &&
        Objects.equals(this.headerType, problemSolveListHeaderModel.headerType) &&
        Objects.equals(this.headerName, problemSolveListHeaderModel.headerName);
  }

  @Override
  public int hashCode() {
    return Objects.hash(pageSize, currentPage, roundId, domain, priority, headerType, headerName);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ProblemSolveListHeaderModel {\n");
    
    sb.append("    pageSize: ").append(toIndentedString(pageSize)).append("\n");
    sb.append("    currentPage: ").append(toIndentedString(currentPage)).append("\n");
    sb.append("    roundId: ").append(toIndentedString(roundId)).append("\n");
    sb.append("    domain: ").append(toIndentedString(domain)).append("\n");
    sb.append("    priority: ").append(toIndentedString(priority)).append("\n");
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

