package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

public class SoftwareRelationQueryModel   {
  @JsonProperty("software")
  private String software = null;

  @JsonProperty("sourceCode")
  private String sourceCode = null;

  @JsonProperty("specName")
  private String specName = null;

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

  public SoftwareRelationQueryModel software(String software) {
    this.software = software;
    return this;
  }

  public String getSoftware() {
    return software;
  }

  public void setSoftware(String software) {
    this.software = software;
  }

  public SoftwareRelationQueryModel sourceCode(String sourceCode) {
    this.sourceCode = sourceCode;
    return this;
  }

  public String getSourceCode() {
    return sourceCode;
  }

  public void setSourceCode(String sourceCode) {
    this.sourceCode = sourceCode;
  }

  public SoftwareRelationQueryModel specName(String specName) {
    this.specName = specName;
    return this;
  }

  public String getSpecName() {
    return specName;
  }

  public void setSpecName(String specName) {
    this.specName = specName;
  }

  public SoftwareRelationQueryModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public SoftwareRelationQueryModel currentPage(Integer currentPage) {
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
    SoftwareRelationQueryModel softwareRelationQueryModel = (SoftwareRelationQueryModel) o;
    return Objects.equals(this.software, softwareRelationQueryModel.software) &&
        Objects.equals(this.sourceCode, softwareRelationQueryModel.sourceCode) &&
        Objects.equals(this.specName, softwareRelationQueryModel.specName) &&
        Objects.equals(this.pageSize, softwareRelationQueryModel.pageSize) &&
        Objects.equals(this.currentPage, softwareRelationQueryModel.currentPage);
  }

  @Override
  public int hashCode() {
    return Objects.hash(software, sourceCode, specName, pageSize, currentPage);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class SoftwareRelationQueryModel {\n");
    
    sb.append("    software: ").append(toIndentedString(software)).append("\n");
    sb.append("    sourceCode: ").append(toIndentedString(sourceCode)).append("\n");
    sb.append("    specName: ").append(toIndentedString(specName)).append("\n");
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

