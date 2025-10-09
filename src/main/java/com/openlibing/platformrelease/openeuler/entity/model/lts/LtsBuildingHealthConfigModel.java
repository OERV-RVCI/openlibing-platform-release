package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class LtsBuildingHealthConfigModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("baseUrl")
  private String baseUrl = null;

  @JsonProperty("firstName")
  private String firstName = null;

  @JsonProperty("secondName")
  private String secondName = null;

  @JsonProperty("deliverableName")
  private String deliverableName = null;

  @JsonProperty("deliverableSize")
  private String deliverableSize = null;

  @JsonProperty("buildingResult")
  private String buildingResult = null;

  public LtsBuildingHealthConfigModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsBuildingHealthConfigModel baseUrl(String baseUrl) {
    this.baseUrl = baseUrl;
    return this;
  }

  public String getBaseUrl() {
    return baseUrl;
  }

  public void setBaseUrl(String baseUrl) {
    this.baseUrl = baseUrl;
  }

  public LtsBuildingHealthConfigModel firstName(String firstName) {
    this.firstName = firstName;
    return this;
  }

  public String getFirstName() {
    return firstName;
  }

  public void setFirstName(String firstName) {
    this.firstName = firstName;
  }

  public LtsBuildingHealthConfigModel secondName(String secondName) {
    this.secondName = secondName;
    return this;
  }

  public String getSecondName() {
    return secondName;
  }

  public void setSecondName(String secondName) {
    this.secondName = secondName;
  }

  public LtsBuildingHealthConfigModel deliverableName(String deliverableName) {
    this.deliverableName = deliverableName;
    return this;
  }

  public String getDeliverableName() {
    return deliverableName;
  }

  public void setDeliverableName(String deliverableName) {
    this.deliverableName = deliverableName;
  }

  public LtsBuildingHealthConfigModel deliverableSize(String deliverableSize) {
    this.deliverableSize = deliverableSize;
    return this;
  }

  public String getDeliverableSize() {
    return deliverableSize;
  }

  public void setDeliverableSize(String deliverableSize) {
    this.deliverableSize = deliverableSize;
  }

  public LtsBuildingHealthConfigModel buildingResult(String buildingResult) {
    this.buildingResult = buildingResult;
    return this;
  }

  public String getBuildingResult() {
    return buildingResult;
  }

  public void setBuildingResult(String buildingResult) {
    this.buildingResult = buildingResult;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    LtsBuildingHealthConfigModel ltsBuildingHealthConfigModel = (LtsBuildingHealthConfigModel) o;
    return Objects.equals(this.id, ltsBuildingHealthConfigModel.id) &&
        Objects.equals(this.baseUrl, ltsBuildingHealthConfigModel.baseUrl) &&
        Objects.equals(this.firstName, ltsBuildingHealthConfigModel.firstName) &&
        Objects.equals(this.secondName, ltsBuildingHealthConfigModel.secondName) &&
        Objects.equals(this.deliverableName, ltsBuildingHealthConfigModel.deliverableName) &&
        Objects.equals(this.deliverableSize, ltsBuildingHealthConfigModel.deliverableSize) &&
        Objects.equals(this.buildingResult, ltsBuildingHealthConfigModel.buildingResult);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, baseUrl, firstName, secondName, deliverableName, deliverableSize, buildingResult);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsBuildingHealthConfigModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    baseUrl: ").append(toIndentedString(baseUrl)).append("\n");
    sb.append("    firstName: ").append(toIndentedString(firstName)).append("\n");
    sb.append("    secondName: ").append(toIndentedString(secondName)).append("\n");
    sb.append("    deliverableName: ").append(toIndentedString(deliverableName)).append("\n");
    sb.append("    deliverableSize: ").append(toIndentedString(deliverableSize)).append("\n");
    sb.append("    buildingResult: ").append(toIndentedString(buildingResult)).append("\n");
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

