package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

import java.util.Objects;

public class BatchModifyCveOrBugfixOperationsModel   {
  @JsonProperty("ids")
  private String ids = null;

  @JsonProperty("reviewId")
  @NotBlank(message = "id不能为空")
  private String reviewId = null;

  @JsonProperty("operations")
  private String operations = null;

  @JsonProperty("operateType")
  private String operateType = null;

  public BatchModifyCveOrBugfixOperationsModel ids(String ids) {
    this.ids = ids;
    return this;
  }

  public String getIds() {
    return ids;
  }

  public void setIds(String ids) {
    this.ids = ids;
  }

  public BatchModifyCveOrBugfixOperationsModel reviewId(String reviewId) {
    this.reviewId = reviewId;
    return this;
  }

  public String getReviewId() {
    return reviewId;
  }

  public void setReviewId(String reviewId) {
    this.reviewId = reviewId;
  }

  public BatchModifyCveOrBugfixOperationsModel operations(String operations) {
    this.operations = operations;
    return this;
  }

  public String getOperations() {
    return operations;
  }

  public void setOperations(String operations) {
    this.operations = operations;
  }

  public BatchModifyCveOrBugfixOperationsModel operateType(String operateType) {
    this.operateType = operateType;
    return this;
  }

  public String getOperateType() {
    return operateType;
  }

  public void setOperateType(String operateType) {
    this.operateType = operateType;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    BatchModifyCveOrBugfixOperationsModel batchModifyCveOrBugfixOperationsModel = (BatchModifyCveOrBugfixOperationsModel) o;
    return Objects.equals(this.ids, batchModifyCveOrBugfixOperationsModel.ids) &&
        Objects.equals(this.reviewId, batchModifyCveOrBugfixOperationsModel.reviewId) &&
        Objects.equals(this.operations, batchModifyCveOrBugfixOperationsModel.operations) &&
        Objects.equals(this.operateType, batchModifyCveOrBugfixOperationsModel.operateType);
  }

  @Override
  public int hashCode() {
    return Objects.hash(ids, reviewId, operations, operateType);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class BatchModifyCveOrBugfixOperationsModel {\n");
    
    sb.append("    ids: ").append(toIndentedString(ids)).append("\n");
    sb.append("    reviewId: ").append(toIndentedString(reviewId)).append("\n");
    sb.append("    operations: ").append(toIndentedString(operations)).append("\n");
    sb.append("    operateType: ").append(toIndentedString(operateType)).append("\n");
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

