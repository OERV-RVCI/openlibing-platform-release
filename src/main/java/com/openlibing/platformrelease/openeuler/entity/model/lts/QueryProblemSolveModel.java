package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

public class QueryProblemSolveModel   {
  @JsonProperty("pageSize")
  @NotNull(message = "页大小不能为空", groups = {CommonGroups.queryData.class})
  @Min(value = 1, message = "页大小不能小于1", groups = {CommonGroups.queryData.class})
  @Max(value = 100, message = "页大小不能大于100", groups = {CommonGroups.queryData.class})
  private Integer pageSize = null;

  @JsonProperty("currentPage")
  @NotNull(message = "页码不能为空", groups = {CommonGroups.queryData.class})
  @Min(value = 1, message = "页码不能小于1", groups = {CommonGroups.queryData.class})
  @Max(value = 1000000, message = "页码不能大于1000000", groups = {CommonGroups.queryData.class})
  private Integer currentPage = null;

  @JsonProperty("roundId")
  private String roundId = null;

  @JsonProperty("milestoneName")
  private String milestoneName = null;

  @JsonProperty("domain")
  private String domain = null;

  @JsonProperty("priority")
  private String priority = null;

  @JsonProperty("filterModel")
  private QueryProblemSolveFilterModel filterModel = null;

  public QueryProblemSolveModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public QueryProblemSolveModel currentPage(Integer currentPage) {
    this.currentPage = currentPage;
    return this;
  }

  public Integer getCurrentPage() {
    return currentPage;
  }

  public void setCurrentPage(Integer currentPage) {
    this.currentPage = currentPage;
  }

  public QueryProblemSolveModel roundId(String roundId) {
    this.roundId = roundId;
    return this;
  }

  public String getRoundId() {
    return roundId;
  }

  public void setRoundId(String roundId) {
    this.roundId = roundId;
  }

  public QueryProblemSolveModel milestoneName(String milestoneName) {
    this.milestoneName = milestoneName;
    return this;
  }

  public String getMilestoneName() {
    return milestoneName;
  }

  public void setMilestoneName(String milestoneName) {
    this.milestoneName = milestoneName;
  }

  public QueryProblemSolveModel domain(String domain) {
    this.domain = domain;
    return this;
  }

  public String getDomain() {
    return domain;
  }

  public void setDomain(String domain) {
    this.domain = domain;
  }

  public QueryProblemSolveModel priority(String priority) {
    this.priority = priority;
    return this;
  }

  public String getPriority() {
    return priority;
  }

  public void setPriority(String priority) {
    this.priority = priority;
  }

  public QueryProblemSolveModel filterModel(QueryProblemSolveFilterModel filterModel) {
    this.filterModel = filterModel;
    return this;
  }

  public QueryProblemSolveFilterModel getFilterModel() {
    return filterModel;
  }

  public void setFilterModel(QueryProblemSolveFilterModel filterModel) {
    this.filterModel = filterModel;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    QueryProblemSolveModel queryProblemSolveModel = (QueryProblemSolveModel) o;
    return Objects.equals(this.pageSize, queryProblemSolveModel.pageSize) &&
        Objects.equals(this.currentPage, queryProblemSolveModel.currentPage) &&
        Objects.equals(this.roundId, queryProblemSolveModel.roundId) &&
        Objects.equals(this.milestoneName, queryProblemSolveModel.milestoneName) &&
        Objects.equals(this.domain, queryProblemSolveModel.domain) &&
        Objects.equals(this.priority, queryProblemSolveModel.priority) &&
        Objects.equals(this.filterModel, queryProblemSolveModel.filterModel);
  }

  @Override
  public int hashCode() {
    return Objects.hash(pageSize, currentPage, roundId, milestoneName, domain, priority, filterModel);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class QueryProblemSolveModel {\n");
    
    sb.append("    pageSize: ").append(toIndentedString(pageSize)).append("\n");
    sb.append("    currentPage: ").append(toIndentedString(currentPage)).append("\n");
    sb.append("    roundId: ").append(toIndentedString(roundId)).append("\n");
    sb.append("    milestoneName: ").append(toIndentedString(milestoneName)).append("\n");
    sb.append("    domain: ").append(toIndentedString(domain)).append("\n");
    sb.append("    priority: ").append(toIndentedString(priority)).append("\n");
    sb.append("    filterModel: ").append(toIndentedString(filterModel)).append("\n");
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

