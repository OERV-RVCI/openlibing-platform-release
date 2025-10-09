package com.openlibing.platformrelease.openeuler.entity.po.virusscan;

import com.openlibing.platformrelease.openeuler.entity.po.PublishFilePO;
import lombok.Data;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * 病毒扫描
 * @author chentao
 */
@Data
@ToString
public class VirusScanPO {

    /**
     * 扫描id(评审单id)
     */
    private String scanId;

    /**
     * 临时文件路径
     */
    private String tempDir;

    /**
     * 远程地址
     */
    private String remoteRepoIp;

    /**
     * 发布仓已存在发布件处理方式 skip-跳过扫描
     */
    private String conflict;
    /**
     * 扫描发布件
     */
    private List<PublishFilePO> files = new ArrayList<>();
}
