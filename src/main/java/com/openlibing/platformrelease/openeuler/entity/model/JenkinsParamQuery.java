package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class JenkinsParamQuery   {
  @JsonProperty("jobName")
  private String jobName = null;

  @JsonProperty("versionNum")
  private String versionNum = null;

  @JsonProperty("reviewId")
  private String reviewId = null;

  @JsonProperty("ids")
  private List<String> ids = new ArrayList<String>();

  @JsonProperty("action")
  private String action = null;

  @JsonProperty("email")
  private String email = null;

  @JsonProperty("choice")
  private String choice = null;

  public JenkinsParamQuery jobName(String jobName) {
    this.jobName = jobName;
    return this;
  }

  public String getJobName() {
    return jobName;
  }

  public void setJobName(String jobName) {
    this.jobName = jobName;
  }

  public JenkinsParamQuery versionNum(String versionNum) {
    this.versionNum = versionNum;
    return this;
  }

  public String getVersionNum() {
    return versionNum;
  }

  public void setVersionNum(String versionNum) {
    this.versionNum = versionNum;
  }

  public JenkinsParamQuery reviewId(String reviewId) {
    this.reviewId = reviewId;
    return this;
  }

  public String getReviewId() {
    return reviewId;
  }

  public void setReviewId(String reviewId) {
    this.reviewId = reviewId;
  }

  public JenkinsParamQuery ids(List<String> ids) {
    this.ids = ids;
    return this;
  }

  public JenkinsParamQuery addIdsItem(String idsItem) {
    this.ids.add(idsItem);
    return this;
  }

  public List<String> getIds() {
    return ids;
  }

  public void setIds(List<String> ids) {
    this.ids = ids;
  }

  public JenkinsParamQuery action(String action) {
    this.action = action;
    return this;
  }

  public String getAction() {
    return action;
  }

  public void setAction(String action) {
    this.action = action;
  }

  public JenkinsParamQuery email(String email) {
    this.email = email;
    return this;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public JenkinsParamQuery choice(String choice) {
    this.choice = choice;
    return this;
  }

  public String getChoice() {
    return choice;
  }

  public void setChoice(String choice) {
    this.choice = choice;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    JenkinsParamQuery jenkinsParamQuery = (JenkinsParamQuery) o;
    return Objects.equals(this.jobName, jenkinsParamQuery.jobName) &&
        Objects.equals(this.versionNum, jenkinsParamQuery.versionNum) &&
        Objects.equals(this.reviewId, jenkinsParamQuery.reviewId) &&
        Objects.equals(this.ids, jenkinsParamQuery.ids) &&
        Objects.equals(this.action, jenkinsParamQuery.action) &&
        Objects.equals(this.email, jenkinsParamQuery.email) &&
        Objects.equals(this.choice, jenkinsParamQuery.choice);
  }

  @Override
  public int hashCode() {
    return Objects.hash(jobName, versionNum, reviewId, ids, action, email, choice);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class JenkinsParamQuery {\n");
    
    sb.append("    jobName: ").append(toIndentedString(jobName)).append("\n");
    sb.append("    versionNum: ").append(toIndentedString(versionNum)).append("\n");
    sb.append("    reviewId: ").append(toIndentedString(reviewId)).append("\n");
    sb.append("    ids: ").append(toIndentedString(ids)).append("\n");
    sb.append("    action: ").append(toIndentedString(action)).append("\n");
    sb.append("    email: ").append(toIndentedString(email)).append("\n");
    sb.append("    choice: ").append(toIndentedString(choice)).append("\n");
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

