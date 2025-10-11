package com.openlibing.platformrelease.openeuler.entity.model.lts;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;

public class LtsAtTestConfigModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("testSuiteName")
  private String testSuiteName = null;

  @JsonProperty("arrch64Status")
  private String arrch64Status = null;

  @JsonProperty("x8664Status")
  private String x8664Status = null;

  @JsonProperty("arrch64Switch")
  private String arrch64Switch = null;

  @JsonProperty("x8664Switch")
  private String x8664Switch = null;

  @JsonProperty("sortFlag")
  private String sortFlag = null;

  @JsonProperty("pageSize")
  private Integer pageSize = null;

  @JsonProperty("currentPage")
  private Integer currentPage = null;

  public LtsAtTestConfigModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsAtTestConfigModel testSuiteName(String testSuiteName) {
    this.testSuiteName = testSuiteName;
    return this;
  }

  public String getTestSuiteName() {
    return testSuiteName;
  }

  public void setTestSuiteName(String testSuiteName) {
    this.testSuiteName = testSuiteName;
  }

  public LtsAtTestConfigModel arrch64Status(String arrch64Status) {
    this.arrch64Status = arrch64Status;
    return this;
  }

  public String getArrch64Status() {
    return arrch64Status;
  }

  public void setArrch64Status(String arrch64Status) {
    this.arrch64Status = arrch64Status;
  }

  public LtsAtTestConfigModel x8664Status(String x8664Status) {
    this.x8664Status = x8664Status;
    return this;
  }

  public String getX8664Status() {
    return x8664Status;
  }

  public void setX8664Status(String x8664Status) {
    this.x8664Status = x8664Status;
  }

  public LtsAtTestConfigModel arrch64Switch(String arrch64Switch) {
    this.arrch64Switch = arrch64Switch;
    return this;
  }

  public String getArrch64Switch() {
    return arrch64Switch;
  }

  public void setArrch64Switch(String arrch64Switch) {
    this.arrch64Switch = arrch64Switch;
  }

  public LtsAtTestConfigModel x8664Switch(String x8664Switch) {
    this.x8664Switch = x8664Switch;
    return this;
  }

  public String getX8664Switch() {
    return x8664Switch;
  }

  public void setX8664Switch(String x8664Switch) {
    this.x8664Switch = x8664Switch;
  }

  public LtsAtTestConfigModel sortFlag(String sortFlag) {
    this.sortFlag = sortFlag;
    return this;
  }

  public String getSortFlag() {
    return sortFlag;
  }

  public void setSortFlag(String sortFlag) {
    this.sortFlag = sortFlag;
  }

  public LtsAtTestConfigModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public LtsAtTestConfigModel currentPage(Integer currentPage) {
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
    LtsAtTestConfigModel ltsAtTestConfigModel = (LtsAtTestConfigModel) o;
    return Objects.equals(this.id, ltsAtTestConfigModel.id) &&
        Objects.equals(this.testSuiteName, ltsAtTestConfigModel.testSuiteName) &&
        Objects.equals(this.arrch64Status, ltsAtTestConfigModel.arrch64Status) &&
        Objects.equals(this.x8664Status, ltsAtTestConfigModel.x8664Status) &&
        Objects.equals(this.arrch64Switch, ltsAtTestConfigModel.arrch64Switch) &&
        Objects.equals(this.x8664Switch, ltsAtTestConfigModel.x8664Switch) &&
        Objects.equals(this.sortFlag, ltsAtTestConfigModel.sortFlag) &&
        Objects.equals(this.pageSize, ltsAtTestConfigModel.pageSize) &&
        Objects.equals(this.currentPage, ltsAtTestConfigModel.currentPage);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, testSuiteName, arrch64Status, x8664Status, arrch64Switch, x8664Switch, sortFlag, pageSize, currentPage);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsAtTestConfigModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    testSuiteName: ").append(toIndentedString(testSuiteName)).append("\n");
    sb.append("    arrch64Status: ").append(toIndentedString(arrch64Status)).append("\n");
    sb.append("    x8664Status: ").append(toIndentedString(x8664Status)).append("\n");
    sb.append("    arrch64Switch: ").append(toIndentedString(arrch64Switch)).append("\n");
    sb.append("    x8664Switch: ").append(toIndentedString(x8664Switch)).append("\n");
    sb.append("    sortFlag: ").append(toIndentedString(sortFlag)).append("\n");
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

