package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class QueryLtsIssueOwnerModel   {
  @JsonProperty("ownerLogin")
  private String ownerLogin = null;

  @JsonProperty("pageSize")
  private Integer pageSize = null;

  @JsonProperty("currentPage")
  private Integer currentPage = null;

  public QueryLtsIssueOwnerModel ownerLogin(String ownerLogin) {
    this.ownerLogin = ownerLogin;
    return this;
  }

  public String getOwnerLogin() {
    return ownerLogin;
  }

  public void setOwnerLogin(String ownerLogin) {
    this.ownerLogin = ownerLogin;
  }

  public QueryLtsIssueOwnerModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public QueryLtsIssueOwnerModel currentPage(Integer currentPage) {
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
    QueryLtsIssueOwnerModel queryLtsIssueOwnerModel = (QueryLtsIssueOwnerModel) o;
    return Objects.equals(this.ownerLogin, queryLtsIssueOwnerModel.ownerLogin) &&
        Objects.equals(this.pageSize, queryLtsIssueOwnerModel.pageSize) &&
        Objects.equals(this.currentPage, queryLtsIssueOwnerModel.currentPage);
  }

  @Override
  public int hashCode() {
    return Objects.hash(ownerLogin, pageSize, currentPage);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class QueryLtsIssueOwnerModel {\n");
    
    sb.append("    ownerLogin: ").append(toIndentedString(ownerLogin)).append("\n");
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

