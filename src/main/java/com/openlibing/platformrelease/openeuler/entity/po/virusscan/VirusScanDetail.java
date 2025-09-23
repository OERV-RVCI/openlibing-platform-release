package com.openlibing.platformrelease.openeuler.entity.po.virusscan;

import lombok.*;

/**
 * @author chentao
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class VirusScanDetail {
    /**
     * 扫描id(评审单id)
     */
    private String reviewId;
    /**
     * 文件名
     */
    private String fileName;


    /**
     * 扫描结果
     */
    private String virusScanResult;

    /**
     * 结果明细
     */
    private String details;
}
