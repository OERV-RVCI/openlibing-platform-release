package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LtsTransferTestEmailModel   {
  @JsonProperty("roundId")
  @NotBlank(message = "id不能为空")
  private String roundId = null;

  @JsonProperty("content")
  private String content = null;

  @JsonProperty("recipientList")
  @NotEmpty(message = "收件人不能为空")
  private List<String> recipientList = new ArrayList<String>();

  @JsonProperty("carBonCopyList")
  private List<String> carBonCopyList = new ArrayList<String>();

  public LtsTransferTestEmailModel roundId(String roundId) {
    this.roundId = roundId;
    return this;
  }

  public String getRoundId() {
    return roundId;
  }

  public void setRoundId(String roundId) {
    this.roundId = roundId;
  }

  public LtsTransferTestEmailModel content(String content) {
    this.content = content;
    return this;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  public LtsTransferTestEmailModel recipientList(List<String> recipientList) {
    this.recipientList = recipientList;
    return this;
  }

  public LtsTransferTestEmailModel addRecipientListItem(String recipientListItem) {
    this.recipientList.add(recipientListItem);
    return this;
  }

  public List<String> getRecipientList() {
    return recipientList;
  }

  public void setRecipientList(List<String> recipientList) {
    this.recipientList = recipientList;
  }

  public LtsTransferTestEmailModel carBonCopyList(List<String> carBonCopyList) {
    this.carBonCopyList = carBonCopyList;
    return this;
  }

  public LtsTransferTestEmailModel addCarBonCopyListItem(String carBonCopyListItem) {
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
    LtsTransferTestEmailModel ltsTransferTestEmailModel = (LtsTransferTestEmailModel) o;
    return Objects.equals(this.roundId, ltsTransferTestEmailModel.roundId) &&
        Objects.equals(this.content, ltsTransferTestEmailModel.content) &&
        Objects.equals(this.recipientList, ltsTransferTestEmailModel.recipientList) &&
        Objects.equals(this.carBonCopyList, ltsTransferTestEmailModel.carBonCopyList);
  }

  @Override
  public int hashCode() {
    return Objects.hash(roundId, content, recipientList, carBonCopyList);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsTransferTestEmailModel {\n");
    
    sb.append("    roundId: ").append(toIndentedString(roundId)).append("\n");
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

