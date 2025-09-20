package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

import java.util.Objects;

public class ApprovalInfoModel   {
  @JsonProperty("dataId")
  @NotBlank(message = "id不能为空")
  private String dataId = null;

  @JsonProperty("approvalContent")
  private String approvalContent = null;

  @JsonProperty("approvalStatus")
  @NotBlank(message = "状态不能为空")
  private String approvalStatus = null;

  public ApprovalInfoModel dataId(String dataId) {
    this.dataId = dataId;
    return this;
  }

  public String getDataId() {
    return dataId;
  }

  public void setDataId(String dataId) {
    this.dataId = dataId;
  }

  public ApprovalInfoModel approvalContent(String approvalContent) {
    this.approvalContent = approvalContent;
    return this;
  }

  public String getApprovalContent() {
    return approvalContent;
  }

  public void setApprovalContent(String approvalContent) {
    this.approvalContent = approvalContent;
  }

  public ApprovalInfoModel approvalStatus(String approvalStatus) {
    this.approvalStatus = approvalStatus;
    return this;
  }

  public String getApprovalStatus() {
    return approvalStatus;
  }

  public void setApprovalStatus(String approvalStatus) {
    this.approvalStatus = approvalStatus;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ApprovalInfoModel approvalInfoModel = (ApprovalInfoModel) o;
    return Objects.equals(this.dataId, approvalInfoModel.dataId) &&
        Objects.equals(this.approvalContent, approvalInfoModel.approvalContent) &&
        Objects.equals(this.approvalStatus, approvalInfoModel.approvalStatus);
  }

  @Override
  public int hashCode() {
    return Objects.hash(dataId, approvalContent, approvalStatus);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ApprovalInfoModel {\n");
    
    sb.append("    dataId: ").append(toIndentedString(dataId)).append("\n");
    sb.append("    approvalContent: ").append(toIndentedString(approvalContent)).append("\n");
    sb.append("    approvalStatus: ").append(toIndentedString(approvalStatus)).append("\n");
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

