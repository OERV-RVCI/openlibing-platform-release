package com.openlibing.platformrelease.openeuler.entity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class JenkinsJobExecStatusModel   {
  @JsonProperty("id")
  private String id = null;

  @JsonProperty("reviewId")
  private String reviewId = null;

  @JsonProperty("startModule")
  private String startModule = null;

  @JsonProperty("checkBaseline")
  private String checkBaseline = null;

  @JsonProperty("checkVersion")
  private String checkVersion = null;

  @JsonProperty("createOrUpdateRepo")
  private String createOrUpdateRepo = null;

  @JsonProperty("delPkgOrRepo")
  private String delPkgOrRepo = null;

  @JsonProperty("sendEmail")
  private String sendEmail = null;

  @JsonProperty("sendData")
  private String sendData = null;

  @JsonProperty("cvrfAndUpdateInfo")
  private String cvrfAndUpdateInfo = null;

  @JsonProperty("generateSecurityAnnouncement")
  private String generateSecurityAnnouncement = null;

  @JsonProperty("radiaAtTest")
  private String radiaAtTest = null;

  @JsonProperty("radiaVersionTest")
  private String radiaVersionTest = null;

  @JsonProperty("getAtTestIsoUrl")
  private String getAtTestIsoUrl = null;

  @JsonProperty("publishCvrfData")
  private String publishCvrfData = null;

  @JsonProperty("pushPublishBulletin")
  private String pushPublishBulletin = null;

  @JsonProperty("radiaAtTestValidate")
  private String radiaAtTestValidate = null;

  @JsonProperty("queryRadiaAtResult")
  private String queryRadiaAtResult = null;

  @JsonProperty("virusScan")
  private String virusScan = null;

  @JsonProperty("binaryVulnerabilityScan")
  private String binaryVulnerabilityScan = null;

  @JsonProperty("reviewCommentResult")
  private String reviewCommentResult = null;

  @JsonProperty("verifySignatureResult")
  private String verifySignatureResult = null;

  @JsonProperty("releaseToolsSoftwareResult")
  private String releaseToolsSoftwareResult = null;

  @JsonProperty("arbitrateResult")
  private String arbitrateResult = null;

  @JsonProperty("signAndIssueResult")
  private String signAndIssueResult = null;

  @JsonProperty("generateSafeNoticeResult")
  private String generateSafeNoticeResult = null;

  @JsonProperty("generateBugfixSafeNoticeResult")
  private String generateBugfixSafeNoticeResult = null;

  @JsonProperty("releaseSafeNoticeResult")
  private String releaseSafeNoticeResult = null;

  @JsonProperty("collectBugfixResult")
  private String collectBugfixResult = null;

  @JsonProperty("publicityIssueAddressResult")
  private String publicityIssueAddressResult = null;

  @JsonProperty("executeSbomResult")
  private String executeSbomResult = null;

  @JsonProperty("fileArchiveStatus")
  private String fileArchiveStatus = null;

  @JsonProperty("tagStatus")
  private String tagStatus = null;

  @JsonProperty("executeFileArchiveStatus")
  private String executeFileArchiveStatus = null;

  @JsonProperty("confirmCveNoticeStatus")
  private String confirmCveNoticeStatus = null;

  public JenkinsJobExecStatusModel id(String id) {
    this.id = id;
    return this;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public JenkinsJobExecStatusModel reviewId(String reviewId) {
    this.reviewId = reviewId;
    return this;
  }

  public String getReviewId() {
    return reviewId;
  }

  public void setReviewId(String reviewId) {
    this.reviewId = reviewId;
  }

  public JenkinsJobExecStatusModel startModule(String startModule) {
    this.startModule = startModule;
    return this;
  }

  public String getStartModule() {
    return startModule;
  }

  public void setStartModule(String startModule) {
    this.startModule = startModule;
  }

  public JenkinsJobExecStatusModel checkBaseline(String checkBaseline) {
    this.checkBaseline = checkBaseline;
    return this;
  }

  public String getCheckBaseline() {
    return checkBaseline;
  }

  public void setCheckBaseline(String checkBaseline) {
    this.checkBaseline = checkBaseline;
  }

  public JenkinsJobExecStatusModel checkVersion(String checkVersion) {
    this.checkVersion = checkVersion;
    return this;
  }

  public String getCheckVersion() {
    return checkVersion;
  }

  public void setCheckVersion(String checkVersion) {
    this.checkVersion = checkVersion;
  }

  public JenkinsJobExecStatusModel createOrUpdateRepo(String createOrUpdateRepo) {
    this.createOrUpdateRepo = createOrUpdateRepo;
    return this;
  }

  public String getCreateOrUpdateRepo() {
    return createOrUpdateRepo;
  }

  public void setCreateOrUpdateRepo(String createOrUpdateRepo) {
    this.createOrUpdateRepo = createOrUpdateRepo;
  }

  public JenkinsJobExecStatusModel delPkgOrRepo(String delPkgOrRepo) {
    this.delPkgOrRepo = delPkgOrRepo;
    return this;
  }

  public String getDelPkgOrRepo() {
    return delPkgOrRepo;
  }

  public void setDelPkgOrRepo(String delPkgOrRepo) {
    this.delPkgOrRepo = delPkgOrRepo;
  }

  public JenkinsJobExecStatusModel sendEmail(String sendEmail) {
    this.sendEmail = sendEmail;
    return this;
  }

  public String getSendEmail() {
    return sendEmail;
  }

  public void setSendEmail(String sendEmail) {
    this.sendEmail = sendEmail;
  }

  public JenkinsJobExecStatusModel sendData(String sendData) {
    this.sendData = sendData;
    return this;
  }

  public String getSendData() {
    return sendData;
  }

  public void setSendData(String sendData) {
    this.sendData = sendData;
  }

  public JenkinsJobExecStatusModel cvrfAndUpdateInfo(String cvrfAndUpdateInfo) {
    this.cvrfAndUpdateInfo = cvrfAndUpdateInfo;
    return this;
  }

  public String getCvrfAndUpdateInfo() {
    return cvrfAndUpdateInfo;
  }

  public void setCvrfAndUpdateInfo(String cvrfAndUpdateInfo) {
    this.cvrfAndUpdateInfo = cvrfAndUpdateInfo;
  }

  public JenkinsJobExecStatusModel generateSecurityAnnouncement(String generateSecurityAnnouncement) {
    this.generateSecurityAnnouncement = generateSecurityAnnouncement;
    return this;
  }

  public String getGenerateSecurityAnnouncement() {
    return generateSecurityAnnouncement;
  }

  public void setGenerateSecurityAnnouncement(String generateSecurityAnnouncement) {
    this.generateSecurityAnnouncement = generateSecurityAnnouncement;
  }

  public JenkinsJobExecStatusModel radiaAtTest(String radiaAtTest) {
    this.radiaAtTest = radiaAtTest;
    return this;
  }

  public String getRadiaAtTest() {
    return radiaAtTest;
  }

  public void setRadiaAtTest(String radiaAtTest) {
    this.radiaAtTest = radiaAtTest;
  }

  public JenkinsJobExecStatusModel radiaVersionTest(String radiaVersionTest) {
    this.radiaVersionTest = radiaVersionTest;
    return this;
  }

  public String getRadiaVersionTest() {
    return radiaVersionTest;
  }

  public void setRadiaVersionTest(String radiaVersionTest) {
    this.radiaVersionTest = radiaVersionTest;
  }

  public JenkinsJobExecStatusModel getAtTestIsoUrl(String getAtTestIsoUrl) {
    this.getAtTestIsoUrl = getAtTestIsoUrl;
    return this;
  }

  public String getGetAtTestIsoUrl() {
    return getAtTestIsoUrl;
  }

  public void setGetAtTestIsoUrl(String getAtTestIsoUrl) {
    this.getAtTestIsoUrl = getAtTestIsoUrl;
  }

  public JenkinsJobExecStatusModel publishCvrfData(String publishCvrfData) {
    this.publishCvrfData = publishCvrfData;
    return this;
  }

  public String getPublishCvrfData() {
    return publishCvrfData;
  }

  public void setPublishCvrfData(String publishCvrfData) {
    this.publishCvrfData = publishCvrfData;
  }

  public JenkinsJobExecStatusModel pushPublishBulletin(String pushPublishBulletin) {
    this.pushPublishBulletin = pushPublishBulletin;
    return this;
  }

  public String getPushPublishBulletin() {
    return pushPublishBulletin;
  }

  public void setPushPublishBulletin(String pushPublishBulletin) {
    this.pushPublishBulletin = pushPublishBulletin;
  }

  public JenkinsJobExecStatusModel radiaAtTestValidate(String radiaAtTestValidate) {
    this.radiaAtTestValidate = radiaAtTestValidate;
    return this;
  }

  public String getRadiaAtTestValidate() {
    return radiaAtTestValidate;
  }

  public void setRadiaAtTestValidate(String radiaAtTestValidate) {
    this.radiaAtTestValidate = radiaAtTestValidate;
  }

  public JenkinsJobExecStatusModel queryRadiaAtResult(String queryRadiaAtResult) {
    this.queryRadiaAtResult = queryRadiaAtResult;
    return this;
  }

  public String getQueryRadiaAtResult() {
    return queryRadiaAtResult;
  }

  public void setQueryRadiaAtResult(String queryRadiaAtResult) {
    this.queryRadiaAtResult = queryRadiaAtResult;
  }

  public JenkinsJobExecStatusModel virusScan(String virusScan) {
    this.virusScan = virusScan;
    return this;
  }

  public String getVirusScan() {
    return virusScan;
  }

  public void setVirusScan(String virusScan) {
    this.virusScan = virusScan;
  }

  public JenkinsJobExecStatusModel binaryVulnerabilityScan(String binaryVulnerabilityScan) {
    this.binaryVulnerabilityScan = binaryVulnerabilityScan;
    return this;
  }

  public String getBinaryVulnerabilityScan() {
    return binaryVulnerabilityScan;
  }

  public void setBinaryVulnerabilityScan(String binaryVulnerabilityScan) {
    this.binaryVulnerabilityScan = binaryVulnerabilityScan;
  }

  public JenkinsJobExecStatusModel reviewCommentResult(String reviewCommentResult) {
    this.reviewCommentResult = reviewCommentResult;
    return this;
  }

  public String getReviewCommentResult() {
    return reviewCommentResult;
  }

  public void setReviewCommentResult(String reviewCommentResult) {
    this.reviewCommentResult = reviewCommentResult;
  }

  public JenkinsJobExecStatusModel verifySignatureResult(String verifySignatureResult) {
    this.verifySignatureResult = verifySignatureResult;
    return this;
  }

  public String getVerifySignatureResult() {
    return verifySignatureResult;
  }

  public void setVerifySignatureResult(String verifySignatureResult) {
    this.verifySignatureResult = verifySignatureResult;
  }

  public JenkinsJobExecStatusModel releaseToolsSoftwareResult(String releaseToolsSoftwareResult) {
    this.releaseToolsSoftwareResult = releaseToolsSoftwareResult;
    return this;
  }

  public String getReleaseToolsSoftwareResult() {
    return releaseToolsSoftwareResult;
  }

  public void setReleaseToolsSoftwareResult(String releaseToolsSoftwareResult) {
    this.releaseToolsSoftwareResult = releaseToolsSoftwareResult;
  }

  public JenkinsJobExecStatusModel arbitrateResult(String arbitrateResult) {
    this.arbitrateResult = arbitrateResult;
    return this;
  }

  public String getArbitrateResult() {
    return arbitrateResult;
  }

  public void setArbitrateResult(String arbitrateResult) {
    this.arbitrateResult = arbitrateResult;
  }

  public JenkinsJobExecStatusModel signAndIssueResult(String signAndIssueResult) {
    this.signAndIssueResult = signAndIssueResult;
    return this;
  }

  public String getSignAndIssueResult() {
    return signAndIssueResult;
  }

  public void setSignAndIssueResult(String signAndIssueResult) {
    this.signAndIssueResult = signAndIssueResult;
  }

  public JenkinsJobExecStatusModel generateSafeNoticeResult(String generateSafeNoticeResult) {
    this.generateSafeNoticeResult = generateSafeNoticeResult;
    return this;
  }

  public String getGenerateSafeNoticeResult() {
    return generateSafeNoticeResult;
  }

  public void setGenerateSafeNoticeResult(String generateSafeNoticeResult) {
    this.generateSafeNoticeResult = generateSafeNoticeResult;
  }

  public JenkinsJobExecStatusModel generateBugfixSafeNoticeResult(String generateBugfixSafeNoticeResult) {
    this.generateBugfixSafeNoticeResult = generateBugfixSafeNoticeResult;
    return this;
  }

  public String getGenerateBugfixSafeNoticeResult() {
    return generateBugfixSafeNoticeResult;
  }

  public void setGenerateBugfixSafeNoticeResult(String generateBugfixSafeNoticeResult) {
    this.generateBugfixSafeNoticeResult = generateBugfixSafeNoticeResult;
  }

  public JenkinsJobExecStatusModel releaseSafeNoticeResult(String releaseSafeNoticeResult) {
    this.releaseSafeNoticeResult = releaseSafeNoticeResult;
    return this;
  }

  public String getReleaseSafeNoticeResult() {
    return releaseSafeNoticeResult;
  }

  public void setReleaseSafeNoticeResult(String releaseSafeNoticeResult) {
    this.releaseSafeNoticeResult = releaseSafeNoticeResult;
  }

  public JenkinsJobExecStatusModel collectBugfixResult(String collectBugfixResult) {
    this.collectBugfixResult = collectBugfixResult;
    return this;
  }

  public String getCollectBugfixResult() {
    return collectBugfixResult;
  }

  public void setCollectBugfixResult(String collectBugfixResult) {
    this.collectBugfixResult = collectBugfixResult;
  }

  public JenkinsJobExecStatusModel publicityIssueAddressResult(String publicityIssueAddressResult) {
    this.publicityIssueAddressResult = publicityIssueAddressResult;
    return this;
  }

  public String getPublicityIssueAddressResult() {
    return publicityIssueAddressResult;
  }

  public void setPublicityIssueAddressResult(String publicityIssueAddressResult) {
    this.publicityIssueAddressResult = publicityIssueAddressResult;
  }

  public JenkinsJobExecStatusModel executeSbomResult(String executeSbomResult) {
    this.executeSbomResult = executeSbomResult;
    return this;
  }

  public String getExecuteSbomResult() {
    return executeSbomResult;
  }

  public void setExecuteSbomResult(String executeSbomResult) {
    this.executeSbomResult = executeSbomResult;
  }

  public JenkinsJobExecStatusModel fileArchiveStatus(String fileArchiveStatus) {
    this.fileArchiveStatus = fileArchiveStatus;
    return this;
  }

  public String getFileArchiveStatus() {
    return fileArchiveStatus;
  }

  public void setFileArchiveStatus(String fileArchiveStatus) {
    this.fileArchiveStatus = fileArchiveStatus;
  }

  public JenkinsJobExecStatusModel tagStatus(String tagStatus) {
    this.tagStatus = tagStatus;
    return this;
  }

  public String getTagStatus() {
    return tagStatus;
  }

  public void setTagStatus(String tagStatus) {
    this.tagStatus = tagStatus;
  }

  public JenkinsJobExecStatusModel executeFileArchiveStatus(String executeFileArchiveStatus) {
    this.executeFileArchiveStatus = executeFileArchiveStatus;
    return this;
  }

  public String getExecuteFileArchiveStatus() {
    return executeFileArchiveStatus;
  }

  public void setExecuteFileArchiveStatus(String executeFileArchiveStatus) {
    this.executeFileArchiveStatus = executeFileArchiveStatus;
  }

  public JenkinsJobExecStatusModel confirmCveNoticeStatus(String confirmCveNoticeStatus) {
    this.confirmCveNoticeStatus = confirmCveNoticeStatus;
    return this;
  }

  public String getConfirmCveNoticeStatus() {
    return confirmCveNoticeStatus;
  }

  public void setConfirmCveNoticeStatus(String confirmCveNoticeStatus) {
    this.confirmCveNoticeStatus = confirmCveNoticeStatus;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    JenkinsJobExecStatusModel jenkinsJobExecStatusModel = (JenkinsJobExecStatusModel) o;
    return Objects.equals(this.id, jenkinsJobExecStatusModel.id) &&
        Objects.equals(this.reviewId, jenkinsJobExecStatusModel.reviewId) &&
        Objects.equals(this.startModule, jenkinsJobExecStatusModel.startModule) &&
        Objects.equals(this.checkBaseline, jenkinsJobExecStatusModel.checkBaseline) &&
        Objects.equals(this.checkVersion, jenkinsJobExecStatusModel.checkVersion) &&
        Objects.equals(this.createOrUpdateRepo, jenkinsJobExecStatusModel.createOrUpdateRepo) &&
        Objects.equals(this.delPkgOrRepo, jenkinsJobExecStatusModel.delPkgOrRepo) &&
        Objects.equals(this.sendEmail, jenkinsJobExecStatusModel.sendEmail) &&
        Objects.equals(this.sendData, jenkinsJobExecStatusModel.sendData) &&
        Objects.equals(this.cvrfAndUpdateInfo, jenkinsJobExecStatusModel.cvrfAndUpdateInfo) &&
        Objects.equals(this.generateSecurityAnnouncement, jenkinsJobExecStatusModel.generateSecurityAnnouncement) &&
        Objects.equals(this.radiaAtTest, jenkinsJobExecStatusModel.radiaAtTest) &&
        Objects.equals(this.radiaVersionTest, jenkinsJobExecStatusModel.radiaVersionTest) &&
        Objects.equals(this.getAtTestIsoUrl, jenkinsJobExecStatusModel.getAtTestIsoUrl) &&
        Objects.equals(this.publishCvrfData, jenkinsJobExecStatusModel.publishCvrfData) &&
        Objects.equals(this.pushPublishBulletin, jenkinsJobExecStatusModel.pushPublishBulletin) &&
        Objects.equals(this.radiaAtTestValidate, jenkinsJobExecStatusModel.radiaAtTestValidate) &&
        Objects.equals(this.queryRadiaAtResult, jenkinsJobExecStatusModel.queryRadiaAtResult) &&
        Objects.equals(this.virusScan, jenkinsJobExecStatusModel.virusScan) &&
        Objects.equals(this.binaryVulnerabilityScan, jenkinsJobExecStatusModel.binaryVulnerabilityScan) &&
        Objects.equals(this.reviewCommentResult, jenkinsJobExecStatusModel.reviewCommentResult) &&
        Objects.equals(this.verifySignatureResult, jenkinsJobExecStatusModel.verifySignatureResult) &&
        Objects.equals(this.releaseToolsSoftwareResult, jenkinsJobExecStatusModel.releaseToolsSoftwareResult) &&
        Objects.equals(this.arbitrateResult, jenkinsJobExecStatusModel.arbitrateResult) &&
        Objects.equals(this.signAndIssueResult, jenkinsJobExecStatusModel.signAndIssueResult) &&
        Objects.equals(this.generateSafeNoticeResult, jenkinsJobExecStatusModel.generateSafeNoticeResult) &&
        Objects.equals(this.generateBugfixSafeNoticeResult, jenkinsJobExecStatusModel.generateBugfixSafeNoticeResult) &&
        Objects.equals(this.releaseSafeNoticeResult, jenkinsJobExecStatusModel.releaseSafeNoticeResult) &&
        Objects.equals(this.collectBugfixResult, jenkinsJobExecStatusModel.collectBugfixResult) &&
        Objects.equals(this.publicityIssueAddressResult, jenkinsJobExecStatusModel.publicityIssueAddressResult) &&
        Objects.equals(this.executeSbomResult, jenkinsJobExecStatusModel.executeSbomResult) &&
        Objects.equals(this.fileArchiveStatus, jenkinsJobExecStatusModel.fileArchiveStatus) &&
        Objects.equals(this.tagStatus, jenkinsJobExecStatusModel.tagStatus) &&
        Objects.equals(this.executeFileArchiveStatus, jenkinsJobExecStatusModel.executeFileArchiveStatus) &&
        Objects.equals(this.confirmCveNoticeStatus, jenkinsJobExecStatusModel.confirmCveNoticeStatus);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, reviewId, startModule, checkBaseline, checkVersion, createOrUpdateRepo, delPkgOrRepo, sendEmail, sendData, cvrfAndUpdateInfo, generateSecurityAnnouncement, radiaAtTest, radiaVersionTest, getAtTestIsoUrl, publishCvrfData, pushPublishBulletin, radiaAtTestValidate, queryRadiaAtResult, virusScan, binaryVulnerabilityScan, reviewCommentResult, verifySignatureResult, releaseToolsSoftwareResult, arbitrateResult, signAndIssueResult, generateSafeNoticeResult, generateBugfixSafeNoticeResult, releaseSafeNoticeResult, collectBugfixResult, publicityIssueAddressResult, executeSbomResult, fileArchiveStatus, tagStatus, executeFileArchiveStatus, confirmCveNoticeStatus);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class JenkinsJobExecStatusModel {\n");
    
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    reviewId: ").append(toIndentedString(reviewId)).append("\n");
    sb.append("    startModule: ").append(toIndentedString(startModule)).append("\n");
    sb.append("    checkBaseline: ").append(toIndentedString(checkBaseline)).append("\n");
    sb.append("    checkVersion: ").append(toIndentedString(checkVersion)).append("\n");
    sb.append("    createOrUpdateRepo: ").append(toIndentedString(createOrUpdateRepo)).append("\n");
    sb.append("    delPkgOrRepo: ").append(toIndentedString(delPkgOrRepo)).append("\n");
    sb.append("    sendEmail: ").append(toIndentedString(sendEmail)).append("\n");
    sb.append("    sendData: ").append(toIndentedString(sendData)).append("\n");
    sb.append("    cvrfAndUpdateInfo: ").append(toIndentedString(cvrfAndUpdateInfo)).append("\n");
    sb.append("    generateSecurityAnnouncement: ").append(toIndentedString(generateSecurityAnnouncement)).append("\n");
    sb.append("    radiaAtTest: ").append(toIndentedString(radiaAtTest)).append("\n");
    sb.append("    radiaVersionTest: ").append(toIndentedString(radiaVersionTest)).append("\n");
    sb.append("    getAtTestIsoUrl: ").append(toIndentedString(getAtTestIsoUrl)).append("\n");
    sb.append("    publishCvrfData: ").append(toIndentedString(publishCvrfData)).append("\n");
    sb.append("    pushPublishBulletin: ").append(toIndentedString(pushPublishBulletin)).append("\n");
    sb.append("    radiaAtTestValidate: ").append(toIndentedString(radiaAtTestValidate)).append("\n");
    sb.append("    queryRadiaAtResult: ").append(toIndentedString(queryRadiaAtResult)).append("\n");
    sb.append("    virusScan: ").append(toIndentedString(virusScan)).append("\n");
    sb.append("    binaryVulnerabilityScan: ").append(toIndentedString(binaryVulnerabilityScan)).append("\n");
    sb.append("    reviewCommentResult: ").append(toIndentedString(reviewCommentResult)).append("\n");
    sb.append("    verifySignatureResult: ").append(toIndentedString(verifySignatureResult)).append("\n");
    sb.append("    releaseToolsSoftwareResult: ").append(toIndentedString(releaseToolsSoftwareResult)).append("\n");
    sb.append("    arbitrateResult: ").append(toIndentedString(arbitrateResult)).append("\n");
    sb.append("    signAndIssueResult: ").append(toIndentedString(signAndIssueResult)).append("\n");
    sb.append("    generateSafeNoticeResult: ").append(toIndentedString(generateSafeNoticeResult)).append("\n");
    sb.append("    generateBugfixSafeNoticeResult: ").append(toIndentedString(generateBugfixSafeNoticeResult)).append("\n");
    sb.append("    releaseSafeNoticeResult: ").append(toIndentedString(releaseSafeNoticeResult)).append("\n");
    sb.append("    collectBugfixResult: ").append(toIndentedString(collectBugfixResult)).append("\n");
    sb.append("    publicityIssueAddressResult: ").append(toIndentedString(publicityIssueAddressResult)).append("\n");
    sb.append("    executeSbomResult: ").append(toIndentedString(executeSbomResult)).append("\n");
    sb.append("    fileArchiveStatus: ").append(toIndentedString(fileArchiveStatus)).append("\n");
    sb.append("    tagStatus: ").append(toIndentedString(tagStatus)).append("\n");
    sb.append("    executeFileArchiveStatus: ").append(toIndentedString(executeFileArchiveStatus)).append("\n");
    sb.append("    confirmCveNoticeStatus: ").append(toIndentedString(confirmCveNoticeStatus)).append("\n");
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

