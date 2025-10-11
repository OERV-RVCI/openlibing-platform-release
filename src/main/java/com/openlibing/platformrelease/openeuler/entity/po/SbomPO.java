package com.openlibing.platformrelease.openeuler.entity.po;

import lombok.Getter;
import lombok.Setter;

/**
 * SBOM随发布件归档
 *
 * @Author chentao
 * @since 2022/08/30
 */
@Getter
@Setter
public class SbomPO {
    private String generateSbomUrl;
    private String publishSbomUrl;
    private String querySbomPublishResultUrl;
    private String publishId;
    private String publishResultDetail;
}
