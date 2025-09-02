package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class QueryProblemSolveFilterModel   {
  @JsonProperty("number")
  private String number = null;

  @JsonProperty("title")
  private String title = null;

  @JsonProperty("issue_state")
  private String issueState = null;

  @JsonProperty("priority")
  private String priority = null;

  @JsonProperty("assignee")
  private String assignee = null;

  @JsonProperty("labels")
  private String labels = null;

  @JsonProperty("issue_type")
  private String issueType = null;

  @JsonProperty("created_at")
  private String createdAt = null;

  @JsonProperty("repo")
  private String repo = null;

  @JsonProperty("sig")
  private String sig = null;

  @JsonProperty("milestone")
  private String milestone = null;

  @JsonProperty("ownerName")
  private String ownerName = null;

  @JsonProperty("domain")
  private String domain = null;

  @JsonProperty("department")
  private String department = null;

  @JsonProperty("ownerRemark")
  private String ownerRemark = null;

  @JsonProperty("author")
  private String author = null;

  @JsonProperty("stayTime")
  private String stayTime = null;

  public QueryProblemSolveFilterModel number(String number) {
    this.number = number;
    return this;
  }

  public String getNumber() {
    return number;
  }

  public void setNumber(String number) {
    this.number = number;
  }

  public QueryProblemSolveFilterModel title(String title) {
    this.title = title;
    return this;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public QueryProblemSolveFilterModel issueState(String issueState) {
    this.issueState = issueState;
    return this;
  }

  public String getIssueState() {
    return issueState;
  }

  public void setIssueState(String issueState) {
    this.issueState = issueState;
  }

  public QueryProblemSolveFilterModel priority(String priority) {
    this.priority = priority;
    return this;
  }

  public String getPriority() {
    return priority;
  }

  public void setPriority(String priority) {
    this.priority = priority;
  }

  public QueryProblemSolveFilterModel assignee(String assignee) {
    this.assignee = assignee;
    return this;
  }

  public String getAssignee() {
    return assignee;
  }

  public void setAssignee(String assignee) {
    this.assignee = assignee;
  }

  public QueryProblemSolveFilterModel labels(String labels) {
    this.labels = labels;
    return this;
  }

  public String getLabels() {
    return labels;
  }

  public void setLabels(String labels) {
    this.labels = labels;
  }

  public QueryProblemSolveFilterModel issueType(String issueType) {
    this.issueType = issueType;
    return this;
  }

  public String getIssueType() {
    return issueType;
  }

  public void setIssueType(String issueType) {
    this.issueType = issueType;
  }

  public QueryProblemSolveFilterModel createdAt(String createdAt) {
    this.createdAt = createdAt;
    return this;
  }

  public String getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(String createdAt) {
    this.createdAt = createdAt;
  }

  public QueryProblemSolveFilterModel repo(String repo) {
    this.repo = repo;
    return this;
  }

  public String getRepo() {
    return repo;
  }

  public void setRepo(String repo) {
    this.repo = repo;
  }

  public QueryProblemSolveFilterModel sig(String sig) {
    this.sig = sig;
    return this;
  }

  public String getSig() {
    return sig;
  }

  public void setSig(String sig) {
    this.sig = sig;
  }

  public QueryProblemSolveFilterModel milestone(String milestone) {
    this.milestone = milestone;
    return this;
  }

  public String getMilestone() {
    return milestone;
  }

  public void setMilestone(String milestone) {
    this.milestone = milestone;
  }

  public QueryProblemSolveFilterModel ownerName(String ownerName) {
    this.ownerName = ownerName;
    return this;
  }

  public String getOwnerName() {
    return ownerName;
  }

  public void setOwnerName(String ownerName) {
    this.ownerName = ownerName;
  }

  public QueryProblemSolveFilterModel domain(String domain) {
    this.domain = domain;
    return this;
  }

  public String getDomain() {
    return domain;
  }

  public void setDomain(String domain) {
    this.domain = domain;
  }

  public QueryProblemSolveFilterModel department(String department) {
    this.department = department;
    return this;
  }

  public String getDepartment() {
    return department;
  }

  public void setDepartment(String department) {
    this.department = department;
  }

  public QueryProblemSolveFilterModel ownerRemark(String ownerRemark) {
    this.ownerRemark = ownerRemark;
    return this;
  }

  public String getOwnerRemark() {
    return ownerRemark;
  }

  public void setOwnerRemark(String ownerRemark) {
    this.ownerRemark = ownerRemark;
  }

  public QueryProblemSolveFilterModel author(String author) {
    this.author = author;
    return this;
  }

  public String getAuthor() {
    return author;
  }

  public void setAuthor(String author) {
    this.author = author;
  }

  public QueryProblemSolveFilterModel stayTime(String stayTime) {
    this.stayTime = stayTime;
    return this;
  }

  public String getStayTime() {
    return stayTime;
  }

  public void setStayTime(String stayTime) {
    this.stayTime = stayTime;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    QueryProblemSolveFilterModel queryProblemSolveFilterModel = (QueryProblemSolveFilterModel) o;
    return Objects.equals(this.number, queryProblemSolveFilterModel.number) &&
        Objects.equals(this.title, queryProblemSolveFilterModel.title) &&
        Objects.equals(this.issueState, queryProblemSolveFilterModel.issueState) &&
        Objects.equals(this.priority, queryProblemSolveFilterModel.priority) &&
        Objects.equals(this.assignee, queryProblemSolveFilterModel.assignee) &&
        Objects.equals(this.labels, queryProblemSolveFilterModel.labels) &&
        Objects.equals(this.issueType, queryProblemSolveFilterModel.issueType) &&
        Objects.equals(this.createdAt, queryProblemSolveFilterModel.createdAt) &&
        Objects.equals(this.repo, queryProblemSolveFilterModel.repo) &&
        Objects.equals(this.sig, queryProblemSolveFilterModel.sig) &&
        Objects.equals(this.milestone, queryProblemSolveFilterModel.milestone) &&
        Objects.equals(this.ownerName, queryProblemSolveFilterModel.ownerName) &&
        Objects.equals(this.domain, queryProblemSolveFilterModel.domain) &&
        Objects.equals(this.department, queryProblemSolveFilterModel.department) &&
        Objects.equals(this.ownerRemark, queryProblemSolveFilterModel.ownerRemark) &&
        Objects.equals(this.author, queryProblemSolveFilterModel.author) &&
        Objects.equals(this.stayTime, queryProblemSolveFilterModel.stayTime);
  }

  @Override
  public int hashCode() {
    return Objects.hash(number, title, issueState, priority, assignee, labels, issueType, createdAt, repo, sig, milestone, ownerName, domain, department, ownerRemark, author, stayTime);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class QueryProblemSolveFilterModel {\n");
    
    sb.append("    number: ").append(toIndentedString(number)).append("\n");
    sb.append("    title: ").append(toIndentedString(title)).append("\n");
    sb.append("    issueState: ").append(toIndentedString(issueState)).append("\n");
    sb.append("    priority: ").append(toIndentedString(priority)).append("\n");
    sb.append("    assignee: ").append(toIndentedString(assignee)).append("\n");
    sb.append("    labels: ").append(toIndentedString(labels)).append("\n");
    sb.append("    issueType: ").append(toIndentedString(issueType)).append("\n");
    sb.append("    createdAt: ").append(toIndentedString(createdAt)).append("\n");
    sb.append("    repo: ").append(toIndentedString(repo)).append("\n");
    sb.append("    sig: ").append(toIndentedString(sig)).append("\n");
    sb.append("    milestone: ").append(toIndentedString(milestone)).append("\n");
    sb.append("    ownerName: ").append(toIndentedString(ownerName)).append("\n");
    sb.append("    domain: ").append(toIndentedString(domain)).append("\n");
    sb.append("    department: ").append(toIndentedString(department)).append("\n");
    sb.append("    ownerRemark: ").append(toIndentedString(ownerRemark)).append("\n");
    sb.append("    author: ").append(toIndentedString(author)).append("\n");
    sb.append("    stayTime: ").append(toIndentedString(stayTime)).append("\n");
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

