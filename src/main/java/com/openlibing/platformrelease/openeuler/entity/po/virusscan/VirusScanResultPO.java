package com.openlibing.platformrelease.openeuler.entity.po.virusscan;

import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * @author chentao
 */
@Data
@ToString
public class VirusScanResultPO {
    /**
     * 扫描id(评审单id)
     */
    private String scanId;

    private String result;

    private List<VirusScanDetail> details;
}
