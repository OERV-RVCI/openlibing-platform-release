package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ManyFrameworkJenkinsQuery   {
  @JsonProperty("manyFrameworkReviewId")
  @NotBlank(message = "评审单ID不能为空")
  private String manyFrameworkReviewId = null;

  @JsonProperty("ids")
  private List<String> ids = new ArrayList<String>();

  @JsonProperty("action")
  private String action = null;

  public ManyFrameworkJenkinsQuery manyFrameworkReviewId(String manyFrameworkReviewId) {
    this.manyFrameworkReviewId = manyFrameworkReviewId;
    return this;
  }

  public String getManyFrameworkReviewId() {
    return manyFrameworkReviewId;
  }

  public void setManyFrameworkReviewId(String manyFrameworkReviewId) {
    this.manyFrameworkReviewId = manyFrameworkReviewId;
  }

  public ManyFrameworkJenkinsQuery ids(List<String> ids) {
    this.ids = ids;
    return this;
  }

  public ManyFrameworkJenkinsQuery addIdsItem(String idsItem) {
    this.ids.add(idsItem);
    return this;
  }

  public List<String> getIds() {
    return ids;
  }

  public void setIds(List<String> ids) {
    this.ids = ids;
  }

  public ManyFrameworkJenkinsQuery action(String action) {
    this.action = action;
    return this;
  }

  public String getAction() {
    return action;
  }

  public void setAction(String action) {
    this.action = action;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ManyFrameworkJenkinsQuery manyFrameworkJenkinsQuery = (ManyFrameworkJenkinsQuery) o;
    return Objects.equals(this.manyFrameworkReviewId, manyFrameworkJenkinsQuery.manyFrameworkReviewId) &&
        Objects.equals(this.ids, manyFrameworkJenkinsQuery.ids) &&
        Objects.equals(this.action, manyFrameworkJenkinsQuery.action);
  }

  @Override
  public int hashCode() {
    return Objects.hash(manyFrameworkReviewId, ids, action);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ManyFrameworkJenkinsQuery {\n");
    
    sb.append("    manyFrameworkReviewId: ").append(toIndentedString(manyFrameworkReviewId)).append("\n");
    sb.append("    ids: ").append(toIndentedString(ids)).append("\n");
    sb.append("    action: ").append(toIndentedString(action)).append("\n");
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

