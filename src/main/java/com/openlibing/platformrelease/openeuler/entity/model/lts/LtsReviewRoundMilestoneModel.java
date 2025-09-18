package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class LtsReviewRoundMilestoneModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("reviewId")
  private String reviewId = null;

  @JsonProperty("roundId")
  private String roundId = null;

  @JsonProperty("milestoneId")
  private String milestoneId = null;

  @JsonProperty("milestoneName")
  private String milestoneName = null;

  public LtsReviewRoundMilestoneModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsReviewRoundMilestoneModel reviewId(String reviewId) {
    this.reviewId = reviewId;
    return this;
  }

  public String getReviewId() {
    return reviewId;
  }

  public void setReviewId(String reviewId) {
    this.reviewId = reviewId;
  }

  public LtsReviewRoundMilestoneModel roundId(String roundId) {
    this.roundId = roundId;
    return this;
  }

  public String getRoundId() {
    return roundId;
  }

  public void setRoundId(String roundId) {
    this.roundId = roundId;
  }

  public LtsReviewRoundMilestoneModel milestoneId(String milestoneId) {
    this.milestoneId = milestoneId;
    return this;
  }

  public String getMilestoneId() {
    return milestoneId;
  }

  public void setMilestoneId(String milestoneId) {
    this.milestoneId = milestoneId;
  }

  public LtsReviewRoundMilestoneModel milestoneName(String milestoneName) {
    this.milestoneName = milestoneName;
    return this;
  }

  public String getMilestoneName() {
    return milestoneName;
  }

  public void setMilestoneName(String milestoneName) {
    this.milestoneName = milestoneName;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    LtsReviewRoundMilestoneModel ltsReviewRoundMilestoneModel = (LtsReviewRoundMilestoneModel) o;
    return Objects.equals(this.id, ltsReviewRoundMilestoneModel.id) &&
        Objects.equals(this.reviewId, ltsReviewRoundMilestoneModel.reviewId) &&
        Objects.equals(this.roundId, ltsReviewRoundMilestoneModel.roundId) &&
        Objects.equals(this.milestoneId, ltsReviewRoundMilestoneModel.milestoneId) &&
        Objects.equals(this.milestoneName, ltsReviewRoundMilestoneModel.milestoneName);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, reviewId, roundId, milestoneId, milestoneName);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsReviewRoundMilestoneModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    reviewId: ").append(toIndentedString(reviewId)).append("\n");
    sb.append("    roundId: ").append(toIndentedString(roundId)).append("\n");
    sb.append("    milestoneId: ").append(toIndentedString(milestoneId)).append("\n");
    sb.append("    milestoneName: ").append(toIndentedString(milestoneName)).append("\n");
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

