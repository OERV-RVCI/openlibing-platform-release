package com.openlibing.platformrelease.openeuler.entity.po;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * 文件发布Model
 *
 * @Author xiongfengbo
 * @since 2022/06/01
 */
@Getter
@Setter
public class PublishPO {
    private String uploadType;
    private String gpgKeyUrl;
    private String keyFileName;
    private String rpmKey;
    private String fileKey;
    private String tempDir;
    private String conflict;
    private String obsUrl;
    private String authorization;
    private String remoteRepoIp;
    private List<PublishFilePO> files = new ArrayList<>();
    private List<RepoIndex> repoIndexList = new ArrayList<>();
    private String publishId;
    private SbomPO sbom;
}
