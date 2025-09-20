package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LtsAtTestResultModels   {
  @JsonProperty("roundId")
  @NotBlank(message = "id不能为空")
  private String roundId = null;

  @JsonProperty("atTestResultModels")
  private List<LtsAtTestResultModel> atTestResultModels = new ArrayList<LtsAtTestResultModel>();

  public LtsAtTestResultModels roundId(String roundId) {
    this.roundId = roundId;
    return this;
  }

  public String getRoundId() {
    return roundId;
  }

  public void setRoundId(String roundId) {
    this.roundId = roundId;
  }

  public LtsAtTestResultModels atTestResultModels(List<LtsAtTestResultModel> atTestResultModels) {
    this.atTestResultModels = atTestResultModels;
    return this;
  }

  public LtsAtTestResultModels addAtTestResultModelsItem(LtsAtTestResultModel atTestResultModelsItem) {
    this.atTestResultModels.add(atTestResultModelsItem);
    return this;
  }

  public List<LtsAtTestResultModel> getAtTestResultModels() {
    return atTestResultModels;
  }

  public void setAtTestResultModels(List<LtsAtTestResultModel> atTestResultModels) {
    this.atTestResultModels = atTestResultModels;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    LtsAtTestResultModels ltsAtTestResultModels = (LtsAtTestResultModels) o;
    return Objects.equals(this.roundId, ltsAtTestResultModels.roundId) &&
        Objects.equals(this.atTestResultModels, ltsAtTestResultModels.atTestResultModels);
  }

  @Override
  public int hashCode() {
    return Objects.hash(roundId, atTestResultModels);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsAtTestResultModels {\n");
    
    sb.append("    roundId: ").append(toIndentedString(roundId)).append("\n");
    sb.append("    atTestResultModels: ").append(toIndentedString(atTestResultModels)).append("\n");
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

