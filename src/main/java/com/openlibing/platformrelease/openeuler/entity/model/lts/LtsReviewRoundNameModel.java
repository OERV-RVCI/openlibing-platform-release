package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class LtsReviewRoundNameModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("roundName")
  private String roundName = null;

  public LtsReviewRoundNameModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsReviewRoundNameModel roundName(String roundName) {
    this.roundName = roundName;
    return this;
  }

  public String getRoundName() {
    return roundName;
  }

  public void setRoundName(String roundName) {
    this.roundName = roundName;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    LtsReviewRoundNameModel ltsReviewRoundNameModel = (LtsReviewRoundNameModel) o;
    return Objects.equals(this.id, ltsReviewRoundNameModel.id) &&
        Objects.equals(this.roundName, ltsReviewRoundNameModel.roundName);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, roundName);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsReviewRoundNameModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    roundName: ").append(toIndentedString(roundName)).append("\n");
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

