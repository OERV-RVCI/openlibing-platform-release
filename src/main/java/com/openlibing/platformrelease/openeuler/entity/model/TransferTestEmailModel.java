package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TransferTestEmailModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("reviewId")
  @NotBlank(message = "评审单id不能为空")
  private String reviewId = null;

  @JsonProperty("content")
  private String content = null;

  @JsonProperty("recipientList")
  @NotEmpty(message = "收件人不能为空")
  private List<String> recipientList = new ArrayList<String>();

  @JsonProperty("carBonCopyList")
  private List<String> carBonCopyList = new ArrayList<String>();

  public TransferTestEmailModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public TransferTestEmailModel reviewId(String reviewId) {
    this.reviewId = reviewId;
    return this;
  }

  public String getReviewId() {
    return reviewId;
  }

  public void setReviewId(String reviewId) {
    this.reviewId = reviewId;
  }

  public TransferTestEmailModel content(String content) {
    this.content = content;
    return this;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  public TransferTestEmailModel recipientList(List<String> recipientList) {
    this.recipientList = recipientList;
    return this;
  }

  public TransferTestEmailModel addRecipientListItem(String recipientListItem) {
    this.recipientList.add(recipientListItem);
    return this;
  }

  public List<String> getRecipientList() {
    return recipientList;
  }

  public void setRecipientList(List<String> recipientList) {
    this.recipientList = recipientList;
  }

  public TransferTestEmailModel carBonCopyList(List<String> carBonCopyList) {
    this.carBonCopyList = carBonCopyList;
    return this;
  }

  public TransferTestEmailModel addCarBonCopyListItem(String carBonCopyListItem) {
    this.carBonCopyList.add(carBonCopyListItem);
    return this;
  }

  public List<String> getCarBonCopyList() {
    return carBonCopyList;
  }

  public void setCarBonCopyList(List<String> carBonCopyList) {
    this.carBonCopyList = carBonCopyList;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    TransferTestEmailModel transferTestEmailModel = (TransferTestEmailModel) o;
    return Objects.equals(this.id, transferTestEmailModel.id) &&
        Objects.equals(this.reviewId, transferTestEmailModel.reviewId) &&
        Objects.equals(this.content, transferTestEmailModel.content) &&
        Objects.equals(this.recipientList, transferTestEmailModel.recipientList) &&
        Objects.equals(this.carBonCopyList, transferTestEmailModel.carBonCopyList);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, reviewId, content, recipientList, carBonCopyList);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class TransferTestEmailModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    reviewId: ").append(toIndentedString(reviewId)).append("\n");
    sb.append("    content: ").append(toIndentedString(content)).append("\n");
    sb.append("    recipientList: ").append(toIndentedString(recipientList)).append("\n");
    sb.append("    carBonCopyList: ").append(toIndentedString(carBonCopyList)).append("\n");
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

