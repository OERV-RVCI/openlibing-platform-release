package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class ReviewMaterialModel   {
  @JsonProperty("materialName")
  private String materialName = null;

  @JsonProperty("materialUrl")
  private String materialUrl = null;

  public ReviewMaterialModel materialName(String materialName) {
    this.materialName = materialName;
    return this;
  }

  public String getMaterialName() {
    return materialName;
  }

  public void setMaterialName(String materialName) {
    this.materialName = materialName;
  }

  public ReviewMaterialModel materialUrl(String materialUrl) {
    this.materialUrl = materialUrl;
    return this;
  }

  public String getMaterialUrl() {
    return materialUrl;
  }

  public void setMaterialUrl(String materialUrl) {
    this.materialUrl = materialUrl;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ReviewMaterialModel reviewMaterialModel = (ReviewMaterialModel) o;
    return Objects.equals(this.materialName, reviewMaterialModel.materialName) &&
        Objects.equals(this.materialUrl, reviewMaterialModel.materialUrl);
  }

  @Override
  public int hashCode() {
    return Objects.hash(materialName, materialUrl);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ReviewMaterialModel {\n");
    
    sb.append("    materialName: ").append(toIndentedString(materialName)).append("\n");
    sb.append("    materialUrl: ").append(toIndentedString(materialUrl)).append("\n");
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

