package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class FileFromRepoModel   {
  @JsonProperty("name")
  private String name = null;

  @JsonProperty("size")
  private String size = null;

  @JsonProperty("Date")
  private String date = null;

  @JsonProperty("parentDir")
  private String parentDir = null;

  @JsonProperty("errorLog")
  private String errorLog = null;

  @JsonProperty("isMultiVersion")
  private String isMultiVersion = null;

  public FileFromRepoModel name(String name) {
    this.name = name;
    return this;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public FileFromRepoModel size(String size) {
    this.size = size;
    return this;
  }

  public String getSize() {
    return size;
  }

  public void setSize(String size) {
    this.size = size;
  }

  public FileFromRepoModel date(String date) {
    this.date = date;
    return this;
  }

  public String getDate() {
    return date;
  }

  public void setDate(String date) {
    this.date = date;
  }

  public FileFromRepoModel parentDir(String parentDir) {
    this.parentDir = parentDir;
    return this;
  }

  public String getParentDir() {
    return parentDir;
  }

  public void setParentDir(String parentDir) {
    this.parentDir = parentDir;
  }

  public FileFromRepoModel errorLog(String errorLog) {
    this.errorLog = errorLog;
    return this;
  }

  public String getErrorLog() {
    return errorLog;
  }

  public void setErrorLog(String errorLog) {
    this.errorLog = errorLog;
  }

  public FileFromRepoModel isMultiVersion(String isMultiVersion) {
    this.isMultiVersion = isMultiVersion;
    return this;
  }

  public String getIsMultiVersion() {
    return isMultiVersion;
  }

  public void setIsMultiVersion(String isMultiVersion) {
    this.isMultiVersion = isMultiVersion;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    FileFromRepoModel fileFromRepoModel = (FileFromRepoModel) o;
    return Objects.equals(this.name, fileFromRepoModel.name) &&
        Objects.equals(this.size, fileFromRepoModel.size) &&
        Objects.equals(this.date, fileFromRepoModel.date) &&
        Objects.equals(this.parentDir, fileFromRepoModel.parentDir) &&
        Objects.equals(this.errorLog, fileFromRepoModel.errorLog) &&
        Objects.equals(this.isMultiVersion, fileFromRepoModel.isMultiVersion);
  }

  @Override
  public int hashCode() {
    return Objects.hash(name, size, date, parentDir, errorLog, isMultiVersion);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class FileFromRepoModel {\n");
    
    sb.append("    name: ").append(toIndentedString(name)).append("\n");
    sb.append("    size: ").append(toIndentedString(size)).append("\n");
    sb.append("    date: ").append(toIndentedString(date)).append("\n");
    sb.append("    parentDir: ").append(toIndentedString(parentDir)).append("\n");
    sb.append("    errorLog: ").append(toIndentedString(errorLog)).append("\n");
    sb.append("    isMultiVersion: ").append(toIndentedString(isMultiVersion)).append("\n");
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

