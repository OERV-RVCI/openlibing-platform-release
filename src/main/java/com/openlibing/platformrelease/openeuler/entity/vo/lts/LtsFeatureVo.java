package com.openlibing.platformrelease.openeuler.entity.vo.lts;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *@author lidebin11
 *@data 2024/10/22 19:51
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LtsFeatureVo {

    private String issue;

    private String issueLink;

    private String feature;

    private String status;

    private String sig;

    private String owner;

    private String ownerLink;
}
