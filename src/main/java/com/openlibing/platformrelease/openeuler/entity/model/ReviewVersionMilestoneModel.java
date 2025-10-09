package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class ReviewVersionMilestoneModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("releaseVersionId")
  private String releaseVersionId = null;

  @JsonProperty("versionNumber")
  private String versionNumber = null;

  @JsonProperty("milestoneName")
  private String milestoneName = null;

  public ReviewVersionMilestoneModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public ReviewVersionMilestoneModel releaseVersionId(String releaseVersionId) {
    this.releaseVersionId = releaseVersionId;
    return this;
  }

  public String getReleaseVersionId() {
    return releaseVersionId;
  }

  public void setReleaseVersionId(String releaseVersionId) {
    this.releaseVersionId = releaseVersionId;
  }

  public ReviewVersionMilestoneModel versionNumber(String versionNumber) {
    this.versionNumber = versionNumber;
    return this;
  }

  public String getVersionNumber() {
    return versionNumber;
  }

  public void setVersionNumber(String versionNumber) {
    this.versionNumber = versionNumber;
  }

  public ReviewVersionMilestoneModel milestoneName(String milestoneName) {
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
    ReviewVersionMilestoneModel reviewVersionMilestoneModel = (ReviewVersionMilestoneModel) o;
    return Objects.equals(this.id, reviewVersionMilestoneModel.id) &&
        Objects.equals(this.releaseVersionId, reviewVersionMilestoneModel.releaseVersionId) &&
        Objects.equals(this.versionNumber, reviewVersionMilestoneModel.versionNumber) &&
        Objects.equals(this.milestoneName, reviewVersionMilestoneModel.milestoneName);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, releaseVersionId, versionNumber, milestoneName);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ReviewVersionMilestoneModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    releaseVersionId: ").append(toIndentedString(releaseVersionId)).append("\n");
    sb.append("    versionNumber: ").append(toIndentedString(versionNumber)).append("\n");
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

