package com.openlibing.platformrelease.openeuler.entity.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 版本待修复问题清单
 */
@Data
public class IssueOwnerVo implements Serializable {

    private String id;
    private String ownerName;
    private String ownerLogin;
    private String ownerId;
    private String ownerRemark;
    private String department;//所属领域
    private String domain;//所属边界
}
