package com.openlibing.platformrelease.openeuler.entity.po;

import lombok.Getter;
import lombok.Setter;

/**
 * 发布文件Model
 *
 * @Author xiongfengbo
 * @since 2022/06/01
 */
@Getter
@Setter
public class PublishFilePO {
    private String name;
    private String size;
    private String parentDir = "";
    private String url;
    private String verifyResult;


    private String sha256;
    private String targetPath;
    private String verifyType = "";
    private String publishResult;
    private String sbomRef;
    private String scanResult;
}
