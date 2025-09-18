package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class LtsOpenSourceComplianceRepoModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("delFlag")
  private String delFlag = null;

  @JsonProperty("community")
  private String community = null;

  @JsonProperty("repository")
  private String repository = null;

  @JsonProperty("repoUrl")
  private String repoUrl = null;

  public LtsOpenSourceComplianceRepoModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsOpenSourceComplianceRepoModel delFlag(String delFlag) {
    this.delFlag = delFlag;
    return this;
  }

  public String getDelFlag() {
    return delFlag;
  }

  public void setDelFlag(String delFlag) {
    this.delFlag = delFlag;
  }

  public LtsOpenSourceComplianceRepoModel community(String community) {
    this.community = community;
    return this;
  }

  public String getCommunity() {
    return community;
  }

  public void setCommunity(String community) {
    this.community = community;
  }

  public LtsOpenSourceComplianceRepoModel repository(String repository) {
    this.repository = repository;
    return this;
  }

  public String getRepository() {
    return repository;
  }

  public void setRepository(String repository) {
    this.repository = repository;
  }

  public LtsOpenSourceComplianceRepoModel repoUrl(String repoUrl) {
    this.repoUrl = repoUrl;
    return this;
  }

  public String getRepoUrl() {
    return repoUrl;
  }

  public void setRepoUrl(String repoUrl) {
    this.repoUrl = repoUrl;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    LtsOpenSourceComplianceRepoModel ltsOpenSourceComplianceRepoModel = (LtsOpenSourceComplianceRepoModel) o;
    return Objects.equals(this.id, ltsOpenSourceComplianceRepoModel.id) &&
        Objects.equals(this.delFlag, ltsOpenSourceComplianceRepoModel.delFlag) &&
        Objects.equals(this.community, ltsOpenSourceComplianceRepoModel.community) &&
        Objects.equals(this.repository, ltsOpenSourceComplianceRepoModel.repository) &&
        Objects.equals(this.repoUrl, ltsOpenSourceComplianceRepoModel.repoUrl);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, delFlag, community, repository, repoUrl);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsOpenSourceComplianceRepoModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    delFlag: ").append(toIndentedString(delFlag)).append("\n");
    sb.append("    community: ").append(toIndentedString(community)).append("\n");
    sb.append("    repository: ").append(toIndentedString(repository)).append("\n");
    sb.append("    repoUrl: ").append(toIndentedString(repoUrl)).append("\n");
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

