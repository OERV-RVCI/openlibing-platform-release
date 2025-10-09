package com.openlibing.platformrelease.openeuler.entity.model.lts;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;

public class LtsBuildingHealthResultModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("roundId")
  private String roundId = null;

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

  public LtsBuildingHealthResultModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsBuildingHealthResultModel roundId(String roundId) {
    this.roundId = roundId;
    return this;
  }

  public String getRoundId() {
    return roundId;
  }

  public void setRoundId(String roundId) {
    this.roundId = roundId;
  }

  public LtsBuildingHealthResultModel firstName(String firstName) {
    this.firstName = firstName;
    return this;
  }

  public String getFirstName() {
    return firstName;
  }

  public void setFirstName(String firstName) {
    this.firstName = firstName;
  }

  public LtsBuildingHealthResultModel secondName(String secondName) {
    this.secondName = secondName;
    return this;
  }

  public String getSecondName() {
    return secondName;
  }

  public void setSecondName(String secondName) {
    this.secondName = secondName;
  }

  public LtsBuildingHealthResultModel deliverableName(String deliverableName) {
    this.deliverableName = deliverableName;
    return this;
  }

  public String getDeliverableName() {
    return deliverableName;
  }

  public void setDeliverableName(String deliverableName) {
    this.deliverableName = deliverableName;
  }

  public LtsBuildingHealthResultModel deliverableSize(String deliverableSize) {
    this.deliverableSize = deliverableSize;
    return this;
  }

  public String getDeliverableSize() {
    return deliverableSize;
  }

  public void setDeliverableSize(String deliverableSize) {
    this.deliverableSize = deliverableSize;
  }

  public LtsBuildingHealthResultModel buildingResult(String buildingResult) {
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
    LtsBuildingHealthResultModel ltsBuildingHealthResultModel = (LtsBuildingHealthResultModel) o;
    return Objects.equals(this.id, ltsBuildingHealthResultModel.id) &&
        Objects.equals(this.roundId, ltsBuildingHealthResultModel.roundId) &&
        Objects.equals(this.firstName, ltsBuildingHealthResultModel.firstName) &&
        Objects.equals(this.secondName, ltsBuildingHealthResultModel.secondName) &&
        Objects.equals(this.deliverableName, ltsBuildingHealthResultModel.deliverableName) &&
        Objects.equals(this.deliverableSize, ltsBuildingHealthResultModel.deliverableSize) &&
        Objects.equals(this.buildingResult, ltsBuildingHealthResultModel.buildingResult);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, roundId, firstName, secondName, deliverableName, deliverableSize, buildingResult);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsBuildingHealthResultModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    roundId: ").append(toIndentedString(roundId)).append("\n");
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

