package com.openlibing.platformrelease.business.entity.decision;

/**
 * @Title: HwProjectInfoEntity
 * @Package: com.openlibing.platformrelease.business.entity.decision
 * @Description:
 * @Author: lidebin
 * @Date: 2025/3/26 15:28
 * @Version: 1.0
 */

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 华为项目信息实体类，用于映射数据库中的hw_project_info表
 * 该类提供了项目信息的基本属性，包括项目ID、华为项目ID、访问密钥等
 */
@TableName(value = "hw_project_info")
@Data
public class HwProjectInfoEntity {
    /**
     * 项目信息的唯一标识符
     */
    private Integer id;

    /**
     * 项目的唯一标识符，用于关联项目
     */
    private Integer projectId;

    /**
     * 华为云项目的唯一标识符
     */
    private String hwProjectId;

    /**
     * 访问华为云API的访问密钥
     */
    private String ak;

    /**
     * 访问华为云API的秘密密钥
     */
    private String sk;

    /**
     * 华为云服务所在的区域
     */
    private String region;

    /**
     * 账户名称(社区名称)
     */
    private String accountName;

    /**
     * 华为云项目终端节点id
     */
    private String endpointId;
}
