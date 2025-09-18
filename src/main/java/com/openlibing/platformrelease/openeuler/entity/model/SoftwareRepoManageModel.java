package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class SoftwareRepoManageModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("software")
  private String software = null;

  @JsonProperty("versionNumSub")
  private String versionNumSub = null;

  @JsonProperty("repoType")
  private String repoType = null;

  @JsonProperty("pageSize")
  private Integer pageSize = null;

  @JsonProperty("currentPage")
  private Integer currentPage = null;

  public SoftwareRepoManageModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public SoftwareRepoManageModel software(String software) {
    this.software = software;
    return this;
  }

  public String getSoftware() {
    return software;
  }

  public void setSoftware(String software) {
    this.software = software;
  }

  public SoftwareRepoManageModel versionNumSub(String versionNumSub) {
    this.versionNumSub = versionNumSub;
    return this;
  }

  public String getVersionNumSub() {
    return versionNumSub;
  }

  public void setVersionNumSub(String versionNumSub) {
    this.versionNumSub = versionNumSub;
  }

  public SoftwareRepoManageModel repoType(String repoType) {
    this.repoType = repoType;
    return this;
  }

  public String getRepoType() {
    return repoType;
  }

  public void setRepoType(String repoType) {
    this.repoType = repoType;
  }

  public SoftwareRepoManageModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public SoftwareRepoManageModel currentPage(Integer currentPage) {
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
    SoftwareRepoManageModel softwareRepoManageModel = (SoftwareRepoManageModel) o;
    return Objects.equals(this.id, softwareRepoManageModel.id) &&
        Objects.equals(this.software, softwareRepoManageModel.software) &&
        Objects.equals(this.versionNumSub, softwareRepoManageModel.versionNumSub) &&
        Objects.equals(this.repoType, softwareRepoManageModel.repoType) &&
        Objects.equals(this.pageSize, softwareRepoManageModel.pageSize) &&
        Objects.equals(this.currentPage, softwareRepoManageModel.currentPage);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, software, versionNumSub, repoType, pageSize, currentPage);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class SoftwareRepoManageModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    software: ").append(toIndentedString(software)).append("\n");
    sb.append("    versionNumSub: ").append(toIndentedString(versionNumSub)).append("\n");
    sb.append("    repoType: ").append(toIndentedString(repoType)).append("\n");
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

