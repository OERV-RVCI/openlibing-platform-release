package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import jakarta.validation.constraints.NotBlank;

import java.util.Objects;

public class SoftwareRelationModel   {
  @JsonProperty("id")
  @NotBlank(message = "id不能为空", groups = {CommonGroups.updateData.class})
  private String id = null;

  @JsonProperty("software")
  @NotBlank(message = "仓库名不能为空", groups = {CommonGroups.addData.class, CommonGroups.updateData.class})
  private String software = null;

  @JsonProperty("sourceCode")
  private String sourceCode = null;

  @JsonProperty("specName")
  private String specName = null;

  public SoftwareRelationModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public SoftwareRelationModel software(String software) {
    this.software = software;
    return this;
  }

  public String getSoftware() {
    return software;
  }

  public void setSoftware(String software) {
    this.software = software;
  }

  public SoftwareRelationModel sourceCode(String sourceCode) {
    this.sourceCode = sourceCode;
    return this;
  }

  public String getSourceCode() {
    return sourceCode;
  }

  public void setSourceCode(String sourceCode) {
    this.sourceCode = sourceCode;
  }

  public SoftwareRelationModel specName(String specName) {
    this.specName = specName;
    return this;
  }

  public String getSpecName() {
    return specName;
  }

  public void setSpecName(String specName) {
    this.specName = specName;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    SoftwareRelationModel softwareRelationModel = (SoftwareRelationModel) o;
    return Objects.equals(this.id, softwareRelationModel.id) &&
        Objects.equals(this.software, softwareRelationModel.software) &&
        Objects.equals(this.sourceCode, softwareRelationModel.sourceCode) &&
        Objects.equals(this.specName, softwareRelationModel.specName);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, software, sourceCode, specName);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class SoftwareRelationModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    software: ").append(toIndentedString(software)).append("\n");
    sb.append("    sourceCode: ").append(toIndentedString(sourceCode)).append("\n");
    sb.append("    specName: ").append(toIndentedString(specName)).append("\n");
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

