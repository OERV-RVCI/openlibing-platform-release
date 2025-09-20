package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

public class QueryOpenSourceComplianceModel   {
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

  @JsonProperty("authentication")
  private String authentication = null;

  @JsonProperty("csrf-token")
  private String csrfToken = null;

  @JsonProperty("referer")
  private String referer = null;

  public QueryOpenSourceComplianceModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public QueryOpenSourceComplianceModel currentPage(Integer currentPage) {
    this.currentPage = currentPage;
    return this;
  }

  public Integer getCurrentPage() {
    return currentPage;
  }

  public void setCurrentPage(Integer currentPage) {
    this.currentPage = currentPage;
  }

  public QueryOpenSourceComplianceModel authentication(String authentication) {
    this.authentication = authentication;
    return this;
  }

  public String getAuthentication() {
    return authentication;
  }

  public void setAuthentication(String authentication) {
    this.authentication = authentication;
  }

  public QueryOpenSourceComplianceModel csrfToken(String csrfToken) {
    this.csrfToken = csrfToken;
    return this;
  }

  public String getCsrfToken() {
    return csrfToken;
  }

  public void setCsrfToken(String csrfToken) {
    this.csrfToken = csrfToken;
  }

  public QueryOpenSourceComplianceModel referer(String referer) {
    this.referer = referer;
    return this;
  }

  public String getReferer() {
    return referer;
  }

  public void setReferer(String referer) {
    this.referer = referer;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    QueryOpenSourceComplianceModel queryOpenSourceComplianceModel = (QueryOpenSourceComplianceModel) o;
    return Objects.equals(this.pageSize, queryOpenSourceComplianceModel.pageSize) &&
        Objects.equals(this.currentPage, queryOpenSourceComplianceModel.currentPage) &&
        Objects.equals(this.authentication, queryOpenSourceComplianceModel.authentication) &&
        Objects.equals(this.csrfToken, queryOpenSourceComplianceModel.csrfToken) &&
        Objects.equals(this.referer, queryOpenSourceComplianceModel.referer);
  }

  @Override
  public int hashCode() {
    return Objects.hash(pageSize, currentPage, authentication, csrfToken, referer);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class QueryOpenSourceComplianceModel {\n");
    
    sb.append("    pageSize: ").append(toIndentedString(pageSize)).append("\n");
    sb.append("    currentPage: ").append(toIndentedString(currentPage)).append("\n");
    sb.append("    authentication: ").append(toIndentedString(authentication)).append("\n");
    sb.append("    csrfToken: ").append(toIndentedString(csrfToken)).append("\n");
    sb.append("    referer: ").append(toIndentedString(referer)).append("\n");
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

