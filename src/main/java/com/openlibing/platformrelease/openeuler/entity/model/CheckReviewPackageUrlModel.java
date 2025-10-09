package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CheckReviewPackageUrlModel   {
  @JsonProperty("projectId")
  private String projectId = null;

  @JsonProperty("paths")
  private List<String> paths = new ArrayList<String>();

  @JsonProperty("sourcePath")
  private String sourcePath = null;

  public CheckReviewPackageUrlModel projectId(String projectId) {
    this.projectId = projectId;
    return this;
  }

  public String getProjectId() {
    return projectId;
  }

  public void setProjectId(String projectId) {
    this.projectId = projectId;
  }

  public CheckReviewPackageUrlModel paths(List<String> paths) {
    this.paths = paths;
    return this;
  }

  public CheckReviewPackageUrlModel addPathsItem(String pathsItem) {
    this.paths.add(pathsItem);
    return this;
  }

  public List<String> getPaths() {
    return paths;
  }

  public void setPaths(List<String> paths) {
    this.paths = paths;
  }

  public CheckReviewPackageUrlModel sourcePath(String sourcePath) {
    this.sourcePath = sourcePath;
    return this;
  }

  public String getSourcePath() {
    return sourcePath;
  }

  public void setSourcePath(String sourcePath) {
    this.sourcePath = sourcePath;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    CheckReviewPackageUrlModel checkReviewPackageUrlModel = (CheckReviewPackageUrlModel) o;
    return Objects.equals(this.projectId, checkReviewPackageUrlModel.projectId) &&
        Objects.equals(this.paths, checkReviewPackageUrlModel.paths) &&
        Objects.equals(this.sourcePath, checkReviewPackageUrlModel.sourcePath);
  }

  @Override
  public int hashCode() {
    return Objects.hash(projectId, paths, sourcePath);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class CheckReviewPackageUrlModel {\n");
    
    sb.append("    projectId: ").append(toIndentedString(projectId)).append("\n");
    sb.append("    paths: ").append(toIndentedString(paths)).append("\n");
    sb.append("    sourcePath: ").append(toIndentedString(sourcePath)).append("\n");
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

