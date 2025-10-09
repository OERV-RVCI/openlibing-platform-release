package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class ReviewMemberModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("userId")
  private String userId = null;

  @JsonProperty("userName")
  private String userName = null;

  @JsonProperty("userEmail")
  private String userEmail = null;

  @JsonProperty("userLogin")
  private String userLogin = null;

  @JsonProperty("userRole")
  private String userRole = null;

  @JsonProperty("projectId")
  private String projectId = null;

  @JsonProperty("pageSize")
  private Integer pageSize = null;

  @JsonProperty("pageNum")
  private Integer pageNum = null;

  public ReviewMemberModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public ReviewMemberModel userId(String userId) {
    this.userId = userId;
    return this;
  }

  public String getUserId() {
    return userId;
  }

  public void setUserId(String userId) {
    this.userId = userId;
  }

  public ReviewMemberModel userName(String userName) {
    this.userName = userName;
    return this;
  }

  public String getUserName() {
    return userName;
  }

  public void setUserName(String userName) {
    this.userName = userName;
  }

  public ReviewMemberModel userEmail(String userEmail) {
    this.userEmail = userEmail;
    return this;
  }

  public String getUserEmail() {
    return userEmail;
  }

  public void setUserEmail(String userEmail) {
    this.userEmail = userEmail;
  }

  public ReviewMemberModel userLogin(String userLogin) {
    this.userLogin = userLogin;
    return this;
  }

  public String getUserLogin() {
    return userLogin;
  }

  public void setUserLogin(String userLogin) {
    this.userLogin = userLogin;
  }

  public ReviewMemberModel userRole(String userRole) {
    this.userRole = userRole;
    return this;
  }

  public String getUserRole() {
    return userRole;
  }

  public void setUserRole(String userRole) {
    this.userRole = userRole;
  }

  public ReviewMemberModel projectId(String projectId) {
    this.projectId = projectId;
    return this;
  }

  public String getProjectId() {
    return projectId;
  }

  public void setProjectId(String projectId) {
    this.projectId = projectId;
  }

  public ReviewMemberModel pageSize(Integer pageSize) {
    this.pageSize = pageSize;
    return this;
  }

  public Integer getPageSize() {
    return pageSize;
  }

  public void setPageSize(Integer pageSize) {
    this.pageSize = pageSize;
  }

  public ReviewMemberModel pageNum(Integer pageNum) {
    this.pageNum = pageNum;
    return this;
  }

  public Integer getPageNum() {
    return pageNum;
  }

  public void setPageNum(Integer pageNum) {
    this.pageNum = pageNum;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ReviewMemberModel reviewMemberModel = (ReviewMemberModel) o;
    return Objects.equals(this.id, reviewMemberModel.id) &&
        Objects.equals(this.userId, reviewMemberModel.userId) &&
        Objects.equals(this.userName, reviewMemberModel.userName) &&
        Objects.equals(this.userEmail, reviewMemberModel.userEmail) &&
        Objects.equals(this.userLogin, reviewMemberModel.userLogin) &&
        Objects.equals(this.userRole, reviewMemberModel.userRole) &&
        Objects.equals(this.projectId, reviewMemberModel.projectId) &&
        Objects.equals(this.pageSize, reviewMemberModel.pageSize) &&
        Objects.equals(this.pageNum, reviewMemberModel.pageNum);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, userId, userName, userEmail, userLogin, userRole, projectId, pageSize, pageNum);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ReviewMemberModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    userId: ").append(toIndentedString(userId)).append("\n");
    sb.append("    userName: ").append(toIndentedString(userName)).append("\n");
    sb.append("    userEmail: ").append(toIndentedString(userEmail)).append("\n");
    sb.append("    userLogin: ").append(toIndentedString(userLogin)).append("\n");
    sb.append("    userRole: ").append(toIndentedString(userRole)).append("\n");
    sb.append("    projectId: ").append(toIndentedString(projectId)).append("\n");
    sb.append("    pageSize: ").append(toIndentedString(pageSize)).append("\n");
    sb.append("    pageNum: ").append(toIndentedString(pageNum)).append("\n");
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

