package com.openlibing.platformrelease.openeuler.entity.po;

import com.openlibing.platformrelease.openeuler.enums.PublishReviewCollectionName;
import lombok.Data;
import lombok.ToString;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * 文件配置
 *
 * @Author xiongfengbo
 * @since 2022/06/01
 */
@Data
@ToString
@Document(collection = PublishReviewCollectionName.PUBLISH_REVIEW_CONFIG)
public class PublishConfig {
    @Field("project_id")
    private String projectId;

    @Field("conflict")
    private String conflict;

    @Field("gpg_url")
    private String gpgUrl;

    @Field("gpg_name")
    private String gpgName;

    @Field("rpm_key")
    private String rpmKey;

    @Field("publish_service")
    private String publishService;

    @Field("publish_result")
    private String publishResult;

    @Field("repo_url")
    private String repoUrl;

    @Field("upload_type")
    private String uploadType;

    @Field("obs_url")
    private String obsUrl;

    @Field("remote_ip")
    private String remoteIp;

    @Field("generate_sbom_url")
    private String generateSbomUrl;

    @Field("publish_sbom_file_url")
    private String publishSbomFileUrl;

    @Field("query_sbom_publish_result_url")
    private String querySbomPublishResultUrl;

    @Field("push_bulletin_url")
    private String pushBulletinUrl;

    @Field("sbom_publish_result")
    private String sbomPublishResult;

    @Field("asc_file_key")
    private String fileKey;

    /**
     * mindspore的发布目录，前端页面填写而来
     */
    private String publishPath;

    /**
     * openeuler 触发cve-manager操作的url
     */
    @Field("generate_sa")
    private String generateSA;

    @Field("delete_cve")
    private String deleteCVE;

    @Field("delete_sa")
    private String deleteSA;

    @Field("sync_unaffected_cve")
    private String syncUnaffectedCVE;

    @Field("sync_sa")
    private String syncSA;

    @Field("sync_all")
    private String syncAll;

    @Field("generate_xml")
    private String generateXml;

    @Field("inspection_xml")
    private String inspectionXml;

    /**
     * 查询radiaTest版本测试结果地址
     */
    @Field("query_version_test_url")
    private String queryVersionTestUrl;

    /**
     * 查询radiaTest AT测试结果地址
     */
    @Field("query_at_test_url")
    private String queryAtTestUrl;

    /**
     * 触发radiaTest AT测试地址
     */
    @Field("trigger_at_test_url")
    private String triggerAtTestUrl;

    /**
     * mindspore地址映射
     */
    @Field("publish_root_map")
    private String publishRootMap;

    /**
     * openQa地址，查询AT测试结果
     */
    @Field("open_qa_url")
    private String openQaUrl;

    /**
     * 执行病毒扫描
     */
    @Field("execute_virus_scan_url")
    private String virusScanUrl;

    /**
     * 执行病毒扫描
     */
    @Field("query_virus_scan_url")
    private String queryVirusScanResultUrl;

    /**
     * 正式repo地址
     */
    @Field("official_repo_address_url")
    private String officialRepoAddress;

    //公示ISSUE链接owner
    @Field("publicity_issue_owner")
    private String publicityIssueOwner;
    //公示ISSUE链接repo
    @Field("publicity_issue_repo")
    private String publicityIssueRepo;

    //cve发布安全公告key
    @Field("release_cve_security_bulletin_key")
    private String releaseCveSecurityBulletinKey;
    //cve发布安全公告value
    @Field("release_cve_security_bulletin_value")
    private String releaseCveSecurityBulletinValue;

    @Field("issue_version_manager")
    private String issueVersionManager;
    @Field("issue_developers")
    private String issueDevelopers;
    @Field("issue_safety_committee")
    private String issueSafetyCommittee;
    @Field("issues_testers")
    private String issuesTesters;
}

