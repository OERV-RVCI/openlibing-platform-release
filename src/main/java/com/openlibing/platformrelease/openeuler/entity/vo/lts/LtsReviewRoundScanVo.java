package com.openlibing.platformrelease.openeuler.entity.vo.lts;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 正式版本评审单扫描轮次
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LtsReviewRoundScanVo {

    public String id;

    public String creatorName;

    public String createTime;

    public String reviewId;

    public String roundId;

    public String scanUrl;

    public String haveBinaryVulnerabilityScan;

    public String haveVirusScan;

    public String haveVerifySignature;

    public String haveSbomStatus;

    public String scanStatus;

    public List<LtsReviewRoundScanAddressVo> addressList;
}