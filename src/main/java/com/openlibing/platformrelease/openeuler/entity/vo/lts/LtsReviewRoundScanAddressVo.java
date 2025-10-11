package com.openlibing.platformrelease.openeuler.entity.vo.lts;

import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsReviewScanTaskModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 正式版本评审单扫描轮次地址
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LtsReviewRoundScanAddressVo {

    public String id;

    public String scanName;

    public String scanUrl;

    public String scanSort;

    public List<LtsReviewScanTaskModel> taskList;
}