package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ReviewFieldInReviewModel   {
  @JsonProperty("field")
  private ReviewFieldWriteModel field = null;

  @JsonProperty("items")
  private List<ReviewFieldInReviewItemModel> items = new ArrayList<ReviewFieldInReviewItemModel>();

  public ReviewFieldInReviewModel field(ReviewFieldWriteModel field) {
    this.field = field;
    return this;
  }

  public ReviewFieldWriteModel getField() {
    return field;
  }

  public void setField(ReviewFieldWriteModel field) {
    this.field = field;
  }

  public ReviewFieldInReviewModel items(List<ReviewFieldInReviewItemModel> items) {
    this.items = items;
    return this;
  }

  public ReviewFieldInReviewModel addItemsItem(ReviewFieldInReviewItemModel itemsItem) {
    this.items.add(itemsItem);
    return this;
  }

  public List<ReviewFieldInReviewItemModel> getItems() {
    return items;
  }

  public void setItems(List<ReviewFieldInReviewItemModel> items) {
    this.items = items;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ReviewFieldInReviewModel reviewFieldInReviewModel = (ReviewFieldInReviewModel) o;
    return Objects.equals(this.field, reviewFieldInReviewModel.field) &&
        Objects.equals(this.items, reviewFieldInReviewModel.items);
  }

  @Override
  public int hashCode() {
    return Objects.hash(field, items);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ReviewFieldInReviewModel {\n");
    
    sb.append("    field: ").append(toIndentedString(field)).append("\n");
    sb.append("    items: ").append(toIndentedString(items)).append("\n");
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

