package com.openlibing.platformrelease.openeuler.entity.model.lts;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.Objects;

public class LtsReviewScanSoftwareModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("reviewId")
  private String reviewId = null;

  @JsonProperty("roundId")
  private String roundId = null;

  @JsonProperty("roundScanId")
  private String roundScanId = null;

  @JsonProperty("roundScanAddressId")
  private String roundScanAddressId = null;

  @JsonProperty("scanTaskId")
  private String scanTaskId = null;

  @JsonProperty("filePath")
  private String filePath = null;

  @JsonProperty("softwareName")
  private String softwareName = null;

  @JsonProperty("softwareSize")
  private BigDecimal softwareSize = null;

  @JsonProperty("virusScan")
  private Boolean virusScan = null;

  @JsonProperty("verifySignature")
  private Boolean verifySignature = null;

  @JsonProperty("virusScanDetails")
  private String virusScanDetails = null;

  @JsonProperty("verifySignatureDetails")
  private String verifySignatureDetails = null;

  public LtsReviewScanSoftwareModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public LtsReviewScanSoftwareModel reviewId(String reviewId) {
    this.reviewId = reviewId;
    return this;
  }

  public String getReviewId() {
    return reviewId;
  }

  public void setReviewId(String reviewId) {
    this.reviewId = reviewId;
  }

  public LtsReviewScanSoftwareModel roundId(String roundId) {
    this.roundId = roundId;
    return this;
  }

  public String getRoundId() {
    return roundId;
  }

  public void setRoundId(String roundId) {
    this.roundId = roundId;
  }

  public LtsReviewScanSoftwareModel roundScanId(String roundScanId) {
    this.roundScanId = roundScanId;
    return this;
  }

  public String getRoundScanId() {
    return roundScanId;
  }

  public void setRoundScanId(String roundScanId) {
    this.roundScanId = roundScanId;
  }

  public LtsReviewScanSoftwareModel roundScanAddressId(String roundScanAddressId) {
    this.roundScanAddressId = roundScanAddressId;
    return this;
  }

  public String getRoundScanAddressId() {
    return roundScanAddressId;
  }

  public void setRoundScanAddressId(String roundScanAddressId) {
    this.roundScanAddressId = roundScanAddressId;
  }

  public LtsReviewScanSoftwareModel scanTaskId(String scanTaskId) {
    this.scanTaskId = scanTaskId;
    return this;
  }

  public String getScanTaskId() {
    return scanTaskId;
  }

  public void setScanTaskId(String scanTaskId) {
    this.scanTaskId = scanTaskId;
  }

  public LtsReviewScanSoftwareModel filePath(String filePath) {
    this.filePath = filePath;
    return this;
  }

  public String getFilePath() {
    return filePath;
  }

  public void setFilePath(String filePath) {
    this.filePath = filePath;
  }

  public LtsReviewScanSoftwareModel softwareName(String softwareName) {
    this.softwareName = softwareName;
    return this;
  }

  public String getSoftwareName() {
    return softwareName;
  }

  public void setSoftwareName(String softwareName) {
    this.softwareName = softwareName;
  }

  public LtsReviewScanSoftwareModel softwareSize(BigDecimal softwareSize) {
    this.softwareSize = softwareSize;
    return this;
  }

  public BigDecimal getSoftwareSize() {
    return softwareSize;
  }

  public void setSoftwareSize(BigDecimal softwareSize) {
    this.softwareSize = softwareSize;
  }

  public LtsReviewScanSoftwareModel virusScan(Boolean virusScan) {
    this.virusScan = virusScan;
    return this;
  }

  public Boolean getVirusScan() {
    return virusScan;
  }

  public void setVirusScan(Boolean virusScan) {
    this.virusScan = virusScan;
  }

  public LtsReviewScanSoftwareModel verifySignature(Boolean verifySignature) {
    this.verifySignature = verifySignature;
    return this;
  }

  public Boolean getVerifySignature() {
    return verifySignature;
  }

  public void setVerifySignature(Boolean verifySignature) {
    this.verifySignature = verifySignature;
  }

  public LtsReviewScanSoftwareModel virusScanDetails(String virusScanDetails) {
    this.virusScanDetails = virusScanDetails;
    return this;
  }

  public String getVirusScanDetails() {
    return virusScanDetails;
  }

  public void setVirusScanDetails(String virusScanDetails) {
    this.virusScanDetails = virusScanDetails;
  }

  public LtsReviewScanSoftwareModel verifySignatureDetails(String verifySignatureDetails) {
    this.verifySignatureDetails = verifySignatureDetails;
    return this;
  }

  public String getVerifySignatureDetails() {
    return verifySignatureDetails;
  }

  public void setVerifySignatureDetails(String verifySignatureDetails) {
    this.verifySignatureDetails = verifySignatureDetails;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    LtsReviewScanSoftwareModel ltsReviewScanSoftwareModel = (LtsReviewScanSoftwareModel) o;
    return Objects.equals(this.id, ltsReviewScanSoftwareModel.id) &&
        Objects.equals(this.reviewId, ltsReviewScanSoftwareModel.reviewId) &&
        Objects.equals(this.roundId, ltsReviewScanSoftwareModel.roundId) &&
        Objects.equals(this.roundScanId, ltsReviewScanSoftwareModel.roundScanId) &&
        Objects.equals(this.roundScanAddressId, ltsReviewScanSoftwareModel.roundScanAddressId) &&
        Objects.equals(this.scanTaskId, ltsReviewScanSoftwareModel.scanTaskId) &&
        Objects.equals(this.filePath, ltsReviewScanSoftwareModel.filePath) &&
        Objects.equals(this.softwareName, ltsReviewScanSoftwareModel.softwareName) &&
        Objects.equals(this.softwareSize, ltsReviewScanSoftwareModel.softwareSize) &&
        Objects.equals(this.virusScan, ltsReviewScanSoftwareModel.virusScan) &&
        Objects.equals(this.verifySignature, ltsReviewScanSoftwareModel.verifySignature) &&
        Objects.equals(this.virusScanDetails, ltsReviewScanSoftwareModel.virusScanDetails) &&
        Objects.equals(this.verifySignatureDetails, ltsReviewScanSoftwareModel.verifySignatureDetails);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, reviewId, roundId, roundScanId, roundScanAddressId, scanTaskId, filePath, softwareName, softwareSize, virusScan, verifySignature, virusScanDetails, verifySignatureDetails);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LtsReviewScanSoftwareModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    reviewId: ").append(toIndentedString(reviewId)).append("\n");
    sb.append("    roundId: ").append(toIndentedString(roundId)).append("\n");
    sb.append("    roundScanId: ").append(toIndentedString(roundScanId)).append("\n");
    sb.append("    roundScanAddressId: ").append(toIndentedString(roundScanAddressId)).append("\n");
    sb.append("    scanTaskId: ").append(toIndentedString(scanTaskId)).append("\n");
    sb.append("    filePath: ").append(toIndentedString(filePath)).append("\n");
    sb.append("    softwareName: ").append(toIndentedString(softwareName)).append("\n");
    sb.append("    softwareSize: ").append(toIndentedString(softwareSize)).append("\n");
    sb.append("    virusScan: ").append(toIndentedString(virusScan)).append("\n");
    sb.append("    verifySignature: ").append(toIndentedString(verifySignature)).append("\n");
    sb.append("    virusScanDetails: ").append(toIndentedString(virusScanDetails)).append("\n");
    sb.append("    verifySignatureDetails: ").append(toIndentedString(verifySignatureDetails)).append("\n");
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

